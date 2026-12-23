package rulemaki.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.LARGO_NOMBRE
import rulemaki.datos.Preferencias

/** [pintarBarras] ajusta lo que rodea a la app: la barra de la hora en Android y el navegador en la web. */
@Composable
fun App(preferencias: Preferencias, pintarBarras: (Estilo) -> Unit) {
    val datos by preferencias.datos.collectAsState()
    val elegido = estiloDe(datos.estilo)
    LaunchedEffect(elegido) { pintarBarras(elegido) }

    TemaRulemaki(elegido) {
        Box(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(estilo.fondo, estilo.fondoAbajo)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            var viendoMuestra by remember { mutableStateOf(false) }
            if (viendoMuestra) PantallaMuestra(elegido, preferencias::ponerEstilo) { viendoMuestra = false }
            else PantallaInicio(datos.nombre, preferencias::ponerNombre) { viendoMuestra = true }
        }
    }
}

/** De momento solo recuerda el nombre. Crear mesa y unirse llegarán con la conexión. */
@Composable
private fun PantallaInicio(nombre: String, ponerNombre: (String) -> Unit, verMuestra: () -> Unit) {
    // Lo que se está escribiendo puede acabar en espacio; lo guardado, no.
    var escrito by remember { mutableStateOf(nombre) }
    Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp)) {
        Text(
            "Rulemaki", Modifier.fillMaxWidth().padding(top = 32.dp).semantics { heading() },
            color = estilo.titulo, fontSize = 44.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        Text(
            "Quien menos sushi coma, se lleva el reto.", Modifier.fillMaxWidth(),
            color = estilo.sobreFondoSuave, fontSize = 18.sp, textAlign = TextAlign.Center,
        )
        Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
            Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    escrito,
                    {
                        escrito = it.take(LARGO_NOMBRE)
                        ponerNombre(escrito)
                    },
                    Modifier.fillMaxWidth(), label = { Text("Tu nombre") }, singleLine = true, shape = esquinas,
                )
                Text("Estamos preparando la mesa: todavía no se puede jugar.", color = estilo.textoSuave)
                Button(verMuestra, Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = esquinas) {
                    Text("Ver los sushis", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
