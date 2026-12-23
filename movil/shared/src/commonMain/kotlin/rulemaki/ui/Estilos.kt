package rulemaki.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import rulemaki.recursos.*
import rulemaki.ui.dibujos.Anime
import rulemaki.ui.dibujos.Chibi
import rulemaki.ui.dibujos.Pixel

private val chibi = Estilo(
    id = "chibi", nombre = "Chibi", claro = true,
    fondo = Color(0xFFFFF1E6), fondoAbajo = Color(0xFFFFD9D2),
    sobreFondo = Color(0xFF4A2A2A), sobreFondoSuave = Color(0xFF7A4F4C), titulo = Color(0xFFB8323F),
    panel = Color.White, texto = Color(0xFF4A2A2A), textoSuave = Color(0xFF7A5A57), hueco = Color(0xFFFFEFEA),
    principal = Color(0xFFC93F4B), sobrePrincipal = Color.White,
    mesa = Color(0xFFF2C9A0), cantoMesa = Color(0xFFD49A6A), sobreMesa = Color(0xFF4A2A2A),
    ruleta = listOf(Color(0xFFFFC9C2), Color(0xFFFFF1D6), Color(0xFFCDE8C5), Color(0xFFFFDCA8)),
    radio = 24.dp, dibujo = Chibi,
    letra = Res.font.mochiy_pop_one, escalaLetra = 0.92f,
)

private val pixel = Estilo(
    id = "pixel", nombre = "Pixel", claro = true,
    fondo = Color(0xFFC9D4FF), fondoAbajo = Color(0xFFA3B4F2),
    sobreFondo = Color(0xFF1B1C3A), sobreFondoSuave = Color(0xFF363A6B), titulo = Color(0xFF4B3FA0),
    panel = Color(0xFFF7F8FF), texto = Color(0xFF1B1C3A), textoSuave = Color(0xFF4A4E7D), hueco = Color(0xFFDDE4FF),
    principal = Color(0xFF4B3FA0), sobrePrincipal = Color.White,
    mesa = Color(0xFFC58A5E), cantoMesa = Color(0xFF1B1C3A), sobreMesa = Color(0xFF1B1C3A),
    ruleta = listOf(Color(0xFFFFB3B8), Color(0xFFF7F8FF), Color(0xFFA8E6B0), Color(0xFFFFE08A)),
    radio = 0.dp, dibujo = Pixel,
    letra = Res.font.jersey_10, escalaLetra = 1.3f,
)

private val anime = Estilo(
    id = "anime", nombre = "Anime", claro = true,
    fondo = Color(0xFFFFF3C4), fondoAbajo = Color(0xFFFFC94D),
    sobreFondo = Color(0xFF17141F), sobreFondoSuave = Color(0xFF4A3D2A), titulo = Color(0xFFC01628),
    panel = Color.White, texto = Color(0xFF17141F), textoSuave = Color(0xFF55505F), hueco = Color(0xFFFFF0B8),
    principal = Color(0xFFC01628), sobrePrincipal = Color.White,
    mesa = Color(0xFFE08A3C), cantoMesa = Color(0xFF17141F), sobreMesa = Color(0xFF17141F),
    ruleta = listOf(Color(0xFFFF9C8F), Color(0xFFFFFFFF), Color(0xFFFFD84D), Color(0xFF9ADCF0)),
    radio = 6.dp, dibujo = Anime,
    letra = Res.font.rocknroll_one, letraFuerte = Res.font.dela_gothic_one, escalaLetra = 0.92f,
)

/** Los que se pueden elegir, en este orden. */
val estilos = listOf(chibi, pixel, anime)

fun estiloDe(id: String): Estilo = estilos.find { it.id == id } ?: chibi
