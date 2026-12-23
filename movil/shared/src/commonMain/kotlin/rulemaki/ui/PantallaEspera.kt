package rulemaki.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.ui.dibujos.Avatar

/** Antes de empezar: el código y quién está sentado. */
@Composable
fun PantallaEspera(
    estado: EstadoPartida,
    mesa: Mesa,
    compartir: () -> Unit,
    empezar: () -> Unit,
    cambiarAspecto: (Sushi, Accesorio) -> Unit,
    anadirInvitado: (String, Sushi) -> Unit,
    verOpciones: (Jugador) -> Unit,
) = Pantalla {
    Panel("Código de la mesa") {
        SelectionContainer(Modifier.align(Alignment.CenterHorizontally)) {
            Text(mesa.codigo, fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp, maxLines = 1)
        }
        BotonSecundario("Compartir", Modifier.fillMaxWidth(), alPulsar = compartir)
    }

    if (estado.soyAnfitrion) {
        BotonPrincipal("Empezar", activo = !estado.ocupado && puedeEmpezar(mesa), alPulsar = empezar)
        if (!puedeEmpezar(mesa)) Aviso("Hacen falta $MINIMO_JUGADORES personas para empezar.")
    } else Aviso("Esperando a que ${mesa.jugador(mesa.anfitrion)?.nombre ?: "el anfitrión"} empiece.")

    Panel("En la mesa: ${mesa.jugadores.size} de $MAXIMO_JUGADORES") {
        mesa.jugadores.forEach { jugador -> key(jugador.id) { Fila(jugador, mesa, estado, verOpciones) } }
        if (estado.soyAnfitrion && mesa.jugadores.size < MAXIMO_JUGADORES) {
            var nuevo by rememberSaveable { mutableStateOf("") }
            val puede = nuevo.isNotBlank() && !estado.ocupado
            val anadir = {
                // El sushi que menos se repita en la mesa.
                anadirInvitado(nuevo, Sushi.entries.minBy { sushi -> mesa.jugadores.count { it.sushi == sushi } })
                nuevo = ""
            }
            CampoTexto(
                nuevo, "Añadir a alguien sin móvil", mayusculas = KeyboardCapitalization.Words, corregir = false,
                alAceptar = { if (puede) anadir() },
            ) { nuevo = it.take(LARGO_NOMBRE) }
            BotonSecundario("Añadir", Modifier.fillMaxWidth(), activo = puede, alPulsar = anadir)
        }
    }

    estado.yo?.let { yo -> Panel("Tu sushi") { ElegirAspecto(yo.sushi, yo.accesorio, !estado.ocupado, cambiarAspecto) } }
}

@Composable
private fun Aviso(texto: String) = Text(texto, Modifier.fillMaxWidth(), color = estilo.sobreFondo, textAlign = TextAlign.Center)

@Composable
private fun Fila(jugador: Jugador, mesa: Mesa, estado: EstadoPartida, verOpciones: (Jugador) -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Avatar(jugador.sushi, jugador.accesorio, Animo.CONTENTO, Modifier.size(56.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (jugador.id == estado.miId) "${jugador.nombre} (tú)" else jugador.nombre,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            val papel = if (jugador.id == mesa.anfitrion) "Anfitrión" else if (jugador.aMano) "Sin móvil" else null
            if (papel != null) Text(papel, color = estilo.textoSuave, fontSize = 14.sp)
        }
        if (estado.soyAnfitrion && jugador.id != estado.miId) {
            TextButton({ verOpciones(jugador) }, enabled = !estado.ocupado) { Text("Opciones") }
        }
    }
}
