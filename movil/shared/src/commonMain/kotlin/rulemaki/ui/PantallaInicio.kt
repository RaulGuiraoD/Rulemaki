package rulemaki.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rulemaki.datos.*
import rulemaki.ui.dibujos.Avatar

/** Quién soy, y crear una mesa o unirse a una. [codigoDelEnlace] es el del enlace con el que se ha abierto la web. */
@Composable
fun PantallaInicio(
    preferencias: Preferencias, codigoDelEnlace: String, ocupado: Boolean,
    version: String, actualizacion: Actualizacion?, actualizar: () -> Unit,
    crear: () -> Unit, unirse: (String) -> Unit,
) = Pantalla {
    val datos by preferencias.datos.collectAsState()
    val sushi = sushiDe(datos.sushi)
    val accesorio = accesorioDe(datos.accesorio)
    // Lo que se está escribiendo puede acabar en espacio; lo guardado, no.
    var nombre by rememberSaveable { mutableStateOf(datos.nombre) }
    var codigo by rememberSaveable { mutableStateOf(limpiarCodigo(codigoDelEnlace)) }
    val listo = !ocupado && datos.nombre.isNotEmpty()

    if (actualizacion != null) AvisoActualizacion(actualizacion, actualizar)

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(sushi, accesorio, Animo.CONTENTO, Modifier.size(120.dp))
        Text("Rulemaki", Modifier.semantics { heading() }, color = estilo.titulo, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        Text("Quien menos sushi coma, se lleva el reto.", color = estilo.sobreFondoSuave, textAlign = TextAlign.Center)
    }

    Panel {
        CampoTexto(nombre, "Tu nombre", mayusculas = KeyboardCapitalization.Words, corregir = false) {
            nombre = it.take(LARGO_NOMBRE)
            preferencias.ponerNombre(nombre)
        }
        if (datos.nombre.isEmpty()) Text("Escribe tu nombre para poder jugar.", color = estilo.textoSuave)
    }

    // Con el enlace de un amigo, lo primero es unirse.
    val unirme = @Composable {
        Panel("Unirme a una mesa") {
            val puede = listo && codigo.length == LARGO_CODIGO
            CampoTexto(
                codigo, "Código de la mesa", mayusculas = KeyboardCapitalization.Characters, corregir = false,
                alAceptar = { if (puede) unirse(codigo) },
            ) { codigo = limpiarCodigo(it) }
            BotonPrincipal("Unirme", activo = puede) { unirse(codigo) }
        }
    }
    val nueva = @Composable {
        Panel("Crear una mesa") {
            Text("Te dará un código para los demás.", color = estilo.textoSuave)
            BotonPrincipal("Crear mesa", activo = listo, alPulsar = crear)
        }
    }
    if (codigoDelEnlace.isEmpty()) { nueva(); unirme() } else { unirme(); nueva() }

    Panel("Tu sushi") {
        ElegirAspecto(sushi, accesorio) { s, a -> preferencias.ponerSushi(s); preferencias.ponerAccesorio(a) }
    }
    Panel("Estilo") {
        Text("Solo cambia en tu móvil.", color = estilo.textoSuave)
        ElegirEstilo(estilo, sushi, accesorio, preferencias::ponerEstilo)
        Text("Mantel", color = estilo.texto, fontWeight = FontWeight.SemiBold)
        val id = estilo.id
        ElegirMantel(mantel) { preferencias.ponerMantel(id, it) }
    }
    val navegador = LocalUriHandler.current
    BotonSecundario("Guía de uso", Modifier.fillMaxWidth(), sobreFondo = true) { navegador.openUri(DIRECCION_WEB + "guia.html") }
    Text("Versión $version", Modifier.fillMaxWidth(), color = estilo.sobreFondoSuave, fontSize = 13.sp, textAlign = TextAlign.Center)
}

@Composable
private fun AvisoActualizacion(actualizacion: Actualizacion, actualizar: () -> Unit) =
    Panel("Hay una versión nueva" + actualizacion.version?.let { ": $it" }.orEmpty()) {
        Text("No pierdes nada de lo que tienes. ${actualizacion.nota}")
        if (actualizacion.fase == FaseActualizacion.FALLO) {
            Text("No se ha podido actualizar. Comprueba la conexión e inténtalo otra vez.", color = estilo.titulo)
        }
        val enMarcha = actualizacion.fase == FaseActualizacion.EN_MARCHA
        BotonPrincipal(
            when {
                !enMarcha -> "Actualizar"
                actualizacion.porcentaje > 0 -> "Descargando ${actualizacion.porcentaje} %"
                else -> "Un momento…"
            },
            activo = !enMarcha, alPulsar = actualizar,
        )
    }
