package rulemaki.red

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal fun Flow<Aviso>.mapear(): Flow<List<Novedad>> = map(::leerAviso)

/** Una respuesta que no se entiende se trata como un fallo de conexión: se reintenta y la app no se cierra. */
internal fun leerJson(texto: String): JsonElement = try {
    Json.parseToJsonElement(texto)
} catch (_: SerializationException) {
    throw ErrorDeRed("Respuesta que no se entiende")
}

/** Firebase avisa con "put" (sustituye una ruta), "patch" (cambia varias) y "keep-alive" (sigo aquí). */
internal fun leerAviso(aviso: Aviso): List<Novedad> = when (aviso.tipo) {
    "put", "patch" -> {
        val mensaje = leerJson(aviso.contenido) as? JsonObject ?: throw ErrorDeRed("Aviso que no se entiende")
        val ruta = (mensaje["path"] as? JsonPrimitive)?.content?.trim('/') ?: throw ErrorDeRed("Aviso sin ruta")
        val valor = mensaje["data"] ?: JsonNull
        if (aviso.tipo == "put") listOf(Novedad.Sustituir(ruta, valor))
        else (valor as? JsonObject).orEmpty().map { (clave, v) -> Novedad.Sustituir("$ruta/${clave.trim('/')}".trim('/'), v) }
    }
    "cancel", "auth_revoked" -> throw ErrorDeRed("El servidor ha cerrado el acceso", rechazado = true)
    else -> listOf(Novedad.SigueAbierta)
}
