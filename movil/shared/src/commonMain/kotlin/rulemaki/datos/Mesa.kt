package rulemaki.datos

enum class Estado { ESPERA, JUGANDO, CLASIFICACION, RULETA }

/** [aMano]: no tiene móvil, lo añadió el anfitrión. [asiento] va de 0 a 11. */
data class Jugador(
    val id: String,
    val nombre: String,
    val sushi: Sushi = Sushi.NIGIRI_SALMON,
    val accesorio: Accesorio = Accesorio.NINGUNO,
    val asiento: Int = 0,
    val entrada: Long = 0,
    val aMano: Boolean = false,
)

/** [listo]: ya ha pasado por la pantalla de los retos. [terminado] es la hora a la que dejó de comer, o null si sigue. */
data class Marcador(val piezas: Int = 0, val listo: Boolean = false, val terminado: Long? = null)

/** Un reto se reconoce por quién lo escribió y su clave. Las sugerencias tienen como autor [AUTOR_SUGERENCIAS]. */
data class Reto(val autor: String, val clave: String, val texto: String)

/** Los piques rápidos que se ven sobre el sushi de quien los hace. [texto] sale en el menú y [dicho] en el bocadillo. */
enum class Gesto(val texto: String, val dicho: String = texto) {
    YA_ESTA("¿Ya está?"),
    VOY_A_POR_TI("¡Voy a por ti!"),
    REIR("Reír", "¡Jajaja!"),
    SUDAR("Sudar", "Uf…"),
    APLAUDIR("Aplaudir", "¡Bravo!"),
}

data class GestoHecho(val gesto: Gesto, val momento: Long)

/** Lo que le ha tocado a alguien en la ruleta. */
data class Giro(val reto: Reto, val momento: Long)

/** Una mesa tal como la ven todos. Las horas son las del servidor, en milisegundos. */
data class Mesa(
    val codigo: String,
    val anfitrion: String,
    val partida: Int,
    val estado: Estado,
    val jugadores: List<Jugador> = emptyList(),
    val marcador: Map<String, Marcador> = emptyMap(),
    /** Última señal de cada móvil. Quien sale de la mesa a mitad de partida deja de estar aquí. */
    val visto: Map<String, Long> = emptyMap(),
    val gestos: Map<String, GestoHecho> = emptyMap(),
    val ruleta: Map<String, Giro> = emptyMap(),
    /** Las sugerencias que el anfitrión no quiere que salgan, por su clave. */
    val quitados: Set<String> = emptySet(),
) {
    fun jugador(id: String?): Jugador? = jugadores.find { it.id == id }
    fun marcadorDe(id: String): Marcador = marcador[id] ?: Marcador()
}
