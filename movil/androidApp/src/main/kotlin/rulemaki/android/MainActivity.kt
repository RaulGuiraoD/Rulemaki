package rulemaki.android

import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as RulemakiApp
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.partida.sincronizar() } }
        setContent {
            App(app.partida, app.preferencias, compartir = ::compartir, mantenerEncendida = ::mantenerEncendida, pintarBarras = ::pintarBarras, puedeVibrar = true)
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
