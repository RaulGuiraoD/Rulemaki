package rulemaki

import rulemaki.datos.*

const val AHORA = 1_000_000_000L

/** Mesa con las personas que se digan, en orden de llegada. La primera es la anfitriona y todas acaban de dar señal. */
fun mesaCon(vararg ids: String, estado: Estado = Estado.JUGANDO) = Mesa(
    codigo = "ABC234", anfitrion = ids.first(), partida = 1, estado = estado,
    jugadores = ids.mapIndexed { i, id -> Jugador(id, id.replaceFirstChar(Char::uppercase), asiento = i, entrada = i.toLong()) },
    visto = ids.associateWith { AHORA },
)

fun Mesa.conPiezas(vararg piezas: Pair<String, Int>) =
    copy(marcador = marcador + piezas.associate { (id, n) -> id to (marcador[id] ?: Marcador()).copy(piezas = n) })

fun Mesa.terminan(vararg cuando: Pair<String, Long>) =
    copy(marcador = marcador + cuando.associate { (id, hora) -> id to (marcador[id] ?: Marcador()).copy(terminado = hora) })

/** Añade a alguien sin móvil. */
fun Mesa.conInvitado(id: String) =
    copy(jugadores = jugadores + Jugador(id, id, asiento = asientoLibre(this)!!, entrada = 99, aMano = true))
