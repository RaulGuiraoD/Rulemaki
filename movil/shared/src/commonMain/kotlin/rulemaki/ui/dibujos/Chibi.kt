package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import rulemaki.datos.Animo
import rulemaki.datos.Sushi

private val LINEA = Color(0xFF4A2A2A)
private val ARROZ = Color(0xFFFFFBF4)
private val SOMBRA_ARROZ = Color(0xFFF6E6DA)
private val COLORETE = Color(0xFFFFB0B4)
private val SOFOCO = Color(0xFFFF7D7D)
private const val GROSOR = 2.6f

/** Redondo, de colores suaves y línea marrón gruesa. */
object Chibi : DibujoVectorial() {
    override fun anclas(sushi: Sushi) = when (sushi) {
        Sushi.NIGIRI_SALMON -> Anclas(Offset(50f, 73f), Offset(50f, 38f), 34f)
        Sushi.ONIGIRI -> Anclas(Offset(50f, 62f), Offset(50f, 34f), 26f)
        Sushi.MAKI_PEPINO -> Anclas(Offset(50f, 67f), Offset(50f, 30f), 32f)
    }

    private fun DrawScope.pieza(forma: Path, relleno: Color) {
        drawPath(forma, relleno)
        drawPath(forma, LINEA, style = trazo(GROSOR))
    }

    /** El arroz lleva una sombra suave abajo. Al ir a explotar se pone rojo. */
    private fun DrawScope.arroz(forma: Path, animo: Animo) {
        drawPath(forma, ARROZ)
        clipPath(forma) {
            elipse(SOMBRA_ARROZ, 50f, 98f, 46f, 13f)
            if (animo == Animo.EXPLOTANDO) drawPath(forma, SOFOCO, alpha = 0.35f)
        }
        drawPath(forma, LINEA, style = trazo(GROSOR))
    }

    override fun DrawScope.detras(animo: Animo, t: Float) = Unit

    override fun DrawScope.cuerpo(sushi: Sushi, animo: Animo) {
        lados { elipse(LINEA, 50 + it * 14, 91.5f, 6.5f, 3.8f) }
        when (sushi) {
            Sushi.NIGIRI_SALMON -> {
                arroz(camino { redondeado(18f, 52f, 82f, 91f, 17f) }, animo)
                val salmon = camino {
                    moveTo(10f, 56f)
                    cubicTo(8f, 42f, 24f, 36f, 50f, 36f)
                    cubicTo(76f, 36f, 92f, 42f, 90f, 56f)
                    cubicTo(89f, 63f, 80f, 63f, 74f, 60f)
                    cubicTo(62f, 56f, 38f, 56f, 26f, 60f)
                    cubicTo(20f, 63f, 11f, 63f, 10f, 56f)
                    close()
                }
                drawPath(salmon, Color(0xFFFF9068))
                clipPath(salmon) {
                    for (x in listOf(20f, 36f, 52f, 68f, 84f)) linea(Color(0xFFFFD3BE), 3f, x + 5, 34f, x - 5, 62f)
                }
                drawPath(salmon, LINEA, style = trazo(GROSOR))
            }
            Sushi.ONIGIRI -> {
                arroz(triangulo(30f, 91f, 38f, 13f), animo)
                pieza(camino { redondeado(37f, 75f, 63f, 91f, 3f) }, Color(0xFF3E6B5C))
            }
            Sushi.MAKI_PEPINO -> {
                pieza(camino { redondeado(16f, 28f, 84f, 91f, 31f) }, Color(0xFF3E6B5C))
                val centro = camino { redondeado(23f, 35f, 77f, 85f, 25f) }
                drawPath(centro, ARROZ)
                if (animo == Animo.EXPLOTANDO) drawPath(centro, SOFOCO, alpha = 0.35f)
                elipse(Color(0xFF8CCB6B), 50f, 46f, 9f, 7.5f)
                elipse(Color(0xFFD5F2B8), 50f, 46f, 5.5f, 4.3f)
                // Pepitas en estrella. Con dos, parecía un hocico.
                repeat(5) { i -> rotate(i * 72f, Offset(50f, 46f)) { elipse(Color(0xFF8CCB6B), 50f, 43.6f, 0.6f, 1.1f) } }
            }
        }
    }

    override fun DrawScope.cara(animo: Animo, t: Float) {
        val rubor = when (animo) { Animo.LLENO -> 6.5f; Animo.EXPLOTANDO -> 6f; else -> 4.8f }
        lados { elipse(if (animo == Animo.EXPLOTANDO) SOFOCO else COLORETE, it * 20, 5f, rubor, rubor * 0.65f) }
        when (animo) {
            Animo.CONTENTO -> {
                if (t > 0.95f) lados { linea(LINEA, 2f, it * 12 - 4, 0f, it * 12 + 4, 0f) }
                else lados {
                    elipse(LINEA, it * 12, -1f, 4.4f, 5.6f)
                    elipse(Color.White, it * 12 - 1.3f, -3.2f, 1.8f)
                    elipse(Color.White, it * 12 + 1.6f, 1.6f, 0.9f)
                }
                lados { arco(LINEA, 1.8f, it * 2.6f, 5f, 2.6f, 2.6f, 0f, 180f) }
            }
            Animo.LLENO -> {
                lados { arco(LINEA, 2.2f, it * 12, 1f, 4.6f, 5f, 195f, 150f) }
                elipse(LINEA, 0f, 6.5f, 2f, 1.6f)
                // Un grano de arroz pegado a la cara.
                elipse(LINEA, 12f, 9.5f, 2.6f, 1.9f)
                elipse(Color.White, 12f, 9.5f, 1.7f, 1f)
            }
            Animo.EXPLOTANDO -> {
                lados { linea(LINEA, 2.2f, it * 16, -5f, it * 9, -1.5f, it * 16, 2f) }
                val boca = camino { redondeado(-6f, 4f, 6f, 13f, 4f) }
                drawPath(boca, Color(0xFFC93F4B))
                clipPath(boca) { elipse(Color(0xFFFF9BA0), 0f, 13f, 5f, 3.5f) }
                drawPath(boca, LINEA, style = trazo(1.8f))
            }
            Animo.DORMIDO -> {
                lados { arco(LINEA, 2.2f, it * 12, -2f, 4.6f, 4f, 15f, 150f) }
                elipse(LINEA, 0f, 7f, 2.2f, 2.6f)
            }
        }
    }

    override fun DrawScope.gorro() {
        pieza(camino {
            moveTo(-17f, -10f)
            cubicTo(-32f, -14f, -26f, -36f, -12f, -31f)
            cubicTo(-7f, -42f, 7f, -42f, 12f, -31f)
            cubicTo(26f, -36f, 32f, -14f, 17f, -10f)
            close()
        }, Color.White)
        pieza(camino { redondeado(-18f, -13f, 18f, 2f, 4f) }, Color.White)
        for (x in listOf(-7f, 7f)) linea(Color(0xFFE3D3CC), 2f, x, -27f, x * 0.8f, -18f)
    }

    override fun DrawScope.gafas() {
        val montura = Color(0xFFC93F4B)
        lados {
            elipse(Color(0x55BFE6FF), it * 12, -0.5f, 9f)
            elipse(montura, it * 12, -0.5f, 9f, 9f, trazo(2.2f))
            linea(montura, 2.2f, it * 21, -2f, it * 26, -4f)
        }
        arco(montura, 2.2f, 0f, -1f, 3.2f, 2.4f, 190f, 160f)
    }

    override fun DrawScope.delante(animo: Animo, t: Float) = when (animo) {
        Animo.DORMIDO -> zetas(Color(0xFF7A6FB0), 2.4f, t)
        Animo.EXPLOTANDO -> {
            // Bocanadas de vapor a los dos lados.
            lados { lado ->
                val avance = (t * 3 + if (lado > 0) 0.5f else 0f) % 1f
                val tamano = 3 + avance * 4
                val x = 50 + lado * (36 + avance * 8)
                elipse(Color.White.copy(alpha = 1 - avance), x, 32 - avance * 18, tamano)
                elipse(LINEA.copy(alpha = 1 - avance), x, 32 - avance * 18, tamano, tamano, trazo(1.4f))
            }
            gota(Color(0xFFA9DCF7), LINEA, 1.6f, 84f, 56f + (t * 2 % 1f) * 10, 6f)
        }
        else -> Unit
    }
}
