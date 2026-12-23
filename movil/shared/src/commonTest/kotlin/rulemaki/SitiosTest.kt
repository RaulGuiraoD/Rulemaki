package rulemaki

import rulemaki.ui.mesaRedonda
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SitiosTest {
    private val pantallas = listOf(288f to 260f, 328f to 420f, 343f to 540f, 398f to 620f, 528f to 700f)

    private fun mesa(cuantos: Int, ancho: Float, alto: Float) = mesaRedonda(cuantos, ancho, alto, 42f, 13f)

    @Test
    fun caben_de_dos_a_doce_sin_taparse_ni_salirse() = pantallas.forEach { (ancho, alto) ->
        for (cuantos in 2..12) {
            val m = mesa(cuantos, ancho, alto)
            val caso = "$cuantos en $ancho x $alto"
            assertEquals(cuantos, m.sitios.size)
            m.sitios.forEachIndexed { i, a ->
                assertTrue(a.x - m.anchoSitio / 2 >= -0.5f && a.x + m.anchoSitio / 2 <= ancho + 0.5f, "$caso: se sale a los lados")
                assertTrue(a.y - m.altoSitio / 2 >= -0.5f && a.y + m.altoSitio / 2 <= m.alto + 0.5f, "$caso: se sale por arriba o por abajo")
                m.sitios.take(i).forEach { b ->
                    assertTrue(abs(a.x - b.x) >= m.anchoSitio * 0.98f || abs(a.y - b.y) >= m.altoSitio * 0.86f, "$caso: se tapan")
                }
            }
        }
    }

    @Test
    fun los_platos_no_tapan_a_nadie_ni_el_total() {
        for (cuantos in 2..12) {
            val m = mesa(cuantos, 343f, 540f)
            m.platos.forEachIndexed { i, plato ->
                assertTrue(plato.x in 0f..343f && plato.y in 0f..m.alto, "$cuantos: el plato $i se sale")
                assertTrue(abs(plato.x - m.centro.x) > 40 || abs(plato.y - m.centro.y) > 36, "$cuantos: el plato $i tapa el total")
                m.sitios.forEachIndexed { j, sitio ->
                    if (i != j) assertTrue(abs(plato.x - sitio.x) >= m.anchoSitio / 2 || abs(plato.y - sitio.y) >= m.altoSitio / 2, "$cuantos: el plato $i tapa a $j")
                }
            }
        }
    }

    @Test
    fun en_una_pantalla_minuscula_tambien_termina() {
        for (cuantos in 2..12) assertEquals(cuantos, mesaRedonda(cuantos, 120f, 80f, 90f, 30f).sitios.size)
    }

    @Test
    fun el_primero_esta_abajo_en_el_centro() = pantallas.forEach { (ancho, alto) ->
        for (cuantos in 2..12) {
            val m = mesa(cuantos, ancho, alto)
            assertEquals(ancho / 2, m.sitios[0].x, 1f)
            assertEquals(m.sitios.maxOf { it.y }, m.sitios[0].y, 1f)
        }
    }

    @Test
    fun la_mesa_es_simetrica() {
        for (cuantos in 2..12) {
            val m = mesa(cuantos, 343f, 540f)
            for (i in 1 until cuantos) {
                assertEquals(343f, m.sitios[i].x + m.sitios[cuantos - i].x, 6f, "$cuantos personas, sitio $i")
                assertEquals(m.sitios[i].y, m.sitios[cuantos - i].y, 6f)
            }
        }
    }

    @Test
    fun con_menos_gente_los_sushis_son_mas_grandes() {
        val lados = (2..12).map { mesa(it, 343f, 540f).sushi }
        // Un número par encaja a veces algo mejor que el impar anterior: se admite un poco de diferencia.
        lados.zipWithNext { antes, ahora -> assertTrue(ahora <= antes + 12, "$lados") }
        assertTrue(lados.first() >= 90f && lados.last() >= 44f, "$lados")
    }
}
