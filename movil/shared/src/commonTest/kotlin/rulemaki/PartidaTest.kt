package rulemaki

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.red.Partida
import rulemaki.red.con
import kotlin.random.Random
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class PartidaTest {
    /** Un móvil con la app abierta. [abrir] y [cerrar] imitan ocultarla o que el sistema la cierre. */
    private inner class Movil(private val prueba: Escena, val almacen: AlmacenDePrueba, desfase: Long = 0) {
        val conexion = prueba.firebase.Conexion()
        private val ambito = prueba.ambito
        val partida = Partida(
            Preferencias(almacen), conexion, "https://prueba", "clave", Random(5), reloj = { prueba.hora() + desfase },
        )
        private var tarea: Job? = null
        val estado: EstadoPartida get() = partida.estado.value
        val mesa: Mesa get() = estado.mesa!!
        val id: String get() = estado.miId!!

        fun abrir() = apply { tarea = ambito.backgroundScope.launch { partida.sincronizar() } }
        fun cerrar() { tarea?.cancel() }
        fun come(veces: Int, id: String = this.id) = repeat(veces) { partida.contar(id, 1) }
    }

    private inner class Escena(val ambito: TestScope) {
        fun hora() = 1_000_000L + ambito.testScheduler.currentTime
        val firebase = FirebaseDePrueba(::hora)

        fun movil(nombre: String, desfase: Long = 0) = Movil(this, AlmacenDePrueba("""{"nombre":"$nombre"}"""), desfase).abrir()
        /** El mismo móvil tras cerrar la app del todo. */
        fun reabrir(movil: Movil) = Movil(this, movil.almacen).abrir()

        suspend fun mesaDe(vararg nombres: String, empezada: Boolean = true): List<Movil> {
            val moviles = nombres.map { movil(it) }
            moviles.first().partida.crearMesa()
            ambito.runCurrent()
            moviles.drop(1).forEach {
                it.partida.unirse(moviles.first().estado.codigo!!.lowercase())
                ambito.runCurrent()
            }
            if (empezada) moviles.first().partida.empezar()
            ambito.runCurrent()
            return moviles
        }

        fun pasan(milisegundos: Long) {
            ambito.advanceTimeBy(milisegundos)
            ambito.runCurrent()
        }
        fun ya() = ambito.runCurrent()
        fun piezas(movil: Movil, id: String = movil.id) = firebase.en("mesas/${movil.estado.codigo}/marcador/$id/piezas")
    }

    private fun probar(prueba: suspend Escena.() -> Unit) = runTest { Escena(this).prueba() }

    @Test
    fun partida_completa_y_revancha() = probar {
        val (ana, luis, eva) = mesaDe("Ana", "Luis", "Eva", empezada = false)
        assertTrue(ana.estado.soyAnfitrion)
        assertFalse(luis.estado.soyAnfitrion)
        ana.partida.anadirInvitado("Abuela", Sushi.ONIGIRI, Accesorio.GAFAS)
        ya()
        val abuela = luis.mesa.jugadores.single { it.aMano }
        assertEquals(Sushi.ONIGIRI, abuela.sushi)
        ana.partida.elegirRetos(sugerencias.map { it.clave }.toSet())
        ana.partida.empezar()
        ya()

        luis.partida.guardarRetos(listOf("Canta", " ", "Baila"))
        ana.partida.guardarRetos(emptyList())
        ya()
        assertTrue(eva.mesa.marcadorDe(luis.id).listo)
        assertFalse(eva.mesa.marcadorDe(eva.id).listo)

        ana.come(9); luis.come(4); eva.come(12); ana.come(4, abuela.id)
        luis.come(5, abuela.id) // No es el anfitrión: no cuenta.
        ya()
        assertEquals(listOf(9, 4, 12, 4), eva.mesa.jugadores.map { eva.mesa.marcadorDe(it.id).piezas })

        luis.partida.hacerGesto(Gesto.REIR)
        ya()
        assertEquals(Gesto.REIR, ana.mesa.gestos[luis.id]?.gesto)

        listOf(luis, eva).forEach { it.partida.terminar(it.id) }
        ana.partida.terminar(abuela.id)
        ana.partida.terminar(ana.id)
        pasan(9_000)
        assertEquals(Estado.JUGANDO, eva.mesa.estado, "Faltan segundos para cerrar")
        pasan(2_000)
        assertEquals(Estado.CLASIFICACION, eva.mesa.estado)
        assertNull(eva.estado.retos)
        assertEquals(listOf("Luis", "Abuela"), perdedores(eva.mesa).map { it.nombre })

        eva.partida.abrirRuleta()
        ya()
        assertEquals(listOf("Canta", "Baila"), eva.estado.retos?.map { it.texto })
        eva.partida.girar(eva.id)
        luis.partida.girar(abuela.id)
        ya()
        assertTrue(ana.mesa.ruleta.isEmpty(), "Ni ha perdido una ni le toca al otro")
        luis.partida.girar(luis.id)
        ya()
        val salido = ana.mesa.ruleta.getValue(luis.id)
        luis.partida.girar(luis.id)
        ana.partida.girar(abuela.id)
        ya()
        assertEquals(salido, eva.mesa.ruleta[luis.id], "Solo se gira una vez")
        assertEquals(setOf("Canta", "Baila"), eva.mesa.ruleta.values.map { it.reto.texto }.toSet(), "No se repite")
        assertEquals(ana.mesa.ruleta, eva.mesa.ruleta)

        ana.partida.jugarOtraVez()
        ya()
        assertEquals(Estado.ESPERA, luis.mesa.estado)
        assertEquals(2, luis.mesa.partida)
        assertEquals(4, luis.mesa.jugadores.size)
        assertEquals(0, luis.estado.piezasDe(luis.id))
        assertNull(luis.estado.retos)
        ana.partida.empezar()
        ya()
        luis.come(1)
        ya()
        assertEquals(1, ana.mesa.marcadorDe(luis.id).piezas)
        assertNull(luis.estado.aviso)
    }

    @Test
    fun el_numero_cambia_al_pulsar_y_se_envia_agrupado() = probar {
        val (_, luis) = mesaDe("Ana", "Luis")
        val antes = firebase.enviosDePiezas
        luis.come(30)
        assertEquals(30, luis.estado.piezasDe(luis.id), "Sin esperar al servidor")
        ya()
        assertEquals(JsonPrimitive(30), piezas(luis))
        assertTrue(firebase.enviosDePiezas - antes <= 2, "Treinta pulsaciones no son treinta envíos")
    }

    @Test
    fun sin_cobertura_se_sigue_contando_y_se_envia_al_volver() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        luis.come(3)
        ya()
        luis.conexion.cortada.value = true
        ya()
        assertFalse(luis.estado.conectada)
        luis.come(4)
        pasan(30_000)
        assertEquals(7, luis.estado.piezasDe(luis.id))
        assertEquals(3, ana.mesa.marcadorDe(luis.id).piezas)
        luis.conexion.cortada.value = false
        pasan(5_000)
        assertEquals(7, ana.mesa.marcadorDe(luis.id).piezas)
        assertTrue(luis.estado.conectada)
    }

    @Test
    fun una_respuesta_perdida_no_duplica_piezas() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        luis.conexion.pierdeRespuestas = true
        luis.come(2)
        pasan(7_000)
        luis.come(1)
        luis.conexion.pierdeRespuestas = false
        pasan(5_000)
        assertEquals(3, ana.mesa.marcadorDe(luis.id).piezas)
        assertEquals(3, luis.estado.piezasDe(luis.id))
    }

    @Test
    fun al_cerrar_la_app_se_vuelve_a_la_misma_partida_con_las_mismas_piezas() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        luis.come(5)
        ya()
        luis.conexion.cortada.value = true
        ya()
        luis.come(2)
        luis.cerrar()
        pasan(60_000)
        val otra = reabrir(luis)
        assertEquals(luis.estado.codigo, otra.estado.codigo)
        ya()
        assertEquals(luis.id, otra.id)
        assertEquals(7, otra.estado.piezasDe(otra.id))
        assertEquals(7, ana.mesa.marcadorDe(luis.id).piezas)
    }

    @Test
    fun quien_se_queda_sin_bateria_puede_volver_y_no_pierde_lo_pendiente() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        luis.conexion.cortada.value = true
        ya()
        luis.come(6)
        ana.partida.terminar(luis.id)
        ya()
        assertNotNull(ana.mesa.marcadorDe(luis.id).terminado)
        luis.conexion.cortada.value = false
        pasan(5_000)
        assertEquals(0, ana.mesa.marcadorDe(luis.id).piezas)
        assertEquals(6, luis.estado.piezasDe(luis.id))
        luis.partida.volverAComer(luis.id)
        ya()
        assertNull(ana.mesa.marcadorDe(luis.id).terminado)
        assertEquals(6, ana.mesa.marcadorDe(luis.id).piezas)
    }

    @Test
    fun volver_a_comer_durante_la_cuenta_atras_la_cancela() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        ana.partida.terminar(ana.id)
        luis.partida.terminar(luis.id)
        pasan(8_000)
        luis.partida.volverAComer(luis.id)
        pasan(60_000)
        assertEquals(Estado.JUGANDO, ana.mesa.estado)
        luis.partida.terminar(luis.id)
        pasan(11_000)
        assertEquals(Estado.CLASIFICACION, ana.mesa.estado)
    }

    @Test
    fun el_recuento_se_cierra_aunque_el_anfitrion_no_este_y_un_movil_vaya_mal_de_hora() = probar {
        val ana = movil("Ana")
        val luis = movil("Luis", desfase = -3_600_000)
        ana.partida.crearMesa()
        ya()
        luis.partida.unirse(ana.estado.codigo!!)
        ya()
        ana.partida.empezar()
        ya()
        ana.partida.terminar(ana.id)
        luis.partida.terminar(luis.id)
        ana.cerrar()
        pasan(14_000)
        assertEquals(Estado.CLASIFICACION, luis.mesa.estado)
    }

    @Test
    fun si_sale_el_anfitrion_el_mando_pasa_a_otro() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis", empezada = false)
        ana.partida.salir()
        ya()
        assertNull(ana.estado.codigo)
        assertNull(ana.estado.aviso)
        assertTrue(luis.estado.soyAnfitrion)
        assertEquals(listOf("Luis"), luis.mesa.jugadores.map { it.nombre })
        luis.partida.salir()
        ya()
        assertEquals(JsonNull, firebase.raiz.value, "Se va el último: no queda nada guardado")
    }

    @Test
    fun el_nuevo_anfitrion_sigue_contando_por_los_invitados() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis", empezada = false)
        ana.partida.anadirInvitado("Abuela", Sushi.ONIGIRI, Accesorio.NINGUNO)
        ya()
        ana.partida.empezar()
        ya()
        val abuela = ana.mesa.jugadores.single { it.aMano }.id
        ana.come(3, abuela)
        ya()
        ana.partida.salir()
        ya()
        luis.come(2, abuela)
        ya()
        assertEquals(5, luis.mesa.marcadorDe(abuela).piezas)
    }

    @Test
    fun salir_a_mitad_cuenta_como_terminar_y_no_pasa_a_la_siguiente() = probar {
        val (ana, luis, eva) = mesaDe("Ana", "Luis", "Eva")
        ana.come(5); eva.come(5); luis.come(2)
        luis.partida.salir()
        ya()
        assertNull(luis.estado.codigo)
        assertEquals(2, ana.mesa.marcadorDe(luis.partida.estado.value.miId!!).piezas, "Lo último que comió también cuenta")
        ana.partida.terminar(ana.id)
        eva.partida.terminar(eva.id)
        pasan(11_000)
        assertEquals(listOf("Luis"), perdedores(ana.mesa).map { it.nombre })
        ana.partida.abrirRuleta()
        ya()
        ana.partida.girar(perdedores(ana.mesa).single().id)
        ya()
        assertEquals(AUTOR_SUGERENCIAS, ana.mesa.ruleta.values.single().reto.autor)
        ana.partida.jugarOtraVez()
        ya()
        assertEquals(listOf("Ana", "Eva"), eva.mesa.jugadores.map { it.nombre })
    }

    @Test
    fun a_los_cinco_minutos_sin_anfitrion_otro_coge_el_mando() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        ana.cerrar()
        pasan(240_000)
        luis.partida.cogerElMando()
        ya()
        assertFalse(luis.estado.soyAnfitrion)
        pasan(70_000)
        luis.partida.cogerElMando()
        ya()
        assertTrue(luis.estado.soyAnfitrion)
        luis.partida.pasarElMando(luis.mesa.jugadores.first { it.nombre == "Ana" }.id)
        ya()
        assertFalse(luis.estado.soyAnfitrion)
    }

    @Test
    fun los_retos_de_un_expulsado_no_entran_en_la_ruleta() = probar {
        val (ana, luis, eva) = mesaDe("Ana", "Luis", "Eva")
        ana.partida.guardarRetos(listOf("Canta"))
        luis.partida.guardarRetos(listOf("Grosería"))
        ana.partida.quitarJugador(luis.id)
        ya()
        ana.partida.terminar(ana.id)
        eva.partida.terminar(eva.id)
        pasan(11_000)
        ana.partida.abrirRuleta()
        ya()
        assertEquals(listOf("Canta") + sugerencias.map { it.texto }, eva.estado.retos?.map { it.texto })
    }

    @Test
    fun el_anfitrion_elige_los_retos_de_la_app_y_su_movil_lo_recuerda() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis", empezada = false)
        ana.partida.elegirRetos(setOf("s1", "s3"))
        ya()
        assertEquals(setOf("s1", "s3"), luis.mesa.quitados)
        ana.partida.salir()
        ana.partida.crearMesa()
        ya()
        assertEquals(setOf("s1", "s3"), ana.mesa.quitados)
        ana.partida.elegirRetos(emptySet())
        ya()
        assertEquals(emptySet(), ana.mesa.quitados)
    }

    @Test
    fun sin_ningun_reto_no_se_gira() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis", empezada = false)
        ana.partida.elegirRetos(sugerencias.map { it.clave }.toSet())
        ana.partida.empezar()
        ya()
        ana.come(1)
        listOf(ana, luis).forEach { it.partida.terminar(it.id) }
        pasan(11_000)
        ana.partida.abrirRuleta()
        ya()
        assertEquals(emptyList(), luis.estado.retos)
        luis.partida.girar(luis.id)
        ya()
        assertTrue(luis.mesa.ruleta.isEmpty())
        ana.partida.jugarOtraVez()
        ya()
        assertEquals(sugerencias.size, luis.mesa.quitados.size, "Se conserva para la siguiente partida")
    }

    @Test
    fun avisos_al_entrar() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        val otro = movil("ANA")
        otro.partida.unirse("abc")
        assertEquals("El código tiene 6 letras y números.", otro.estado.aviso)
        otro.partida.unirse("ZZZZZZ")
        assertEquals("No hay ninguna mesa con ese código.", otro.estado.aviso)
        otro.partida.unirse(ana.estado.codigo!!)
        assertEquals("Ya hay alguien que se llama ANA. Usa otro nombre.", otro.estado.aviso)
        val sinNombre = movil("")
        sinNombre.partida.crearMesa()
        assertEquals("Escribe tu nombre.", sinNombre.estado.aviso)
        firebase.raiz.value = firebase.raiz.value.con("mesas/${ana.estado.codigo}/info/version", JsonPrimitive(2))
        val antiguo = movil("Leo")
        antiguo.partida.unirse(ana.estado.codigo!!)
        assertEquals("Esta mesa es de una versión más nueva. Actualiza la app.", antiguo.estado.aviso)
        ana.partida.quitarJugador(luis.id)
        ya()
        assertEquals("Ya no estás en la mesa.", luis.estado.aviso)
        assertNull(luis.estado.codigo)
    }

    @Test
    fun los_gestos_no_se_pueden_saturar() = probar {
        val (ana, luis) = mesaDe("Ana", "Luis")
        luis.partida.hacerGesto(Gesto.REIR)
        luis.partida.hacerGesto(Gesto.SUDAR)
        ya()
        assertEquals(Gesto.REIR, ana.mesa.gestos[luis.id]?.gesto)
        pasan(2_000)
        luis.partida.hacerGesto(Gesto.SUDAR)
        ya()
        assertEquals(Gesto.SUDAR, ana.mesa.gestos[luis.id]?.gesto)
    }
}
