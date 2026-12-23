package rulemaki.android

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import rulemaki.AlmacenAndroid
import rulemaki.datos.Preferencias
import rulemaki.ui.App
import rulemaki.ui.Estilo

/** Las preferencias son únicas mientras la app vive, aunque la pantalla se gire o se recree. */
class RulemakiApp : Application() {
    val preferencias by lazy { Preferencias(AlmacenAndroid(this)) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val preferencias = (application as RulemakiApp).preferencias
        setContent { App(preferencias, ::pintarBarras) }
    }

    /** Con fondo claro, la hora y la batería se ven en oscuro. */
    private fun pintarBarras(estilo: Estilo) {
        val barras = if (estilo.claro) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT) else SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(barras, barras)
    }
}
