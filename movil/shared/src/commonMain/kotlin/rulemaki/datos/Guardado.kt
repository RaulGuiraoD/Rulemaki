package rulemaki.datos

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Lo poco que recuerda el móvil. */
@Serializable
data class Guardado(val nombre: String = "", val estilo: String = "")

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
