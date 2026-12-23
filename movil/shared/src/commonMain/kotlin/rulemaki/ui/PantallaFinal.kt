package rulemaki.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.*
import rulemaki.ui.dibujos.Avatar

/** El podio, el resto de puestos y a quién le toca la ruleta. La puede abrir cualquiera de la mesa. */
@Composable
fun PantallaFinal(mesa: Mesa, ocupado: Boolean, abrirRuleta: () -> Unit) = Pantalla {
    val puestos = clasificacion(mesa)
    Panel("Clasificación") {
        Podio(puestos.take(3))
        puestos.drop(3).forEach { (puesto, jugador, piezas) ->
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Text("$puesto.º", Modifier.widthIn(min = 36.dp), fontWeight = FontWeight.Bold)
                Avatar(jugador.sushi, jugador.accesorio, Animo.LLENO, Modifier.size(48.dp))
                Text(jugador.nombre, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$piezas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    val pierden = perdedores(mesa)
    Text(
        "${enumerar(pierden.map { it.nombre })} ${if (pierden.size == 1) "ha comido menos: le" else "han comido menos: les"} toca la ruleta.",
        Modifier.fillMaxWidth(), color = estilo.sobreFondo, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
    )
    BotonPrincipal("Ir a la ruleta", activo = !ocupado, alPulsar = abrirRuleta)
}

/** El segundo a la izquierda, el primero en el centro y el tercero a la derecha. La altura es la del puesto: los empatados, igual. */
@Composable
private fun Podio(primeros: List<Puesto>) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp), Alignment.Bottom) {
        listOf(1, 0, 2).forEach { i ->
            val puesto = primeros.getOrNull(i)
            if (puesto == null) Spacer(Modifier.weight(1f)) else Escalon(puesto, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Escalon(puesto: Puesto, modifier: Modifier) {
    val alto = when (puesto.puesto) {
        1 -> 104.dp
        2 -> 80.dp
        else -> 60.dp
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(puesto.jugador.sushi, puesto.jugador.accesorio, Animo.CONTENTO, Modifier.fillMaxWidth(0.9f).aspectRatio(1f))
        Text(puesto.jugador.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Column(
            Modifier.fillMaxWidth().height(alto).background(estilo.mesa, RoundedCornerShape(topStart = estilo.radio / 2, topEnd = estilo.radio / 2)).padding(4.dp),
            Arrangement.Center, Alignment.CenterHorizontally,
        ) {
            Text("${puesto.piezas}", color = estilo.sobreMesa, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            Text("${puesto.puesto}.º", color = estilo.sobreMesa, fontSize = 14.sp, lineHeight = 18.sp)
        }
    }
}

/** "Ana", "Ana y Luis", "Ana, Luis y Eva". */
fun enumerar(nombres: List<String>): String =
    if (nombres.size < 2) nombres.joinToString() else nombres.dropLast(1).joinToString() + " y " + nombres.last()
