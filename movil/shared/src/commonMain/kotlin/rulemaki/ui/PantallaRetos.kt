package rulemaki.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import rulemaki.datos.LARGO_RETO
import rulemaki.datos.MAXIMO_RETOS

private val guardarLista = listSaver<SnapshotStateList<String>, String>({ it.toList() }, { it.toMutableStateList() })

/** Los retos de cada uno, antes de ir a la mesa. Se puede no escribir ninguno. */
@Composable
fun PantallaRetos(sugerencias: Int, ocupado: Boolean, guardar: (List<String>) -> Unit) = Pantalla {
    val retos = rememberSaveable(saver = guardarLista) { mutableStateListOf("") }
    Panel("Escribe retos") {
        Text("Quien menos coma se llevará uno al azar. Nadie verá los tuyos hasta la ruleta.", color = estilo.textoSuave)
        retos.forEachIndexed { i, texto ->
            CampoTexto(texto, "Reto ${i + 1}", unaLinea = false) { retos[i] = it.replace('\n', ' ').take(LARGO_RETO) }
        }
        if (retos.size < MAXIMO_RETOS) {
            BotonSecundario("Añadir otro", Modifier.fillMaxWidth(), activo = retos.last().isNotBlank()) { retos.add("") }
        }
        Text(
            when (sugerencias) {
                0 -> "Es opcional, pero solo saldrán los que escribáis vosotros."
                1 -> "Es opcional. También puede salir uno de la app."
                else -> "Es opcional. También pueden salir $sugerencias de la app."
            },
            color = estilo.textoSuave,
        )
    }
    BotonPrincipal(if (retos.all { it.isBlank() }) "Ir a la mesa sin retos" else "Guardar e ir a la mesa", activo = !ocupado) { guardar(retos.toList()) }
}
