package rulemaki.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val chibi = Estilo(
    id = "chibi", nombre = "Chibi", claro = true,
    fondo = Color(0xFFFFF1E6), fondoAbajo = Color(0xFFFFD9D2),
    sobreFondo = Color(0xFF4A2A2A), sobreFondoSuave = Color(0xFF7A4F4C), titulo = Color(0xFFB8323F),
    panel = Color.White, texto = Color(0xFF4A2A2A), textoSuave = Color(0xFF7A5A57), hueco = Color(0xFFFFEFEA),
    principal = Color(0xFFC93F4B), sobrePrincipal = Color.White,
    radio = 24.dp,
)

/** Los que se pueden elegir, en este orden. */
val estilos = listOf(chibi)

fun estiloDe(id: String): Estilo = estilos.find { it.id == id } ?: chibi
