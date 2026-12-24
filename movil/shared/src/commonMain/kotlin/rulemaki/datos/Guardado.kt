package rulemaki.datos

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Lo poco que recuerda el móvil. [llave] renueva la identidad anónima y [mesa] permite volver tras cerrar la app. */
@Serializable
data class Guardado(
    val nombre: String = "",
    val sushi: String = "",
    val accesorio: String = "",
    val estilo: String = "",
    /** El mantel elegido en cada estilo. */
    val manteles: Map<String, String> = emptyMap(),
    val animaciones: Boolean = true,
    val vibracion: Boolean = true,
    /** Las sugerencias que no quiso en su última mesa: la siguiente empieza igual. */
    val quitados: Set<String> = emptySet(),
    val llave: String? = null,
    val mesa: String? = null,
    val cuentas: Cuentas = Cuentas(),
)

/** Las piezas que cuenta este móvil: las suyas y, si es el anfitrión, las de los invitados. Solo valen para esa partida. */
@Serializable
data class Cuentas(val mesa: String = "", val partida: Int = 0, val de: Map<String, Contador> = emptyMap())

/** Dónde se guarda el texto en cada sistema. */
interface Almacen {
    fun leer(): String?
    fun guardar(texto: String)
}

private val formato = Json { ignoreUnknownKeys = true }

/** Si lo guardado no se entiende, se empieza de cero: aquí no hay nada que no se pueda volver a escribir. */
fun Almacen.leerGuardado(): Guardado = try {
    leer()?.let { formato.decodeFromString<Guardado>(it) } ?: Guardado()
} catch (_: SerializationException) {
    Guardado()
} catch (_: IllegalArgumentException) {
    Guardado()
}

fun Almacen.escribirGuardado(datos: Guardado) = guardar(formato.encodeToString(datos))
