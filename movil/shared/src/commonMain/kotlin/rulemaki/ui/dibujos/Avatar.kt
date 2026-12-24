package rulemaki.ui.dibujos

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.Mantel
import rulemaki.ui.Motivo
import rulemaki.ui.animaciones
import rulemaki.ui.estilo
import rulemaki.ui.reloj
import kotlin.random.Random

/** Cómo dibuja un estilo a los sushis. Ocupa todo el lienzo, que debe ser cuadrado. */
interface Dibujo {
    /** [t] va de 0 a 1 y vuelve a empezar: con él se mueven la respiración, el parpadeo y los efectos. */
    fun DrawScope.avatar(sushi: Sushi, accesorio: Accesorio, animo: Animo, t: Float)

    /** La mesa redonda con su mantel, vista desde arriba. Ocupa todo el lienzo. */
    fun DrawScope.mesa(mantel: Mantel) {
        val grosor = 5.dp.toPx().coerceAtMost(size.minDimension / 16)
        val tabla = Rect(grosor, grosor, size.width - grosor, size.height - grosor)
        drawOval(mantel.canto)
        drawOval(mantel.color, tabla.topLeft, tabla.size)
        if (mantel.motivo != Motivo.LISO) clipPath(Path().apply { addOval(tabla) }) { adorno(mantel) }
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

/** El dibujo del mantel, por todo el lienzo. El tamaño depende de la mesa, para que en la miniatura se vea igual. */
private fun DrawScope.adorno(mantel: Mantel) {
    val color = mantel.adorno
    val paso = size.width / 9
    val columnas = 0..9
    val filas = 0..(size.height / paso).toInt() + 1
    when (mantel.motivo) {
        Motivo.LISO -> Unit
        // Rayas cruzadas: donde coinciden, más oscuro.
        Motivo.CUADROS -> {
            for (i in columnas step 2) drawRect(color, Offset(i * paso, 0f), Size(paso, size.height), alpha = 0.55f)
            for (j in filas step 2) drawRect(color, Offset(0f, j * paso), Size(size.width, paso), alpha = 0.55f)
        }
        Motivo.LUNARES -> for (j in filas) for (i in columnas) drawCircle(color, paso * 0.17f, Offset((i + (j % 2) * 0.5f) * paso, j * paso))
        // De arriba abajo: cada fila tapa media ola de la anterior.
        Motivo.OLAS -> for (j in -1..filas.last * 2) for (i in columnas) {
            val centro = Offset((i + (j and 1) * 0.5f) * paso * 1.2f, (j + 1) * paso * 0.35f + paso * 0.4f)
            for (vuelta in 3 downTo 1) {
                val radio = paso * 0.6f * vuelta / 3
                drawCircle(mantel.color, radio, centro)
                drawCircle(color, radio, centro, style = Stroke(paso * 0.055f))
            }
        }
        Motivo.TATAMI -> {
            for (j in 0..filas.last * 4) drawRect(color, Offset(0f, j * paso / 4), Size(size.width, paso * 0.045f))
            // Las juntas de las esteras.
            for (x in listOf(3, 6)) drawRect(mantel.canto, Offset(x * paso - paso * 0.06f, 0f), Size(paso * 0.12f, size.height))
        }
    }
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
