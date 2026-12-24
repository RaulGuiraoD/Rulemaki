package rulemaki

import rulemaki.datos.Guardado
import rulemaki.datos.Preferencias
import rulemaki.datos.limpiarNombre
import kotlin.test.Test
import kotlin.test.assertEquals

class PreferenciasTest {
    @Test
    fun el_nombre_se_recuerda_al_volver_a_abrir() {
        val almacen = AlmacenDePrueba()
        Preferencias(almacen).ponerNombre("  Raúl  ")
        assertEquals("Raúl", Preferencias(almacen).datos.value.nombre)
    }

    @Test
    fun los_ajustes_se_recuerdan_y_vienen_encendidos() {
        val almacen = AlmacenDePrueba("""{"nombre":"Ana"}""")
        val preferencias = Preferencias(almacen)
        assertEquals(true to true, preferencias.datos.value.run { animaciones to vibracion })
        preferencias.ponerAnimaciones(false)
        preferencias.ponerVibracion(false)
        assertEquals(false to false, Preferencias(almacen).datos.value.run { animaciones to vibracion })
    }

    @Test
    fun cada_estilo_recuerda_su_mantel() {
        val almacen = AlmacenDePrueba()
        Preferencias(almacen).run { ponerMantel("chibi", "cuadros"); ponerMantel("anime", "olas"); ponerMantel("chibi", "lunares") }
        assertEquals(mapOf("chibi" to "lunares", "anime" to "olas"), Preferencias(almacen).datos.value.manteles)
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
