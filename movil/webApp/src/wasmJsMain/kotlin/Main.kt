@file:OptIn(ExperimentalWasmJsInterop::class)

import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.ComposeViewport
import rulemaki.AlmacenWeb
import rulemaki.datos.Actualizacion
import rulemaki.datos.FaseActualizacion
import rulemaki.datos.Preferencias
import rulemaki.red.Partida
import rulemaki.red.TransporteWeb
import rulemaki.ui.App

// Las funciones de "navegador" están en arranque.js.
private fun quitarPantallaDeCarga(): Unit = js("{ document.getElementById('carga')?.remove(); }")
private fun codigoDelEnlace(): String = js("navegador.codigoDelEnlace()")
private fun compartir(texto: String): Unit = js("{ navegador.compartir(texto); }")
private fun mantenerEncendida(encendida: Boolean): Unit = js("{ navegador.mantenerEncendida(encendida); }")
private fun pintarFondo(arriba: String, abajo: String): Unit = js("{ navegador.pintarFondo(arriba, abajo); }")
private fun versionInstalada(): String = js("versiones.instalada")
/** Avisa cuando haya una versión nueva ya descargada. */
private fun alHaberVersionNueva(avisar: () -> Unit): Unit = js("{ versiones.alHaberNueva = avisar; if (versiones.hayNueva) avisar(); }")
private fun activarVersionNueva(): Unit = js("{ versiones.actualizar(); }")

private fun Color.hex() = "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0')

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val preferencias = Preferencias(AlmacenWeb())
    val partida = Partida(preferencias, TransporteWeb())
    val codigo = codigoDelEnlace()
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        LaunchedEffect(Unit) { partida.sincronizar() }
        var actualizacion by remember { mutableStateOf<Actualizacion?>(null) }
        LaunchedEffect(Unit) { alHaberVersionNueva { actualizacion = Actualizacion(null, "La app se abrirá de nuevo.") } }
        App(
            partida, preferencias, codigo, ::compartir, ::mantenerEncendida,
            pintarBarras = { pintarFondo(it.fondo.hex(), it.fondoAbajo.hex()) },
            version = versionInstalada(), actualizacion = actualizacion,
            actualizar = {
                actualizacion = actualizacion?.copy(fase = FaseActualizacion.EN_MARCHA)
                activarVersionNueva()
            },
        )
    }
}
