package rulemaki.red

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import rulemaki.datos.*
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val SENAL = 60.seconds
private val REINTENTO = 2.seconds

/**
 * Lo que necesitan las pantallas. [codigo] es la mesa en la que está este móvil y [mesa] lo que se sabe de ella: es null
 * mientras se conecta. [ocupado] evita pulsar dos veces mientras contesta el servidor; sumar piezas nunca espera.
 */
data class EstadoPartida(
    val codigo: String? = null,
    val mesa: Mesa? = null,
    val miId: String? = null,
    val conectada: Boolean = false,
    val ocupado: Boolean = false,
    /** Las piezas que cuenta este móvil, aunque el servidor aún no las tenga. */
    val cuentas: Map<String, Int> = emptyMap(),
    /** Lo que puede salir en la ruleta. Es null hasta que se abre, porque antes son secretos. */
    val retos: List<Reto>? = null,
    val aviso: String? = null,
) {
    val soyAnfitrion: Boolean get() = mesa != null && mesa.anfitrion == miId
    val yo: Jugador? get() = mesa?.jugador(miId)
    fun piezasDe(id: String): Int = cuentas[id] ?: mesa?.marcadorDe(id)?.piezas ?: 0
}

/** Une las pantallas con el servidor: cada botón llama a una función de aquí y los cambios vuelven por [estado]. */
class Partida(
    private val preferencias: Preferencias,
    transporte: Transporte,
    direccion: String = DIRECCION_SERVIDOR,
    claveApi: String = CLAVE_API,
    private val azar: Random = AzarSeguro,
    private val reloj: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    private val guardado get() = preferencias.datos.value
    private val identidad = Identidad(transporte, claveApi, { guardado.llave }, { llave -> preferencias.cambiar { copy(llave = llave) } })
    private val servidor = Servidor(direccion, transporte, identidad)

    private val _estado = MutableStateFlow(EstadoPartida(codigo = guardado.mesa))
    val estado: StateFlow<EstadoPartida> = _estado.asStateFlow()

    /** Lo que va adelantado el servidor respecto a este móvil, que puede tener mal la hora. */
    private var desfase = 0L
    private var saliendo = false
    private var ultimoGesto = Long.MIN_VALUE / 2
    /** Las piezas, la señal y la salida van de una en una: así no llegan desordenadas. */
    private val turno = Mutex()

    /** La hora del servidor, en milisegundos. */
    fun ahora(): Long = reloj() + desfase

    // ---------- Conexión ----------

    /** Mantiene la mesa al día mientras la app está a la vista. No termina: se cancela al ocultarla. */
    suspend fun sincronizar() {
        // Un envío que se cortó al ocultar la app no se sabe si llegó: se repite.
        cambiarCuentas { it.alFallar() }
        _estado.map { it.codigo }.distinctUntilChanged().collectLatest { codigo ->
            if (codigo != null) coroutineScope {
                launch { mantenerConexion(codigo) }
                launch { enviarPiezas(codigo) }
                launch { darSenal(codigo) }
                launch { cerrarRecuento() }
                launch { traerRetos(codigo) }
            }
        }
    }

    private suspend fun mantenerConexion(codigo: String) {
        var rechazos = 0
        while (true) {
            try {
                val miId = identidad.miId()
                var json: JsonElement = JsonNull
                var primera = true
                servidor.escuchar("mesas/$codigo").collect { novedades ->
                    val cambios = novedades.filterIsInstance<Novedad.Sustituir>()
                    if (cambios.isEmpty()) return@collect
                    rechazos = 0
                    cambios.forEach { json = json.con(it.ruta, it.valor) }
                    recibir(codigo, miId, leerMesa(codigo, json), primera)
                    primera = false
                }
            } catch (error: ErrorDeRed) {
                if (error.rechazado) {
                    // Puede haber caducado el permiso. Si con uno nuevo tampoco deja, la mesa ha caducado.
                    identidad.olvidarPermiso()
                    if (++rechazos >= 2) {
                        intentar { borrarMesa(codigo) }
                        return dejarMesa(codigo, "Esta mesa ha caducado.")
                    }
                }
            }
            _estado.update { if (it.codigo == codigo) it.copy(conectada = false) else it }
            delay(REINTENTO)
        }
    }

    private fun recibir(codigo: String, miId: String, mesa: Mesa?, primera: Boolean) {
        when {
            mesa == null -> dejarMesa(codigo, "La mesa se ha cerrado.")
            mesa.jugador(miId) == null -> dejarMesa(codigo, "Ya no estás en la mesa.")
            _estado.value.codigo == codigo -> {
                ponerCuentas(mesa, miId, primera)
                _estado.update {
                    val retos = it.retos.takeIf { _ -> mesa.estado == Estado.RULETA && it.mesa?.partida == mesa.partida }
                    it.copy(mesa = mesa, miId = miId, conectada = true, retos = retos)
                }
            }
        }
    }

    private fun dejarMesa(codigo: String, aviso: String? = null) {
        if (_estado.value.codigo != codigo) return
        preferencias.cambiar { copy(mesa = null, cuentas = Cuentas()) }
        // A quien sale por su cuenta no hay que explicarle por qué está fuera.
        _estado.update { EstadoPartida(miId = it.miId, ocupado = it.ocupado, aviso = aviso.takeIf { !saliendo }) }
    }

    /** Dice cada minuto que este móvil sigue aquí. De paso, aprende la hora del servidor. */
    private suspend fun darSenal(codigo: String) {
        _estado.first { it.conectada }
        while (true) {
            intentar {
                turno.withLock {
                    if (saliendo || _estado.value.codigo != codigo) return
                    val antes = reloj()
                    val hora = servidor.guardarHora("mesas/$codigo/visto/${identidad.miId()}")
                    if (hora != null) desfase = hora - (antes + reloj()) / 2
                }
            }
            delay(SENAL)
        }
    }

    // ---------- Piezas ----------

    /** Suma o resta al momento. El envío va por detrás, en [enviarPiezas]. */
    fun contar(id: String, cambio: Int) {
        val actual = _estado.value
        if (!puedeContar(actual.mesa ?: return, actual.miId ?: return, id)) return
        cambiarCuentas(id) { it.pulsar(cambio) }
    }

    private suspend fun enviarPiezas(codigo: String) {
        combine(_estado, preferencias.datos) { actual, datos -> actual to datos.cuentas }.conflate().collect {
            while (true) {
                val actual = _estado.value
                // Sin conexión, lo que se sabe de la mesa puede ser viejo. Al volver se envía todo junto.
                val mesa = actual.mesa?.takeIf { actual.conectada } ?: break
                val miId = actual.miId ?: break
                val id = guardado.cuentas.de.entries.find { it.value.porEnviar != null && puedeContar(mesa, miId, it.key) }?.key ?: break
                val enviado = intentar { enviarCuenta(id) { total -> servidor.guardar("mesas/$codigo/marcador/$id/piezas", total) } }
                if (!enviado) delay(REINTENTO)
            }
        }
    }

    /** Hace un envío que lleva el total de [id] y apunta si ha llegado. */
    private suspend fun enviarCuenta(id: String, enviar: suspend (JsonPrimitive) -> Unit) = turno.withLock {
        cambiarCuentas(id) { it.alEnviar() }
        var llegado = false
        try {
            enviar(JsonPrimitive(guardado.cuentas.de[id]?.enviando ?: 0))
            llegado = true
        } finally {
            cambiarCuentas(id) { if (llegado) it.alConfirmar() else it.alFallar() }
        }
    }

    /** Pone al día lo que cuenta este móvil con lo que dice el servidor. */
    private fun ponerCuentas(mesa: Mesa, miId: String, primera: Boolean) {
        val anteriores = guardado.cuentas.takeIf { it.mesa == mesa.codigo && it.partida == mesa.partida }?.de.orEmpty()
        val mias = mesa.jugadores.filter { it.id == miId || (it.aMano && mesa.anfitrion == miId) }.associate { jugador ->
            val servidor = mesa.marcadorDe(jugador.id).piezas
            val cuenta = anteriores[jugador.id]
            jugador.id to when {
                cuenta == null -> Contador(servidor)
                primera -> cuenta.alReconectar(servidor)
                else -> cuenta.alAvisar(servidor)
            }
        }
        guardarCuentas(Cuentas(mesa.codigo, mesa.partida, mias))
    }

    private fun cambiarCuentas(id: String? = null, cambio: (Contador) -> Contador) {
        val cuentas = guardado.cuentas
        guardarCuentas(cuentas.copy(de = cuentas.de.mapValues { if (id == null || it.key == id) cambio(it.value) else it.value }))
    }

    private fun guardarCuentas(cuentas: Cuentas) {
        preferencias.cambiar { copy(cuentas = cuentas) }
        _estado.update { it.copy(cuentas = cuentas.de.mapValues { cuenta -> cuenta.value.total }) }
    }

    // ---------- Entrar y salir ----------

    suspend fun crearMesa() = hacer {
        val nombre = miNombre() ?: return@hacer
        val miId = identidad.miId()
        val mesa = objeto(
            "info" to objeto(
                "version" to JsonPrimitive(VERSION_MESA),
                "anfitrion" to JsonPrimitive(miId),
                "creadaEn" to HORA_DEL_SERVIDOR,
                "partida" to JsonPrimitive(1),
                "estado" to JsonPrimitive("espera"),
                "quitados" to quitados(guardado.quitados),
            ),
            "asientos" to objeto("s0" to JsonPrimitive(miId)),
            "jugadores" to objeto(miId to ficha(nombre, sushiDe(guardado.sushi), accesorioDe(guardado.accesorio), 0)),
            "visto" to objeto(miId to HORA_DEL_SERVIDOR),
        )
        suspend fun crear(codigo: String): String {
            // El código pudo ser de una mesa caducada: sus retos se borran.
            servidor.cambiar(mapOf("mesas/$codigo" to mesa, "retos/$codigo" to JsonNull))
            return codigo
        }
        val codigo = try {
            crear(crearCodigo(azar))
        } catch (error: ErrorDeRed) {
            // Rechazado: lo normal es que ese código ya esté en uso. Se prueba con otro una vez.
            if (!error.rechazado) throw error
            crear(crearCodigo(azar))
        }
        entrar(codigo)
    }

    suspend fun unirse(texto: String) = hacer {
        val nombre = miNombre() ?: return@hacer
        val codigo = limpiarCodigo(texto)
        if (codigo.length != LARGO_CODIGO) return@hacer avisar("El código tiene $LARGO_CODIGO letras y números.")
        val miId = identidad.miId()
        // Si dos personas se sientan a la vez en el mismo sitio, la segunda prueba con el siguiente.
        repeat(4) { intento ->
            val json = try {
                servidor.leer("mesas/$codigo")
            } catch (error: ErrorDeRed) {
                if (error.rechazado) null else throw error
            }
            if ((versionDeMesa(json) ?: 0) > VERSION_MESA) return@hacer avisar("Esta mesa es de una versión más nueva. Actualiza la app.")
            val mesa = leerMesa(codigo, json) ?: return@hacer avisar("No hay ninguna mesa con ese código.")
            when (comprobarEntrada(mesa, miId, nombre)) {
                Entrada.PUEDE -> Unit
                Entrada.LLENA -> return@hacer avisar("La mesa está llena: caben $MAXIMO_JUGADORES.")
                Entrada.CERRADA -> return@hacer avisar("Esta partida ya está acabando. Espera a la siguiente.")
                Entrada.NOMBRE_REPETIDO -> return@hacer avisar("Ya hay alguien que se llama $nombre. Usa otro nombre.")
            }
            try {
                servidor.cambiar(enMesa(codigo, sentarme(mesa, miId, nombre)))
                return@hacer entrar(codigo)
            } catch (error: ErrorDeRed) {
                if (!error.rechazado || intento == 3) throw error
            }
        }
    }

    /** Quien ya estaba conserva su sitio. */
    private fun sentarme(mesa: Mesa, miId: String, nombre: String): Map<String, JsonElement> {
        val sushi = sushiDe(guardado.sushi)
        val accesorio = accesorioDe(guardado.accesorio)
        val sitio = if (mesa.jugador(miId) != null) {
            mapOf(
                "jugadores/$miId/nombre" to JsonPrimitive(nombre),
                "jugadores/$miId/sushi" to JsonPrimitive(sushi.name),
                "jugadores/$miId/accesorio" to JsonPrimitive(accesorio.name),
            )
        } else sentar(miId, nombre, sushi, accesorio, asientoLibre(mesa) ?: 0)
        return sitio + ("visto/$miId" to HORA_DEL_SERVIDOR)
    }

    private fun sentar(id: String, nombre: String, sushi: Sushi, accesorio: Accesorio, asiento: Int, aMano: Boolean = false) = mapOf(
        "jugadores/$id" to ficha(nombre, sushi, accesorio, asiento, aMano),
        "asientos/s$asiento" to JsonPrimitive(id),
    )

    private fun entrar(codigo: String) {
        preferencias.cambiar { copy(mesa = codigo, cuentas = Cuentas()) }
        _estado.update { EstadoPartida(codigo = codigo, miId = it.miId, ocupado = it.ocupado) }
    }

    /**
     * En la espera se libera el sitio. Con la partida empezada, salir cuenta como haber terminado: así no sirve para
     * librarse del reto. Si salía el anfitrión, el mando pasa a otro; si no queda nadie con móvil, se borra la mesa.
     */
    suspend fun salir() = hacer {
        val actual = _estado.value
        val codigo = actual.codigo ?: return@hacer
        val mesa = actual.mesa
        val miId = actual.miId
        saliendo = true
        try {
            if (mesa != null && miId != null) try {
                val heredero = siguienteAnfitrion(mesa)
                when {
                    heredero == null && mesa.anfitrion == miId -> turno.withLock { borrarMesa(codigo) }
                    else -> {
                        val mando = if (mesa.anfitrion == miId) mapOf("info/anfitrion" to JsonPrimitive(heredero!!.id)) else emptyMap()
                        irse(mesa, miId, mando)
                    }
                }
            } catch (error: ErrorDeRed) {
                // Un jugador puede irse aunque no tenga conexión. El anfitrión no, porque la mesa se quedaría sin nadie al mando.
                if (mesa.anfitrion == miId) throw error
            }
            dejarMesa(codigo)
        } finally {
            saliendo = false
        }
    }

    private suspend fun irse(mesa: Mesa, miId: String, mando: Map<String, JsonElement>) {
        val sinSenal = mando + ("visto/$miId" to JsonNull)
        when {
            mesa.estado == Estado.ESPERA -> turno.withLock { servidor.cambiar(enMesa(mesa.codigo, mando + quitar(mesa.jugador(miId)!!))) }
            puedeContar(mesa, miId, miId) -> enviarCuenta(miId) { total ->
                servidor.cambiar(enMesa(mesa.codigo, sinSenal + mapOf("marcador/$miId/piezas" to total, "marcador/$miId/terminado" to HORA_DEL_SERVIDOR)))
            }
            else -> turno.withLock { servidor.cambiar(enMesa(mesa.codigo, sinSenal)) }
        }
    }

    private suspend fun borrarMesa(codigo: String) = servidor.cambiar(mapOf("mesas/$codigo" to JsonNull, "retos/$codigo" to JsonNull))

    private fun miNombre(): String? = guardado.nombre.ifEmpty {
        avisar("Escribe tu nombre.")
        null
    }

    // ---------- Durante la partida ----------

    /** Cambia el sushi y el accesorio, también para los demás. */
    suspend fun cambiarAspecto(sushi: Sushi, accesorio: Accesorio) = enPartida { mesa, miId ->
        preferencias.ponerSushi(sushi)
        preferencias.ponerAccesorio(accesorio)
        servidor.cambiar(
            enMesa(mesa.codigo, mapOf("jugadores/$miId/sushi" to JsonPrimitive(sushi.name), "jugadores/$miId/accesorio" to JsonPrimitive(accesorio.name))),
        )
    }

    /** Guarda los retos, que pueden ser ninguno, y pasa a la mesa. */
    suspend fun guardarRetos(textos: List<String>) = enPartida { mesa, miId ->
        val retos = limpiarRetos(textos).mapIndexed { i, texto -> "r${i + 1}" to JsonPrimitive(texto) }
        val valor = if (retos.isEmpty()) JsonNull else JsonObject(retos.toMap() + ("partida" to JsonPrimitive(mesa.partida)))
        servidor.cambiar(mapOf("retos/${mesa.codigo}/$miId" to valor, "mesas/${mesa.codigo}/marcador/$miId/listo" to JsonPrimitive(true)))
    }

    /** Uno mismo, un invitado o, si es el anfitrión, cualquiera. */
    suspend fun terminar(id: String) = enPartida { mesa, miId ->
        val ruta = "mesas/${mesa.codigo}/marcador/$id"
        val terminado = "$ruta/terminado" to HORA_DEL_SERVIDOR
        when {
            mesa.estado != Estado.JUGANDO || mesa.marcadorDe(id).terminado != null -> Unit
            puedeContar(mesa, miId, id) -> enviarCuenta(id) { servidor.cambiar(mapOf("$ruta/piezas" to it, terminado)) }
            else -> try {
                servidor.guardar("$ruta/terminado", HORA_DEL_SERVIDOR)
            } catch (error: ErrorDeRed) {
                // Si no llegó a apuntar nada, hay que ponerle el 0.
                if (!error.rechazado) throw error
                servidor.cambiar(mapOf("$ruta/piezas" to JsonPrimitive(0), terminado))
            }
        }
    }

    suspend fun volverAComer(id: String) = enPartida { mesa, _ ->
        val ruta = "mesas/${mesa.codigo}/marcador/$id"
        if (id !in guardado.cuentas.de) return@enPartida
        enviarCuenta(id) { servidor.cambiar(mapOf("$ruta/terminado" to JsonNull, "$ruta/piezas" to it)) }
    }

    /** No avisa si falla: un gesto que llega tarde no tiene gracia. */
    suspend fun hacerGesto(gesto: Gesto) {
        val actual = _estado.value
        val mesa = actual.mesa ?: return
        val miId = actual.miId ?: return
        if (reloj() - ultimoGesto < ESPERA_GESTO_MS) return
        ultimoGesto = reloj()
        intentar {
            servidor.guardar("mesas/${mesa.codigo}/gestos/$miId", objeto("tipo" to JsonPrimitive(gesto.name), "momento" to HORA_DEL_SERVIDOR))
        }
    }

    /** Lo puede pedir cualquier móvil: el servidor comprueba que todos terminaron hace 10 segundos. El anfitrión va primero. */
    private suspend fun cerrarRecuento() {
        _estado.map { it.mesa }.distinctUntilChanged().collectLatest { mesa ->
            if (mesa == null) return@collectLatest
            while (true) {
                val falta = faltaParaCerrar(mesa, ahora()) ?: return@collectLatest
                delay((falta + if (mesa.anfitrion == _estado.value.miId) 200 else 1500 + azar.nextInt(1500)).milliseconds)
                val minimo = perdedores(mesa).firstOrNull()?.let { mesa.marcadorDe(it.id).piezas } ?: return@collectLatest
                intentar {
                    servidor.cambiar(enMesa(mesa.codigo, mapOf("info/estado" to JsonPrimitive("clasificacion"), "info/minimo" to JsonPrimitive(minimo))))
                }
                delay(REINTENTO)
            }
        }
    }

    // ---------- Ruleta ----------

    suspend fun abrirRuleta() = enPartida { mesa, _ -> servidor.guardar("mesas/${mesa.codigo}/info/estado", JsonPrimitive("ruleta")) }

    private suspend fun traerRetos(codigo: String) {
        _estado.map { it.mesa?.partida.takeIf { _ -> it.mesa?.estado == Estado.RULETA } }.distinctUntilChanged().collectLatest { partida ->
            while (partida != null) {
                val traidos = intentar {
                    val mesa = _estado.value.mesa
                    // Los de quien fue expulsado no cuentan.
                    val escritos = leerRetos(servidor.leer("retos/$codigo"), partida).filter { mesa?.jugador(it.autor) != null }
                    _estado.update { it.copy(retos = retosEnJuego(escritos, mesa?.quitados.orEmpty())) }
                }
                if (traidos) break
                delay(REINTENTO)
            }
        }
    }

    /** Gira la ruleta de [por]. El servidor solo admite un resultado por persona. */
    suspend fun girar(por: String) = enPartida { mesa, miId ->
        val retos = _estado.value.retos?.ifEmpty { null } ?: return@enPartida
        if (!puedeGirar(mesa, miId, por, ahora())) return@enPartida
        val reto = sortearReto(retos, mesa.ruleta.values, azar)
        servidor.guardar(
            "mesas/${mesa.codigo}/ruleta/$por",
            objeto(
                "autor" to JsonPrimitive(reto.autor), "reto" to JsonPrimitive(reto.clave),
                "texto" to JsonPrimitive(reto.texto), "momento" to HORA_DEL_SERVIDOR,
            ),
        )
    }

    // ---------- Anfitrión. El servidor comprueba que lo es. ----------

    suspend fun anadirInvitado(nombre: String, sushi: Sushi, accesorio: Accesorio) = enPartida { mesa, _ ->
        val limpio = limpiarNombre(nombre)
        if (limpio.isEmpty()) return@enPartida
        if (nombreRepetido(mesa, limpio, null)) return@enPartida avisar("Ya hay alguien que se llama $limpio.")
        val asiento = asientoLibre(mesa) ?: return@enPartida avisar("La mesa está llena: caben $MAXIMO_JUGADORES.")
        servidor.cambiar(enMesa(mesa.codigo, sentar("mano-${crearCodigo(azar)}", limpio, sushi, accesorio, asiento, aMano = true)))
    }

    /** Qué sugerencias no salen. Solo se puede cambiar antes de empezar, y su móvil lo recuerda para la próxima mesa. */
    suspend fun elegirRetos(quitados: Set<String>) = enPartida { mesa, _ ->
        servidor.guardar("mesas/${mesa.codigo}/info/quitados", quitados(quitados))
        preferencias.ponerQuitados(quitados)
    }

    suspend fun quitarJugador(id: String) = enPartida { mesa, _ ->
        servidor.cambiar(enMesa(mesa.codigo, quitar(mesa.jugador(id) ?: return@enPartida)))
    }

    suspend fun empezar() = enPartida { mesa, _ ->
        if (!puedeEmpezar(mesa)) return@enPartida avisar("Hacen falta $MINIMO_JUGADORES personas para empezar.")
        servidor.guardar("mesas/${mesa.codigo}/info/estado", JsonPrimitive("jugando"))
    }

    suspend fun pasarElMando(id: String) = enPartida { mesa, _ -> servidor.guardar("mesas/${mesa.codigo}/info/anfitrion", JsonPrimitive(id)) }

    suspend fun cogerElMando() = enPartida { mesa, miId ->
        if (puedeCogerElMando(mesa, miId, ahora())) servidor.guardar("mesas/${mesa.codigo}/info/anfitrion", JsonPrimitive(miId))
    }

    /** Vuelve a la espera con los mismos jugadores, menos los que se fueron. */
    suspend fun jugarOtraVez() = enPartida { mesa, _ ->
        val fuera = (mesa.jugadores - siguenEnLaMesa(mesa).toSet()).map { mapOf("jugadores/${it.id}" to JsonNull, "asientos/s${it.asiento}" to JsonNull) }
        servidor.cambiar(
            enMesa(
                mesa.codigo,
                mapOf(
                    "info/estado" to JsonPrimitive("espera"), "info/partida" to JsonPrimitive(mesa.partida + 1), "info/minimo" to JsonNull,
                    "marcador" to JsonNull, "gestos" to JsonNull, "ruleta" to JsonNull,
                ) + fuera.flatMap { it.entries }.associate { it.key to it.value },
            ),
        )
    }

    // ---------- Común ----------

    fun avisoVisto() = _estado.update { it.copy(aviso = null) }

    private fun avisar(texto: String) = _estado.update { it.copy(aviso = texto) }

    private suspend fun enPartida(accion: suspend (Mesa, String) -> Unit) = hacer {
        val actual = _estado.value
        accion(actual.mesa ?: return@hacer, actual.miId ?: return@hacer)
    }

    /** Hace una cosa cada vez y convierte los fallos en avisos. */
    private suspend fun hacer(accion: suspend () -> Unit) {
        if (_estado.value.ocupado) return
        _estado.update { it.copy(ocupado = true, aviso = null) }
        try {
            accion()
        } catch (error: ErrorDeRed) {
            avisar(if (error.rechazado) "El servidor no lo ha permitido. Vuelve a intentarlo." else "No hay conexión. Vuelve a intentarlo.")
        } finally {
            _estado.update { it.copy(ocupado = false) }
        }
    }

    /** Para lo que va por detrás: si falla, no molesta. Devuelve si ha salido bien. */
    private inline fun intentar(accion: () -> Unit): Boolean = try {
        accion()
        true
    } catch (error: CancellationException) {
        throw error
    } catch (_: ErrorDeRed) {
        false
    }
}

private fun objeto(vararg campos: Pair<String, JsonElement>) = JsonObject(campos.toMap())

private fun quitados(claves: Set<String>): JsonElement = if (claves.isEmpty()) JsonNull else JsonPrimitive(claves.joinToString(","))

private fun enMesa(codigo: String, cambios: Map<String, JsonElement>) = cambios.mapKeys { "mesas/$codigo/${it.key}" }

private fun ficha(nombre: String, sushi: Sushi, accesorio: Accesorio, asiento: Int, aMano: Boolean = false) = JsonObject(
    buildMap {
        put("nombre", JsonPrimitive(nombre))
        put("sushi", JsonPrimitive(sushi.name))
        put("accesorio", JsonPrimitive(accesorio.name))
        put("asiento", JsonPrimitive("s$asiento"))
        put("entrada", HORA_DEL_SERVIDOR)
        if (aMano) put("aMano", JsonPrimitive(true))
    },
)

/** Borra todo lo de alguien, incluido su sitio. */
private fun quitar(jugador: Jugador): Map<String, JsonElement> =
    listOf("jugadores", "visto", "marcador", "gestos").associate { "$it/${jugador.id}" to JsonNull } + ("asientos/s${jugador.asiento}" to JsonNull)
