package rulemaki.red

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class TransporteAndroid : Transporte {
    override suspend fun pedir(metodo: String, url: String, cuerpo: String?): String = withContext(Dispatchers.IO) {
        val conexion = abrir(url)
        try {
            conexion.readTimeout = 15_000
            // HttpURLConnection no admite PATCH en todas las versiones; Firebase acepta que se indique así.
            conexion.requestMethod = if (metodo == "PATCH") "POST" else metodo
            if (metodo == "PATCH") conexion.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { it.write(cuerpo.encodeToByteArray()) }
            }
            comprobar(conexion)
            conexion.inputStream.use { it.readBytes().decodeToString() }
        } catch (error: IOException) {
            throw ErrorDeRed(error.message.orEmpty())
        } finally {
            conexion.disconnect()
        }
    }

    override fun escuchar(url: String): Flow<Aviso> = callbackFlow {
        val conexion = abrir(url)
        launch(Dispatchers.IO) {
            try {
                conexion.readTimeout = 60_000
                conexion.setRequestProperty("Accept", "text/event-stream")
                comprobar(conexion)
                var tipo = ""
                conexion.inputStream.bufferedReader().forEachLine { linea ->
                    when {
                        linea.startsWith("event:") -> tipo = linea.substringAfter(':').trim()
                        linea.startsWith("data:") -> trySendBlocking(Aviso(tipo, linea.substringAfter(':').trim()))
                    }
                }
                close(ErrorDeRed("El servidor ha cerrado la conexión"))
            } catch (error: IOException) {
                close(ErrorDeRed(error.message.orEmpty()))
            } catch (error: ErrorDeRed) {
                close(error)
            }
        }
        // Cortar la conexión es la única forma de despertar a la lectura, que está bloqueada esperando.
        awaitClose { Thread { conexion.disconnect() }.start() }
    }.buffer(Channel.UNLIMITED)

    private fun abrir(url: String) = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = 10_000 }

    private fun comprobar(conexion: HttpURLConnection) {
        val codigo = conexion.responseCode
        if (codigo !in 200..299) throw ErrorDeRed("Respuesta $codigo", rechazado = codigo in 400..499)
    }
}
