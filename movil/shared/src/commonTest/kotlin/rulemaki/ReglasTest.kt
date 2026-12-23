package rulemaki

import rulemaki.datos.*
import kotlin.random.Random
import kotlin.test.*

class ReglasTest {
    // ---------- Entrar ----------

    @Test
    fun el_codigo_tiene_seis_letras_que_no_se_confunden() {
        repeat(200) { semilla ->
            val codigo = crearCodigo(Random(semilla))
            assertEquals(LARGO_CODIGO, codigo.length)
            assertEquals(codigo, limpiarCodigo(codigo))
            assertTrue(codigo.none { it in "01OIL" })
        }
        assertEquals("ABC234", limpiarCodigo(" abc-234/../x"))
    }

    @Test
    fun los_retos_se_limpian_y_se_recortan() {
        assertEquals("Baila la conga", limpiarReto("  Baila \n la   conga "))
        assertEquals(LARGO_RETO, limpiarReto("a".repeat(500)).length)
        assertEquals(listOf("Uno", "Dos"), limpiarRetos(listOf("Uno", " ", " uno", "Dos")))
        assertEquals(MAXIMO_RETOS, limpiarRetos(List(9) { "Reto $it" }).size)
    }

    @Test
    fun caben_doce_y_el_siguiente_se_queda_fuera() {
        val llena = mesaCon(*Array(12) { "j$it" })
        assertNull(asientoLibre(llena))
        assertEquals(Entrada.LLENA, comprobarEntrada(llena, "nuevo", "Nuevo"))
        // Quien ya estaba puede volver, aunque la mesa esté llena.
        assertEquals(Entrada.PUEDE, comprobarEntrada(llena, "j3", "J3"))
    }

    @Test
    fun se_ocupa_el_primer_hueco_que_quede() {
        val mesa = mesaCon("ana", "luis", "eva")
        assertEquals(3, asientoLibre(mesa))
        assertEquals(1, asientoLibre(mesa.copy(jugadores = mesa.jugadores.filter { it.id != "luis" })))
    }

    @Test
    fun se_puede_llegar_tarde_pero_no_con_el_recuento_cerrado() {
        assertEquals(Entrada.PUEDE, comprobarEntrada(mesaCon("ana"), "luis", "Luis"))
        assertEquals(Entrada.CERRADA, comprobarEntrada(mesaCon("ana", estado = Estado.CLASIFICACION), "luis", "Luis"))
        assertEquals(Entrada.CERRADA, comprobarEntrada(mesaCon("ana", estado = Estado.RULETA), "luis", "Luis"))
        assertEquals(Entrada.PUEDE, comprobarEntrada(mesaCon("ana", estado = Estado.RULETA), "ana", "Ana"))
    }

    @Test
    fun no_hay_dos_personas_con_el_mismo_nombre() {
        assertEquals(Entrada.NOMBRE_REPETIDO, comprobarEntrada(mesaCon("ana"), "otra", "ANA"))
    }

    @Test
    fun hacen_falta_dos_para_empezar_y_un_invitado_cuenta() {
        val sola = mesaCon("ana", estado = Estado.ESPERA)
        assertFalse(puedeEmpezar(sola))
        assertTrue(puedeEmpezar(sola.conInvitado("abuela")))
        assertFalse(puedeEmpezar(mesaCon("ana", "luis")), "Ya ha empezado")
    }

    // ---------- Comer ----------

    @Test
    fun el_estado_del_sushi_depende_de_las_piezas() {
        assertEquals(Animo.CONTENTO, animoDe(Marcador(11)))
        assertEquals(Animo.LLENO, animoDe(Marcador(12)))
        assertEquals(Animo.LLENO, animoDe(Marcador(23)))
        assertEquals(Animo.EXPLOTANDO, animoDe(Marcador(24)))
        assertEquals(Animo.DORMIDO, animoDe(Marcador(24, terminado = AHORA)))
        assertEquals(listOf(0, 0, 1, 1, 2), listOf(0, 4, 5, 9, 10).map(::platosDe))
    }

    @Test
    fun cada_uno_cuenta_lo_suyo_y_el_anfitrion_ademas_los_invitados() {
        val mesa = mesaCon("ana", "luis").conInvitado("abuela")
        assertTrue(puedeContar(mesa, "luis", "luis"))
        assertTrue(puedeContar(mesa, "ana", "abuela"))
        assertFalse(puedeContar(mesa, "luis", "abuela"))
        assertFalse(puedeContar(mesa, "ana", "luis"), "El anfitrión no toca el contador de quien tiene móvil")
        assertFalse(puedeContar(mesa.terminan("luis" to AHORA), "luis", "luis"), "Ha terminado")
        assertFalse(puedeContar(mesa.copy(estado = Estado.CLASIFICACION), "luis", "luis"))
    }

    // ---------- Terminar ----------

    @Test
    fun la_cuenta_atras_empieza_cuando_termina_el_ultimo() {
        val mesa = mesaCon("ana", "luis").terminan("ana" to AHORA)
        assertNull(faltaParaCerrar(mesa, AHORA), "Luis sigue comiendo")
        val todos = mesa.terminan("luis" to AHORA + 60_000)
        assertEquals(10_000, faltaParaCerrar(todos, AHORA + 60_000))
        assertEquals(4_000, faltaParaCerrar(todos, AHORA + 66_000))
        assertEquals(0, faltaParaCerrar(todos, AHORA + 999_000))
    }

    @Test
    fun volver_a_comer_o_llegar_tarde_cancela_la_cuenta_atras() {
        val todos = mesaCon("ana", "luis").conPiezas("luis" to 7).terminan("ana" to AHORA, "luis" to AHORA)
        assertNotNull(faltaParaCerrar(todos, AHORA))
        val vuelve = todos.copy(marcador = todos.marcador + ("luis" to todos.marcadorDe("luis").copy(terminado = null)))
        assertNull(faltaParaCerrar(vuelve, AHORA))
        assertEquals(7, vuelve.marcadorDe("luis").piezas, "Conserva sus piezas")
        assertNull(faltaParaCerrar(todos.conInvitado("tarde"), AHORA))
    }

    @Test
    fun solo_se_cierra_una_partida_en_marcha() {
        assertNull(faltaParaCerrar(mesaCon("ana", estado = Estado.ESPERA).terminan("ana" to AHORA), AHORA))
        assertNull(faltaParaCerrar(mesaCon("ana", estado = Estado.RULETA).terminan("ana" to AHORA), AHORA))
    }

    // ---------- Clasificación ----------

    @Test
    fun los_empatados_comparten_puesto() {
        val mesa = mesaCon("ana", "luis", "eva", "leo").conPiezas("ana" to 10, "luis" to 15, "eva" to 10, "leo" to 3)
        assertEquals(listOf("luis" to 1, "ana" to 2, "eva" to 2, "leo" to 4), clasificacion(mesa).map { it.jugador.id to it.puesto })
    }

    @Test
    fun pierde_quien_menos_ha_comido_y_todos_los_empatados() {
        val mesa = mesaCon("ana", "luis", "eva")
        fun pierden(vararg piezas: Pair<String, Int>) = perdedores(mesa.conPiezas(*piezas)).map { it.id }
        assertEquals(listOf("eva"), pierden("ana" to 10, "luis" to 12, "eva" to 9))
        assertEquals(listOf("ana", "eva"), pierden("ana" to 4, "luis" to 12, "eva" to 4))
        assertEquals(listOf("ana", "luis", "eva"), pierden("ana" to 5, "luis" to 5, "eva" to 5))
        assertEquals(listOf("eva"), pierden("ana" to 1, "luis" to 1), "Quien no ha apuntado nada tiene 0")
    }

    // ---------- Anfitrión ----------

    @Test
    fun si_el_anfitrion_sale_manda_quien_ha_dado_senal_mas_tarde() {
        val mesa = mesaCon("ana", "luis", "eva").conInvitado("abuela")
            .copy(visto = mapOf("ana" to AHORA, "luis" to AHORA - 90_000, "eva" to AHORA - 5_000))
        assertEquals("eva", siguienteAnfitrion(mesa)?.id)
    }

    @Test
    fun con_la_misma_senal_manda_quien_llego_antes() = assertEquals("luis", siguienteAnfitrion(mesaCon("ana", "luis", "eva"))?.id)

    @Test
    fun ni_un_invitado_ni_quien_se_ha_ido_pueden_mandar() {
        val mesa = mesaCon("ana", "luis").conInvitado("abuela").copy(visto = mapOf("ana" to AHORA))
        assertNull(siguienteAnfitrion(mesa))
    }

    @Test
    fun el_mando_se_puede_coger_a_los_cinco_minutos_sin_senal() {
        val mesa = mesaCon("ana", "luis").conInvitado("abuela")
        assertFalse(puedeCogerElMando(mesa, "luis", AHORA + 299_999))
        assertTrue(puedeCogerElMando(mesa, "luis", AHORA + 300_000))
        assertFalse(puedeCogerElMando(mesa, "ana", AHORA + 300_000), "Ya lo tiene")
        assertFalse(puedeCogerElMando(mesa, "abuela", AHORA + 300_000), "No tiene móvil")
        assertFalse(puedeCogerElMando(mesa, "desconocido", AHORA + 300_000))
    }

    @Test
    fun a_la_siguiente_partida_no_pasan_los_que_se_fueron() {
        val mesa = mesaCon("ana", "luis", "eva", estado = Estado.RULETA).conInvitado("abuela").let { it.copy(visto = it.visto - "luis") }
        assertEquals(listOf("ana", "eva", "abuela"), siguenEnLaMesa(mesa).map { it.id })
    }
}
