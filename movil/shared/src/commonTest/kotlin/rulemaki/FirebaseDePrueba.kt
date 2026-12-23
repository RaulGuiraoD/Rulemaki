package rulemaki

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.yield
import kotlinx.serialization.json.*
import rulemaki.datos.Almacen
import rulemaki.red.Aviso
import rulemaki.red.ErrorDeRed
import rulemaki.red.Transporte
import rulemaki.red.con

/** Imita a Firebase en memoria, sin las reglas de seguridad: esas se prueban con servidor/probar_reglas.py. */
class FirebaseDePrueba(private val hora: () -> Long) {
    val raiz = MutableStateFlow<JsonElement>(JsonNull)
    /** Cuántas veces se han guardado piezas. */
    var enviosDePiezas = 0
    private var usuarios = 0

    fun en(ruta: String): JsonElement =
        ruta.split('/').filter { it.isNotEmpty() }.fold(raiz.value) { nodo, clave -> (nodo as? JsonObject)?.get(clave) ?: JsonNull }

    /** La conexión de un móvil, que se puede cortar sin afectar a los demás. */
    inner class Conexion : Transporte {
        val cortada = MutableStateFlow(false)
        /** El envío llega, pero la respuesta se pierde. */
        var pierdeRespuestas = false

        override suspend fun pedir(metodo: String, url: String, cuerpo: String?): String {
            if (cortada.value) throw ErrorDeRed("Sin conexión")
            if ("accounts:signUp" in url) {
                val n = ++usuarios
                return """{"idToken":"t$n","localId":"u$n","refreshToken":"r$n","expiresIn":"3600"}"""
            }
            if ("/v1/token?" in url) {
                val n = Json.parseToJsonElement(cuerpo!!).jsonObject["refresh_token"]!!.jsonPrimitive.content.drop(1)
                return """{"id_token":"t$n","user_id":"u$n","refresh_token":"r$n","expires_in":"3600"}"""
            }
            val ruta = ruta(url)
            if (ruta.endsWith("/piezas")) enviosDePiezas++
            val valor = cuerpo?.let { conHora(Json.parseToJsonElement(it)) }
            when (metodo) {
                "GET" -> return en(ruta).toString()
                "PUT" -> raiz.value = raiz.value.con(ruta, valor!!)
                "PATCH" -> raiz.value = valor!!.jsonObject.entries.fold(raiz.value) { todo, (k, v) -> todo.con("$ruta/$k".trim('/'), v) }
            }
            yield() // Como en Firebase, el aviso del cambio puede llegar antes que la respuesta.
            if (pierdeRespuestas) throw ErrorDeRed("Respuesta perdida")
            return valor.toString()
        }

        override fun escuchar(url: String): Flow<Aviso> = combine(raiz, cortada) { _, corte -> corte }.transformWhile {
            if (it) throw ErrorDeRed("Sin conexión")
            emit(Unit)
            true
        }.map { Aviso("put", """{"path":"/","data":${en(ruta(url))}}""") }
    }

    private fun ruta(url: String) = url.substringAfter("https://prueba/").substringBefore(".json")

    private fun conHora(valor: JsonElement): JsonElement = when {
        valor is JsonObject && ".sv" in valor -> JsonPrimitive(hora())
        valor is JsonObject -> JsonObject(valor.mapValues { conHora(it.value) })
        else -> valor
    }
}

class AlmacenDePrueba(var texto: String? = null) : Almacen {
    override fun leer() = texto
    override fun guardar(texto: String) { this.texto = texto }
}
