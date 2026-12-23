package rulemaki.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.Accesorio
import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.dibujos.Avatar

/** Muestra de los dibujos para opinar sobre ellos. Es provisional: desaparecerá cuando se elijan en el inicio. */
@Composable
fun PantallaMuestra(elegido: Estilo, ponerEstilo: (String) -> Unit, volver: () -> Unit) {
    var accesorio by remember { mutableStateOf(Accesorio.NINGUNO) }
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Muestra", color = estilo.titulo, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            TextButton(volver) { Text("Volver", color = estilo.sobreFondo, fontWeight = FontWeight.SemiBold) }
        }
        Opciones(estilos, elegido, { it.nombre }) { ponerEstilo(it.id) }
        Opciones(Accesorio.entries, accesorio, { if (it == Accesorio.NINGUNO) "Sin nada" else it.nombre }) { accesorio = it }
        Animo.entries.forEach { animo ->
            Column(Modifier.fillMaxWidth().clip(esquinas).background(estilo.panel).padding(8.dp)) {
                Text(animo.nombre, Modifier.fillMaxWidth(), color = estilo.texto, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Sushi.entries.forEach { Avatar(it, accesorio, animo, Modifier.weight(1f).aspectRatio(1f)) }
                }
            }
        }
    }
}

@Composable
private fun <T> Opciones(todas: List<T>, elegida: T, nombre: (T) -> String, elegir: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        todas.forEach { opcion ->
            val marcada = opcion == elegida
            Surface(
                selected = marcada, onClick = { elegir(opcion) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = esquinas,
                color = if (marcada) estilo.principal else estilo.panel, contentColor = if (marcada) estilo.sobrePrincipal else estilo.texto,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(nombre(opcion), Modifier.padding(4.dp), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, fontSize = 14.sp)
                }
            }
        }
    }
}
