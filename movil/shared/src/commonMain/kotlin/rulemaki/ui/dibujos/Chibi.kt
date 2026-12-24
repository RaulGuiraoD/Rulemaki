package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val LINEA = Color(0xFF4A2A2A)
private val ARROZ = Color(0xFFFFFBF4)
private val SOMBRA_ARROZ = Color(0xFFF6E6DA)
private val ALGA = Color(0xFF3E6B5C)
private val COLORETE = Color(0xFFFFB0B4)
private val SOFOCO = Color(0xFFFF7D7D)
private const val GROSOR = 2.6f

/** Redondo, de colores suaves y línea marrón gruesa. */
object Chibi : DibujoVectorial() {
    override fun anclas(sushi: Sushi) = when (sushi) {
        Sushi.NIGIRI_SALMON, Sushi.NIGIRI_ATUN, Sushi.GAMBA, Sushi.TAMAGO, Sushi.ANGUILA, Sushi.PULPO ->
            Anclas(Offset(50f, 73f), Offset(50f, 38f), 34f, Offset(50f, 46f), 78f)
        Sushi.ONIGIRI -> Anclas(Offset(50f, 62f), Offset(50f, 34f), 26f, Offset(50f, 47f), 35f)
        Sushi.MAKI_PEPINO, Sushi.CALIFORNIA_ROLL, Sushi.URAMAKI_SALMON, Sushi.DRAGON_ROLL ->
            Anclas(Offset(50f, 67f), Offset(50f, 30f), 32f, Offset(50f, 41f), 57f)
        Sushi.TEMAKI -> Anclas(Offset(50f, 57f), Offset(50f, 37f), 32f, Offset(50f, 43f), 55f)
        Sushi.GUNKAN_IKURA -> Anclas(Offset(50f, 70f), Offset(50f, 36f), 34f, Offset(50f, 46f), 72f)
        Sushi.INARI -> Anclas(Offset(50f, 70f), Offset(50f, 36f), 32f, Offset(50f, 45f), 52f)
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
            Sushi.NIGIRI_SALMON -> nigiri(animo, Color(0xFFFF9068)) {
                for (x in listOf(20f, 36f, 52f, 68f, 84f)) linea(Color(0xFFFFD3BE), 3f, x + 5, 34f, x - 5, 62f)
            }
            Sushi.NIGIRI_ATUN -> nigiri(animo, Color(0xFFDD4F63)) {
                elipse(Color(0xFFEE7C8A), 34f, 41f, 17f, 2.6f)
                for (x in listOf(30f, 50f, 70f)) linea(Color(0xFFC03A50), 1.8f, x - 6, 58f, x + 2, 50f, x + 12, 47f)
            }
            Sushi.GAMBA -> {
                // La cola asoma por detrás.
                pieza(camino {
                    moveTo(80f, 46f)
                    cubicTo(80f, 34f, 82f, 26f, 90f, 23f)
                    quadraticTo(93f, 28f, 90f, 33f)
                    quadraticTo(96f, 32f, 98f, 38f)
                    cubicTo(97f, 46f, 92f, 50f, 86f, 52f)
                    close()
                }, Color(0xFFF0603F))
                nigiri(animo, Color(0xFFFFEBDD)) {
                    for (x in listOf(17f, 34f, 51f, 68f, 85f)) drawPath(camino {
                        moveTo(x + 5, 32f)
                        quadraticTo(x - 5, 46f, x + 1, 64f)
                    }, Color(0xFFFF8F66), style = trazo(8f))
                }
            }
            Sushi.TAMAGO -> {
                nigiri(animo, Color(0xFFFFD864), camino { redondeado(13f, 37f, 87f, 60f, 8f) }) {
                    linea(Color(0xFFF3B93E), 2f, 18f, 53.5f, 82f, 53.5f)
                    linea(Color(0xFFFFEFB0), 2.4f, 20f, 43f, 34f, 43f)
                }
                pieza(camino { redondeado(41f, 35.5f, 59f, 61.5f, 2.5f) }, ALGA)
            }
            Sushi.ANGUILA -> nigiri(animo, Color(0xFFB9743F)) {
                for (x in listOf(24f, 40f, 56f, 72f)) linea(Color(0xFF85492A), 3f, x - 5, 36f, x + 7, 60f)
                linea(Color(0xFFE9B57C), 2.6f, 22f, 44f, 34f, 40.5f, 46f, 39.5f)
                for ((x, y) in listOf(37f to 50f, 52f to 45f, 66f to 51f, 80f to 48f, 21f to 53f)) elipse(Color(0xFFFFF1CF), x, y, 1.9f, 1.3f)
            }
            Sushi.PULPO -> {
                // La punta del tentáculo, enroscada.
                for ((color, grosor) in listOf(LINEA to 10f, Color(0xFFC4628C) to 5.2f)) drawPath(camino {
                    moveTo(82f, 48f)
                    cubicTo(98f, 46f, 99f, 27f, 88f, 27f)
                    cubicTo(80f, 27f, 81f, 37f, 87f, 36f)
                }, color, style = trazo(grosor))
                nigiri(animo, Color(0xFFFCE4EA)) {
                    drawPath(camino { moveTo(8f, 50f); cubicTo(12f, 36f, 88f, 36f, 92f, 50f) }, Color(0xFFC4628C), style = trazo(11f))
                    for (x in listOf(19f, 34.5f, 50f, 65.5f, 81f)) {
                        elipse(Color.White, x, 53f, 4.2f, 3.6f)
                        elipse(Color(0xFFC4628C), x, 53f, 4.2f, 3.6f, trazo(1.7f))
                    }
                }
            }
            Sushi.ONIGIRI -> {
                arroz(triangulo(30f, 91f, 38f, 13f), animo)
                pieza(camino { redondeado(37f, 75f, 63f, 91f, 3f) }, ALGA)
            }
            Sushi.MAKI_PEPINO -> {
                pieza(rollo, ALGA)
                drawPath(centroRollo, ARROZ)
                if (animo == Animo.EXPLOTANDO) drawPath(centroRollo, SOFOCO, alpha = 0.35f)
                elipse(Color(0xFF8CCB6B), 50f, 46f, 9f, 7.5f)
                elipse(Color(0xFFD5F2B8), 50f, 46f, 5.5f, 4.3f)
                // Pepitas en estrella. Con dos, parecía un hocico.
                repeat(5) { i -> rotate(i * 72f, Offset(50f, 46f)) { elipse(Color(0xFF8CCB6B), 50f, 43.6f, 0.6f, 1.1f) } }
            }
            Sushi.CALIFORNIA_ROLL -> {
                arroz(rollo, animo)
                // Huevas de pez volador, repartidas por el borde.
                clipPath(rollo) {
                    repeat(30) { i ->
                        val angulo = i * 2 * PI.toFloat() / 30
                        val lejos = if (i % 2 == 0) 0.93f else 0.86f
                        elipse(if (i % 3 == 0) Color(0xFFFFB03B) else Color(0xFFFF8A3D), 50 + cos(angulo) * 34 * lejos, 59.5f + sin(angulo) * 31.5f * lejos, 1.9f)
                    }
                }
                centroUramaki(animo)
                elipse(Color(0xFF9BD070), 40.5f, 47.5f, 5f, 4.6f)
                drawPath(camino { redondeado(45f, 41f, 55f, 51f, 2.5f) }, Color.White)
                drawPath(camino { redondeado(45f, 41f, 55f, 45.5f, 2.2f) }, Color(0xFFF0605A))
                elipse(Color(0xFF5FA653), 59.5f, 47.5f, 5f, 4.6f)
                elipse(Color(0xFFD5F2B8), 59.5f, 47.5f, 3.3f, 3f)
            }
            Sushi.URAMAKI_SALMON -> {
                arroz(rollo, animo)
                tapa(Color(0xFFFF9068)) { for (i in 0..6) linea(Color(0xFFFFD3BE), 3f, i * 14f + 12, 24f, i * 14f, 60f) }
                centroUramaki(animo)
                elipse(Color(0xFF9BD070), 44f, 47f, 5.4f, 5f)
                elipse(Color(0xFFFF9068), 55.5f, 47f, 5.4f, 5f)
            }
            Sushi.DRAGON_ROLL -> {
                // Dos colas de gamba hacen de cuernos.
                lados { lado ->
                    pieza(camino {
                        moveTo(50 + lado * 14, 34f)
                        cubicTo(50 + lado * 16, 24f, 50 + lado * 22, 18f, 50 + lado * 31, 15f)
                        quadraticTo(50 + lado * 32, 21f, 50 + lado * 29, 24f)
                        quadraticTo(50 + lado * 35, 25f, 50 + lado * 35, 30f)
                        quadraticTo(50 + lado * 30, 38f, 50 + lado * 24, 42f)
                        close()
                    }, Color(0xFFF0603F))
                }
                arroz(rollo, animo)
                tapa(Color(0xFF7DBB5A)) {
                    // Láminas de aguacate, como escamas.
                    for (i in listOf(0, 6, 1, 5, 2, 4, 3)) {
                        elipse(Color(0xFFBCE08C), 11f + i * 13, 40f, 9.5f, 18f)
                        elipse(Color(0xFF5E9E48), 11f + i * 13, 40f, 9.5f, 18f, trazo(1.8f))
                    }
                }
                centroUramaki(animo)
                elipse(Color(0xFFFF8F66), 50f, 47f, 7.5f, 5.4f)
                elipse(Color(0xFFFFEBDD), 50f, 47f, 4.4f, 2.8f)
            }
            Sushi.TEMAKI -> {
                // Lo que asoma del cucurucho: pepino, salmón y aguacate.
                rotate(-16f, Offset(35f, 45f)) { pieza(camino { redondeado(29f, 22f, 41f, 60f, 4f) }, Color(0xFF8CCB6B)); linea(Color(0xFFD5F2B8), 2.6f, 35f, 28f, 35f, 40f) }
                rotate(14f, Offset(66f, 45f)) { pieza(camino { redondeado(60f, 21f, 73f, 60f, 5f) }, Color(0xFFFFD864)) }
                pieza(camino { redondeado(42f, 23f, 58f, 60f, 6f) }, Color(0xFFFF9068))
                linea(Color(0xFFFFD3BE), 2.4f, 46f, 33f, 54f, 29f)
                arroz(camino { redondeado(18f, 36f, 82f, 78f, 20f) }, animo)
                val cono = camino {
                    moveTo(16f, 56f)
                    quadraticTo(50f, 90f, 84f, 56f)
                    cubicTo(84f, 68f, 74f, 82f, 66f, 89f)
                    quadraticTo(50f, 94f, 34f, 89f)
                    cubicTo(26f, 82f, 16f, 68f, 16f, 56f)
                    close()
                }
                drawPath(cono, ALGA)
                clipPath(cono) { linea(Color(0xFF5A8A79), 2.4f, 76f, 64f, 56f, 92f) }
                drawPath(cono, LINEA, style = trazo(GROSOR))
            }
            Sushi.GUNKAN_IKURA -> {
                for ((y, primera, cuantas) in listOf(Triple(39f, 30f, 5), Triple(47f, 21f, 7))) repeat(cuantas) { i ->
                    val x = primera + i * if (cuantas == 5) 10f else 9.7f
                    pieza(camino { redondeado(x - 6.5f, y - 6.5f, x + 6.5f, y + 6.5f, 6.5f) }, Color(0xFFFF8240))
                    elipse(Color(0xFFFFD0A6), x - 2, y - 2.2f, 1.8f)
                }
                pieza(camino { redondeado(14f, 50f, 86f, 91f, 15f) }, ALGA)
                val hueco = camino { redondeado(22f, 56f, 78f, 86f, 12f) }
                drawPath(hueco, ARROZ)
                if (animo == Animo.EXPLOTANDO) drawPath(hueco, SOFOCO, alpha = 0.35f)
            }
            Sushi.INARI -> {
                arroz(camino { redondeado(25f, 34f, 75f, 64f, 15f) }, animo)
                for ((x, y) in listOf(38f to 41f, 49f to 44f, 60f to 40f)) elipse(LINEA, x, y, 1.8f, 1.2f)
                val bolsa = camino {
                    moveTo(20f, 52f)
                    quadraticTo(28f, 47f, 35f, 51f)
                    quadraticTo(43f, 55f, 50f, 51f)
                    quadraticTo(58f, 47f, 65f, 51f)
                    quadraticTo(73f, 55f, 80f, 52f)
                    cubicTo(88f, 64f, 90f, 91f, 74f, 91f)
                    lineTo(26f, 91f)
                    cubicTo(10f, 91f, 12f, 64f, 20f, 52f)
                    close()
                }
                drawPath(bolsa, Color(0xFFF4C271))
                clipPath(bolsa) {
                    elipse(Color(0xFFE5A650), 50f, 98f, 46f, 13f)
                    lados { linea(Color(0xFFD08F3C), 1.8f, 50 + it * 27, 56f, 50 + it * 30, 63f) }
                    if (animo == Animo.EXPLOTANDO) drawPath(bolsa, SOFOCO, alpha = 0.35f)
                }
                drawPath(bolsa, LINEA, style = trazo(GROSOR))
            }
        }
    }

    /** Arroz con una [loncha] encima. [detalle] se dibuja sobre ella, sin salirse. */
    private fun DrawScope.nigiri(animo: Animo, color: Color, loncha: Path = this@Chibi.loncha, detalle: DrawScope.() -> Unit) {
        arroz(camino { redondeado(18f, 52f, 82f, 91f, 17f) }, animo)
        drawPath(loncha, color)
        clipPath(loncha) { detalle() }
        drawPath(loncha, LINEA, style = trazo(GROSOR))
    }

    /** Lo que cubre la mitad de arriba de un rollo. */
    private fun DrawScope.tapa(color: Color, detalle: DrawScope.() -> Unit) {
        clipPath(rollo) {
            clipRect(0f, 0f, 100f, 59f) {
                drawRect(color, Offset.Zero, Size(100f, 100f))
                detalle()
            }
            linea(LINEA, 2f, 10f, 59f, 90f, 59f)
        }
        drawPath(rollo, LINEA, style = trazo(GROSOR))
    }

    /** El centro de un rollo con el arroz por fuera: el alga va dentro. */
    private fun DrawScope.centroUramaki(animo: Animo) {
        drawPath(centroRollo, ARROZ)
        if (animo == Animo.EXPLOTANDO) drawPath(centroRollo, SOFOCO, alpha = 0.35f)
        drawPath(centroRollo, ALGA, style = trazo(3.6f))
    }

    private val loncha by lazy {
        camino {
            moveTo(10f, 56f)
            cubicTo(8f, 42f, 24f, 36f, 50f, 36f)
            cubicTo(76f, 36f, 92f, 42f, 90f, 56f)
            cubicTo(89f, 63f, 80f, 63f, 74f, 60f)
            cubicTo(62f, 56f, 38f, 56f, 26f, 60f)
            cubicTo(20f, 63f, 11f, 63f, 10f, 56f)
            close()
        }
    }
    private val rollo by lazy { camino { redondeado(16f, 28f, 84f, 91f, 31f) } }
    private val centroRollo by lazy { camino { redondeado(23f, 35f, 77f, 85f, 25f) } }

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

    override fun DrawScope.gafasDeSol() {
        lados {
            drawPath(camino { redondeado(it * 12 - 9.5f, -8f, it * 12 + 9.5f, 6.5f, 6f) }, LINEA)
            linea(Color(0xFF9C7F86), 2.2f, it * 12 - 4.5f, -1f, it * 12 - 0.5f, -4.8f)
            linea(LINEA, 2.6f, it * 20, -4f, it * 26, -5.5f)
        }
        linea(LINEA, 3f, -4f, -4.5f, 4f, -4.5f)
    }

    override fun DrawScope.bigote() = pieza(camino {
        moveTo(0f, 3.4f)
        cubicTo(4f, 0f, 10f, 1f, 12f, 5f)
        quadraticTo(14.5f, 7f, 18f, 3.5f)
        cubicTo(18f, 11f, 6f, 13.5f, 0f, 8f)
        cubicTo(-6f, 13.5f, -18f, 11f, -18f, 3.5f)
        quadraticTo(-14.5f, 7f, -12f, 5f)
        cubicTo(-10f, 1f, -4f, 0f, 0f, 3.4f)
        close()
    }, Color(0xFF7A4B3A))

    override fun DrawScope.corona() {
        pieza(camino {
            moveTo(-17f, 2f)
            lineTo(-20f, -18f)
            lineTo(-9f, -9f)
            lineTo(0f, -23f)
            lineTo(9f, -9f)
            lineTo(20f, -18f)
            lineTo(17f, 2f)
            close()
        }, Color(0xFFFFCF4D))
        linea(Color(0xFFE8A62E), 2.4f, -14f, -2f, 14f, -2f)
        for ((x, y) in listOf(-20f to -19f, 0f to -24f, 20f to -19f)) {
            elipse(Color(0xFFF0605A), x, y, 3.4f)
            elipse(LINEA, x, y, 3.4f, 3.4f, trazo(2f))
        }
    }

    override fun DrawScope.flor() {
        repeat(5) { i -> rotate(i * 72f, Offset.Zero) { elipse(Color(0xFFFF9DB8), 0f, -7f, 5.4f, 6f); elipse(LINEA, 0f, -7f, 5.4f, 6f, trazo(2.2f)) } }
        repeat(5) { i -> rotate(i * 72f, Offset.Zero) { elipse(Color(0xFFFF9DB8), 0f, -5.5f, 4f, 5f) } }
        elipse(Color(0xFFFFD864), 0f, 0f, 3.8f)
        elipse(LINEA, 0f, 0f, 3.8f, 3.8f, trazo(1.6f))
    }

    override fun DrawScope.cinta(ancho: Float) {
        val medio = ancho / 2
        // Las puntas del nudo, a un lado.
        for (y in listOf(-6f, 7f)) pieza(camino {
            moveTo(medio, -1.5f)
            lineTo(medio + 11, y - 2.5f)
            lineTo(medio + 9, y + 3.5f)
            lineTo(medio, 2.5f)
            close()
        }, Color.White)
        val banda = camino { moveTo(-medio, 0f); quadraticTo(0f, 5f, medio, 0f) }
        drawPath(banda, LINEA, style = trazo(11.5f))
        drawPath(banda, Color.White, style = trazo(6.8f))
        elipse(Color(0xFFE0485A), 0f, 2.5f, 3.6f)
    }

    override fun DrawScope.pajarita() {
        lados {
            pieza(camino {
                moveTo(0f, 0f)
                lineTo(it * 12, -6.5f)
                quadraticTo(it * 15, 0f, it * 12, 6.5f)
                close()
            }, Color(0xFFE0485A))
        }
        pieza(camino { redondeado(-3.6f, -3.8f, 3.6f, 3.8f, 2.6f) }, Color(0xFFC03A50))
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
