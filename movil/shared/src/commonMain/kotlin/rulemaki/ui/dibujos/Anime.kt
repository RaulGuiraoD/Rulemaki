package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val TINTA = Color(0xFF17141F)
private val ARROZ = Color(0xFFFFFFFF)
private val SOMBRA_ARROZ = Color(0xFFC9CCE6)
private val ALGA = Color(0xFF1F3D3A)
private val SOMBRA_ALGA = Color(0xFF11211F)
private val ROJO = Color(0xFFE02B3C)
private const val GROSOR = 2f

/** De cómic de acción: tinta negra, sombras duras, ojos grandes y mucha exageración. */
object Anime : DibujoVectorial() {
    override fun anclas(sushi: Sushi) = when (sushi) {
        Sushi.NIGIRI_SALMON -> Anclas(Offset(50f, 73f), Offset(50f, 35f), 34f)
        Sushi.ONIGIRI -> Anclas(Offset(50f, 60f), Offset(50f, 30f), 24f, 0.95f)
        Sushi.MAKI_PEPINO -> Anclas(Offset(46f, 68f), Offset(48f, 30f), 32f)
    }

    /** Color plano, una sombra de borde duro y la línea encima. */
    private fun DrawScope.pieza(forma: Path, relleno: Color, sombra: Color, corte: Path) {
        drawPath(forma, relleno)
        clipPath(forma) { drawPath(corte, sombra) }
        drawPath(forma, TINTA, style = trazo(GROSOR))
    }

    /** Franja de la derecha y de abajo, como si la luz viniera de arriba a la izquierda. */
    private val sombraLateral by lazy {
        camino {
            moveTo(84f, 20f)
            lineTo(76f, 60f)
            lineTo(70f, 84f)
            lineTo(10f, 87f)
            lineTo(10f, 100f)
            lineTo(100f, 100f)
            lineTo(100f, 20f)
            close()
        }
    }

    override fun DrawScope.detras(animo: Animo, t: Float) {
        if (animo != Animo.EXPLOTANDO) return
        // Líneas de tensión. Se mueven poco y despacio: nada de destellos.
        repeat(18) { i ->
            val angulo = i * 2 * PI.toFloat() / 18
            val desde = 45 + (i % 3) * 2 + sin((t * 4 + i / 3f) * 2 * PI.toFloat())
            linea(ROJO, 1.6f, 50 + cos(angulo) * desde, 58 + sin(angulo) * desde * 0.9f, 50 + cos(angulo) * 58, 58 + sin(angulo) * 52)
        }
    }

    override fun DrawScope.cuerpo(sushi: Sushi, animo: Animo) {
        when (sushi) {
            Sushi.NIGIRI_SALMON -> {
                pieza(camino { redondeado(17f, 50f, 83f, 92f, 12f) }, ARROZ, SOMBRA_ARROZ, sombraLateral)
                val salmon = camino {
                    moveTo(6f, 60f)
                    cubicTo(8f, 44f, 22f, 32f, 48f, 33f)
                    cubicTo(74f, 33f, 90f, 42f, 95f, 62f)
                    lineTo(84f, 58f)
                    lineTo(78f, 63f)
                    cubicTo(64f, 55f, 38f, 54f, 24f, 61f)
                    lineTo(17f, 57f)
                    close()
                }
                // Sombra del salmón sobre el arroz.
                linea(SOMBRA_ARROZ, 3f, 22f, 64f, 36f, 60f, 64f, 60f, 78f, 65f)
                pieza(salmon, Color(0xFFFF6B3D), Color(0xFFC93E22), camino {
                    moveTo(0f, 66f)
                    cubicTo(20f, 48f, 70f, 46f, 100f, 58f)
                    lineTo(100f, 70f)
                    lineTo(0f, 70f)
                    close()
                })
                clipPath(salmon) {
                    for (x in listOf(22f, 38f, 54f, 70f, 84f)) linea(Color(0xFFFFC7A8), 1.8f, x + 6, 32f, x, 46f, x - 5, 62f)
                }
                linea(Color.White, 2.4f, 24f, 42f, 34f, 38.5f)
                drawPath(salmon, TINTA, style = trazo(GROSOR))
            }
            Sushi.ONIGIRI -> {
                pieza(triangulo(27f, 92f, 41f, 9f), ARROZ, SOMBRA_ARROZ, camino {
                    moveTo(54f, 20f)
                    lineTo(76f, 78f)
                    lineTo(70f, 88f)
                    lineTo(5f, 89f)
                    lineTo(5f, 100f)
                    lineTo(100f, 100f)
                    lineTo(100f, 20f)
                    close()
                })
                pieza(camino { redondeado(35f, 76f, 65f, 92f, 1f) }, ALGA, SOMBRA_ALGA, camino {
                    moveTo(58f, 70f)
                    lineTo(52f, 95f)
                    lineTo(70f, 95f)
                    lineTo(70f, 70f)
                    close()
                })
                linea(Color(0xFF5C8A80), 1.6f, 39f, 80f, 46f, 80f)
            }
            Sushi.MAKI_PEPINO -> {
                // De tres cuartos: detrás asoma el grosor del rollo.
                pieza(camino { redondeado(24f, 27f, 92f, 89f, 30f) }, SOMBRA_ALGA, TINTA, sombraLateral)
                linea(Color(0xFF5C8A80), 1.8f, 84f, 42f, 87f, 52f)
                pieza(camino { redondeado(10f, 29f, 80f, 92f, 31f) }, ALGA, SOMBRA_ALGA, sombraLateral)
                val centro = camino { redondeado(17f, 36f, 73f, 86f, 25f) }
                pieza(centro, ARROZ, SOMBRA_ARROZ, camino {
                    moveTo(72f, 30f)
                    lineTo(64f, 74f)
                    lineTo(20f, 82f)
                    lineTo(20f, 95f)
                    lineTo(90f, 95f)
                    lineTo(90f, 30f)
                    close()
                })
                val pepino = camino {
                    moveTo(38f, 42f)
                    lineTo(54f, 41f)
                    lineTo(55f, 52f)
                    lineTo(39f, 53f)
                    close()
                }
                pieza(pepino, Color(0xFF9FE06A), Color(0xFF4F9C3A), camino {
                    moveTo(50f, 38f)
                    lineTo(49f, 50f)
                    lineTo(36f, 50f)
                    lineTo(36f, 56f)
                    lineTo(60f, 56f)
                    lineTo(60f, 38f)
                    close()
                })
            }
        }
    }

    override fun DrawScope.cara(animo: Animo, t: Float) {
        when (animo) {
            Animo.CONTENTO -> {
                if (t > 0.95f) lados { linea(TINTA, 2.6f, it * 13 - 5, 1f, it * 13 + 5, 1f) } else lados { ojo(it, 1f) }
                lados { linea(TINTA, 2.2f, it * 7, -9f, it * 19, -12.5f) }
                val boca = camino {
                    moveTo(-6f, 6.5f)
                    lineTo(7f, 5f)
                    cubicTo(6f, 13f, -2f, 14f, -6f, 6.5f)
                    close()
                }
                drawPath(boca, Color(0xFF9E1B2A))
                clipPath(boca) { drawRect(Color.White, Offset(-7f, 3f), androidx.compose.ui.geometry.Size(15f, 4.6f)) }
                drawPath(boca, TINTA, style = trazo(1.5f))
            }
            Animo.LLENO -> {
                lados { ojo(it, 0.45f) }
                lados { linea(TINTA, 1.8f, it * 8, -8.5f, it * 18, -7f) }
                lados { for (i in 0..2) linea(ROJO, 1.1f, it * 19 + i * 2.6f - 2.6f, 9f, it * 19 + i * 2.6f - 4.2f, 12f) }
                drawPath(camino {
                    moveTo(-6f, 9f)
                    quadraticTo(-3f, 6f, 0f, 9f)
                    quadraticTo(3f, 12f, 6f, 9f)
                }, TINTA, style = trazo(1.8f))
                gota(Color(0xFF9ED8FF), TINTA, 1.3f, 25f, -5f + (t * 2 % 1f) * 3, 5f)
            }
            Animo.EXPLOTANDO -> {
                // Ojos en blanco con la pupila diminuta y sombra de susto en la frente.
                for (i in -3..3) linea(Color(0xFF6C7BC4), 1.2f, i * 5f, -14f, i * 5f, -9f + (i and 1) * 2)
                lados {
                    elipse(Color.White, it * 13, 0f, 7.2f, 7.6f)
                    elipse(TINTA, it * 13, 0f, 7.2f, 7.6f, trazo(2.2f))
                    elipse(TINTA, it * 13, 0f, 1.5f)
                }
                val boca = camino { redondeado(-8f, 7f, 8f, 15f, 2.5f) }
                drawPath(boca, Color.White)
                linea(TINTA, 1.2f, -8f, 11f, 8f, 11f)
                for (x in listOf(-4f, 0f, 4f)) linea(TINTA, 1.2f, x, 7f, x, 15f)
                drawPath(boca, TINTA, style = trazo(1.8f))
            }
            Animo.DORMIDO -> {
                lados { lado ->
                    arco(TINTA, 2.6f, lado * 13, -2f, 5.6f, 4.4f, 10f, 160f)
                    linea(TINTA, 1.4f, lado * 17.5f, 1.2f, lado * 20.5f, 2.8f)
                }
                val boca = camino {
                    moveTo(-4f, 7f)
                    lineTo(5f, 7f)
                    cubicTo(4f, 13f, -3f, 13f, -4f, 7f)
                    close()
                }
                drawPath(boca, Color(0xFF9E1B2A))
                drawPath(boca, TINTA, style = trazo(1.5f))
                // Burbuja de la nariz, que crece y mengua al respirar.
                val burbuja = 4.5f + sin(t * 2 * PI.toFloat()) * 1.5f
                elipse(Color(0xCCBFE6FF), 2 + burbuja, 3 - burbuja * 0.4f, burbuja)
                elipse(TINTA, 2 + burbuja, 3 - burbuja * 0.4f, burbuja, burbuja, trazo(1.1f))
            }
        }
    }

    /** Ojo de anime. [abierto] baja el párpado: 1 del todo, 0,45 con cara de no poder más. */
    private fun DrawScope.ojo(lado: Float, abierto: Float) {
        val x = lado * 13
        val alto = 7.5f
        val parpado = -alto + alto * 2 * (1 - abierto)
        val forma = camino { redondeado(x - 5.4f, -alto, x + 5.4f, alto, 5f) }
        val visible = camino { addRect(androidx.compose.ui.geometry.Rect(x - 8, parpado, x + 8, alto + 1)) }
        clipPath(visible) {
            drawPath(forma, Color.White)
            clipPath(forma) {
                elipse(Color(0xFFB3401A), x, 1f, 4.4f, 6.6f)
                elipse(Color(0xFFFFA62B), x, 4f, 3.4f, 3.4f)
                elipse(TINTA, x, 0f, 2.1f, 3.4f)
            }
            elipse(Color.White, x - 1.7f, -3.2f, 1.7f, 2.1f)
            elipse(Color.White, x + 2f, 3.6f, 0.9f)
        }
        linea(TINTA, 2.8f, x - lado * 5.4f, parpado + 0.8f, x, parpado - 0.6f, x + lado * 6.4f, parpado + 1.6f)
        linea(TINTA, 1.2f, x - 2.6f, alto, x + 2.6f, alto)
    }

    override fun DrawScope.gorro() {
        val copa = camino {
            moveTo(-15f, -10f)
            lineTo(-22f, -24f)
            cubicTo(-24f, -36f, -12f, -38f, -8f, -33f)
            cubicTo(-4f, -43f, 9f, -42f, 11f, -34f)
            cubicTo(20f, -38f, 27f, -28f, 22f, -21f)
            lineTo(15f, -10f)
            close()
        }
        val corte = camino {
            moveTo(12f, -45f)
            lineTo(5f, -8f)
            lineTo(30f, -8f)
            lineTo(30f, -45f)
            close()
        }
        pieza(copa, Color.White, SOMBRA_ARROZ, corte)
        linea(TINTA, 1.3f, -8f, -26f, -6f, -16f)
        linea(TINTA, 1.3f, 5f, -28f, 4f, -16f)
        pieza(camino { redondeado(-17f, -12f, 17f, 2f, 1.5f) }, Color.White, SOMBRA_ARROZ, camino { addRect(androidx.compose.ui.geometry.Rect(8f, -14f, 20f, 4f)) })
    }

    override fun DrawScope.gafas() {
        lados {
            val cristal = camino { redondeado(it * 13 - 9, -9f, it * 13 + 9, 9f, 3f) }
            drawPath(cristal, Color(0x3390C8FF))
            linea(Color(0xCCFFFFFF), 2f, it * 13 + 2, -7f, it * 13 - 6, 5f)
            drawPath(cristal, ROJO, style = trazo(2f))
            linea(ROJO, 2f, it * 22, -4f, it * 27, -6f)
        }
        linea(ROJO, 2f, -4f, -2f, 4f, -2f)
    }

    override fun DrawScope.delante(animo: Animo, t: Float) {
        if (animo == Animo.DORMIDO) zetas(TINTA, 2.6f, t)
        if (animo == Animo.EXPLOTANDO) {
            // La vena hinchada de los cómics.
            translate(84f, 26f) {
                val pulso = 1 + sin(t * 8 * PI.toFloat()) * 0.12f
                repeat(4) { i ->
                    rotate(i * 90f, Offset.Zero) { arco(ROJO, 2.4f, 6f * pulso, 6f * pulso, 4.5f * pulso, 4.5f * pulso, 180f, 90f) }
                }
            }
            lados { gota(Color(0xFF9ED8FF), TINTA, 1.4f, 50 + it * 43, 50f + ((t * 2 + if (it > 0) 0.4f else 0f) % 1f) * 12, 6f) }
        }
    }
}
