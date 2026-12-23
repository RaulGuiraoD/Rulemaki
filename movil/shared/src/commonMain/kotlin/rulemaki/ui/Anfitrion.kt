package rulemaki.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import rulemaki.datos.*

/** La hora del servidor, al día cada medio segundo. */
@Composable
fun rememberHora(ahora: () -> Long): State<Long> = produceState(ahora()) {
    while (true) {
        value = ahora()
        delay(500)
    }
}

/** Lo que el anfitrión puede hacer con otra persona. El servidor comprueba que lo es. */
@Composable
fun OpcionesJugador(jugador: Jugador, mesa: Mesa, terminar: () -> Unit, darElMando: () -> Unit, quitar: () -> Unit, cerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text(jugador.nombre, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (mesa.estado == Estado.JUGANDO && mesa.marcadorDe(jugador.id).terminado == null) {
                    BotonSecundario("Dar por terminado", Modifier.fillMaxWidth()) { cerrar(); terminar() }
                }
                if (!jugador.aMano) BotonSecundario("Pasarle el mando", Modifier.fillMaxWidth()) { cerrar(); darElMando() }
                BotonSecundario("Quitar de la mesa", Modifier.fillMaxWidth()) { cerrar(); quitar() }
            }
        },
        confirmButton = { TextButton(cerrar) { Text("Cerrar") } },
        shape = esquinas,
    )
}

/** Aparece cuando el anfitrión lleva 5 minutos sin dar señal, para que la partida no se quede parada. */
@Composable
fun MandoLibre(mesa: Mesa, miId: String?, ocupado: Boolean, ahora: () -> Long, coger: () -> Unit) {
    val hora by rememberHora(ahora)
    if (miId == null || !puedeCogerElMando(mesa, miId, hora)) return
    Surface(Modifier.fillMaxWidth(), color = estilo.panel, contentColor = estilo.texto) {
        Row(Modifier.padding(16.dp, 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Text("${mesa.jugador(mesa.anfitrion)?.nombre ?: "El anfitrión"} no está. ¿Llevas tú la mesa?", Modifier.weight(1f))
            BotonSecundario("Sí, yo", activo = !ocupado, alPulsar = coger)
        }
    }
}
