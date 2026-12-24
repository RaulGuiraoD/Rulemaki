package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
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
        Sushi.NIGIRI_SALMON, Sushi.NIGIRI_ATUN, Sushi.GAMBA, Sushi.TAMAGO, Sushi.ANGUILA, Sushi.PULPO ->
            Anclas(Offset(50f, 73f), Offset(50f, 35f), 34f, Offset(50f, 46f), 72f)
        Sushi.ONIGIRI -> Anclas(Offset(50f, 60f), Offset(50f, 30f), 24f, Offset(50f, 41f), 27f, 0.95f)
        Sushi.MAKI_PEPINO, Sushi.CALIFORNIA_ROLL, Sushi.URAMAKI_SALMON, Sushi.DRAGON_ROLL ->
            Anclas(Offset(46f, 68f), Offset(48f, 30f), 32f, Offset(46f, 40f), 54f, cuello = Offset(46f, 91f))
        Sushi.TEMAKI -> Anclas(Offset(50f, 58f), Offset(50f, 35f), 32f, Offset(50f, 41f), 54f)
        Sushi.GUNKAN_IKURA -> Anclas(Offset(50f, 71f), Offset(50f, 33f), 34f, Offset(50f, 45f), 70f, 0.95f)
        Sushi.INARI -> Anclas(Offset(50f, 71f), Offset(50f, 34f), 32f, Offset(50f, 43f), 50f)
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
            Sushi.NIGIRI_SALMON -> nigiri(Color(0xFFFF6B3D), Color(0xFFC93E22)) {
                for (x in listOf(22f, 38f, 54f, 70f, 84f)) linea(Color(0xFFFFC7A8), 1.8f, x + 6, 32f, x, 46f, x - 5, 62f)
                linea(Color.White, 2.4f, 24f, 42f, 34f, 38.5f)
            }
            Sushi.NIGIRI_ATUN -> nigiri(Color(0xFFD4213F), Color(0xFF8E1030)) {
                for (x in listOf(34f, 54f, 74f)) linea(Color(0xFFF0697C), 1.4f, x - 8, 56f, x, 47f, x + 12, 43f)
                linea(Color.White, 2.4f, 24f, 42f, 34f, 38.5f)
                linea(Color.White, 2.4f, 38f, 37.4f, 40f, 37f)
            }
            Sushi.GAMBA -> {
                pieza(camino {
                    moveTo(80f, 46f)
                    lineTo(84f, 22f)
                    lineTo(92f, 14f)
                    lineTo(92f, 26f)
                    lineTo(100f, 23f)
                    lineTo(97f, 38f)
                    lineTo(88f, 52f)
                    close()
                }, Color(0xFFF0432B), Color(0xFFA81F1C), camino {
                    moveTo(100f, 16f)
                    lineTo(91f, 28f)
                    lineTo(84f, 54f)
                    lineTo(100f, 54f)
                    close()
                })
                nigiri(Color(0xFFFFF0E4), Color(0xFFE9B9A6)) {
                    for (x in listOf(20f, 37f, 54f, 71f, 87f)) drawPath(camino {
                        moveTo(x + 4, 30f)
                        lineTo(x + 10, 30f)
                        quadraticTo(x - 1, 46f, x, 64f)
                        lineTo(x - 8, 64f)
                        quadraticTo(x - 7, 46f, x + 4, 30f)
                        close()
                    }, Color(0xFFFF6A3C))
                    linea(Color.White, 2.4f, 24f, 42f, 32f, 39f)
                }
            }
            Sushi.TAMAGO -> {
                nigiri(Color(0xFFFFCB2E), Color(0xFFDB8F14), camino {
                    moveTo(12f, 38f)
                    lineTo(18f, 33f)
                    lineTo(84f, 33f)
                    lineTo(89f, 39f)
                    lineTo(87f, 60f)
                    lineTo(14f, 60f)
                    close()
                }) {
                    linea(Color(0xFFDB8F14), 1.4f, 12f, 47f, 90f, 47f)
                    linea(Color.White, 2.4f, 21f, 40f, 32f, 40f)
                }
                pieza(camino { moveTo(41f, 32f); lineTo(59f, 32f); lineTo(60f, 62f); lineTo(40f, 62f); close() }, ALGA, SOMBRA_ALGA, camino { addRect(Rect(53f, 30f, 62f, 64f)) })
                linea(Color(0xFF5C8A80), 1.6f, 44f, 37f, 44f, 44f)
            }
            Sushi.ANGUILA -> nigiri(Color(0xFFA85A2A), Color(0xFF6B2F16)) {
                for (x in listOf(24f, 41f, 58f, 75f)) linea(Color(0xFF5A2612), 2.8f, x - 3, 34f, x + 6, 60f)
                linea(Color(0xFFFFC98A), 2.4f, 22f, 44f, 32f, 40f, 44f, 38f)
                for ((x, y) in listOf(36f to 50f, 52f to 44f, 68f to 50f, 81f to 46f)) elipse(Color(0xFFFFF1CF), x, y, 1.9f, 1.2f)
            }
            Sushi.PULPO -> {
                for ((color, grosor) in listOf(TINTA to 9.4f, Color(0xFFA5305F) to 5.4f)) drawPath(camino {
                    moveTo(82f, 48f)
                    cubicTo(101f, 46f, 101f, 23f, 88f, 23f)
                    cubicTo(78f, 23f, 80f, 35f, 87f, 33f)
                }, color, style = trazo(grosor))
                nigiri(Color(0xFFFFE3EA), Color(0xFFE0A3B8)) {
                    drawPath(camino { moveTo(2f, 56f); cubicTo(12f, 32f, 84f, 28f, 98f, 56f) }, Color(0xFFA5305F), style = trazo(12f))
                    drawPath(camino { moveTo(18f, 46f); cubicTo(30f, 36f, 40f, 35f, 48f, 35f) }, Color(0xFFDE6C97), style = trazo(2.2f))
                    for ((x, y) in listOf(21f to 55f, 35.5f to 51.5f, 50f to 50.5f, 64.5f to 51.5f, 79f to 55f)) {
                        elipse(Color.White, x, y, 4.2f, 3.6f)
                        elipse(Color(0xFFA5305F), x, y, 4.2f, 3.6f, trazo(1.5f))
                    }
                }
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
                rollo(ALGA, SOMBRA_ALGA, SOMBRA_ALGA, TINTA)
                linea(Color(0xFF5C8A80), 1.8f, 84f, 42f, 87f, 52f)
                pieza(centroRollo, ARROZ, SOMBRA_ARROZ, sombraCentro)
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
            Sushi.CALIFORNIA_ROLL -> {
                rollo(ARROZ, SOMBRA_ARROZ, SOMBRA_ARROZ, Color(0xFF9FA3C8))
                clipPath(frenteRollo) {
                    repeat(28) { i ->
                        val angulo = i * 2 * PI.toFloat() / 28
                        val lejos = if (i % 2 == 0) 0.95f else 0.88f
                        elipse(if (i % 3 == 0) Color(0xFFFFB020) else Color(0xFFFF5A24), 45 + cos(angulo) * 35 * lejos, 60.5f + sin(angulo) * 31.5f * lejos, 1.9f)
                    }
                }
                for ((x, y) in listOf(85f to 44f, 88f to 53f, 86f to 63f, 82f to 73f)) elipse(Color(0xFFD9461C), x, y, 1.8f)
                centroUramaki()
                trozo(34f, Color(0xFF9FE06A), Color(0xFF4F9C3A))
                trozo(46f, Color.White, ROJO)
                trozo(58f, Color(0xFFC9F09A), Color(0xFF3E8A35))
            }
            Sushi.URAMAKI_SALMON -> {
                rollo(ARROZ, SOMBRA_ARROZ, Color(0xFFC93E22), Color(0xFF8E2A18))
                linea(Color(0xFFFF9C78), 1.8f, 84f, 42f, 87f, 52f)
                tapa(Color(0xFFFF6B3D)) {
                    for (i in 0..5) linea(Color(0xFFFFC7A8), 1.8f, i * 15f + 14, 26f, i * 15f + 2, 62f)
                    linea(Color.White, 2.4f, 24f, 39f, 30f, 35f)
                }
                centroUramaki()
                trozo(39f, Color(0xFF9FE06A), Color(0xFF4F9C3A))
                trozo(53f, Color(0xFFFF8A5E), Color(0xFFC93E22))
            }
            Sushi.DRAGON_ROLL -> {
                for ((x, lado) in listOf(27f to -1f, 65f to 1f)) pieza(camino {
                    moveTo(x - 6, 36f)
                    lineTo(x + lado * 4, 18f)
                    lineTo(x + lado * 15, 8f)
                    lineTo(x + lado * 13, 19f)
                    lineTo(x + lado * 20, 20f)
                    lineTo(x + lado * 12, 32f)
                    lineTo(x + 6, 40f)
                    close()
                }, Color(0xFFF0432B), Color(0xFFA81F1C), camino { addRect(Rect(x, 24f, x + 30, 44f)) })
                rollo(ARROZ, SOMBRA_ARROZ, Color(0xFF3E8A35), Color(0xFF1F4F24))
                linea(Color(0xFF9FE06A), 1.8f, 84f, 42f, 87f, 52f)
                tapa(Color(0xFF6DBB45)) {
                    for (i in listOf(0, 6, 1, 5, 2, 4, 3)) {
                        val lamina = camino { redondeado(-3f + i * 13, 20f, 17f + i * 13, 57f, 10f) }
                        drawPath(lamina, Color(0xFFB5E876))
                        clipPath(lamina) { drawRect(Color(0xFF6DBB45), Offset(11f + i * 13, 20f), Size(8f, 40f)) }
                        drawPath(lamina, Color(0xFF1F4F24), style = trazo(1.3f))
                    }
                }
                centroUramaki()
                trozo(46f, Color(0xFFFFF0E4), Color(0xFFFF6A3C), 7f)
            }
            Sushi.TEMAKI -> {
                val corte = camino { addRect(Rect(37f, 10f, 45f, 70f)) }
                rotate(-18f, Offset(35f, 45f)) { pieza(camino { redondeado(28f, 18f, 41f, 60f, 2f) }, Color(0xFF9FE06A), Color(0xFF4F9C3A), corte) }
                rotate(16f, Offset(66f, 45f)) { pieza(camino { redondeado(60f, 17f, 74f, 60f, 2f) }, Color(0xFFFFCB2E), Color(0xFFDB8F14), camino { addRect(Rect(69f, 10f, 80f, 70f)) }) }
                pieza(camino { redondeado(42f, 18f, 59f, 60f, 4f) }, Color(0xFFFF6B3D), Color(0xFFC93E22), camino { addRect(Rect(54f, 10f, 62f, 70f)) })
                linea(Color(0xFFFFC7A8), 1.8f, 45f, 31f, 53f, 26f)
                pieza(camino {
                    moveTo(18f, 54f)
                    cubicTo(18f, 40f, 24f, 35f, 34f, 35f)
                    lineTo(66f, 35f)
                    cubicTo(76f, 35f, 82f, 40f, 82f, 54f)
                    lineTo(56f, 88f)
                    lineTo(44f, 88f)
                    close()
                }, ARROZ, SOMBRA_ARROZ, camino { addRect(Rect(74f, 30f, 90f, 80f)) })
                pieza(camino {
                    moveTo(12f, 53f)
                    quadraticTo(50f, 97f, 88f, 50f)
                    lineTo(57f, 95f)
                    lineTo(44f, 95f)
                    close()
                }, ALGA, SOMBRA_ALGA, camino {
                    moveTo(90f, 45f)
                    lineTo(56f, 76f)
                    lineTo(50f, 98f)
                    lineTo(90f, 98f)
                    close()
                })
                linea(Color(0xFF5C8A80), 1.6f, 24f, 67f, 32f, 77f)
            }
            Sushi.GUNKAN_IKURA -> {
                for ((y, primera, cuantas) in listOf(Triple(36f, 30f, 5), Triple(45f, 20f, 7))) repeat(cuantas) { i ->
                    val x = primera + i * 10f
                    pieza(camino { redondeado(x - 6.6f, y - 6.6f, x + 6.6f, y + 6.6f, 6.6f) }, Color(0xFFFF6A1F), Color(0xFFC4330F), camino { addRect(Rect(x + 1.5f, y - 8, x + 8, y + 8)) })
                    elipse(Color.White, x - 2.2f, y - 2.4f, 1.7f, 1.4f)
                }
                pieza(camino { redondeado(12f, 48f, 88f, 92f, 10f) }, ALGA, SOMBRA_ALGA, sombraLateral)
                linea(Color(0xFF5C8A80), 1.6f, 16.5f, 58f, 16.5f, 68f)
                pieza(camino { redondeado(21f, 54f, 79f, 87f, 8f) }, ARROZ, SOMBRA_ARROZ, camino {
                    moveTo(76f, 50f)
                    lineTo(70f, 81f)
                    lineTo(20f, 84f)
                    lineTo(20f, 90f)
                    lineTo(85f, 90f)
                    lineTo(85f, 50f)
                    close()
                })
            }
            Sushi.INARI -> {
                pieza(camino { redondeado(25f, 31f, 75f, 64f, 13f) }, ARROZ, SOMBRA_ARROZ, camino { addRect(Rect(67f, 28f, 80f, 66f)) })
                for ((x, y) in listOf(37f to 38f, 49f to 41f, 60f to 37f)) elipse(TINTA, x, y, 1.9f, 1.1f)
                pieza(camino {
                    moveTo(17f, 48f)
                    lineTo(34f, 52f)
                    lineTo(49f, 48f)
                    lineTo(64f, 52f)
                    lineTo(83f, 47f)
                    cubicTo(90f, 62f, 93f, 84f, 86f, 92f)
                    lineTo(14f, 92f)
                    cubicTo(7f, 84f, 10f, 62f, 17f, 48f)
                    close()
                }, Color(0xFFFFC05A), Color(0xFFCC7A22), sombraLateral)
                lados { linea(Color(0xFF9C5512), 1.5f, 50 + it * 29, 54f, 50 + it * 33, 62f) }
            }
        }
    }

    /** Arroz con una [loncha] encima. [detalle] se dibuja sobre ella, sin salirse. */
    private fun DrawScope.nigiri(color: Color, sombra: Color, loncha: Path = this@Anime.loncha, detalle: DrawScope.() -> Unit) {
        pieza(camino { redondeado(17f, 50f, 83f, 92f, 12f) }, ARROZ, SOMBRA_ARROZ, sombraLateral)
        // Sombra de la loncha sobre el arroz.
        linea(SOMBRA_ARROZ, 3f, 22f, 64f, 36f, 60f, 64f, 60f, 78f, 65f)
        pieza(loncha, color, sombra, sombraLoncha)
        clipPath(loncha) { detalle() }
        drawPath(loncha, TINTA, style = trazo(GROSOR))
    }

    /** De tres cuartos: por detrás asoma el grosor del rollo. */
    private fun DrawScope.rollo(color: Color, sombra: Color, fondo: Color, sombraFondo: Color) {
        pieza(camino { redondeado(24f, 27f, 92f, 89f, 30f) }, fondo, sombraFondo, sombraLateral)
        pieza(frenteRollo, color, sombra, sombraLateral)
    }

    /** Lo que cubre la mitad de arriba de un rollo. */
    private fun DrawScope.tapa(color: Color, detalle: DrawScope.() -> Unit) {
        clipPath(frenteRollo) {
            clipRect(0f, 0f, 100f, 60f) {
                drawRect(color, Offset.Zero, Size(100f, 100f))
                detalle()
            }
            linea(TINTA, 1.6f, 5f, 60f, 85f, 60f)
        }
        drawPath(frenteRollo, TINTA, style = trazo(GROSOR))
    }

    /** El centro de un rollo con el arroz por fuera: el alga va dentro. */
    private fun DrawScope.centroUramaki() {
        pieza(centroRollo, ARROZ, SOMBRA_ARROZ, sombraCentro)
        drawPath(centroRollo, TINTA, style = trazo(4.6f))
        drawPath(centroRollo, ALGA, style = trazo(2.2f))
    }

    /** Un trozo de relleno, en el centro del rollo. */
    private fun DrawScope.trozo(x: Float, color: Color, sombra: Color, medio: Float = 5f) =
        pieza(camino { redondeado(x - medio, 42f, x + medio, 52f, 1.5f) }, color, sombra, camino { addRect(Rect(x - 9, 48f, x + 9, 54f)) })

    private val loncha by lazy {
        camino {
            moveTo(6f, 60f)
            cubicTo(8f, 44f, 22f, 32f, 48f, 33f)
            cubicTo(74f, 33f, 90f, 42f, 95f, 62f)
            lineTo(84f, 58f)
            lineTo(78f, 63f)
            cubicTo(64f, 55f, 38f, 54f, 24f, 61f)
            lineTo(17f, 57f)
            close()
        }
    }
    private val sombraLoncha by lazy {
        camino {
            moveTo(0f, 66f)
            cubicTo(20f, 48f, 70f, 46f, 100f, 58f)
            lineTo(100f, 70f)
            lineTo(0f, 70f)
            close()
        }
    }
    private val frenteRollo by lazy { camino { redondeado(10f, 29f, 80f, 92f, 31f) } }
    private val centroRollo by lazy { camino { redondeado(17f, 36f, 73f, 86f, 25f) } }
    private val sombraCentro by lazy {
        camino {
            moveTo(72f, 30f)
            lineTo(64f, 74f)
            lineTo(20f, 82f)
            lineTo(20f, 95f)
            lineTo(90f, 95f)
            lineTo(90f, 30f)
            close()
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
                clipPath(boca) { drawRect(Color.White, Offset(-7f, 3f), Size(15f, 4.6f)) }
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
        val visible = camino { addRect(Rect(x - 8, parpado, x + 8, alto + 1)) }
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
        pieza(camino { redondeado(-17f, -12f, 17f, 2f, 1.5f) }, Color.White, SOMBRA_ARROZ, camino { addRect(Rect(8f, -14f, 20f, 4f)) })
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

    override fun DrawScope.gafasDeSol() {
        lados {
            val cristal = camino {
                moveTo(it * 3, -7f)
                lineTo(it * 24, -8.5f)
                lineTo(it * 21, 5.5f)
                lineTo(it * 9, 7f)
                close()
            }
            drawPath(cristal, TINTA)
            clipPath(cristal) { linea(Color(0xFF6C7BC4), 3.4f, it * 13 + 5, -9f, it * 13 - 5, 8f) }
            drawPath(cristal, TINTA, style = trazo(2f))
            linea(TINTA, 2.4f, it * 23, -7f, it * 29, -8.5f)
        }
        linea(TINTA, 3f, -4f, -6f, 4f, -6f)
    }

    override fun DrawScope.bigote() = pieza(camino {
        moveTo(0f, 3f)
        lineTo(9f, 1f)
        quadraticTo(14f, 5f, 23f, -1f)
        quadraticTo(19f, 12f, 6f, 9.5f)
        lineTo(0f, 6.5f)
        lineTo(-6f, 9.5f)
        quadraticTo(-19f, 12f, -23f, -1f)
        quadraticTo(-14f, 5f, -9f, 1f)
        close()
    }, Color(0xFF5A3524), TINTA, camino { addRect(Rect(-20f, 7f, 20f, 14f)) })

    override fun DrawScope.corona() {
        pieza(camino {
            moveTo(-17f, 2f)
            lineTo(-22f, -20f)
            lineTo(-10f, -10f)
            lineTo(0f, -28f)
            lineTo(10f, -10f)
            lineTo(22f, -20f)
            lineTo(17f, 2f)
            close()
        }, Color(0xFFFFCB2E), Color(0xFFDB8F14), camino {
            moveTo(6f, -30f)
            lineTo(8f, 4f)
            lineTo(30f, 4f)
            lineTo(30f, -30f)
            close()
        })
        linea(TINTA, 1.4f, -18f, -4f, 18f, -4f)
        val gema = camino { moveTo(0f, -15f); lineTo(4f, -10f); lineTo(0f, -5f); lineTo(-4f, -10f); close() }
        pieza(gema, ROJO, Color(0xFF8E1030), camino { addRect(Rect(0f, -16f, 5f, -4f)) })
    }

    override fun DrawScope.flor() {
        repeat(5) { i ->
            rotate(i * 72f, Offset.Zero) {
                pieza(camino {
                    moveTo(0f, 0f)
                    cubicTo(-9f, -5f, -7f, -14f, -2.5f, -14.5f)
                    lineTo(0f, -12f)
                    lineTo(2.5f, -14.5f)
                    cubicTo(7f, -14f, 9f, -5f, 0f, 0f)
                    close()
                }, Color(0xFFFFA3C4), Color(0xFFE0608F), camino { addRect(Rect(1f, -16f, 9f, 0f)) })
            }
        }
        elipse(Color(0xFFFFD84D), 0f, 0f, 3.2f)
        elipse(TINTA, 0f, 0f, 3.2f, 3.2f, trazo(1.4f))
    }

    override fun DrawScope.cinta(ancho: Float) {
        val medio = ancho / 2
        // Las puntas ondean al viento.
        for ((y, largo) in listOf(-9f to 19f, 3f to 16f)) pieza(camino {
            moveTo(medio - 1, -2f)
            quadraticTo(medio + 8, y - 5, medio + largo, y - 1)
            lineTo(medio + largo - 4, y + 2.5f)
            lineTo(medio + largo - 1, y + 6)
            quadraticTo(medio + 7, y + 2, medio - 1, 3f)
            close()
        }, Color.White, SOMBRA_ARROZ, camino { addRect(Rect(medio, y + 2, medio + 25, y + 10)) })
        pieza(camino {
            moveTo(-medio - 1, -4.5f)
            quadraticTo(0f, 0f, medio + 1, -4.5f)
            lineTo(medio + 1, 4f)
            quadraticTo(0f, 8.5f, -medio - 1, 4f)
            close()
        }, Color.White, SOMBRA_ARROZ, camino { addRect(Rect(medio * 0.55f, -10f, medio + 2, 10f)) })
        elipse(ROJO, 0f, 2f, 3.6f)
    }

    override fun DrawScope.pajarita() {
        lados {
            pieza(camino {
                moveTo(0f, -2f)
                lineTo(it * 14, -8f)
                lineTo(it * 12, 0f)
                lineTo(it * 14, 7f)
                lineTo(0f, 2f)
                close()
            }, ROJO, Color(0xFF8E1030), camino { addRect(Rect(-16f, 1f, 16f, 9f)) })
        }
        pieza(camino { redondeado(-3.6f, -4f, 3.6f, 4f, 1f) }, ROJO, Color(0xFF8E1030), camino { addRect(Rect(0f, -5f, 5f, 5f)) })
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
