package rulemaki.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import rulemaki.datos.ESPERA_GESTO_MS
import rulemaki.datos.Gesto
import rulemaki.datos.GestoHecho
import rulemaki.datos.platosDe
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// Todo lo de este archivo es adorno. Se deduce de la mesa que ya ha llegado: ni envía nada ni retrasa el contador.

private const val VUELO_MS = 420
private const val SUBIDA_MS = 750
private const val MORDISCO_MS = 450
private const val GESTO_MS = 1_300
private const val BOCADILLO_MS = 3_000L
private const val PANEL_MS = 6_000L
/** Si alguien suma muy deprisa, las piezas de más no vuelan. */
private const val VUELOS_A_LA_VEZ = 3
/** A partir de aquí la pila ya no crece: taparía a otros. */
private const val PLATOS_A_LA_VISTA = 8

/** Los movimientos de un sushi: mastica al llegarle una pieza y se mueve con cada gesto. */
class Movimientos {
    internal var bocados by mutableIntStateOf(0)
    internal val mordisco = Animatable(1f)
    internal val baile = Animatable(1f)
    internal var gesto by mutableStateOf<Gesto?>(null)

    /** Se aplica al dibujar, sin recalcular la pantalla en cada fotograma. */
    fun aplicar(capa: GraphicsLayerScope) = with(capa) {
        transformOrigin = TransformOrigin(0.5f, 0.92f)
        val m = mordisco.value
        if (m < 1f) {
            val boca = abs(sin(m * 3 * PI.toFloat()))
            scaleY = 1 - boca * 0.11f
            scaleX = 1 + boca * 0.07f
        }
        val b = baile.value
        if (b < 1f) {
            fun onda(veces: Int) = sin(b * veces * PI.toFloat())
            when (gesto) {
                Gesto.YA_ESTA -> rotationZ = onda(4) * 9
                Gesto.VOY_A_POR_TI -> { scaleX = 1 + abs(onda(2)) * 0.18f; scaleY = scaleX }
                Gesto.REIR -> { translationY = -abs(onda(8)) * size.height * 0.07f; rotationZ = onda(8) * 4 }
                Gesto.SUDAR -> translationX = onda(18) * size.width * 0.03f
                Gesto.APLAUDIR -> translationY = -abs(onda(3)) * size.height * 0.16f
                null -> Unit
            }
        }
    }
}

/** Devuelve los movimientos y el gesto que hay que enseñar en el bocadillo. Los gestos viejos, al entrar, no se repiten. */
@Composable
fun rememberMovimientos(hecho: GestoHecho?, ahora: () -> Long): Pair<Movimientos, Gesto?> {
    val movimientos = remember { Movimientos() }
    val animar = animaciones
    var visible by remember { mutableStateOf<Gesto?>(null) }
    LaunchedEffect(movimientos.bocados) {
        if (movimientos.bocados == 0) return@LaunchedEffect
        movimientos.mordisco.snapTo(0f)
        movimientos.mordisco.animateTo(1f, tween(MORDISCO_MS, easing = LinearEasing))
    }
    LaunchedEffect(hecho) {
        visible = null
        if (hecho == null || ahora() - hecho.momento > BOCADILLO_MS) return@LaunchedEffect
        visible = hecho.gesto
        movimientos.gesto = hecho.gesto
        val inicio = ahora()
        if (animar) {
            movimientos.baile.snapTo(0f)
            movimientos.baile.animateTo(1f, tween(GESTO_MS, easing = LinearEasing))
        }
        delay(BOCADILLO_MS - (ahora() - inicio))
        visible = null
    }
    return movimientos to visible
}

private class Vuelo(val numero: Int, val piezas: Int)

/** Las piezas que van del centro de la mesa a quien las come. Al llegar mastica y sube el «+1». */
@Composable
fun Vuelos(piezas: Int, desde: Sitio, hasta: Sitio, movimientos: Movimientos) {
    val animar = animaciones
    val vuelos = remember { mutableStateListOf<Vuelo>() }
    var antes by remember { mutableIntStateOf(piezas) }
    var numero by remember { mutableIntStateOf(0) }
    LaunchedEffect(piezas) {
        val nuevas = piezas - antes
        antes = piezas
        if (animar && nuevas > 0 && vuelos.size < VUELOS_A_LA_VEZ) vuelos += Vuelo(numero++, nuevas)
    }
    vuelos.forEach { vuelo -> key(vuelo.numero) { UnVuelo(vuelo, desde, hasta, { movimientos.bocados++ }) { vuelos.remove(vuelo) } } }
}

@Composable
private fun BoxScope.EnElAire(lado: Int, sitio: () -> Sitio, capa: GraphicsLayerScope.() -> Unit, contenido: @Composable BoxScope.() -> Unit) = Box(
    Modifier.align(Alignment.TopStart).zIndex(3_000f).size(lado.dp).clearAndSetSemantics {}.graphicsLayer {
        translationX = sitio().x.dp.toPx() - size.width / 2
        translationY = sitio().y.dp.toPx() - size.height / 2
        capa()
    },
    Alignment.Center, content = contenido,
)

@Composable
private fun UnVuelo(vuelo: Vuelo, desde: Sitio, hasta: Sitio, alLlegar: () -> Unit, alAcabar: () -> Unit) = Box(Modifier.fillMaxSize().zIndex(3_000f)) {
    val viaje = remember { Animatable(0f) }
    val subida = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        viaje.animateTo(1f, tween(VUELO_MS, easing = FastOutSlowInEasing))
        alLlegar()
        subida.animateTo(1f, tween(SUBIDA_MS))
        alAcabar()
    }
    val dibujo = estilo.dibujo
    if (viaje.value < 1f) EnElAire(34, {
        val v = viaje.value
        // En arco, como si la lanzaran.
        Sitio(desde.x + (hasta.x - desde.x) * v, desde.y + (hasta.y - desde.y) * v - sin(v * PI.toFloat()) * 36)
    }, { rotationZ = viaje.value * 360 * dibujo.giroPieza }) { Canvas(Modifier.fillMaxSize()) { with(dibujo) { pieza() } } }
    else EnElAire(72, { Sitio(hasta.x, hasta.y - 14 - subida.value * 30) }, { alpha = (2 - subida.value * 2).coerceIn(0f, 1f) }) {
        Surface(shape = RoundedCornerShape(estilo.radio / 2), color = estilo.principal, contentColor = estilo.sobrePrincipal) {
            Text("+${vuelo.piezas}", Modifier.padding(8.dp, 1.dp), fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Un plato por cada cinco piezas, de colores como en los de cinta. La pila crece hacia arriba desde [sitio]. */
@Composable
fun BoxScope.Platos(piezas: Int, sitio: Sitio, ancho: Float) {
    val cuantos = platosDe(piezas)
    if (cuantos == 0) return
    val vistos = minOf(cuantos, PLATOS_A_LA_VISTA)
    val alto = ancho * ALTO_PLATO
    val paso = alto * PASO_PLATO
    val dibujo = estilo.dibujo
    val (colores, borde) = estilo.ruleta to estilo.sobreMesa
    Canvas(
        Modifier.align(Alignment.TopStart).offset((sitio.x - ancho / 2).dp, (sitio.y + alto / 2 - alto - paso * (vistos - 1)).dp)
            .size(ancho.dp, (alto + paso * (vistos - 1)).dp).zIndex(2_000f)
            .semantics { contentDescription = if (cuantos == 1) "1 plato" else "$cuantos platos" },
    ) {
        repeat(vistos) { i ->
            translate(0f, size.height - (alto + paso * i).dp.toPx()) {
                with(dibujo) { plato(ancho.dp.toPx(), alto.dp.toPx(), colores[i % colores.size], borde) }
            }
        }
    }
}

/** Lo que dice alguien, encima de su sushi. No se sale por los lados ni por arriba. */
@Composable
fun BoxScope.Bocadillo(texto: String, sitio: Sitio, anchoMesa: Float) {
    val medio = 64f
    Box(
        Modifier.align(Alignment.TopStart).zIndex(4_000f)
            .offset((sitio.x.coerceIn(medio, maxOf(medio, anchoMesa - medio)) - medio).dp, (sitio.y - 34).coerceAtLeast(0f).dp)
            .size((medio * 2).dp, 34.dp),
        Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(estilo.radio / 2), color = estilo.panel, contentColor = estilo.texto,
            border = BorderStroke(2.dp, estilo.texto),
        ) {
            Text(
                texto, Modifier.padding(10.dp, 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Los gestos que salen al tocar mi sushi, sobre la mesa y encima de él. No es un menú de los normales a propósito:
 * esos se tragan la siguiente pulsación, y aquí +1 tiene que funcionar siempre. Se cierra solo.
 */
@Composable
fun BoxScope.PanelGestos(abierto: Boolean, bajo: Float, cerrar: () -> Unit, hacer: (Gesto) -> Unit) {
    var enviados by remember { mutableIntStateOf(0) }
    var descansando by remember { mutableStateOf(false) }
    // Tras un gesto hay que esperar un momento: el servidor no admite más.
    LaunchedEffect(enviados) {
        if (enviados == 0) return@LaunchedEffect
        delay(ESPERA_GESTO_MS + 200)
        descansando = false
    }
    if (!abierto) return
    LaunchedEffect(Unit) {
        delay(PANEL_MS)
        cerrar()
    }
    Box(Modifier.align(Alignment.TopCenter).zIndex(5_000f).fillMaxWidth().height(bajo.dp), Alignment.BottomCenter) {
        Surface(
            Modifier.widthIn(max = 320.dp), shape = esquinas, color = estilo.panel, contentColor = estilo.texto,
            border = BorderStroke(2.dp, estilo.texto),
        ) {
            FlowRow(Modifier.padding(8.dp), Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), Arrangement.spacedBy(6.dp)) {
                Gesto.entries.forEach { gesto ->
                    Surface(
                        {
                            cerrar()
                            descansando = true
                            enviados++
                            hacer(gesto)
                        },
                        enabled = !descansando, shape = RoundedCornerShape(estilo.radio / 2),
                        color = estilo.hueco, contentColor = if (descansando) estilo.textoSuave else estilo.texto,
                    ) {
                        Box(Modifier.heightIn(min = 44.dp).padding(horizontal = 12.dp), Alignment.Center) { Text(gesto.texto, fontWeight = FontWeight.SemiBold, maxLines = 1) }
                    }
                }
            }
        }
    }
}
