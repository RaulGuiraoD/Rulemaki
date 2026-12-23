package rulemaki.datos

import kotlinx.serialization.json.*

/** Convierte lo que guarda el servidor en una [Mesa]. Devuelve null si falta algo imprescindible. */
fun leerMesa(codigo: String, json: JsonElement?): Mesa? {
    val raiz = json as? JsonObject ?: return null
    val info = raiz.hijo("info")
    return Mesa(
        codigo = codigo,
        anfitrion = info.texto("anfitrion") ?: return null,
        partida = info.numero("partida")?.toInt() ?: return null,
        estado = Estado.entries.find { it.name.lowercase() == info.texto("estado") } ?: return null,
        jugadores = raiz.cada("jugadores") { id, datos ->
            Jugador(
                id = id,
                nombre = datos.texto("nombre") ?: return@cada null,
                sushi = sushiDe(datos.texto("sushi")),
                accesorio = accesorioDe(datos.texto("accesorio")),
                asiento = datos.texto("asiento")?.removePrefix("s")?.toIntOrNull() ?: return@cada null,
                entrada = datos.numero("entrada") ?: 0,
                aMano = "aMano" in datos,
            )
        }.values.sortedBy { it.asiento },
        marcador = raiz.cada("marcador") { _, datos ->
            Marcador(datos.numero("piezas")?.toInt() ?: 0, "listo" in datos, datos.numero("terminado"))
        },
        visto = raiz.hijo("visto").let { visto -> visto.keys.mapNotNull { id -> visto.numero(id)?.let { id to it } }.toMap() },
        gestos = raiz.cada("gestos") { _, datos ->
            val gesto = Gesto.entries.find { it.name == datos.texto("tipo") } ?: return@cada null
            GestoHecho(gesto, datos.numero("momento") ?: 0)
        },
        ruleta = raiz.cada("ruleta") { _, datos ->
            val reto = Reto(datos.texto("autor") ?: return@cada null, datos.texto("reto").orEmpty(), datos.texto("texto").orEmpty())
            Giro(reto, datos.numero("momento") ?: 0)
        },
        quitados = info.texto("quitados")?.split(',')?.toSet().orEmpty(),
    )
}

/** Con qué versión de la app se creó la mesa, o null si no hay mesa. */
fun versionDeMesa(json: JsonElement?): Int? = (json as? JsonObject)?.hijo("info")?.numero("version")?.toInt()

/** Los retos de esta partida. Pueden quedar guardados los de quien no ha escrito ninguno desde la anterior. */
fun leerRetos(json: JsonElement?, partida: Int): List<Reto> {
    val raiz = json as? JsonObject ?: return emptyList()
    return raiz.keys.sorted().flatMap { autor ->
        val datos = raiz.hijo(autor)
        if (datos.numero("partida")?.toInt() != partida) emptyList()
        else (1..MAXIMO_RETOS).mapNotNull { n -> datos.texto("r$n")?.let { Reto(autor, "r$n", it) } }
    }
}

private fun JsonObject.hijo(clave: String): JsonObject = this[clave] as? JsonObject ?: JsonObject(emptyMap())
private fun JsonObject.texto(clave: String): String? = (this[clave] as? JsonPrimitive)?.contentOrNull
private fun JsonObject.numero(clave: String): Long? = (this[clave] as? JsonPrimitive)?.longOrNull

private inline fun <T : Any> JsonObject.cada(clave: String, leer: (String, JsonObject) -> T?): Map<String, T> {
    val todos = hijo(clave)
    return buildMap { for (id in todos.keys) leer(id, todos.hijo(id))?.let { put(id, it) } }
}
