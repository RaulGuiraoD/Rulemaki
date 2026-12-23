package rulemaki.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.ui.dibujos.Avatar

private const val VUELTAS = 6
private const val DURACION_GIRO_MS = 5_500
/** Un momento para ver dónde ha caído, antes de enseñar el reto en grande. */
private const val PAUSA_MS = 900L
private val frenado = CubicBezierEasing(0.12f, 0.75f, 0.15f, 1f)

/** Una ruleta por perdedor. El resultado viene del servidor y cada móvil dibuja el mismo giro. */
@Composable
fun PantallaRuleta(estado: EstadoPartida, mesa: Mesa, ahora: () -> Long, girar: (String) -> Unit, otraVez: () -> Unit) = Pantalla {
    val hora by rememberHora(ahora)
    val pierden = perdedores(mesa)
    // Los que ya han dejado de girar en este móvil.
    val vistos = remember(mesa.partida) { mutableStateMapOf<String, Boolean>() }

    if (estado.retos?.isEmpty() == true) Panel("Sin retos") {
        Text("Nadie ha escrito ninguno y los de la app están quitados. ${enumerar(pierden.map { it.nombre })}: que la mesa decida.")
    } else pierden.forEach { jugador ->
        key(mesa.partida, jugador.id) { SuRuleta(jugador, estado, mesa, hora, { vistos[jugador.id] = true }) { girar(jugador.id) } }
    }

    if (estado.retos?.isEmpty() == true || pierden.all { it.id in vistos }) {
        if (estado.soyAnfitrion) BotonPrincipal("Jugar otra vez", activo = !estado.ocupado, alPulsar = otraVez)
        else Text("${mesa.jugador(mesa.anfitrion)?.nombre ?: "El anfitrión"} puede empezar otra partida.", Modifier.fillMaxWidth(), color = estilo.sobreFondo, textAlign = TextAlign.Center)
    } else if (estado.soyAnfitrion) {
        BotonSecundario("Jugar otra vez sin acabar", Modifier.fillMaxWidth(), activo = !estado.ocupado, sobreFondo = true, alPulsar = otraVez)
    }
}

@Composable
private fun SuRuleta(jugador: Jugador, estado: EstadoPartida, mesa: Mesa, hora: Long, alAcabar: () -> Unit, girar: () -> Unit) = Panel {
    val giro = mesa.ruleta[jugador.id]
    val miId = estado.miId.orEmpty()
    // Quien entra con el giro ya acabado ve directamente el reto.
    var acabado by rememberSaveable { mutableStateOf(giro != null && hora - giro.momento > DURACION_GIRO_MS + PAUSA_MS) }
    LaunchedEffect(acabado) { if (acabado) alAcabar() }

    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Avatar(jugador.sushi, jugador.accesorio, Animo.CONTENTO, Modifier.size(64.dp))
        Text(if (jugador.id == miId) "Te toca a ti" else "Le toca a ${jugador.nombre}", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
    if (acabado && giro != null) {
        Text(
            giro.reto.texto, Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
            color = estilo.titulo, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        return@Panel
    }
    val retos = estado.retos
    if (retos == null) {
        Text("Preparando la ruleta…", color = estilo.textoSuave)
        return@Panel
    }

    val angulo = remember { Animatable(0f) }
    val animar = animaciones
    LaunchedEffect(giro) {
        if (giro == null) return@LaunchedEffect
        if (animar) angulo.animateTo(-360f * VUELTAS + anguloDe(retos, giro), tween(DURACION_GIRO_MS, easing = frenado))
        else angulo.snapTo(anguloDe(retos, giro))
        delay(PAUSA_MS)
        acabado = true
    }
    val sectores = remember(retos, giro) { if (giro != null) sectoresDe(retos, giro) else retos.take(MAXIMO_SECTORES) }
    Ruleta(sectores, { angulo.value }, Modifier.fillMaxWidth().wrapContentWidth().widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f))

    when {
        giro != null -> Text("Girando…", Modifier.fillMaxWidth(), color = estilo.textoSuave, textAlign = TextAlign.Center)
        puedeGirar(mesa, miId, jugador.id, hora) ->
            BotonPrincipal(if (jugador.id == miId) "Girar" else "Girar por ${jugador.nombre}", activo = !estado.ocupado, alPulsar = girar)
        else -> Text(
            if (jugador.aMano) "Gira ${mesa.jugador(mesa.anfitrion)?.nombre ?: "el anfitrión"} por ${jugador.nombre}." else "Esperando a que gire.",
            Modifier.fillMaxWidth(), color = estilo.textoSuave, textAlign = TextAlign.Center,
        )
    }
}

/** El primer sector empieza arriba, donde está la flecha, y siguen como las agujas del reloj. */
@Composable
private fun Ruleta(sectores: List<Reto>, angulo: () -> Float, modifier: Modifier) {
    val medidor = rememberTextMeasurer(cacheSize = MAXIMO_SECTORES * 2)
    val colores = estilo.ruleta
    val tinta = estilo.texto
    val flecha = estilo.principal
    val letra = TextStyle(tinta, 12.sp, FontWeight.SemiBold, fontSynthesis = FontSynthesis.None, fontFamily = letraActual)
    Canvas(modifier.clearAndSetSemantics {}) {
        val borde = 4.dp.toPx()
        val radio = size.minDimension / 2 - borde
        val barrido = 360f / sectores.size
        val hueco = radio * 0.2f
        rotate(angulo()) {
            sectores.forEachIndexed { i, reto ->
                // Que el último no quede del mismo color que el primero, que está a su lado.
                val color = if (i > 0 && i == sectores.lastIndex && i % colores.size == 0) colores[1] else colores[i % colores.size]
                val esquina = Offset(center.x - radio, center.y - radio)
                val medida = Size(radio * 2, radio * 2)
                drawArc(color, i * barrido - 90, barrido, true, esquina, medida)
                if (sectores.size > 1) drawArc(tinta, i * barrido - 90, barrido, true, esquina, medida, style = Stroke(1.5.dp.toPx()))
                val texto = medidor.measure(
                    reto.texto, letra, TextOverflow.Ellipsis, maxLines = if (sectores.size <= 6) 2 else 1,
                    constraints = Constraints(maxWidth = (radio * 0.92f - hueco).toInt().coerceAtLeast(1)),
                )
                rotate((i + 0.5f) * barrido - 90) { drawText(texto, topLeft = Offset(center.x + hueco, center.y - texto.size.height / 2f)) }
            }
            drawCircle(tinta, radio, style = Stroke(borde))
            drawCircle(tinta, hueco * 0.75f)
        }
        val ancho = 14.dp.toPx()
        drawPath(
            Path().apply {
                moveTo(center.x - ancho, 0f)
                lineTo(center.x + ancho, 0f)
                lineTo(center.x, ancho * 2)
                close()
            },
            flecha,
        )
    }
}
