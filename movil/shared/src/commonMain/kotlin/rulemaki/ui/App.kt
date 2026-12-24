package rulemaki.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rulemaki.datos.*
import rulemaki.red.EstadoPartida
import rulemaki.red.Partida

private const val DIRECCION_WEB = "https://raulguiraod.github.io/Rulemaki/"
private const val ESPERA_AVISO_MS = 4_000L

/**
 * La pantalla que se ve depende solo del estado de la mesa, así todos los móviles cambian a la vez.
 * [pintarBarras] ajusta lo que rodea a la app: la barra de la hora en Android y el navegador en la web.
 * [puedeVibrar] es solo de Android: el iPhone no deja a las webs. [compartir] abre el menú de compartir del móvil. [mantenerEncendida] evita que se apague la pantalla en la mesa.
 * [version] es la instalada. [actualizacion] es la nueva, si la hay, y [actualizar] la instala.
 */
@Composable
fun App(
    partida: Partida,
    preferencias: Preferencias,
    codigoDelEnlace: String = "",
    compartir: (String) -> Unit,
    mantenerEncendida: (Boolean) -> Unit,
    pintarBarras: (Estilo) -> Unit,
    puedeVibrar: Boolean = false,
    version: String,
    actualizacion: Actualizacion?,
    actualizar: () -> Unit,
) {
    val estado by partida.estado.collectAsState()
    val datos by preferencias.datos.collectAsState()
    val alcance = rememberCoroutineScope()
    val avisos = remember { SnackbarHostState() }
    val elegido = estiloDe(datos.estilo)
    val conMantel = mantelDe(elegido, datos.manteles[elegido.id])
    val mesa = estado.mesa
    val enMesa = estado.codigo != null
    var eligiendoEstilo by remember { mutableStateOf(false) }
    var saliendo by remember { mutableStateOf(false) }
    var opcionesDe by remember { mutableStateOf<String?>(null) }
    var quitando by remember { mutableStateOf<Jugador?>(null) }

    fun hacer(accion: suspend Partida.() -> Unit) {
        alcance.launch { partida.accion() }
    }

    val haptica = LocalHapticFeedback.current
    val vibrar = { if (puedeVibrar && datos.vibracion) haptica.performHapticFeedback(HapticFeedbackType.KeyboardTap) }

    LaunchedEffect(estado.aviso) {
        estado.aviso?.let {
            avisos.showSnackbar(it)
            partida.avisoVisto()
        }
    }
    LaunchedEffect(enMesa) { mantenerEncendida(enMesa) }
    LaunchedEffect(elegido) { pintarBarras(elegido) }

    TemaRulemaki(elegido, conMantel, datos.animaciones) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(estilo.fondo, estilo.fondoAbajo)))
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            if (enMesa) Cabecera(estado, { eligiendoEstilo = true }) { saliendo = true }
            if (mesa != null && estado.conectada) MandoLibre(mesa, estado.miId, estado.ocupado, partida::ahora) { hacer { cogerElMando() } }
            Box(Modifier.weight(1f)) {
                when {
                    !enMesa -> PantallaInicio(
                        preferencias, codigoDelEnlace, estado.ocupado, version, actualizacion, actualizar,
                        crear = { hacer { crearMesa() } }, unirse = { hacer { unirse(it) } },
                    )
                    mesa == null -> Entrando()
                    mesa.estado == Estado.ESPERA -> PantallaEspera(
                        estado, mesa,
                        compartir = { compartir("Cuenta tus piezas de sushi conmigo en Rulemaki. Código de la mesa: ${mesa.codigo}\n$DIRECCION_WEB#${mesa.codigo}") },
                        empezar = { hacer { empezar() } },
                        cambiarAspecto = { sushi, accesorio -> hacer { cambiarAspecto(sushi, accesorio) } },
                        anadirInvitado = { nombre, sushi -> hacer { anadirInvitado(nombre, sushi, Accesorio.NINGUNO) } },
                        verOpciones = { opcionesDe = it.id },
                        elegirRetos = { hacer { elegirRetos(it) } },
                    )
                    mesa.estado == Estado.JUGANDO -> {
                        val mio = mesa.marcadorDe(estado.miId.orEmpty())
                        if (!mio.listo && mio.terminado == null) PantallaRetos(sugerenciasEnJuego(mesa.quitados).size, estado.ocupado) { hacer { guardarRetos(it) } }
                        else PantallaMesa(
                            estado, mesa, partida::ahora, partida::contar,
                            terminar = { hacer { terminar(it) } }, volverAComer = { hacer { volverAComer(it) } },
                            verOpciones = { opcionesDe = it.id },
                            vibrar = vibrar, hacerGesto = { hacer { hacerGesto(it) } },
                        )
                    }
                    mesa.estado == Estado.CLASIFICACION -> PantallaFinal(mesa, estado.ocupado) { hacer { abrirRuleta() } }
                    else -> PantallaRuleta(estado, mesa, partida::ahora, girar = { hacer { girar(it) } }, otraVez = { hacer { jugarOtraVez() } })
                }
                // Arriba, para no tapar los botones de contar.
                SnackbarHost(avisos, Modifier.align(Alignment.TopCenter)) {
                    Snackbar(it, shape = esquinas, containerColor = estilo.texto, contentColor = estilo.panel)
                }
            }
        }

        if (eligiendoEstilo) Ventana("Estilo", "Hecho", { eligiendoEstilo = false }, { eligiendoEstilo = false }) {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                ElegirEstilo(elegido, sushiDe(datos.sushi), accesorioDe(datos.accesorio), preferencias::ponerEstilo)
                Text("Mantel", color = estilo.texto, fontWeight = FontWeight.SemiBold)
                ElegirMantel(conMantel) { preferencias.ponerMantel(elegido.id, it) }
                Interruptor("Animaciones", datos.animaciones, preferencias::ponerAnimaciones)
                if (puedeVibrar) Interruptor("Vibrar al contar", datos.vibracion, preferencias::ponerVibracion)
            }
        }
        if (saliendo && enMesa) Confirmacion("¿Salir de la mesa?", alSalir(estado), "Salir", { hacer { salir() } }) { saliendo = false }
        // Si mientras tanto se cierra el recuento o cambia el mando, las opciones desaparecen.
        val conOpciones = mesa?.jugador(opcionesDe)?.takeIf { estado.soyAnfitrion && (mesa.estado == Estado.ESPERA || mesa.estado == Estado.JUGANDO) }
        if (mesa != null && conOpciones != null) OpcionesJugador(
            conOpciones, mesa,
            terminar = { hacer { terminar(conOpciones.id) } },
            darElMando = { hacer { pasarElMando(conOpciones.id) } },
            quitar = { quitando = conOpciones },
        ) { opcionesDe = null }
        quitando?.let { jugador ->
            Confirmacion("¿Quitar a ${jugador.nombre}?", if (mesa?.estado == Estado.JUGANDO) "Se perderán sus piezas y sus retos." else "Dejará de estar en la mesa.", "Quitar", { hacer { quitarJugador(jugador.id) } }) { quitando = null }
        }
    }
}

/** Qué pasa si se sale ahora. */
private fun alSalir(estado: EstadoPartida): String {
    val mesa = estado.mesa ?: return "Dejarás de intentar entrar."
    val heredero = siguienteAnfitrion(mesa)
    val partes = listOfNotNull(
        if (mesa.estado == Estado.JUGANDO) "Contará como que has terminado, con lo que llevas." else null,
        when {
            !estado.soyAnfitrion -> null
            heredero == null -> "No queda nadie más con móvil: la mesa se borrará."
            else -> "${heredero.nombre} llevará la mesa."
        },
        if (mesa.estado == Estado.ESPERA && heredero != null) "Podrás volver con el mismo código." else null,
    )
    return partes.joinToString(" ").ifEmpty { "No estarás en la siguiente partida." }
}

@Composable
private fun Entrando() = Column(Modifier.fillMaxSize(), Arrangement.spacedBy(16.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
    CircularProgressIndicator(color = estilo.sobreFondo)
    Text("Entrando en la mesa…", color = estilo.sobreFondo)
}

@Composable
private fun Cabecera(estado: EstadoPartida, elegirEstilo: () -> Unit, salir: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(16.dp, 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Mesa ${estado.codigo}", Modifier.weight(1f), color = estilo.sobreFondo, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        BotonSecundario("Estilo", sobreFondo = true, alPulsar = elegirEstilo)
        BotonSecundario("Salir", activo = !estado.ocupado, sobreFondo = true, alPulsar = salir)
    }
    // Al volver a la app se reconecta en un momento: solo se avisa si tarda.
    val cortada = estado.mesa != null && !estado.conectada
    val avisar by produceState(false, cortada) {
        value = false
        if (cortada) {
            delay(ESPERA_AVISO_MS)
            value = true
        }
    }
    if (avisar) Surface(Modifier.fillMaxWidth(), color = estilo.texto, contentColor = estilo.panel) {
        Text(
            if (estado.mesa?.estado == Estado.JUGANDO) "Sin conexión. Puedes seguir contando: se enviará al volver." else "Sin conexión. Volviendo a conectar…",
            Modifier.padding(16.dp, 8.dp),
        )
    }
}
