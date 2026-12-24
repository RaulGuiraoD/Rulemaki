package rulemaki.ui.dibujos

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.Mantel
import rulemaki.ui.Motivo
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Cada letra es un color. El punto es transparente. */
private val PALETA = mapOf(
    'o' to Color(0xFF2B1B2E), 'w' to Color(0xFFFFFDF5), 'g' to Color(0xFFD5D6EA), 'W' to Color.White,
    's' to Color(0xFFFF7F50), 'S' to Color(0xFFE05A35), 'l' to Color(0xFFFFC9AD),
    'n' to Color(0xFF24473D), 'N' to Color(0xFF3B7263), 'v' to Color(0xFF6FBF4A), 'V' to Color(0xFFC8F09A),
    'p' to Color(0xFFFF9EB0), 'R' to Color(0xFFD6344A), 'b' to Color(0xFF8FD3FF), 'z' to Color(0xFF4B3FA0),
    't' to Color(0xFFD63A55), 'T' to Color(0xFFA62244), 'h' to Color(0xFFF58A9A), 'e' to Color(0xFFFFE3C4),
    'y' to Color(0xFFFFD34D), 'Y' to Color(0xFFFFF0B0), 'k' to Color(0xFFEBA93A), 'm' to Color(0xFFB06A38), 'M' to Color(0xFF7A3F22),
    'c' to Color(0xFFE8B27A), 'u' to Color(0xFFB04A7A), 'U' to Color(0xFF7E2F57), 'q' to Color(0xFFF2B5CB), 'i' to Color(0xFFFF7A2E), 'I' to Color(0xFFFFD9A8),
    'a' to Color(0xFFF7BE62), 'A' to Color(0xFFD98F35), 'f' to Color(0xFFFF9EC2), 'B' to Color(0xFF6B3F2C),
)

/** El arroz se pone rojo al ir a explotar. */
private val SOFOCO = PALETA + mapOf('w' to Color(0xFFFFC2BC), 'g' to Color(0xFFEE9A9E), 'a' to Color(0xFFFF9A78), 'A' to Color(0xFFE0705C))

/** Lado del lienzo en cuadros. Sobra sitio alrededor del cuerpo, de 24, para el gorro y para cuando engorda. */
internal const val CUADROS = 28
internal const val ANCHO_CUERPO = 24

/** [arriba], [cara] y [cabeza] son filas del cuerpo de 24 x 24: dónde empieza, dónde va la cara y dónde se apoya el gorro. La cinta ocupa 4 filas desde la [frente]. */
internal class CuerpoPixel(val arriba: Int, val cara: Int, val cabeza: Int, val frente: Int, val filas: List<String>)

/** Consola antigua: cuadros grandes, pocos colores y nada suavizado. */
object Pixel : Dibujo {
    internal fun cuerpo(sushi: Sushi) = when (sushi) {
        Sushi.NIGIRI_SALMON -> NIGIRI_SALMON
        Sushi.NIGIRI_ATUN -> NIGIRI_ATUN
        Sushi.GAMBA -> GAMBA
        Sushi.TAMAGO -> TAMAGO
        Sushi.ANGUILA -> ANGUILA
        Sushi.PULPO -> PULPO
        Sushi.MAKI_PEPINO -> MAKI_PEPINO
        Sushi.CALIFORNIA_ROLL -> CALIFORNIA_ROLL
        Sushi.URAMAKI_SALMON -> URAMAKI_SALMON
        Sushi.TEMAKI -> TEMAKI
        Sushi.GUNKAN_IKURA -> GUNKAN_IKURA
        Sushi.ONIGIRI -> ONIGIRI
        Sushi.INARI -> INARI
        Sushi.DRAGON_ROLL -> DRAGON_ROLL
    }

    internal fun cara(animo: Animo, parpadea: Boolean) = when (animo) {
        Animo.CONTENTO -> if (parpadea) PARPADEO else CONTENTO
        Animo.LLENO -> LLENO
        Animo.EXPLOTANDO -> EXPLOTANDO
        Animo.DORMIDO -> DORMIDO
    }

    /** La mesa redonda, a escalones. */
    override fun DrawScope.mesa(mantel: Mantel) {
        val lado = floor(size.minDimension / 44).coerceAtLeast(1f)
        /** Cada fila de cuadros del óvalo: su número, la primera columna y cuántas tiene. */
        fun ovalo(margen: Int, fila: (Int, Int, Int) -> Unit) {
            val filas = (size.height / lado).toInt() - margen * 2
            val columnas = (size.width / lado).toInt() - margen * 2
            for (j in 0 until filas) {
                val v = (j + 0.5f) / filas * 2 - 1
                val medio = (columnas / 2 * sqrt(1 - v * v)).roundToInt()
                fila(margen + j, -medio, medio * 2)
            }
        }
        fun tira(color: Color, j: Int, desde: Int, cuantas: Int) = drawRect(color, Offset(floor(center.x) + desde * lado, j * lado), Size(cuantas * lado, lado))
        ovalo(0) { j, desde, cuantas -> tira(mantel.canto, j, desde, cuantas) }
        ovalo(1) { j, desde, cuantas ->
            tira(mantel.color, j, desde, cuantas)
            if (mantel.motivo != Motivo.LISO) for (i in desde until desde + cuantas) if (adornado(mantel.motivo, i + 100, j)) tira(mantel.adorno, j, i, 1)
        }
    }

    /** Si ese cuadro del mantel lleva el color del adorno. */
    private fun adornado(motivo: Motivo, i: Int, j: Int) = when (motivo) {
        Motivo.LISO -> false
        Motivo.CUADROS -> (i / 4 + j / 4) % 2 == 0
        Motivo.LUNARES -> i % 8 == j / 6 * 5 % 8 && j % 6 == 2
        Motivo.OLAS -> j % 4 == if (i % 4 < 2) 1 else 2
        Motivo.TATAMI -> j % 3 == 0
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
        when (accesorio) {
            Accesorio.NINGUNO -> Unit
            Accesorio.GORRO_CHEF -> pegar(GORRO, x + 6, y + cuerpo.cabeza - GORRO.size + 2)
            Accesorio.CINTA -> {
                val filas = cinta(cuerpo, extra)
                pegar(filas, x - extra, y + cuerpo.frente)
                pegar(NUDO, x - extra + filas[1].trimEnd('.').length, y + cuerpo.frente)
            }
            Accesorio.GAFAS -> pegar(GAFAS, x + 5, y + cuerpo.cara - 1)
            Accesorio.GAFAS_DE_SOL -> pegar(GAFAS_DE_SOL, x + 5, y + cuerpo.cara - 1)
            Accesorio.CORONA -> pegar(CORONA, x + 6, y + cuerpo.cabeza - CORONA.size + 2)
            Accesorio.PAJARITA -> pegar(PAJARITA, x + 7, y + ANCHO_CUERPO - PAJARITA.size)
            Accesorio.FLOR -> pegar(FLOR, x + 14, y + cuerpo.cabeza - 3)
            Accesorio.BIGOTE -> pegar(BIGOTE, x + 5, y + cuerpo.cara + 3)
        }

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

/** La cinta se ajusta a lo que mide el cuerpo en esas filas. */
internal fun cinta(cuerpo: CuerpoPixel, extra: Int): List<String> {
    val filas = cuerpo.filas.drop(cuerpo.frente - cuerpo.arriba).take(4).map { it.ensanchar(extra) }
    val medio = filas.first().length / 2
    return filas.mapIndexed { j, fila ->
        val dentro = fila.indexOfFirst { it != '.' }..fila.indexOfLast { it != '.' }
        fila.indices.joinToString("") { i ->
            when {
                i !in dentro -> "."
                j == 0 || j == 3 || i == dentro.first || i == dentro.last -> "o"
                i == medio || i == medio - 1 -> "R"
                else -> "W"
            }
        }
    }
}

/** Repite [veces] cada una de las dos columnas del centro. */
internal fun String.ensanchar(veces: Int): String {
    val medio = length / 2
    return substring(0, medio) + this[medio - 1].toString().repeat(veces) + this[medio].toString().repeat(veces) + substring(medio)
}

private val NIGIRI_SALMON = CuerpoPixel(arriba = 8, cara = 16, cabeza = 8, frente = 10, filas = listOf(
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

private val ONIGIRI = CuerpoPixel(arriba = 6, cara = 12, cabeza = 6, frente = 8, filas = listOf(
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

private val MAKI_PEPINO = CuerpoPixel(arriba = 5, cara = 13, cabeza = 5, frente = 7, filas = listOf(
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

private val NIGIRI_ATUN = CuerpoPixel(arriba = 8, cara = 16, cabeza = 8, frente = 10, filas = listOf(
    ".....oooooooooooooo.....",
    "....ohhhhhttttttttto....",
    "..otTtttttttTtttttttTo..",
    ".ottttTtttttttTttttttto.",
    ".ottttttTtttttttTttttto.",
    ".oTtttttttTtttttttTttto.",
    "..oTTTTTTTTTTTTTTTTTTo..",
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

private val GAMBA = CuerpoPixel(arriba = 5, cara = 16, cabeza = 8, frente = 10, filas = listOf(
    "...................ooooo",
    "..................oSSoSo",
    "..................oSSSSo",
    ".....ooooooooooooooSSoo.",
    "....ossWWWssWWWssWWo....",
    "..oWWssWWWssWWWssWWWso..",
    ".oWWssWWWssWWWssWWWssWo.",
    ".oWWssWWWssWWWssWWWssWo.",
    ".oWWssWWWssWWWssWWWssWo.",
    "..oeeSSeeeSSeeeSSeeeSo..",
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

private val TAMAGO = CuerpoPixel(arriba = 8, cara = 16, cabeza = 8, frente = 10, filas = listOf(
    "...oooooooooooooooooo...",
    "..oyyYYyyonNnnoyyyyyyo..",
    "..oyyyyyyonnnnoyyyyyyo..",
    "..okkkkkkonnnnokkkkkko..",
    "..oyyyyyyonnnnoyyyyyyo..",
    "..okkkkkkonnnnokkkkkko..",
    "..okkkkkkonnnnokkkkkko..",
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

private val ANGUILA = CuerpoPixel(arriba = 8, cara = 16, cabeza = 8, frente = 10, filas = listOf(
    ".....oooooooooooooo.....",
    "....omcccccMmmmmMmmo....",
    "..ommmmMmmmmemmmmMmmmo..",
    ".omMmmmmMmmmmMmmmmMmemo.",
    ".ommMmmemMmmmmMmemmMmmo.",
    ".ommmMmmmmMmmmmMmmmmMmo.",
    "..oMMMMMMMMMMMMMMMMMMo..",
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

private val PULPO = CuerpoPixel(arriba = 5, cara = 16, cabeza = 8, frente = 10, filas = listOf(
    "...................ooooo",
    "..................ouuuuo",
    "..................ouoouo",
    ".....ooooooooooooooouuo.",
    "....ouqqqquuuuuuuuuuuuo.",
    "..ouuuuuuuuuuuuuuuuuuo..",
    ".ouuuuuuuuuuuuuuuuuuuuo.",
    ".oWuuWWuuWWuuWWuuWWuuWo.",
    ".oWuuWWuuWWuuWWuuWWuuWo.",
    "..oUUUUUUUUUUUUUUUUUUo..",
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

private val CALIFORNIA_ROLL = CuerpoPixel(arriba = 5, cara = 13, cabeza = 5, frente = 7, filas = listOf(
    ".........oooooo.........",
    ".......oowiwwywoo.......",
    ".....oowwwwwwiwywoo.....",
    "....owywwnnnnnnwiywo....",
    "...owiwnnwwwwwwnnwwio...",
    "...owwnwvvRRvVvvwnwgo...",
    "..owinwwvvRRvVvvwwnggo..",
    "..oywnwwwwwwwwwwwwnggo..",
    "..oiwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwngio..",
    "..owwnwwwwwwwwwwwwngyo..",
    "..owwnwwwwwwwwwwwwnigo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "...oiwnwwwwwwwwwwnigo...",
    "...owwynnggggggnnywgo...",
    "....ogggynnnnnnggigo....",
    ".....oogggyggigggoo.....",
    ".......oooooooooo.......",
    "........................",
))

private val URAMAKI_SALMON = CuerpoPixel(arriba = 5, cara = 13, cabeza = 5, frente = 7, filas = listOf(
    ".........oooooo.........",
    ".......ooslssssoo.......",
    ".....oosslsssslssoo.....",
    "....ossslnnnnnnssslo....",
    "...osssnnwwwwwwnnlsSo...",
    "...ossnwwvvvssswwnsSo...",
    "..ossnwwwvvvssswwwnSlo..",
    "..oslnwwwwwwwwwwwwnlSo..",
    "..olsnwwwwwwwwwwwwnSSo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "...owwnwwwwwwwwwwnwgo...",
    "...owwwnnggggggnnwwgo...",
    "....oggggnnnnnnggggo....",
    ".....ooggggggggggoo.....",
    ".......oooooooooo.......",
    "........................",
))

private val DRAGON_ROLL = CuerpoPixel(arriba = 2, cara = 13, cabeza = 5, frente = 7, filas = listOf(
    "...oo..............oo...",
    "...oSoo..........ooSo...",
    "...oSSSo........oSSSo...",
    "....oSSoooooooooooSSo...",
    ".......ooVVvVVvoo.......",
    ".....oovVVvVVvVVvoo.....",
    "....oVvVVnnnnnnvVVvo....",
    "...oVvVnnwwwwwwnnvVVo...",
    "...ovVnwwwsssswwwnVvo...",
    "..ovVnwwwwsWWswwwwnVVo..",
    "..oVVnwwwwwwwwwwwwnVvo..",
    "..oVvnwwwwwwwwwwwwnvVo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "..owwnwwwwwwwwwwwwnggo..",
    "...owwnwwwwwwwwwwnwgo...",
    "...owwwnnggggggnnwwgo...",
    "....oggggnnnnnnggggo....",
    ".....ooggggggggggoo.....",
    ".......oooooooooo.......",
    "........................",
))

private val TEMAKI = CuerpoPixel(arriba = 3, cara = 11, cabeza = 6, frente = 7, filas = listOf(
    "......ooo...ooooo.......",
    ".....ovVvo.osslso.ooo...",
    ".....ovVvooosslsooyyyo..",
    "......ovVvoosllsooyyyo..",
    "......ovVvoosssloyyyo...",
    ".....ooooooooooooooooo..",
    "...oowwwwwwwwwwwwwwggoo.",
    "..owwwwwwwwwwwwwwwwwggo.",
    "..owwwwwwwwwwwwwwwwwggo.",
    "..owwwwwwwwwwwwwwwwwggo.",
    "..owwwwwwwwwwwwwwwwwggo.",
    "..onwwwwwwwwwwwwwwwggno.",
    "..onnwwwwwwwwwwwwwwgnno.",
    "...onnnwwwwwwwwwwwnnno..",
    "...onNnnnwwwwwwwnnnnno..",
    "....oNnnnnnnnnnnnnnno...",
    ".....oNnnnnnnnnnnnno....",
    "......onnnnnnnnnnno.....",
    ".......onnnnnnnnno......",
    "........ooooooooo.......",
))

private val GUNKAN_IKURA = CuerpoPixel(arriba = 7, cara = 15, cabeza = 7, frente = 9, filas = listOf(
    ".......oooooooooo.......",
    ".....ooiIiiIiiIiioo.....",
    "....oiiiioiiioiiiiio....",
    "...oiIiiIiiIiiIiiIiio...",
    "...oiiiioiiioiiioiiio...",
    "..oooooooooooooooooooo..",
    "..oNnnnnnnnnnnnnnnnnno..",
    "..oNnwwwwwwwwwwwwwwnno..",
    "..oNwwwwwwwwwwwwwwwgno..",
    "..oNwwwwwwwwwwwwwwwgno..",
    "..oNwwwwwwwwwwwwwwwgno..",
    "..oNwwwwwwwwwwwwwwwgno..",
    "..onwwwwwwwwwwwwwwggno..",
    "..onnggggggggggggggnno..",
    "...onnnnnnnnnnnnnnnno...",
    "....oooooooooooooooo....",
))

private val INARI = CuerpoPixel(arriba = 6, cara = 14, cabeza = 6, frente = 7, filas = listOf(
    ".......oooooooooo.......",
    ".....oowwwowwwwwgoo.....",
    "....owwwwwwwwowwwggo....",
    "....owwowwwwwwwwwggo....",
    "...ooooowwwoooowwoooo...",
    "...oaaaaoooaaaaooaaao...",
    "..oaaaaaaaaaaaaaaaaAAo..",
    "..oaaaaaaaaaaaaaaaaAAo..",
    ".oaaaaaaaaaaaaaaaaaaAAo.",
    ".oaaaaaaaaaaaaaaaaaaAAo.",
    ".oaaaaaaaaaaaaaaaaaaAAo.",
    ".oaaaaaaaaaaaaaaaaaaAAo.",
    ".oaaaaaaaaaaaaaaaaaAAAo.",
    ".oaaaaaaaaaaaaaaaaAAAAo.",
    "..oAAAAAAAAAAAAAAAAAAo..",
    "...oooooooooooooooooo...",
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

private val GAFAS_DE_SOL = listOf(
    "oooooooooooooo",
    "ooWoooooooWooo",
    "oWooo.oooWoooo",
    ".oooo....oooo.",
)

private val CORONA = listOf(
    ".....oo.....",
    ".o..oRRo..o.",
    "oyo.oyyo.oyo",
    "oyyoyyyyoyko",
    "oyyyyyyyyyko",
    ".oyyRyyRyko.",
    ".oooooooooo.",
)

private val PAJARITA = listOf(
    "oRRo..oRRo",
    "oRRRooRRRo",
    "oRRo..oRRo",
)

private val FLOR = listOf(
    "..ooo..",
    ".offfo.",
    "offyffo",
    "ofyyyfo",
    "offyffo",
    ".offfo.",
    "..ooo..",
)

private val BIGOTE = listOf(
    ".....BB.BB....",
    "..B.BBBBBBB.B.",
    "...BBB...BBB..",
)

private val NUDO = listOf(
    ".oo.",
    "oWWo",
    "ooWo",
    ".oo.",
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
