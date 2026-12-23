package rulemaki

import rulemaki.datos.Almacen
import rulemaki.datos.Guardado
import rulemaki.datos.Preferencias
import rulemaki.datos.limpiarNombre
import kotlin.test.Test
import kotlin.test.assertEquals

private class AlmacenDePrueba(var texto: String? = null) : Almacen {
    override fun leer() = texto
    override fun guardar(texto: String) { this.texto = texto }
}

class PreferenciasTest {
    @Test
    fun el_nombre_se_recuerda_al_volver_a_abrir() {
        val almacen = AlmacenDePrueba()
        Preferencias(almacen).ponerNombre("  Raúl  ")
        assertEquals("Raúl", Preferencias(almacen).datos.value.nombre)
    }

    @Test
    fun los_nombres_se_limpian_y_se_recortan() {
        assertEquals("Ana María", limpiarNombre("  Ana \n  María "))
        assertEquals("abcdefghijklmn", limpiarNombre("abcdefghijklmnopq"))
        assertEquals("", limpiarNombre("   "))
    }

    @Test
    fun unos_datos_estropeados_no_impiden_abrir_la_app() {
        assertEquals(Guardado(), Preferencias(AlmacenDePrueba("{roto")).datos.value)
        assertEquals("Ana", Preferencias(AlmacenDePrueba("""{"nombre":"Ana","deOtraVersion":1}""")).datos.value.nombre)
    }
}
