package rulemaki.android

import android.app.Application
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import rulemaki.datos.Actualizacion
import rulemaki.datos.ApkPublicado
import rulemaki.datos.FaseActualizacion
import rulemaki.datos.leerApkPublicado
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val ULTIMA_VERSION = "https://api.github.com/repos/RaulGuiraoD/Rulemaki/releases/latest"
private const val ENTRE_CONSULTAS = 10 * 60 * 1000L
private const val NOTA = "Si Android pide permiso para instalar, acéptalo."

/**
 * Busca versiones nuevas en GitHub, las descarga y prepara su instalación, que siempre confirma la persona.
 * Android solo acepta un APK con la misma firma que la app instalada.
 */
class Actualizador(private val app: Application, private val alcance: CoroutineScope = MainScope()) {
    val instalada: String = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()

    private val _aviso = MutableStateFlow<Actualizacion?>(null)
    val aviso: StateFlow<Actualizacion?> = _aviso.asStateFlow()

    private val carpeta = File(app.cacheDir, "actualizacion")
    private var publicado: ApkPublicado? = null
    private var consultada: Long? = null
    private var descarga: Deferred<File?>? = null

    /** Se llama cada vez que la app queda a la vista. Sin conexión no pasa nada: se mira la próxima vez. */
    suspend fun buscar() {
        // La versión de prueba tiene otro identificador: el APK publicado no la actualizaría.
        if (instalada.endsWith("-prueba") || descarga?.isActive == true) return
        val ahora = SystemClock.elapsedRealtime()
        if (consultada.let { it != null && ahora - it < ENTRE_CONSULTAS }) return
        val respuesta = withContext(Dispatchers.IO) { runCatching { leer(ULTIMA_VERSION) }.getOrNull() } ?: return
        consultada = ahora
        publicado = leerApkPublicado(respuesta, instalada)
        _aviso.value = publicado?.let { Actualizacion(it.version, NOTA) }
        if (publicado == null) withContext(Dispatchers.IO) { carpeta.deleteRecursively() }
    }

    /** Descarga la versión nueva, o aprovecha la que ya estuviera descargada. null si falla, y el aviso lo dice. */
    suspend fun descargar(): File? {
        val apk = publicado ?: return null
        // La descarga no depende de la pantalla: sigue aunque se gire el móvil o se cambie de app.
        val enCurso = descarga?.takeIf { it.isActive } ?: alcance.async {
            _aviso.update { it?.copy(fase = FaseActualizacion.EN_MARCHA, porcentaje = 0) }
            val archivo = withContext(Dispatchers.IO) {
                try {
                    guardar(apk)
                } catch (_: IOException) {
                    null
                }
            }
            _aviso.update { it?.copy(fase = if (archivo == null) FaseActualizacion.FALLO else FaseActualizacion.LISTA) }
            archivo
        }.also { descarga = it }
        return enCurso.await()
    }

    /** Abre el instalador de Android, que pide confirmación y, la primera vez, permiso para instalar. */
    fun instalar(apk: File): Intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(FileProvider.getUriForFile(app, "${app.packageName}.actualizacion", apk), "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    private fun guardar(apk: ApkPublicado): File {
        val destino = File(carpeta, "Rulemaki-${apk.version}.apk")
        if (esValido(destino, apk)) return destino
        carpeta.deleteRecursively()
        if (!carpeta.mkdirs()) throw IOException("No se puede crear la carpeta")
        conectar(apk.enlace) { conexion ->
            destino.outputStream().use { salida ->
                val trozo = ByteArray(64 * 1024)
                var recibidos = 0L
                while (true) {
                    val leidos = conexion.inputStream.read(trozo)
                    if (leidos < 0) break
                    salida.write(trozo, 0, leidos)
                    recibidos += leidos
                    val porcentaje = (recibidos * 100 / apk.bytes).toInt().coerceIn(0, 100)
                    _aviso.update { it?.copy(porcentaje = porcentaje) }
                }
            }
        }
        if (!esValido(destino, apk)) throw IOException("La descarga no es la versión esperada")
        return destino
    }

    /** Completo, de Rulemaki y de la versión anunciada. La firma la comprueba Android al instalar. */
    private fun esValido(archivo: File, apk: ApkPublicado): Boolean {
        if (archivo.length() != apk.bytes) return false
        val contenido = app.packageManager.getPackageArchiveInfo(archivo.path, 0) ?: return false
        return contenido.packageName == app.packageName && contenido.versionName == apk.version
    }

    private fun leer(direccion: String): String = conectar(direccion) { it.inputStream.bufferedReader().readText() }

    private fun <T> conectar(direccion: String, usar: (HttpURLConnection) -> T): T {
        val conexion = URL(direccion).openConnection() as HttpURLConnection
        conexion.connectTimeout = 10_000
        conexion.readTimeout = 15_000
        try {
            return usar(conexion)
        } finally {
            conexion.disconnect()
        }
    }
}
