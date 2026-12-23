package rulemaki.datos

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull

/**
 * Aviso de versión nueva que se enseña en Inicio.
 * [version] es null si no se sabe el número, como en la web. [nota] explica qué va a pasar en ese móvil.
 */
data class Actualizacion(
    val version: String?,
    val nota: String,
    val fase: FaseActualizacion = FaseActualizacion.LISTA,
    /** De 0 a 100, solo mientras se descarga. */
    val porcentaje: Int = 0,
)

enum class FaseActualizacion { LISTA, EN_MARCHA, FALLO }

/** APK publicado en GitHub. */
data class ApkPublicado(val version: String, val enlace: String, val bytes: Long)

/** Lee la respuesta de GitHub sobre la última versión. null si no es más nueva que [instalada] o no trae el APK. */
fun leerApkPublicado(respuesta: String, instalada: String): ApkPublicado? {
    val publicacion = try {
        Json.parseToJsonElement(respuesta) as? JsonObject
    } catch (_: SerializationException) {
        null
    } ?: return null
    val version = publicacion.texto("tag_name") ?: return null
    if (!esMasNueva(version, instalada)) return null
    val apk = (publicacion["assets"] as? JsonArray).orEmpty()
        .filterIsInstance<JsonObject>().find { it.texto("name") == "Rulemaki.apk" } ?: return null
    return ApkPublicado(
        version = version.removePrefix("v"),
        enlace = apk.texto("browser_download_url") ?: return null,
        bytes = (apk["size"] as? JsonPrimitive)?.longOrNull?.takeIf { it > 0 } ?: return null,
    )
}

private fun JsonObject.texto(campo: String): String? = (get(campo) as? JsonPrimitive)?.contentOrNull

/** Compara números como "1.10.0" y "1.9.2". Ignora la "v" inicial y lo que siga a un guion. */
fun esMasNueva(publicada: String, instalada: String): Boolean {
    val a = numeros(publicada) ?: return false
    val b = numeros(instalada) ?: return false
    for (i in 0 until maxOf(a.size, b.size)) {
        val diferencia = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (diferencia != 0) return diferencia > 0
    }
    return false
}

private fun numeros(version: String): List<Int>? =
    version.trim().removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() ?: return null }
