package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Cada letra es un color. El punto es transparente. */
private val PALETA = mapOf(
    'o' to Color(0xFF2B1B2E), 'w' to Color(0xFFFFFDF5), 'g' to Color(0xFFD5D6EA), 'W' to Color.White,
    's' to Color(0xFFFF7F50), 'S' to Color(0xFFE05A35), 'l' to Color(0xFFFFC9AD),
    'n' to Color(0xFF24473D), 'N' to Color(0xFF3B7263), 'v' to Color(0xFF6FBF4A), 'V' to Color(0xFFC8F09A),
    'p' to Color(0xFFFF9EB0), 'R' to Color(0xFFD6344A), 'b' to Color(0xFF8FD3FF), 'z' to Color(0xFF4B3FA0),
)

/** El arroz se pone rojo al ir a explotar. */
private val SOFOCO = PALETA + mapOf('w' to Color(0xFFFFC2BC), 'g' to Color(0xFFEE9A9E))

/** Lado del lienzo en cuadros. Sobra sitio alrededor del cuerpo, de 24, para el gorro y para cuando engorda. */
internal const val CUADROS = 28
internal const val ANCHO_CUERPO = 24

/** [arriba], [cara] y [cabeza] son filas del cuerpo de 24 x 24: dónde empieza, dónde va la cara y dónde se apoya el gorro. */
internal class CuerpoPixel(val arriba: Int, val cara: Int, val cabeza: Int, val filas: List<String>)

/** Consola antigua: cuadros grandes, pocos colores y nada suavizado. */
object Pixel : Dibujo {
    internal fun cuerpo(sushi: Sushi) = when (sushi) {
        Sushi.NIGIRI_SALMON -> NIGIRI_SALMON
        Sushi.ONIGIRI -> ONIGIRI
        Sushi.MAKI_PEPINO -> MAKI_PEPINO
    }

    internal fun cara(animo: Animo, parpadea: Boolean) = when (animo) {
        Animo.CONTENTO -> if (parpadea) PARPADEO else CONTENTO
        Animo.LLENO -> LLENO
        Animo.EXPLOTANDO -> EXPLOTANDO
        Animo.DORMIDO -> DORMIDO
    }

    /** La mesa redonda, a escalones. */
    override fun DrawScope.mesa(tabla: Color, canto: Color) {
        val lado = floor(size.minDimension / 44).coerceAtLeast(1f)
        fun ovalo(margen: Int, color: Color) {
            val filas = (size.height / lado).toInt() - margen * 2
            val columnas = (size.width / lado).toInt() - margen * 2
            for (j in 0 until filas) {
                val v = (j + 0.5f) / filas * 2 - 1
                val medio = (columnas / 2 * sqrt(1 - v * v)).roundToInt()
                drawRect(color, Offset(floor(center.x) - medio * lado, (margen + j) * lado), Size(medio * 2 * lado, lado))
            }
        }
        ovalo(0, canto)
        ovalo(1, tabla)
    }

    override fun DrawScope.plato(ancho: Float, alto: Float, color: Color, borde: Color) {
        val lado = floor(ancho / 14).coerceAtLeast(1f)
        fun fila(y: Int, margen: Int, color: Color) = drawRect(color, Offset(margen * lado, y * lado), Size((14 - margen * 2) * lado, lado))
        fila(0, 2, borde)
        for (y in 1..2) { fila(y, 0, borde); fila(y, 1, color) }
        fila(3, 2, borde)
    }

    override fun DrawScope.pieza() {
        val lado = floor(size.minDimension / PIEZA.size).coerceAtLeast(1f)
        PIEZA.forEachIndexed { j, fila -> fila.forEachIndexed { i, letra -> PALETA_PIEZA[letra]?.let { drawRect(it, Offset(i * lado, j * lado), Size(lado, lado)) } } }
    }

    /** Los cuadros girados no quedan bien. */
    override val giroPieza get() = 0f

    override fun DrawScope.avatar(sushi: Sushi, accesorio: Accesorio, animo: Animo, t: Float) {
        // Los cuadros miden píxeles enteros para que los bordes salgan nítidos.
        val lado = floor(size.minDimension / CUADROS).coerceAtLeast(1f)
        val x0 = floor((size.width - lado * CUADROS) / 2)
        val y0 = floor((size.height - lado * CUADROS) / 2)
        fun cuadro(x: Int, y: Int, color: Color) = drawRect(color, Offset(x0 + x * lado, y0 + y * lado), Size(lado, lado))
        fun pegar(filas: List<String>, x: Int, y: Int, paleta: Map<Char, Color> = PALETA) = filas.forEachIndexed { j, fila ->
            fila.forEachIndexed { i, letra -> paleta[letra]?.let { cuadro(x + i, y + j, it) } }
        }

        // Engorda repitiendo las columnas del centro: así los cuadros no se deforman.
        val extra = when (animo) { Animo.LLENO -> 1; Animo.EXPLOTANDO -> 2; else -> 0 }
        val pasos = if (animo == Animo.DORMIDO) 2 else 4
        val bote = if ((t * pasos).toInt() % 2 == 0) 0 else 1
        val temblor = if (animo == Animo.EXPLOTANDO && (t * 24).toInt() % 2 == 0) 1 else 0
        val x = (CUADROS - ANCHO_CUERPO) / 2 + temblor
        val y = CUADROS - ANCHO_CUERPO + bote - 1

        val cuerpo = cuerpo(sushi)
        pegar(cuerpo.filas.map { it.ensanchar(extra) }, x - extra, y + cuerpo.arriba, if (animo == Animo.EXPLOTANDO) SOFOCO else PALETA)
        pegar(cara(animo, t > 0.95f), x + 5, y + cuerpo.cara)
        if (accesorio == Accesorio.GAFAS) pegar(GAFAS, x + 5, y + cuerpo.cara - 1)
        if (accesorio == Accesorio.GORRO_CHEF) pegar(GORRO, x + 6, y + cuerpo.cabeza - GORRO.size + 2)

        when (animo) {
            Animo.DORMIDO -> repeat(2) { i ->
                val avance = (t + i / 2f) % 1f
                pegar(ZETA, 22 + (avance * 3).toInt(), 6 - (avance * 6).toInt())
            }
            Animo.EXPLOTANDO -> {
                val avance = (t * 3) % 1f
                lados { pegar(VAPOR, if (it < 0) 1 else 24, 6 - (avance * 5).toInt()) }
                pegar(GOTA, 25, 11 + (avance * 5).toInt())
            }
            else -> Unit
        }
    }
}

/** Repite [veces] cada una de las dos columnas del centro. */
internal fun String.ensanchar(veces: Int): String {
    val medio = length / 2
    return substring(0, medio) + this[medio - 1].toString().repeat(veces) + this[medio].toString().repeat(veces) + substring(medio)
}

private val NIGIRI_SALMON = CuerpoPixel(arriba = 8, cara = 16, cabeza = 8, filas = listOf(
    ".....oooooooooooooo.....",
    "....olssssslssssslso....",
    "..oslssssslssssslsssso..",
    ".oslssssslssssslssssslo.",
    ".olssssslssssslssssslso.",
    ".ossssslssssslssssslsso.",
    "..oSSSSSSSSSSSSSSSSSSo..",
    "...oooooooooooooooooo...",
    "...owwwwwwwwwwwwwwggo...",
    "...owwwwwwwwwwwwwwggo...",
    "...owwwwwwwwwwwwwwggo...",
    "...owwwwwwwwwwwwwwggo...",
    "...oggggggggggggggggo...",
    "....oggggggggggggggo....",
    ".....oooooooooooooo.....",
    "........................",
))

private val ONIGIRI = CuerpoPixel(arriba = 6, cara = 12, cabeza = 6, filas = listOf(
    "..........oooo..........",
    ".........owwggo.........",
    ".......oowwwwggoo.......",
    "......owwwwwwwwggo......",
    "......owwwwwwwwggo......",
    ".....owwwwwwwwwwggo.....",
    "....owwwwwwwwwwwwggo....",
    "...owwwwwwwwwwwwwwggo...",
    "...owwwwwwwwwwwwwwggo...",
    "..owwwwwwwwwwwwwwwwggo..",
    "..owwwwwwwwwwwwwwwwggo..",
    ".owwwwwwwwwwwwwwwwwwggo.",
    ".owwwwwoooooooooowwwggo.",
    ".owwwwwoNNNNNNNNowwwggo.",
    ".owwwwwonnnnnnnnowwwggo.",
    "..oggggonnnnnnnnoggggo..",
    "...oooooooooooooooooo...",
    "........................",
))

private val MAKI_PEPINO = CuerpoPixel(arriba = 5, cara = 13, cabeza = 5, filas = listOf(
    ".........oooooo.........",
    ".......ooNnnnnnoo.......",
    ".....ooNnnnnnnnnnoo.....",
    "....oNnnnwvvvvwnnnno....",
    "...oNnnwwvVVVVvwwnnno...",
    "...oNnwwwvVVVVvwwwnno...",
    "..oNnwwwwwvvvvwwwwgnno..",
    "..oNnwwwwwwwwwwwwwgnno..",
    "..oNnwwwwwwwwwwwwwgnno..",
    "..oNnwwwwwwwwwwwwwgnno..",
    "..oNnwwwwwwwwwwwwwgnno..",
    "..onnwwwwwwwwwwwwwgnno..",
    "..onnwwwwwwwwwwwwwgnno..",
    "...onnwwwwwwwwwwwwnno...",
    "...onnnggggggggggnnno...",
    "....onnnnggggggnnnno....",
    ".....oonnnnnnnnnnoo.....",
    ".......oooooooooo.......",
    "........................",
))

private val CONTENTO = listOf(
    "..Wo......Wo..",
    "..oo......oo..",
    "..oo......oo..",
    "pp...o..o...pp",
    "......oo......",
)

private val PARPADEO = listOf(
    "..............",
    "..............",
    ".ooo......ooo.",
    "pp...o..o...pp",
    "......oo......",
)

private val LLENO = listOf(
    "..oo......oo..",
    ".o..o....o..o.",
    "..............",
    "ppp...oo...ppp",
    "ppp.......wppp",
)

private val EXPLOTANDO = listOf(
    ".oo........oo.",
    "...oo....oo...",
    ".oo........oo.",
    "RR..oooooo..RR",
    "....oRRRRo....",
    "....oooooo....",
)

private val DORMIDO = listOf(
    "..............",
    ".o..o....o..o.",
    "..oo......oo..",
    "pp....oo....pp",
    "......oo......",
)

private val GORRO = listOf(
    "..ooo..ooo..",
    ".oWWWooWWWo.",
    "oWWWWWWWWWgo",
    "oWWWWWWWWggo",
    ".oWWWWWWWgo.",
    "..oWgWWgWo..",
    "..oWWWWWgo..",
    "..oooooooo..",
)

private val GAFAS = listOf(
    ".RRRR....RRRR.",
    "R....RRRR....R",
    "R....R..R....R",
    "R....R..R....R",
    ".RRRR....RRRR.",
)

private val ZETA = listOf(
    "zzz",
    "..z",
    ".z.",
    "zzz",
)

private val VAPOR = listOf(
    "g.",
    "gg",
    ".g",
)

private val PALETA_PIEZA = mapOf('o' to Color(0xFF23403A), 'w' to Color(0xFFFFFDF5), 'n' to Color(0xFFFF8052))

internal val PIEZA = listOf(
    "..oooo..",
    ".owwwwo.",
    "owwnnwwo",
    "ownnnnwo",
    "ownnnnwo",
    "owwnnwwo",
    ".owwwwo.",
    "..oooo..",
)

private val GOTA = listOf(
    "b.",
    "bb",
    "bb",
)
