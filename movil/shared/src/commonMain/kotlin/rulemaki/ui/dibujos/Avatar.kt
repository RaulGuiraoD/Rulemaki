package rulemaki.ui.dibujos

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.estilo

/** Cómo dibuja un estilo a los sushis. Ocupa todo el lienzo, que debe ser cuadrado. */
interface Dibujo {
    /** [t] va de 0 a 1 y vuelve a empezar: con él se mueven la respiración, el parpadeo y los efectos. */
    fun DrawScope.avatar(sushi: Sushi, accesorio: Accesorio, animo: Animo, t: Float)

    /** La mesa redonda, vista desde arriba. Ocupa todo el lienzo. */
    fun DrawScope.mesa(tabla: Color, canto: Color) {
        val grosor = 5.dp.toPx()
        drawOval(canto)
        drawOval(tabla, Offset(grosor, grosor), Size(size.width - grosor * 2, size.height - grosor * 2))
    }
}

private const val CICLO = 3200

/** Un sushi con su cara y su accesorio, en el estilo en uso salvo que se pida otro [dibujo]. */
@Composable
fun Avatar(
    sushi: Sushi, accesorio: Accesorio, animo: Animo, modifier: Modifier = Modifier,
    animado: Boolean = true, dibujo: Dibujo = estilo.dibujo,
) {
    val descripcion = if (accesorio == Accesorio.NINGUNO) "${sushi.nombre}, ${animo.nombre.lowercase()}"
    else "${sushi.nombre} con ${accesorio.nombre.lowercase()}, ${animo.nombre.lowercase()}"
    val lienzo = modifier.semantics { contentDescription = descripcion }
    if (!animado) return Canvas(lienzo) { with(dibujo) { avatar(sushi, accesorio, animo, 0.3f) } }

    val reloj = rememberInfiniteTransition()
    val t by reloj.animateFloat(0f, 1f, infiniteRepeatable(tween(CICLO, easing = LinearEasing)))
    // t se lee solo al dibujar: así no se recalcula la pantalla en cada fotograma.
    Canvas(lienzo) { with(dibujo) { avatar(sushi, accesorio, animo, t) } }
}
