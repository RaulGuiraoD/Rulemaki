package rulemaki.datos

import kotlin.random.Random

const val LARGO_CODIGO = 6
const val LARGO_NOMBRE = 14
const val LARGO_RETO = 100
const val MAXIMO_RETOS = 5
const val MAXIMO_JUGADORES = 12
const val MINIMO_JUGADORES = 2
const val MAXIMO_PIEZAS = 999

/** Lo que se espera desde que termina el último, por si alguien se arrepiente. */
const val ESPERA_CIERRE_MS = 10_000L
/** Sin señal durante este tiempo, cualquiera puede coger el mando. */
const val MANDO_LIBRE_MS = 300_000L
/** Cada móvil da señal una vez por minuto: con dos perdidas se le da por ausente. */
const val AUSENTE_MS = 150_000L
/** Entre dos gestos de la misma persona. El servidor rechaza los que lleguen antes. */
const val ESPERA_GESTO_MS = 2_000L
/** Cambia si cambia lo que se guarda de una mesa. Una app antigua no entra en una mesa más nueva. */
const val VERSION_MESA = 1

private const val PIEZAS_LLENO = 12
private const val PIEZAS_EXPLOTANDO = 24
private const val PIEZAS_POR_PLATO = 5

/** Sin letras ni números que se confundan al leerlos en voz alta: 0/O, 1/I/L. */
private const val LETRAS_CODIGO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

// ---------- Textos ----------

fun crearCodigo(azar: Random): String = CharArray(LARGO_CODIGO) { LETRAS_CODIGO.random(azar) }.concatToString()

/** Deja solo las letras válidas de un código. Lo que se escribe acaba en una dirección web, así que no se fía de nada. */
fun limpiarCodigo(texto: String): String = texto.uppercase().filter { it in LETRAS_CODIGO }.take(LARGO_CODIGO)

fun limpiarNombre(texto: String): String = limpiar(texto, LARGO_NOMBRE)

fun limpiarReto(texto: String): String = limpiar(texto, LARGO_RETO)

/** Quita los vacíos y los repetidos. */
fun limpiarRetos(textos: List<String>): List<String> =
    textos.map(::limpiarReto).filter { it.isNotEmpty() }.distinctBy { it.lowercase() }.take(MAXIMO_RETOS)

private fun limpiar(texto: String, largo: Int) = texto.trim().replace(Regex("\\s+"), " ").take(largo).trim()

// ---------- Entrar y empezar ----------

enum class Entrada { PUEDE, LLENA, CERRADA, NOMBRE_REPETIDO }

/** Quien ya está sentado puede volver siempre: por ejemplo, tras cerrar la app. */
fun comprobarEntrada(mesa: Mesa, id: String, nombre: String): Entrada = when {
    nombreRepetido(mesa, nombre, id) -> Entrada.NOMBRE_REPETIDO
    mesa.jugador(id) != null -> Entrada.PUEDE
    mesa.estado == Estado.CLASIFICACION || mesa.estado == Estado.RULETA -> Entrada.CERRADA
    asientoLibre(mesa) == null -> Entrada.LLENA
    else -> Entrada.PUEDE
}

/** Con dos personas del mismo nombre no se sabría quién ha perdido. */
fun nombreRepetido(mesa: Mesa, nombre: String, id: String?): Boolean =
    mesa.jugadores.any { it.id != id && it.nombre.equals(nombre, ignoreCase = true) }

fun asientoLibre(mesa: Mesa): Int? {
    val ocupados = mesa.jugadores.map { it.asiento }.toSet()
    return (0 until MAXIMO_JUGADORES).find { it !in ocupados }
}

fun puedeEmpezar(mesa: Mesa): Boolean = mesa.estado == Estado.ESPERA && mesa.jugadores.size >= MINIMO_JUGADORES

// ---------- Comer y terminar ----------

fun animoDe(marcador: Marcador): Animo = when {
    marcador.terminado != null -> Animo.DORMIDO
    marcador.piezas >= PIEZAS_EXPLOTANDO -> Animo.EXPLOTANDO
    marcador.piezas >= PIEZAS_LLENO -> Animo.LLENO
    else -> Animo.CONTENTO
}

fun platosDe(piezas: Int): Int = piezas / PIEZAS_POR_PLATO

/** Si [quien] puede sumar y restar piezas de [de]. */
fun puedeContar(mesa: Mesa, quien: String, de: String): Boolean {
    val jugador = mesa.jugador(de) ?: return false
    val lleva = if (jugador.aMano) quien == mesa.anfitrion else quien == de
    return lleva && mesa.estado == Estado.JUGANDO && mesa.marcadorDe(de).terminado == null
}

/** Milisegundos que quedan para cerrar el recuento, o null si alguien sigue comiendo. Con 0 ya se puede cerrar. */
fun faltaParaCerrar(mesa: Mesa, ahora: Long): Long? {
    if (mesa.estado != Estado.JUGANDO || mesa.jugadores.isEmpty()) return null
    val ultimo = mesa.jugadores.maxOf { mesa.marcadorDe(it.id).terminado ?: return null }
    return (ultimo + ESPERA_CIERRE_MS - ahora).coerceIn(0, ESPERA_CIERRE_MS)
}

// ---------- Clasificación ----------

data class Puesto(val puesto: Int, val jugador: Jugador, val piezas: Int)

/** De más a menos piezas. Los empatados comparten puesto y el siguiente se salta: 1, 2, 2, 4. */
fun clasificacion(mesa: Mesa): List<Puesto> {
    val orden = mesa.jugadores.map { it to mesa.marcadorDe(it.id).piezas }
        .sortedWith(compareBy({ -it.second }, { it.first.asiento }))
    return orden.map { (jugador, piezas) -> Puesto(orden.count { it.second > piezas } + 1, jugador, piezas) }
}

/** Quien menos ha comido. Con empate, todos los empatados. */
fun perdedores(mesa: Mesa): List<Jugador> {
    val minimo = mesa.jugadores.minOfOrNull { mesa.marcadorDe(it.id).piezas } ?: return emptyList()
    return mesa.jugadores.filter { mesa.marcadorDe(it.id).piezas == minimo }
}

// ---------- Anfitrión ----------

/** A quién pasa el mando si sale el anfitrión. Con null no queda nadie con móvil: la mesa se borra. */
fun siguienteAnfitrion(mesa: Mesa): Jugador? = mesa.jugadores
    .filter { it.id != mesa.anfitrion && !it.aMano && it.id in mesa.visto }
    .minWithOrNull(compareBy({ -mesa.visto.getValue(it.id) }, { it.entrada }, { it.id }))

fun puedeCogerElMando(mesa: Mesa, quien: String, ahora: Long): Boolean {
    val jugador = mesa.jugador(quien) ?: return false
    return !jugador.aMano && quien != mesa.anfitrion && ahora - (mesa.visto[mesa.anfitrion] ?: 0) >= MANDO_LIBRE_MS
}

fun estaAusente(mesa: Mesa, id: String, ahora: Long): Boolean = ahora - (mesa.visto[id] ?: 0) >= AUSENTE_MS

/** Quién pasa a la partida siguiente: los invitados y quienes no se han ido. */
fun siguenEnLaMesa(mesa: Mesa): List<Jugador> = mesa.jugadores.filter { it.aMano || it.id in mesa.visto }
