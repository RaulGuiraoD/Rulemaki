package rulemaki

import rulemaki.datos.Animo
import rulemaki.datos.Sushi
import rulemaki.ui.dibujos.ANCHO_CUERPO
import rulemaki.ui.dibujos.Pixel
import rulemaki.ui.dibujos.ensanchar
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Los dibujos de cuadros se escriben a mano: es fácil comerse una letra. */
class PixelTest {
    @Test
    fun los_cuerpos_miden_lo_que_deben() = Sushi.entries.forEach { sushi ->
        val cuerpo = Pixel.cuerpo(sushi)
        assertTrue(cuerpo.filas.all { it.length == ANCHO_CUERPO }, "Hay una fila de otro largo en $sushi")
        assertTrue(cuerpo.arriba + cuerpo.filas.size <= ANCHO_CUERPO, "$sushi se sale por abajo")
    }

    @Test
    fun las_caras_caben_en_todos_los_cuerpos() = Animo.entries.forEach { animo ->
        val cara = Pixel.cara(animo, parpadea = false)
        assertEquals(1, cara.map { it.length }.toSet().size, "Hay una fila de otro largo en $animo")
        Sushi.entries.map(Pixel::cuerpo).forEach { assertTrue(it.cara + cara.size <= it.arriba + it.filas.size) }
    }

    @Test
    fun engordar_repite_el_centro() = assertEquals("abbbcccd", "abcd".ensanchar(2))
}
