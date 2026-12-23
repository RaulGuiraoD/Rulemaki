package rulemaki.datos

const val LARGO_NOMBRE = 14

fun limpiarNombre(texto: String): String = texto.trim().replace(Regex("\\s+"), " ").take(LARGO_NOMBRE).trim()
