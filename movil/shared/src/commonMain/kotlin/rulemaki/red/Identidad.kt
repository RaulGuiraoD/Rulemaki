package rulemaki.red

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Identidad anónima de este móvil en Firebase. Las reglas del servidor la usan para saber quién es el anfitrión.
 * El permiso dura una hora; la llave, que se guarda en el móvil, sirve para pedir otro siendo la misma persona.
 */
class Identidad(
    private val transporte: Transporte,
    private val claveApi: String,
    private val leerLlave: () -> String?,
    private val guardarLlave: (String) -> Unit,
) {
    private class Permiso(val texto: String, val id: String, val caduca: Instant)

    private val turno = Mutex()
    private var actual: Permiso? = null

    suspend fun permiso(): String = vigente().texto
    suspend fun miId(): String = vigente().id

    /** El servidor ha rechazado el permiso: el próximo se pide de nuevo. */
    fun olvidarPermiso() {
        actual = null
    }

    private suspend fun vigente(): Permiso = turno.withLock {
        actual?.takeIf { it.caduca - Clock.System.now() > 5.minutes } ?: pedirPermiso().also { actual = it }
    }

    private suspend fun pedirPermiso(): Permiso {
        val llave = leerLlave() ?: return darseDeAlta()
        return try {
            renovar(llave)
        } catch (error: ErrorDeRed) {
            // La llave ya no vale, por ejemplo porque se borró el usuario en la consola.
            if (error.rechazado) darseDeAlta() else throw error
        }
    }

    private suspend fun darseDeAlta(): Permiso {
        val respuesta = pedir(DIRECCION_ALTA, """{"returnSecureToken":true}""")
        return leer(respuesta, "idToken", "localId", "refreshToken", "expiresIn")
    }

    private suspend fun renovar(llave: String): Permiso {
        val cuerpo = JsonObject(mapOf("grant_type" to JsonPrimitive("refresh_token"), "refresh_token" to JsonPrimitive(llave)))
        return leer(pedir(DIRECCION_RENOVAR, cuerpo.toString()), "id_token", "user_id", "refresh_token", "expires_in")
    }

    private suspend fun pedir(direccion: String, cuerpo: String): JsonObject =
        leerJson(transporte.pedir("POST", "$direccion?key=$claveApi", cuerpo)) as? JsonObject ?: throw ErrorDeRed("Respuesta que no se entiende")

    private fun leer(json: JsonObject, permiso: String, id: String, llave: String, segundos: String): Permiso {
        fun dato(clave: String) = (json[clave] as? JsonPrimitive)?.contentOrNull ?: throw ErrorDeRed("Falta $clave en la respuesta")
        guardarLlave(dato(llave))
        return Permiso(dato(permiso), dato(id), Clock.System.now() + (dato(segundos).toIntOrNull() ?: 0).seconds)
    }
}
