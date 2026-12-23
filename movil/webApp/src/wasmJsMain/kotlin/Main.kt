@file:OptIn(ExperimentalWasmJsInterop::class)

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.ComposeViewport
import rulemaki.AlmacenWeb
import rulemaki.datos.Preferencias
import rulemaki.ui.App

// Las funciones de "navegador" están en arranque.js.
private fun quitarPantallaDeCarga(): Unit = js("{ document.getElementById('carga')?.remove(); }")
private fun pintarFondo(arriba: String, abajo: String): Unit = js("{ navegador.pintarFondo(arriba, abajo); }")

private fun Color.hex() = "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0')

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val preferencias = Preferencias(AlmacenWeb())
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        App(preferencias) { pintarFondo(it.fondo.hex(), it.fondoAbajo.hex()) }
    }
}
