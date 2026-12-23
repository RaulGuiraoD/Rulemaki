package rulemaki

import rulemaki.datos.*
import kotlin.random.Random
import kotlin.test.*

class RuletaTest {
    private val retos = listOf(Reto("ana", "r1", "Canta"), Reto("luis", "r1", "Baila"), Reto("luis", "r2", "Cuenta un chiste"))
    private fun giro(reto: Reto) = Giro(reto, AHORA)

    @Test
    fun todos_los_retos_pueden_salir_mas_o_menos_igual() {
        val azar = Random(7)
        val veces = List(3000) { sortearReto(retos, emptyList(), azar) }.groupingBy { it }.eachCount()
        assertEquals(retos.toSet(), veces.keys)
        assertTrue(veces.values.all { it in 850..1150 }, "$veces")
    }

    @Test
    fun en_un_empate_no_se_repite_mientras_queden_otros() {
        val azar = Random(1)
        repeat(100) {
            val primero = sortearReto(retos, emptyList(), azar)
            val segundo = sortearReto(retos, listOf(giro(primero)), azar)
            val tercero = sortearReto(retos, listOf(giro(primero), giro(segundo)), azar)
            assertEquals(3, setOf(primero, segundo, tercero).size)
            // Con cuatro perdedores y tres retos hay que repetir, no quedarse sin reto.
            assertTrue(sortearReto(retos, listOf(primero, segundo, tercero).map(::giro), azar) in retos)
        }
    }

    @Test
    fun el_mismo_reto_escrito_por_dos_personas_tambien_es_repetido() {
        val iguales = listOf(Reto("ana", "r1", "Canta"), Reto("luis", "r1", "canta"), Reto("eva", "r1", "Baila"))
        repeat(50) { assertEquals("Baila", sortearReto(iguales, listOf(giro(iguales[0])), Random(it)).texto) }
    }

    @Test
    fun salen_los_escritos_y_las_sugerencias_que_deja_el_anfitrion() {
        val claves = sugerencias.map { it.clave }.toSet()
        assertEquals(retos + sugerencias, retosEnJuego(retos, emptySet()))
        assertEquals(retos, retosEnJuego(retos, claves))
        assertEquals(sugerencias.filter { it.clave != "s1" }, retosEnJuego(emptyList(), setOf("s1", "s99")), "s1 no quita s10")
        assertTrue(retosEnJuego(emptyList(), claves).isEmpty())
    }

    @Test
    fun las_sugerencias_son_validas() {
        assertTrue(sugerencias.size >= 20)
        assertTrue(sugerencias.all { it.texto == limpiarReto(it.texto) && it.texto.isNotEmpty() }, "Alguna es demasiado larga")
        assertEquals(sugerencias.size, sugerencias.map { it.texto.lowercase() }.toSet().size)
    }

    @Test
    fun la_ruleta_dibuja_doce_como_mucho_y_siempre_el_elegido() {
        val muchos = List(60) { Reto("j${it / 5}", "r${it % 5 + 1}", "Reto $it") }
        muchos.forEach { elegido ->
            val sectores = sectoresDe(muchos, Giro(elegido, AHORA + elegido.texto.length))
            assertEquals(12, sectores.size)
            assertEquals(12, sectores.toSet().size)
            assertTrue(elegido in sectores)
        }
        assertEquals(retos.toSet(), sectoresDe(retos, giro(retos[1])).toSet())
    }

    @Test
    fun todos_los_moviles_dibujan_la_misma_ruleta() {
        val muchos = List(30) { Reto("j${it / 5}", "r${it % 5 + 1}", "Reto $it") }
        val giro = giro(muchos[17])
        assertEquals(sectoresDe(muchos, giro), sectoresDe(muchos.shuffled(Random(3)), giro), "El orden en que llegan no importa")
        val posiciones = (0 until 200L).map { sectoresDe(muchos, Giro(muchos[17], it)).indexOf(muchos[17]) }.toSet()
        assertEquals(12, posiciones.size, "El elegido no cae siempre en el mismo sitio")
    }

    @Test
    fun la_flecha_queda_sobre_el_reto_elegido() {
        for (cuantos in listOf(1, 2, 5, 12, 30)) repeat(40) { vez ->
            val todos = List(cuantos) { Reto("j${it / 5}", "r${it % 5 + 1}", "Reto $it") }
            val giro = Giro(todos[vez % cuantos], AHORA + vez)
            val sectores = sectoresDe(todos, giro)
            // Al girar la ruleta hacia la izquierda, bajo la flecha queda lo que estaba a esos grados.
            assertEquals(giro.reto, sectores[(-anguloDe(todos, giro) / (360f / sectores.size)).toInt()])
        }
    }

    @Test
    fun cada_perdedor_gira_la_suya_una_sola_vez() {
        val mesa = mesaCon("ana", "luis", "eva", estado = Estado.RULETA).conPiezas("ana" to 9, "luis" to 2, "eva" to 2)
        assertTrue(puedeGirar(mesa, "luis", "luis", AHORA))
        assertFalse(puedeGirar(mesa, "ana", "ana", AHORA), "No ha perdido")
        assertFalse(puedeGirar(mesa, "eva", "luis", AHORA), "La de otro no")
        assertFalse(puedeGirar(mesa.copy(ruleta = mapOf("luis" to giro(retos[0]))), "luis", "luis", AHORA), "Ya ha girado")
        assertFalse(puedeGirar(mesa.copy(estado = Estado.CLASIFICACION), "luis", "luis", AHORA))
    }

    @Test
    fun el_anfitrion_gira_por_invitados_y_ausentes() {
        val mesa = mesaCon("ana", "luis", estado = Estado.RULETA).conInvitado("abuela").conPiezas("ana" to 9)
        assertTrue(puedeGirar(mesa, "ana", "abuela", AHORA))
        assertFalse(puedeGirar(mesa, "luis", "abuela", AHORA))
        assertFalse(puedeGirar(mesa, "ana", "luis", AHORA), "Luis está delante: gira él")
        assertTrue(puedeGirar(mesa, "ana", "luis", AHORA + AUSENTE_MS), "Luis no da señal")
        assertTrue(puedeGirar(mesa.copy(visto = mesa.visto - "luis"), "ana", "luis", AHORA), "Luis se ha ido")
    }
}
