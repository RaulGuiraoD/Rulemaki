package rulemaki.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.Font
import rulemaki.recursos.Res
import rulemaki.recursos.outfit_negrita
import rulemaki.recursos.outfit_normal
import rulemaki.recursos.outfit_semi
import rulemaki.ui.dibujos.Dibujo
import kotlin.time.TimeSource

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

private val LocalAnimaciones = staticCompositionLocalOf { true }
private val LocalReloj = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

/** Si se pueden mover los dibujos. Cada persona las puede quitar en su móvil. */
val animaciones: Boolean
    @Composable @ReadOnlyComposable get() = LocalAnimaciones.current

/** Va de 0 a 1 y vuelve a empezar. Lo comparten todos los sushis de la pantalla. */
val reloj: State<Float>
    @Composable @ReadOnlyComposable get() = LocalReloj.current

private const val CICLO_MS = 3_200L
/** Unas 20 imágenes por segundo bastan para respirar y parpadear, y gastan mucha menos batería. */
private const val PASO_MS = 50L

/** Estilo en uso. */
val estilo: Estilo
    @Composable @ReadOnlyComposable get() = LocalEstilo.current

val esquinas: Shape
    @Composable @ReadOnlyComposable get() = RoundedCornerShape(estilo.radio)

@Composable
fun TemaRulemaki(elegido: Estilo, animado: Boolean, contenido: @Composable () -> Unit) {
    val outfit = FontFamily(
        Font(Res.font.outfit_normal, FontWeight.Normal),
        Font(Res.font.outfit_semi, FontWeight.SemiBold),
        Font(Res.font.outfit_negrita, FontWeight.Bold),
    )
    val pulso = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animado) {
        val inicio = TimeSource.Monotonic.markNow()
        while (animado) {
            pulso.floatValue = inicio.elapsedNow().inWholeMilliseconds % CICLO_MS / CICLO_MS.toFloat()
            delay(PASO_MS)
            // Con la app en segundo plano no hay fotogramas: aquí se queda parado.
            withFrameNanos {}
        }
    }
    CompositionLocalProvider(LocalEstilo provides elegido, LocalLetra provides outfit, LocalAnimaciones provides animado, LocalReloj provides pulso) {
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
