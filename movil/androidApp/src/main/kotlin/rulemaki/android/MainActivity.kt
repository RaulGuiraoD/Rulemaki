package rulemaki.android

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withStarted
import kotlinx.coroutines.launch
import rulemaki.AlmacenAndroid
import rulemaki.datos.Preferencias
import rulemaki.red.Partida
import rulemaki.red.TransporteAndroid
import rulemaki.ui.App
import rulemaki.ui.Estilo

/** La partida es única mientras la app vive, aunque la pantalla se gire o se recree. */
class RulemakiApp : Application() {
    val preferencias by lazy { Preferencias(AlmacenAndroid(this)) }
    val partida by lazy { Partida(preferencias, TransporteAndroid()) }
    val actualizador by lazy { Actualizador(this) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as RulemakiApp
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.partida.sincronizar() } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.actualizador.buscar() } }
        setContent {
            val actualizacion by app.actualizador.aviso.collectAsState()
            App(
                app.partida, app.preferencias, compartir = ::compartir, mantenerEncendida = ::mantenerEncendida, pintarBarras = ::pintarBarras,
                puedeVibrar = true, version = app.actualizador.instalada, actualizacion = actualizacion, actualizar = { actualizar(app.actualizador) },
            )
        }
    }

    private fun actualizar(actualizador: Actualizador) {
        lifecycleScope.launch {
            val apk = actualizador.descargar() ?: return@launch
            // Si la descarga termina con la app en segundo plano, el instalador se abre al volver.
            withStarted {
                try {
                    startActivity(actualizador.instalar(apk))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this@MainActivity, "Este móvil no permite instalar la actualización", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun compartir(texto: String) {
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, null))
    }

    /** Con fondo claro, la hora y la batería se ven en oscuro. */
    private fun pintarBarras(estilo: Estilo) {
        val barras = if (estilo.claro) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT) else SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(barras, barras)
    }

    private fun mantenerEncendida(encendida: Boolean) {
        if (encendida) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
