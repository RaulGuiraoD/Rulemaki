package rulemaki.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.Font
import rulemaki.recursos.Res
import rulemaki.recursos.outfit_negrita
import rulemaki.recursos.outfit_normal
import rulemaki.recursos.outfit_semi
import rulemaki.ui.dibujos.Dibujo

/**
 * Aspecto completo de la app. Las pantallas nunca usan un color directamente.
 * Para añadir un estilo se crea otro en Estilos.kt y se apunta en la lista.
 */
class Estilo(
    val id: String,
    val nombre: String,
    /** El fondo es claro: la hora y la batería del móvil se ven en oscuro. */
    val claro: Boolean = false,
    val fondo: Color,
    val fondoAbajo: Color,
    val sobreFondo: Color,
    val sobreFondoSuave: Color,
    val titulo: Color,
    val panel: Color,
    val texto: Color,
    val textoSuave: Color,
    val hueco: Color,
    val principal: Color,
    val sobrePrincipal: Color,
    /** El tablero de la mesa y su canto. */
    val mesa: Color,
    val cantoMesa: Color,
    val sobreMesa: Color,
    /** Sectores de la ruleta. Encima va [texto], así que son claros. */
    val ruleta: List<Color>,
    val radio: Dp = 16.dp,
    /** Cómo se dibujan los sushis (ver la carpeta dibujos). */
    val dibujo: Dibujo,
)

private val LocalEstilo = staticCompositionLocalOf { estilos.first() }

private val LocalLetra = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

/** Letra en uso, para lo que se escribe dentro de un dibujo. */
val letraActual: FontFamily
    @Composable @ReadOnlyComposable get() = LocalLetra.current

/** Estilo en uso. */
val estilo: Estilo
    @Composable @ReadOnlyComposable get() = LocalEstilo.current

val esquinas: Shape
    @Composable @ReadOnlyComposable get() = RoundedCornerShape(estilo.radio)

@Composable
fun TemaRulemaki(elegido: Estilo, contenido: @Composable () -> Unit) {
    val outfit = FontFamily(
        Font(Res.font.outfit_normal, FontWeight.Normal),
        Font(Res.font.outfit_semi, FontWeight.SemiBold),
        Font(Res.font.outfit_negrita, FontWeight.Bold),
    )
    CompositionLocalProvider(LocalEstilo provides elegido, LocalLetra provides outfit) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = elegido.principal,
                onPrimary = elegido.sobrePrincipal,
                background = elegido.fondo,
                onBackground = elegido.sobreFondo,
                surface = elegido.panel,
                onSurface = elegido.texto,
                onSurfaceVariant = elegido.textoSuave,
                surfaceContainerHigh = elegido.panel,
                surfaceContainerHighest = elegido.hueco,
                outline = elegido.textoSuave,
            ),
            typography = Typography().conLetra(outfit),
            content = contenido,
        )
    }
}

private fun Typography.conLetra(familia: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = familia)
    return Typography(
        displayLarge.f(), displayMedium.f(), displaySmall.f(),
        headlineLarge.f(), headlineMedium.f(), headlineSmall.f(),
        titleLarge.f(), titleMedium.f(), titleSmall.f(),
        bodyLarge.f(), bodyMedium.f(), bodySmall.f(),
        labelLarge.f(), labelMedium.f(), labelSmall.f(),
    )
}
