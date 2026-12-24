package rulemaki.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private val ANCHO_OPCION = 104.dp
private val ALTO_OPCION = 100.dp

/** Fila que se desliza: la opción del centro es la elegida. Con ratón no se puede arrastrar, así que hay flechas y se puede tocar otra. */
@Composable
fun <T> Carrusel(opciones: List<T>, elegida: T, nombre: (T) -> String, elegir: (T) -> Unit, dibujo: @Composable (T, Modifier) -> Unit) {
    val pagina = rememberPagerState(opciones.indexOf(elegida).coerceAtLeast(0)) { opciones.size }
    val alcance = rememberCoroutineScope()
    val alElegir by rememberUpdatedState(elegir)
    // Solo cuenta donde se para, no las opciones por las que pasa.
    LaunchedEffect(pagina) { snapshotFlow { pagina.settledPage }.drop(1).collect { alElegir(opciones[it]) } }
    LaunchedEffect(elegida) {
        val puesto = opciones.indexOf(elegida)
        if (puesto >= 0 && puesto != pagina.settledPage) pagina.animateScrollToPage(puesto)
    }
    fun ir(puesto: Int) { alcance.launch { pagina.animateScrollToPage(puesto.coerceIn(opciones.indices)) } }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Flecha("Anterior", -1f, pagina.targetPage > 0) { ir(pagina.targetPage - 1) }
            BoxWithConstraints(Modifier.weight(1f)) {
                HorizontalPager(
                    pagina, Modifier.fillMaxWidth(), pageSize = PageSize.Fixed(ANCHO_OPCION),
                    contentPadding = PaddingValues(horizontal = ((maxWidth - ANCHO_OPCION) / 2).coerceAtLeast(0.dp)),
                    flingBehavior = PagerDefaults.flingBehavior(pagina, PagerSnapDistance.atMost(opciones.size)),
                ) { i ->
                    val centrada = i == pagina.currentPage
                    Surface(
                        selected = centrada, onClick = { ir(i) },
                        modifier = Modifier.padding(4.dp).fillMaxWidth().height(ALTO_OPCION)
                            .semantics { contentDescription = nombre(opciones[i]) }
                            // Los de los lados, más pequeños y apagados.
                            .graphicsLayer {
                                val lejos = (pagina.currentPage - i + pagina.currentPageOffsetFraction).absoluteValue.coerceAtMost(1f)
                                scaleX = 1 - lejos * 0.25f
                                scaleY = scaleX
                                alpha = 1 - lejos * 0.35f
                            },
                        shape = esquinas, color = if (centrada) estilo.hueco else Color.Transparent,
                        border = if (centrada) BorderStroke(3.dp, estilo.principal) else null,
                    ) { Box(contentAlignment = Alignment.Center) { dibujo(opciones[i], Modifier.size(80.dp)) } }
                }
            }
            Flecha("Siguiente", 1f, pagina.targetPage < opciones.lastIndex) { ir(pagina.targetPage + 1) }
        }
        Text(nombre(opciones[pagina.currentPage]), fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
        Text("${pagina.currentPage + 1} de ${opciones.size}", color = estilo.textoSuave, fontSize = 13.sp)
    }
}

@Composable
private fun Flecha(descripcion: String, lado: Float, activa: Boolean, alPulsar: () -> Unit) {
    val color = estilo.principal.copy(alpha = if (activa) 1f else 0.25f)
    IconButton(alPulsar, Modifier.size(44.dp).semantics { contentDescription = descripcion }, enabled = activa) {
        Canvas(Modifier.size(18.dp)) {
            val punta = Path().apply {
                moveTo(center.x - lado * size.width * 0.2f, size.height * 0.1f)
                lineTo(center.x + lado * size.width * 0.25f, center.y)
                lineTo(center.x - lado * size.width * 0.2f, size.height * 0.9f)
            }
            drawPath(punta, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
