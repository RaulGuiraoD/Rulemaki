package rulemaki.ui.dibujos

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.animaciones
import rulemaki.ui.estilo
import rulemaki.ui.reloj
import kotlin.random.Random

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

    /** Un plato visto de lado, en la esquina de arriba del lienzo. */
    fun DrawScope.plato(ancho: Float, alto: Float, color: Color, borde: Color) {
        val grosor = 1.5.dp.toPx()
        val dentro = Size(ancho - grosor, alto - grosor)
        drawOval(color, Offset(grosor / 2, grosor / 2), dentro)
        drawOval(borde, Offset(grosor / 2, grosor / 2), dentro, style = Stroke(grosor))
        drawOval(borde.copy(alpha = 0.35f), Offset(ancho * 0.24f, alto * 0.3f), Size(ancho * 0.52f, alto * 0.4f), style = Stroke(grosor * 0.7f))
    }

    /** La pieza que vuela: un maki. Ocupa todo el lienzo, que debe ser cuadrado. */
    fun DrawScope.pieza() {
        val r = size.minDimension / 2
        drawCircle(Color(0xFF23403A), r)
        drawCircle(Color(0xFFFFFBF2), r * 0.78f)
        drawCircle(Color(0xFFFF8E66), r * 0.36f)
    }

    /** Vueltas que da la pieza al volar. */
    val giroPieza: Float get() = 1f
}

/** Un sushi con su cara y su accesorio, en el estilo en uso salvo que se pida otro [dibujo]. */
@Composable
fun Avatar(
    sushi: Sushi, accesorio: Accesorio, animo: Animo, modifier: Modifier = Modifier,
    animado: Boolean = animaciones, dibujo: Dibujo = estilo.dibujo,
) {
    val descripcion = if (accesorio == Accesorio.NINGUNO) "${sushi.nombre}, ${animo.nombre.lowercase()}"
    else "${sushi.nombre} con ${accesorio.nombre.lowercase()}, ${animo.nombre.lowercase()}"
    val lienzo = modifier.semantics { contentDescription = descripcion }
    if (!animado) return Canvas(lienzo) { with(dibujo) { avatar(sushi, accesorio, animo, 0.3f) } }

    val pulso = reloj
    // Cada uno va a su aire: que no parpadeen todos a la vez.
    val desfase = remember { Random.nextFloat() }
    // El reloj se lee solo al dibujar: así no se recalcula la pantalla en cada fotograma.
    Canvas(lienzo) { with(dibujo) { avatar(sushi, accesorio, animo, (pulso.value + desfase) % 1f) } }
}
