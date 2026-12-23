package rulemaki.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.ui.dibujos.Avatar

/** La partida: todos alrededor de la mesa, conmigo abajo, y mis botones siempre a mano. [ahora] da la hora del servidor. */
@Composable
fun PantallaMesa(
    estado: EstadoPartida,
    mesa: Mesa,
    ahora: () -> Long,
    contar: (String, Int) -> Unit,
    terminar: (String) -> Unit,
    volverAComer: (String) -> Unit,
    verOpciones: (Jugador) -> Unit,
    vibrar: () -> Unit,
    hacerGesto: (Gesto) -> Unit,
) {
    val yo = estado.yo ?: return
    val hora by rememberHora(ahora)
    val invitados = if (estado.soyAnfitrion) mesa.jugadores.filter { it.aMano } else emptyList()
    val abajo = @Composable {
        Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
            Column(Modifier.padding(16.dp, 10.dp), Arrangement.spacedBy(10.dp)) {
                if (invitados.isNotEmpty()) {
                    // Con muchos invitados se desplazan aquí dentro, para no quitarle sitio a la mesa.
                    Column(Modifier.heightIn(max = 124.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                        invitados.forEach { key(it.id) { FilaInvitado(it, estado, { id, cuantas -> vibrar(); contar(id, cuantas) }, terminar, volverAComer) } }
                    }
                    HorizontalDivider(color = estilo.hueco)
                }
                LoMio(yo, mesa, estado, { id, cuantas -> vibrar(); contar(id, cuantas) }, terminar, volverAComer)
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Con el móvil tumbado no caben las dos partes: se desplaza todo, con lo mío primero.
        if (maxHeight < 480.dp) Column(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxSize().verticalScroll(rememberScrollState())) {
            abajo()
            Alrededor(yo, mesa, estado, ahora, hora, 400.dp, verOpciones, hacerGesto)
        }
        else Column(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxSize()) {
            BoxWithConstraints(Modifier.weight(1f)) {
                val alto = maxHeight
                Box(Modifier.verticalScroll(rememberScrollState())) { Alrededor(yo, mesa, estado, ahora, hora, alto, verOpciones, hacerGesto) }
            }
            abajo()
        }
    }
}

/** La mesa redonda. Cada móvil la ve desde su sitio: el mismo orden, pero con su dueño abajo. */
@Composable
private fun Alrededor(
    yo: Jugador, mesa: Mesa, estado: EstadoPartida, ahora: () -> Long, hora: Long, alto: Dp,
    verOpciones: (Jugador) -> Unit, hacerGesto: (Gesto) -> Unit,
) {
    val miSitio = mesa.jugadores.indexOfFirst { it.id == yo.id }.coerceAtLeast(0)
    val sentados = mesa.jugadores.drop(miSitio) + mesa.jugadores.take(miSitio)
    BoxWithConstraints(Modifier.fillMaxWidth().padding(8.dp)) {
        val ancho = maxWidth
        // Las letras crecen con el tamaño elegido en el móvil, y los sitios con ellas.
        val (etiqueta, situacion) = with(LocalDensity.current) { (ALTO_NOMBRE + ALTO_PIEZAS).sp.toDp() + 4.dp to ALTO_SITUACION.sp.toDp() }
        val redonda = remember(sentados.size, ancho, alto, etiqueta, situacion) {
            mesaRedonda(sentados.size, ancho.value, alto.value - 16, etiqueta.value, situacion.value)
        }
        Box(Modifier.fillMaxWidth().height(redonda.alto.dp)) {
            val dibujo = estilo.dibujo
            val (tabla, canto) = estilo.mesa to estilo.cantoMesa
            Canvas(Modifier.align(Alignment.Center).size(redonda.radioX.dp * 2, redonda.radioY.dp * 2)) { with(dibujo) { mesa(tabla, canto) } }
            Centro(sentados.sumOf { estado.piezasDe(it.id) }, faltaParaCerrar(mesa, hora), Modifier.align(Alignment.Center).width(redonda.radioX.dp))
            var conGestos by remember { mutableStateOf(false) }
            PanelGestos(conGestos, redonda.cabezas[0].y - redonda.sushi / 2, { conGestos = false }, hacerGesto)
            sentados.forEachIndexed { i, jugador ->
                key(jugador.id) {
                    val sitio = redonda.sitios[i]
                    val lugar = Modifier.offset(sitio.x.dp - redonda.anchoSitio.dp / 2, sitio.y.dp - redonda.altoSitio.dp / 2)
                        .width(redonda.anchoSitio.dp).zIndex(sitio.y)
                    val soyYo = jugador.id == yo.id
                    val tocable = when {
                        soyYo -> lugar.clip(esquinas).clickable(onClickLabel = "Hacer un gesto") { conGestos = !conGestos }
                        estado.soyAnfitrion -> lugar.clip(esquinas).clickable(onClickLabel = "Ver opciones") { verOpciones(jugador) }
                        else -> lugar
                    }
                    val (movimientos, gesto) = rememberMovimientos(mesa.gestos[jugador.id], ahora)
                    Sentado(jugador, soyYo, mesa, estado, hora, redonda, movimientos, tocable)
                    val piezas = estado.piezasDe(jugador.id)
                    Platos(piezas, redonda.platos[i], redonda.anchoPlato)
                    Vuelos(piezas, redonda.centro, redonda.cabezas[i], movimientos)
                    if (gesto != null) Bocadillo(gesto.dicho, Sitio(sitio.x, sitio.y - redonda.altoSitio / 2 + redonda.sushi * 0.42f), redonda.ancho)
                }
            }
        }
    }
}

/** En medio de la mesa: lo que lleváis entre todos o, al acabar, la cuenta atrás. */
@Composable
private fun Centro(total: Int, falta: Long?, modifier: Modifier) {
    val (texto, numero) = when {
        falta == null -> "Entre todos" to "$total"
        falta > 0 -> "Se cierra en" to "${(falta + 999) / 1000}"
        else -> "Cerrando el recuento…" to ""
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(texto, color = estilo.sobreMesa, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (numero.isNotEmpty()) Text(numero, color = estilo.sobreMesa, fontSize = if (falta == null) 24.sp else 44.sp, lineHeight = if (falta == null) 28.sp else 48.sp, fontWeight = FontWeight.Bold)
    }
}

private const val ALTO_NOMBRE = 16
private const val ALTO_PIEZAS = 22
private const val ALTO_SITUACION = 13

@Composable
private fun Sentado(jugador: Jugador, soyYo: Boolean, mesa: Mesa, estado: EstadoPartida, hora: Long, redonda: MesaRedonda, movimientos: Movimientos, modifier: Modifier) {
    val marcador = mesa.marcadorDe(jugador.id).copy(piezas = estado.piezasDe(jugador.id))
    val ausente = !soyYo && !jugador.aMano && marcador.terminado == null && estaAusente(mesa, jugador.id, hora)
    val situacion = when {
        marcador.terminado != null -> "Terminado"
        ausente -> "Ausente"
        !jugador.aMano && !marcador.listo -> "Pensando"
        else -> "Comiendo"
    }
    Column(
        modifier.semantics(mergeDescendants = true) { if (!redonda.conSituacion) stateDescription = situacion },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Quien no está se ve apagado, también cuando no cabe escribirlo.
        Avatar(jugador.sushi, jugador.accesorio, animoDe(marcador), Modifier.size(redonda.sushi.dp).graphicsLayer(movimientos::aplicar).alpha(if (ausente) 0.45f else 1f))
        Surface(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(estilo.radio / 2), color = estilo.panel, contentColor = estilo.texto,
            border = if (soyYo) BorderStroke(2.dp, estilo.principal) else null,
        ) {
            Column(Modifier.padding(4.dp, 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(jugador.nombre, fontSize = 13.sp, lineHeight = ALTO_NOMBRE.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${marcador.piezas}", fontSize = 20.sp, lineHeight = ALTO_PIEZAS.sp, fontWeight = FontWeight.Bold)
                if (redonda.conSituacion) Text(situacion, color = estilo.textoSuave, fontSize = 11.sp, lineHeight = ALTO_SITUACION.sp, maxLines = 1)
            }
        }
    }
}

/** El anfitrión cuenta por quien no tiene móvil. */
@Composable
private fun FilaInvitado(
    jugador: Jugador, estado: EstadoPartida,
    contar: (String, Int) -> Unit, terminar: (String) -> Unit, volverAComer: (String) -> Unit,
) {
    val terminado = estado.mesa?.marcadorDe(jugador.id)?.terminado != null
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Text(jugador.nombre, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (terminado) BotonSecundario("Volver a comer", activo = !estado.ocupado) { volverAComer(jugador.id) }
        else {
            BotonContar("–1", "Quitar una pieza a ${jugador.nombre}", Modifier.size(52.dp, 48.dp), true, false) { contar(jugador.id, -1) }
            Text("${estado.piezasDe(jugador.id)}", Modifier.widthIn(min = 32.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            BotonContar("+1", "Sumar una pieza a ${jugador.nombre}", Modifier.size(64.dp, 48.dp), true, true) { contar(jugador.id, 1) }
            TextButton({ terminar(jugador.id) }, Modifier.semantics { contentDescription = "${jugador.nombre} ha terminado" }, enabled = !estado.ocupado, contentPadding = PaddingValues(4.dp)) { Text("Fin") }
        }
    }
}

@Composable
private fun LoMio(
    yo: Jugador, mesa: Mesa, estado: EstadoPartida,
    contar: (String, Int) -> Unit, terminar: (String) -> Unit, volverAComer: (String) -> Unit,
) {
    val piezas = estado.piezasDe(yo.id)
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), Alignment.Bottom) {
        Text("$piezas", Modifier.semantics { liveRegion = LiveRegionMode.Polite }, fontSize = 52.sp, lineHeight = 54.sp, fontWeight = FontWeight.Bold)
        Text(if (piezas == 1) "pieza" else "piezas", Modifier.padding(bottom = 9.dp), color = estilo.textoSuave)
    }
    if (mesa.marcadorDe(yo.id).terminado != null) BotonPrincipal("Volver a comer", activo = !estado.ocupado) { volverAComer(yo.id) }
    else {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            BotonContar("–1", "Quitar una pieza", Modifier.weight(1f).height(72.dp), true, false) { contar(yo.id, -1) }
            BotonContar("+1", "Sumar una pieza", Modifier.weight(2f).height(72.dp), true, true) { contar(yo.id, 1) }
        }
        BotonSecundario("He terminado", Modifier.fillMaxWidth(), activo = !estado.ocupado) { terminar(yo.id) }
    }
}

@Composable
private fun BotonContar(texto: String, descripcion: String, modifier: Modifier, activo: Boolean, principal: Boolean, alPulsar: () -> Unit) {
    Button(
        alPulsar, modifier.semantics { contentDescription = descripcion }, enabled = activo, shape = esquinas, contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (principal) estilo.principal else estilo.hueco, contentColor = if (principal) estilo.sobrePrincipal else estilo.texto,
            disabledContainerColor = estilo.hueco, disabledContentColor = estilo.textoSuave,
        ),
    ) { Text(texto, fontSize = if (principal) 28.sp else 24.sp, fontWeight = FontWeight.Bold) }
}
