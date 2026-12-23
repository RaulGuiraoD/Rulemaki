package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dónde van la cara y el gorro de cada sushi. [anchoGorro] es lo que mide la cabeza en ese punto.
 * Las medidas de todos los dibujos vectoriales son sobre un cuadrado de 100 x 100.
 */
class Anclas(val cara: Offset, val cabeza: Offset, val anchoGorro: Float, val tamanoCara: Float = 1f)

/** Parte común de chibi y anime: coloca las capas y las mueve. Cada estilo dibuja las suyas alrededor del (0, 0) de su ancla. */
abstract class DibujoVectorial : Dibujo {
    protected abstract fun anclas(sushi: Sushi): Anclas
    protected abstract fun DrawScope.detras(animo: Animo, t: Float)
    protected abstract fun DrawScope.cuerpo(sushi: Sushi, animo: Animo)
    protected abstract fun DrawScope.cara(animo: Animo, t: Float)
    /** Gorro de 40 de ancho, apoyado en el (0, 0). */
    protected abstract fun DrawScope.gorro()
    protected abstract fun DrawScope.gafas()
    protected abstract fun DrawScope.delante(animo: Animo, t: Float)

    override fun DrawScope.avatar(sushi: Sushi, accesorio: Accesorio, animo: Animo, t: Float) {
        val respira = sin(t * 2 * PI.toFloat() * if (animo == Animo.DORMIDO) 1 else 2)
        val (ancho, alto) = when (animo) {
            Animo.CONTENTO -> 1f to 1f
            Animo.LLENO -> 1.08f to 1f
            Animo.EXPLOTANDO -> 1.16f to 1.03f
            Animo.DORMIDO -> 1.05f to 0.94f
        }
        val temblor = if (animo == Animo.EXPLOTANDO) sin(t * 2 * PI.toFloat() * 24) * 0.9f else 0f
        val puntos = anclas(sushi)
        withTransform({
            translate((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2)
            scale(size.minDimension / 100, size.minDimension / 100, Offset.Zero)
        }) {
            detras(animo, t)
            withTransform({
                translate(temblor, 0f)
                scale(ancho - respira * 0.012f, alto + respira * 0.02f, Offset(50f, 92f))
            }) {
                cuerpo(sushi, animo)
                withTransform({ translate(puntos.cara.x, puntos.cara.y); scale(puntos.tamanoCara, puntos.tamanoCara, Offset.Zero) }) {
                    cara(animo, t)
                    if (accesorio == Accesorio.GAFAS) gafas()
                }
                if (accesorio == Accesorio.GORRO_CHEF) {
                    val escala = puntos.anchoGorro / 40
                    withTransform({ translate(puntos.cabeza.x, puntos.cabeza.y); scale(escala, escala, Offset.Zero) }) { gorro() }
                }
            }
            delante(animo, t)
        }
    }
}

// ---------- Herramientas de dibujo ----------

internal fun camino(crear: Path.() -> Unit) = Path().apply(crear)

internal fun Path.redondeado(izquierda: Float, arriba: Float, derecha: Float, abajo: Float, radio: Float) =
    addRoundRect(androidx.compose.ui.geometry.RoundRect(izquierda, arriba, derecha, abajo, radio, radio))

internal fun trazo(grosor: Float) = Stroke(grosor, cap = StrokeCap.Round, join = StrokeJoin.Round)

internal fun DrawScope.elipse(color: Color, x: Float, y: Float, rx: Float, ry: Float = rx, estilo: DrawStyle = Fill) =
    drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2), style = estilo)

internal fun DrawScope.linea(color: Color, grosor: Float, vararg puntos: Float) =
    drawPath(camino {
        moveTo(puntos[0], puntos[1])
        for (i in 2 until puntos.size step 2) lineTo(puntos[i], puntos[i + 1])
    }, color, style = trazo(grosor))

/** Arco abierto dentro de la elipse. Los ángulos van en grados, desde la derecha y hacia abajo. */
internal fun DrawScope.arco(color: Color, grosor: Float, x: Float, y: Float, rx: Float, ry: Float, desde: Float, giro: Float) =
    drawArc(color, desde, giro, false, Offset(x - rx, y - ry), Size(rx * 2, ry * 2), style = trazo(grosor))

/** Lo que se hace con cada lado de la cara: -1 el izquierdo y 1 el derecho. */
internal inline fun lados(accion: (Float) -> Unit) { accion(-1f); accion(1f) }

/** Zetas que suben y se desvanecen. */
internal fun DrawScope.zetas(color: Color, grosor: Float, t: Float) = repeat(3) { i ->
    val avance = (t + i / 3f) % 1f
    val lado = 4f + avance * 5
    val x = 74f + avance * 14
    val y = 36f - avance * 30
    linea(color.copy(alpha = if (avance < 0.2f) avance * 5 else (1 - avance) * 1.25f), grosor, x, y, x + lado, y, x, y + lado, x + lado, y + lado)
}

internal fun DrawScope.gota(relleno: Color, borde: Color, grosor: Float, x: Float, y: Float, alto: Float) {
    val forma = camino {
        moveTo(x, y - alto)
        cubicTo(x + alto * 0.1f, y - alto * 0.5f, x + alto * 0.5f, y - alto * 0.3f, x + alto * 0.5f, y)
        cubicTo(x + alto * 0.5f, y + alto * 0.6f, x - alto * 0.5f, y + alto * 0.6f, x - alto * 0.5f, y)
        cubicTo(x - alto * 0.5f, y - alto * 0.3f, x - alto * 0.1f, y - alto * 0.5f, x, y - alto)
        close()
    }
    drawPath(forma, relleno)
    drawPath(forma, borde, style = trazo(grosor))
}

/** Triángulo de esquinas redondeadas del onigiri. */
internal fun triangulo(arriba: Float, abajo: Float, medioAncho: Float, curva: Float) = camino {
    moveTo(50 - curva * 0.8f, arriba + curva * 0.7f)
    quadraticTo(50f, arriba - curva * 0.5f, 50 + curva * 0.8f, arriba + curva * 0.7f)
    lineTo(50 + medioAncho - curva * 0.3f, abajo - curva * 1.3f)
    quadraticTo(50 + medioAncho + curva * 0.3f, abajo, 50 + medioAncho - curva, abajo)
    lineTo(50 - medioAncho + curva, abajo)
    quadraticTo(50 - medioAncho - curva * 0.3f, abajo, 50 - medioAncho + curva * 0.3f, abajo - curva * 1.3f)
    close()
}
