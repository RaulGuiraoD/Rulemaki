package rulemaki.ui

import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ANCHO_MAXIMO = 560.dp

/** Columna centrada y con desplazamiento. */
@Composable
fun Pantalla(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = contenido,
        )
    }
}

@Composable
fun Panel(titulo: String? = null, contenido: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (titulo != null) Text(titulo, Modifier.semantics { heading() }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            contenido()
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, modifier: Modifier = Modifier, activo: Boolean = true, alPulsar: () -> Unit) {
    Button(
        alPulsar, modifier.fillMaxWidth().heightIn(min = 56.dp), enabled = activo, shape = esquinas,
        // El gris de Material casi no se ve sobre los fondos de color.
        colors = ButtonDefaults.buttonColors(disabledContainerColor = estilo.hueco, disabledContentColor = estilo.textoSuave),
    ) { Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
}

/** Botón secundario. [sobreFondo] si no está dentro de un panel. */
@Composable
fun BotonSecundario(texto: String, modifier: Modifier = Modifier, activo: Boolean = true, sobreFondo: Boolean = false, alPulsar: () -> Unit) {
    val color = if (sobreFondo) estilo.sobreFondo else estilo.texto
    OutlinedButton(
        alPulsar, modifier.heightIn(min = 48.dp), enabled = activo, shape = esquinas,
        border = BorderStroke(1.5.dp, color.copy(alpha = if (activo) 0.6f else 0.2f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = color.copy(alpha = 0.4f)),
    ) { Text(texto, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
}

/** [alAceptar] es lo que hace la tecla de aceptar: el teclado suele tapar el botón. */
@Composable
fun CampoTexto(
    valor: String, etiqueta: String, unaLinea: Boolean = true, mayusculas: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    corregir: Boolean = true, alAceptar: () -> Unit = {}, alCambiar: (String) -> Unit,
) {
    val foco = LocalFocusManager.current
    OutlinedTextField(
        valor, alCambiar, Modifier.fillMaxWidth(), label = { Text(etiqueta) }, singleLine = unaLinea, shape = esquinas,
        keyboardOptions = KeyboardOptions(capitalization = mayusculas, autoCorrectEnabled = corregir, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { foco.clearFocus(); alAceptar() }),
    )
}

/** Una ventana sobre la pantalla, con la letra del estilo. */
@Composable
fun Ventana(titulo: String, boton: String, alAceptar: () -> Unit, alCerrar: () -> Unit, cancelar: Boolean = false, contenido: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { ConSuLetra { Text(titulo, fontWeight = FontWeight.Bold) } },
        text = { ConSuLetra(contenido) },
        confirmButton = { ConSuLetra { TextButton(alAceptar) { Text(boton) } } },
        dismissButton = if (cancelar) ({ ConSuLetra { TextButton(alCerrar) { Text("Cancelar") } } }) else null,
        shape = esquinas,
    )
}

/** Pregunta antes de algo que no tiene vuelta atrás. */
@Composable
fun Confirmacion(titulo: String, texto: String, boton: String, alAceptar: () -> Unit, alCerrar: () -> Unit) {
    Ventana(titulo, boton, { alCerrar(); alAceptar() }, alCerrar, cancelar = true) { Text(texto) }
}

/** Un ajuste de sí o no. Se toca en toda la fila. */
@Composable
fun Interruptor(texto: String, encendido: Boolean, cambiar: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(encendido, role = Role.Switch, onValueChange = cambiar).padding(vertical = 4.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically,
    ) {
        Text(texto, color = estilo.texto, fontWeight = FontWeight.SemiBold)
        Switch(encendido, onCheckedChange = null)
    }
}

/** Una opción de una lista en la que se pueden marcar varias. Se toca en toda la fila. */
@Composable
fun Casilla(texto: String, marcada: Boolean, cambiar: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(marcada, role = Role.Checkbox, onValueChange = cambiar).padding(vertical = 8.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
    ) {
        Checkbox(marcada, onCheckedChange = null)
        Text(texto, Modifier.weight(1f), color = estilo.texto)
    }
}
