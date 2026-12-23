package rulemaki

import rulemaki.datos.ApkPublicado
import rulemaki.datos.leerApkPublicado
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VersionesTest {
    private val enlace = "https://github.com/RaulGuiraoD/Rulemaki/releases/download/v1.3.0/Rulemaki.apk"
    private val respuesta = """{"tag_name":"v1.3.0","name":"Rulemaki 1.3.0","draft":false,"assets":[
        {"name":"notas.txt","size":5,"browser_download_url":"https://x/notas.txt"},
        {"name":"Rulemaki.apk","size":10543456,"browser_download_url":"$enlace"}]}"""

    @Test
    fun ofreceElApkSiEsMasNuevo() {
        assertEquals(ApkPublicado("1.3.0", enlace, 10_543_456), leerApkPublicado(respuesta, "1.2.0"))
    }

    @Test
    fun noOfreceLaVersionInstaladaNiUnaAnterior() {
        assertNull(leerApkPublicado(respuesta, "1.3.0"))
        assertNull(leerApkPublicado(respuesta, "1.10.0"))
    }

    @Test
    fun esperaSiLaVersionAunNoTieneApk() {
        assertNull(leerApkPublicado("""{"tag_name":"v1.3.0","assets":[]}""", "1.2.0"))
        assertNull(leerApkPublicado("""{"tag_name":"v1.3.0"}""", "1.2.0"))
    }

    @Test
    fun noFallaConRespuestasRaras() {
        listOf("", "<html>Entra en la wifi</html>", "[]", "null", """{"message":"rate limit"}""").forEach {
            assertNull(leerApkPublicado(it, "1.2.0"), it)
        }
    }
}
