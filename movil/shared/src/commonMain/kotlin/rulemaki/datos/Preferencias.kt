package rulemaki.datos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lo que cada persona elige y su móvil recuerda. Cada cambio se guarda al momento. */
class Preferencias(private val almacen: Almacen) {
    private val _datos = MutableStateFlow(almacen.leerGuardado())
    val datos: StateFlow<Guardado> = _datos.asStateFlow()

    fun ponerNombre(texto: String) = cambiar { copy(nombre = limpiarNombre(texto)) }

    fun ponerEstilo(id: String) = cambiar { copy(estilo = id) }

    fun ponerMantel(estilo: String, id: String) = cambiar { copy(manteles = manteles + (estilo to id)) }

    fun ponerAnimaciones(si: Boolean) = cambiar { copy(animaciones = si) }

    fun ponerVibracion(si: Boolean) = cambiar { copy(vibracion = si) }

    fun ponerSushi(sushi: Sushi) = cambiar { copy(sushi = sushi.name) }

    fun ponerAccesorio(accesorio: Accesorio) = cambiar { copy(accesorio = accesorio.name) }

    fun ponerQuitados(claves: Set<String>) = cambiar { copy(quitados = claves) }

    internal fun cambiar(cambio: Guardado.() -> Guardado) {
        val nuevo = _datos.value.cambio()
        if (nuevo == _datos.value) return
        almacen.escribirGuardado(nuevo)
        _datos.value = nuevo
    }
}
