package rulemaki.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.ui.dibujos.Avatar

/** La partida: los demás alrededor de la mesa y, abajo y siempre a mano, lo mío. [ahora] da la hora del servidor. */
@Composable
fun PantallaMesa(
    estado: EstadoPartida,
    mesa: Mesa,
    ahora: () -> Long,
    contar: (String, Int) -> Unit,
    terminar: (String) -> Unit,
    volverAComer: (String) -> Unit,
    verOpciones: (Jugador) -> Unit,
) {
    val yo = estado.yo ?: return
    val hora by rememberHora(ahora)
    val otros = mesa.jugadores.filter { it.id != yo.id }
    val invitados = if (estado.soyAnfitrion) mesa.jugadores.filter { it.aMano } else emptyList()

    val alrededor = @Composable {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
            faltaParaCerrar(mesa, hora)?.let { CuentaAtras(((it + 999) / 1000).toInt()) }
            Tablero(otros, mesa, estado, hora, verOpciones)
            if (estado.soyAnfitrion) Text(
                "Toca a alguien para darlo por terminado, quitarlo o pasarle el mando.",
                color = estilo.sobreFondoSuave, fontSize = 14.sp, textAlign = TextAlign.Center,
            )
            if (invitados.isNotEmpty()) Panel("Cuentas por ellos") {
                invitados.forEach { key(it.id) { FilaInvitado(it, estado, contar, terminar, volverAComer) } }
            }
        }
    }
    val mio = @Composable { LoMio(yo, mesa, estado, contar, terminar, volverAComer) }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Con el móvil tumbado no caben las dos partes: se desplaza todo, con lo mío primero.
        if (maxHeight < 480.dp) Column(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxSize().verticalScroll(rememberScrollState())) { mio(); alrededor() }
        else Column(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxSize()) {
            Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { alrededor() }
            mio()
        }
    }
}

@Composable
private fun CuentaAtras(segundos: Int) {
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.principal, contentColor = estilo.sobrePrincipal) {
        Text(
            if (segundos > 0) "Todos han terminado. El recuento se cierra en $segundos" else "Cerrando el recuento…",
            Modifier.padding(16.dp), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Tablero(otros: List<Jugador>, mesa: Mesa, estado: EstadoPartida, hora: Long, verOpciones: (Jugador) -> Unit) {
    // Con pocos se ven más grandes.
    val porFila = when {
        otros.size <= 4 -> 2
        otros.size <= 9 -> 3
        else -> 4
    }
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.mesa, border = BorderStroke(4.dp, estilo.cantoMesa)) {
        Column(Modifier.padding(12.dp), Arrangement.spacedBy(12.dp)) {
            otros.chunked(porFila).forEach { fila ->
                // Si la fila no se llena, se centra sin agrandar a nadie.
                val hueco = (porFila - fila.size) / 2f
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                    if (hueco > 0) Spacer(Modifier.weight(hueco))
                    fila.forEach { jugador ->
                        key(jugador.id) {
                            val sitio = Modifier.weight(1f, fill = false).widthIn(max = 150.dp).fillMaxWidth()
                            val tocable = if (estado.soyAnfitrion) sitio.clip(esquinas).clickable(onClickLabel = "Ver opciones") { verOpciones(jugador) } else sitio
                            Sentado(jugador, mesa, estado, hora, tocable)
                        }
                    }
                    if (hueco > 0) Spacer(Modifier.weight(hueco))
                }
            }
        }
    }
}

@Composable
private fun Sentado(jugador: Jugador, mesa: Mesa, estado: EstadoPartida, hora: Long, modifier: Modifier) {
    val marcador = mesa.marcadorDe(jugador.id).copy(piezas = estado.piezasDe(jugador.id))
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(jugador.sushi, jugador.accesorio, animoDe(marcador), Modifier.fillMaxWidth(0.85f).aspectRatio(1f))
        Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
            Column(Modifier.padding(6.dp, 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(jugador.nombre, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${marcador.piezas}", fontSize = 24.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                val situacion = when {
                    marcador.terminado != null -> "Terminado"
                    jugador.aMano -> "Comiendo"
                    estaAusente(mesa, jugador.id, hora) -> "Ausente"
                    !marcador.listo -> "Pensando"
                    else -> "Comiendo"
                }
                Text(situacion, color = estilo.textoSuave, fontSize = 12.sp, lineHeight = 14.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun FilaInvitado(
    jugador: Jugador, estado: EstadoPartida,
    contar: (String, Int) -> Unit, terminar: (String) -> Unit, volverAComer: (String) -> Unit,
) {
    val terminado = estado.mesa?.marcadorDe(jugador.id)?.terminado != null
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            Text(jugador.nombre, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            BotonContar("−1", "Quitar una pieza a ${jugador.nombre}", Modifier.size(64.dp, 48.dp), !terminado, false) { contar(jugador.id, -1) }
            Text("${estado.piezasDe(jugador.id)}", Modifier.widthIn(min = 36.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            BotonContar("+1", "Sumar una pieza a ${jugador.nombre}", Modifier.size(64.dp, 48.dp), !terminado, true) { contar(jugador.id, 1) }
        }
        TextButton({ if (terminado) volverAComer(jugador.id) else terminar(jugador.id) }, enabled = !estado.ocupado) {
            Text(if (terminado) "Vuelve a comer" else "Ha terminado")
        }
    }
}

@Composable
private fun LoMio(
    yo: Jugador, mesa: Mesa, estado: EstadoPartida,
    contar: (String, Int) -> Unit, terminar: (String) -> Unit, volverAComer: (String) -> Unit,
) {
    val piezas = estado.piezasDe(yo.id)
    val marcador = mesa.marcadorDe(yo.id).copy(piezas = piezas)
    val terminado = marcador.terminado != null
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
        Column(Modifier.padding(16.dp, 12.dp), Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Avatar(yo.sushi, yo.accesorio, animoDe(marcador), Modifier.size(112.dp))
                Column(Modifier.weight(1f)) {
                    Text(yo.nombre, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$piezas", Modifier.semantics { liveRegion = LiveRegionMode.Polite }, fontSize = 56.sp, lineHeight = 60.sp, fontWeight = FontWeight.Bold)
                        Text(if (piezas == 1) "pieza" else "piezas", Modifier.padding(bottom = 10.dp), color = estilo.textoSuave)
                    }
                }
            }
            if (terminado) BotonPrincipal("Volver a comer", activo = !estado.ocupado) { volverAComer(yo.id) }
            else {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                    BotonContar("−1", "Quitar una pieza", Modifier.weight(1f).height(72.dp), true, false) { contar(yo.id, -1) }
                    BotonContar("+1", "Sumar una pieza", Modifier.weight(2f).height(72.dp), true, true) { contar(yo.id, 1) }
                }
                BotonSecundario("He terminado", Modifier.fillMaxWidth(), activo = !estado.ocupado) { terminar(yo.id) }
            }
        }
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
