package rulemaki

import android.content.Context
import android.util.AtomicFile
import rulemaki.datos.Almacen
import java.io.File

/** Archivo privado de la app. AtomicFile evita que se quede a medias si el móvil se apaga al guardar. */
class AlmacenAndroid(contexto: Context) : Almacen {
    private val archivo = AtomicFile(File(contexto.filesDir, "datos.json"))

    override fun leer(): String? =
        if (archivo.baseFile.exists()) archivo.readFully().decodeToString() else null

    override fun guardar(texto: String) {
        val salida = archivo.startWrite()
        try {
            salida.write(texto.encodeToByteArray())
            archivo.finishWrite(salida)
        } catch (error: Throwable) {
            archivo.failWrite(salida)
            throw error
        }
    }
}
