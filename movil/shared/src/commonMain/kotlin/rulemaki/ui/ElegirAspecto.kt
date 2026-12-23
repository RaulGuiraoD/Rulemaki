package rulemaki.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.dibujos.Avatar

/** El sushi y el accesorio. Los accesorios se ven puestos en el sushi elegido. */
@Composable
fun ElegirAspecto(sushi: Sushi, accesorio: Accesorio, activo: Boolean = true, elegir: (Sushi, Accesorio) -> Unit) {
    Cuadricula(Sushi.entries) { opcion, modifier ->
        Opcion(opcion.nombre, opcion == sushi, modifier, activo, { elegir(opcion, accesorio) }) { Avatar(opcion, Accesorio.NINGUNO, Animo.CONTENTO, it, animado = false) }
    }
    Text("Accesorio", fontWeight = FontWeight.SemiBold)
    Cuadricula(Accesorio.entries) { opcion, modifier ->
        Opcion(opcion.nombre, opcion == accesorio, modifier, activo, { elegir(sushi, opcion) }) { Avatar(sushi, opcion, Animo.CONTENTO, it, animado = false) }
    }
}

/** Los estilos se enseñan con el sushi de cada uno. */
@Composable
fun ElegirEstilo(elegido: Estilo, sushi: Sushi, accesorio: Accesorio, elegir: (String) -> Unit) {
    Cuadricula(estilos) { opcion, modifier ->
        Opcion(opcion.nombre, opcion == elegido, modifier, true, { elegir(opcion.id) }) {
            Avatar(sushi, accesorio, Animo.CONTENTO, it, animado = false, dibujo = opcion.dibujo)
        }
    }
}

/** Tres por fila, todos del mismo ancho. */
@Composable
private fun <T> Cuadricula(opciones: List<T>, celda: @Composable (T, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.chunked(3).forEach { fila ->
            Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(8.dp)) {
                fila.forEach { celda(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(3 - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Opcion(texto: String, elegida: Boolean, modifier: Modifier, activo: Boolean, elegir: () -> Unit, dibujo: @Composable (Modifier) -> Unit) {
    Surface(
        selected = elegida, onClick = elegir, modifier = modifier, enabled = activo, shape = esquinas,
        color = if (elegida) estilo.hueco else estilo.panel, contentColor = estilo.texto,
        border = BorderStroke(if (elegida) 3.dp else 1.dp, if (elegida) estilo.principal else estilo.hueco),
    ) {
        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // El nombre ya lo dice el texto de abajo.
            dibujo(Modifier.size(64.dp).clearAndSetSemantics {})
            Text(texto, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = if (elegida) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center)
        }
    }
}
