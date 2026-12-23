package rulemaki.ui

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** Centro de un sitio, medido desde la esquina de la zona de la mesa. */
data class Sitio(val x: Float, val y: Float)

/**
 * Cómo se sienta la gente. El primer sitio está abajo, en el centro, y los demás siguen como las agujas del reloj.
 * Todas las medidas van en dp.
 */
class MesaRedonda(
    val sitios: List<Sitio>,
    /** Lado del sushi. */
    val sushi: Float,
    val anchoSitio: Float,
    val altoSitio: Float,
    /** Cabe una tercera línea con lo que hace cada uno. */
    val conSituacion: Boolean,
    /** Alto que ocupa todo. Puede ser más del que había: entonces hay que desplazarse. */
    val alto: Float,
    /** El tablero, centrado. Los sushis pisan su borde. */
    val radioX: Float,
    val radioY: Float,
    val ancho: Float,
) {
    val centro = Sitio(ancho / 2, alto / 2)
    val anchoPlato = (sushi * 0.34f).coerceIn(18f, 30f)

    /** El centro del sushi de cada uno: el sitio incluye también su etiqueta. */
    val cabezas = sitios.map { Sitio(it.x, it.y - (altoSitio - sushi) / 2) }

    /** Dónde empieza la pila de platos: delante de cada uno, hacia el centro. Si ahí no cabe, junto a su sushi. */
    val platos = sitios.mapIndexed { i, sitio ->
        val (dx, dy) = centro.x - sitio.x to centro.y - sitio.y
        val hastaBorde = minOf((anchoSitio / 2 + anchoPlato * 0.6f) / abs(dx).coerceAtLeast(0.01f), (altoSitio / 2 + anchoPlato * 0.3f) / abs(dy).coerceAtLeast(0.01f))
        // La pila crece hacia arriba: quien está enfrente la necesita un poco más abajo para no tapar su nombre.
        val abajo = if (dy > altoSitio / 2) anchoPlato * 0.9f else 0f
        val delante = Sitio(sitio.x + dx * hastaBorde, sitio.y + dy * hastaBorde + abajo)
        val tapaElCentro = abs(delante.x - centro.x) < MEDIO_CENTRO_X + anchoPlato / 2 && delante.y > centro.y - MEDIO_CENTRO_Y && delante.y - anchoPlato * 1.4f < centro.y + MEDIO_CENTRO_Y
        if (hastaBorde < 1 && !tapaElCentro) delante else Sitio(cabezas[i].x + sushi * 0.46f, cabezas[i].y + sushi * 0.4f)
    }
}

/** Lo que ocupa el total de piezas, en medio de la mesa. */
private const val MEDIO_CENTRO_X = 46f
private const val MEDIO_CENTRO_Y = 44f

/** Alto de un plato respecto a su ancho, y lo que sube cada uno sobre el de debajo respecto a su alto. */
const val ALTO_PLATO = 0.3f
const val PASO_PLATO = 0.42f

private const val SUSHI_MAXIMO = 104
private const val SUSHI_MINIMO = 44
/** Con menos de esto, se prefiere un sushi más grande a la línea de la situación. */
private const val SUSHI_COMODO = 60
private const val ANCHO_NOMBRE = 72f
/** La parte de arriba del dibujo es hueco para el gorro: los sitios se pueden acercar un poco. */
private const val APURAR = 0.12f

/** Reparte a [cuantos] alrededor de la mesa con el sushi más grande que quepa sin que nadie tape a nadie. */
fun mesaRedonda(cuantos: Int, ancho: Float, alto: Float, altoEtiqueta: Float, altoSituacion: Float): MesaRedonda {
    // Si no caben, se alarga la mesa. Con dos columnas entran siempre, así que hay un final.
    val tope = maxOf(alto, cuantos * (SUSHI_MINIMO + altoEtiqueta))
    var altura = alto
    while (true) {
        // Lo más redonda posible. Solo se alarga cuando sois muchos.
        for (proporcion in listOf(1.15f, 1.45f, Float.MAX_VALUE)) {
            buscar(cuantos, ancho, altura, altoEtiqueta + altoSituacion, SUSHI_COMODO, proporcion, true)?.let { return it }
        }
        buscar(cuantos, ancho, altura, altoEtiqueta, SUSHI_MINIMO, Float.MAX_VALUE, false)?.let { return it }
        if (altura >= tope) return apretada(cuantos, ancho, altura, altoEtiqueta)
        altura += 16
    }
}

/** Pantalla demasiado estrecha para sentarlos bien: se reparten igual, aunque alguno roce a otro. */
private fun apretada(cuantos: Int, ancho: Float, alto: Float, etiqueta: Float): MesaRedonda {
    val sushi = SUSHI_MINIMO.toFloat()
    val h = sushi + etiqueta
    val radioX = ((ancho - ANCHO_NOMBRE) / 2).coerceAtLeast(1f)
    val radioY = ((alto - h) / 2).coerceAtLeast(1f)
    val sitios = repartir(cuantos, radioX, radioY, 4f, ANCHO_NOMBRE, h).map { Sitio(it.x + ancho / 2, it.y + alto / 2) }
    return MesaRedonda(sitios, sushi, ANCHO_NOMBRE, h, false, alto, radioX, radioY, ancho)
}

private fun buscar(cuantos: Int, ancho: Float, alto: Float, etiqueta: Float, minimo: Int, proporcion: Float, conSituacion: Boolean): MesaRedonda? {
    for (sushi in SUSHI_MAXIMO downTo minimo step 2) {
        val w = max(sushi + 8f, ANCHO_NOMBRE)
        val h = sushi + etiqueta
        val radioX = (ancho - w) / 2
        val radioY = minOf((alto - h) / 2, radioX * proporcion)
        if (radioX < w * 0.6f || radioY < h * 0.6f) continue
        val separacion = h - sushi * APURAR
        // Cuanta más gente, más cuadrada la vuelta: así caben en las esquinas.
        for (forma in listOf(2f, 2.4f, 3f, 4f)) {
            val sitios = repartir(cuantos, radioX, radioY, forma, w, separacion).map { Sitio(it.x + ancho / 2, it.y + alto / 2) }
            if (sitios.indices.all { i -> (0 until i).all { j -> distancia(sitios[i], sitios[j], w, separacion) >= 0.99f } }) {
                // Con dos no hay nadie a los lados y el tablero puede ocupar todo el ancho.
                val libre = if (cuantos == 2) ancho / 2 - 8 else radioX + w * 0.2f
                return MesaRedonda(sitios, sushi.toFloat(), w, h, conSituacion, alto, minOf(libre, radioY), radioY, ancho)
            }
        }
    }
    return null
}

/** A partir de 1, dos sitios no se tocan. */
private fun distancia(a: Sitio, b: Sitio, w: Float, h: Float) = max(abs(a.x - b.x) / w, abs(a.y - b.y) / h)

private const val PASOS = 720

private fun repartir(cuantos: Int, radioX: Float, radioY: Float, forma: Float, w: Float, h: Float): List<Sitio> {
    fun eje(v: Double) = (sign(v) * abs(v).pow(2.0 / forma)).toFloat()
    val curva = List(PASOS + 1) { i ->
        val angulo = PI / 2 + 2 * PI * i / PASOS
        Sitio(radioX * eje(cos(angulo)), radioY * eje(sin(angulo)))
    }
    // La vuelta se reparte según lo que ocupa cada sitio, que es más alto que ancho.
    val recorrido = curva.zipWithNext { a, b -> distancia(a, b, w, h) }.runningFold(0f, Float::plus)
    return List(cuantos) { i ->
        val meta = recorrido.last() * i / cuantos
        curva[recorrido.indexOfFirst { it >= meta - 1e-4f }]
    }
}
