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
    manteles = listOf(
        Mantel("madera", "Madera", Color(0xFFF2C9A0), Color(0xFFD49A6A), Color(0xFF4A2A2A)),
        Mantel("cuadros", "Cuadros", Color(0xFFFFF7F2), Color(0xFFE58A94), Color(0xFF4A2A2A), Motivo.CUADROS, Color(0xFFFFB3B8)),
        Mantel("lunares", "Lunares", Color(0xFFBFE6D2), Color(0xFF7DBFA1), Color(0xFF4A2A2A), Motivo.LUNARES, Color(0xFFF4FFF8)),
    ),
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
    manteles = listOf(
        Mantel("madera", "Madera", Color(0xFFC58A5E), Color(0xFF1B1C3A), Color(0xFF1B1C3A)),
        Mantel("tablero", "Tablero", Color(0xFFF7F8FF), Color(0xFF1B1C3A), Color(0xFF1B1C3A), Motivo.CUADROS, Color(0xFF9FD8C0)),
        Mantel("noche", "Noche", Color(0xFF2B2A5C), Color(0xFF14142E), Color.White, Motivo.LUNARES, Color(0xFF6F6CC0)),
    ),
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
    manteles = listOf(
        Mantel("madera", "Madera", Color(0xFFE08A3C), Color(0xFF17141F), Color(0xFF17141F)),
        Mantel("olas", "Olas", Color(0xFF6CB8E6), Color(0xFF17141F), Color(0xFF17141F), Motivo.OLAS, Color(0xFFA3D5F2)),
        Mantel("tatami", "Tatami", Color(0xFFC9D47E), Color(0xFF17141F), Color(0xFF17141F), Motivo.TATAMI, Color(0xFF9DB055)),
    ),
    ruleta = listOf(Color(0xFFFF9C8F), Color(0xFFFFFFFF), Color(0xFFFFD84D), Color(0xFF9ADCF0)),
    radio = 6.dp, dibujo = Anime,
    letra = Res.font.rocknroll_one, letraFuerte = Res.font.dela_gothic_one, escalaLetra = 0.92f,
)

/** Los que se pueden elegir, en este orden. */
val estilos = listOf(chibi, pixel, anime)

fun estiloDe(id: String): Estilo = estilos.find { it.id == id } ?: chibi

fun mantelDe(estilo: Estilo, id: String?): Mantel = estilo.manteles.find { it.id == id } ?: estilo.manteles.first()
