package rulemaki.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.Animo
import rulemaki.datos.Mesa
import rulemaki.datos.clasificacion
import rulemaki.red.EstadoPartida
import rulemaki.ui.dibujos.Avatar

/** Provisional: la lista de puestos. Faltan el podio y la ruleta. */
@Composable
fun PantallaFinal(estado: EstadoPartida, mesa: Mesa, otraVez: () -> Unit) = Pantalla {
    Panel("Clasificación") {
        clasificacion(mesa).forEach { (puesto, jugador, piezas) ->
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Text("$puesto.º", Modifier.widthIn(min = 32.dp), fontWeight = FontWeight.Bold)
                Avatar(jugador.sushi, jugador.accesorio, Animo.DORMIDO, Modifier.size(56.dp))
                Text(jugador.nombre, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$piezas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    if (estado.soyAnfitrion) BotonPrincipal("Jugar otra vez", activo = !estado.ocupado, alPulsar = otraVez)
    else Text("El anfitrión puede empezar otra partida.", Modifier.fillMaxWidth(), color = estilo.sobreFondo, textAlign = TextAlign.Center)
}
