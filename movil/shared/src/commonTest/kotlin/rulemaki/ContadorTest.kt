package rulemaki

import rulemaki.datos.Contador
import rulemaki.datos.MAXIMO_PIEZAS
import kotlin.random.Random
import kotlin.test.*

class ContadorTest {
    @Test
    fun suma_al_momento_y_nunca_baja_de_cero() {
        assertEquals(1, Contador().pulsar(1).total)
        assertEquals(0, Contador().pulsar(-1).total)
        assertEquals(MAXIMO_PIEZAS, Contador(MAXIMO_PIEZAS).pulsar(1).total)
        assertNull(Contador().pulsar(-1).porEnviar, "No ha cambiado nada: no hay que enviar")
    }

    @Test
    fun muchas_pulsaciones_seguidas_son_pocos_envios_con_el_ultimo_total() {
        var c = Contador().pulsar(1)
        assertEquals(1, c.porEnviar)
        c = c.alEnviar()
        repeat(9) { c = c.pulsar(1) }
        assertNull(c.porEnviar, "Hay un envío en marcha: se espera")
        c = c.alConfirmar()
        assertEquals(10, c.porEnviar)
        c = c.alEnviar().alConfirmar()
        assertNull(c.porEnviar)
        assertFalse(c.pendiente)
    }

    @Test
    fun si_falla_se_vuelve_a_enviar_el_total() {
        val c = Contador(4).pulsar(1).alEnviar().pulsar(1).alFallar()
        assertEquals(6, c.porEnviar)
    }

    @Test
    fun sumar_y_restar_durante_un_envio_puede_dejarlo_como_estaba() {
        assertNull(Contador(4).pulsar(1).alEnviar().pulsar(1).pulsar(-1).alConfirmar().porEnviar)
    }

    @Test
    fun al_reconectar_mandan_las_piezas_sin_enviar() {
        assertEquals(6, Contador(5).pulsar(1).alReconectar(3).total)
        assertEquals(6, Contador(5).pulsar(1).alEnviar().alReconectar(3).porEnviar, "El envío a medias se repite")
        assertEquals(8, Contador(5).alReconectar(8).total, "Sin nada pendiente vale lo del servidor")
    }

    @Test
    fun un_aviso_viejo_no_cambia_el_numero_y_se_corrige_el_servidor() {
        val c = Contador(8).alAvisar(5)
        assertEquals(8, c.total)
        assertEquals(8, c.porEnviar)
        assertNull(Contador(8).alAvisar(8).porEnviar)
    }

    /** Un servidor con mala cobertura: unas veces no llega el envío y otras llega, pero se pierde la respuesta. */
    @Test
    fun con_mala_cobertura_no_se_pierden_ni_se_duplican_piezas() = repeat(300) { semilla ->
        val azar = Random(semilla)
        var servidor = 0
        var esperado = 0
        var c = Contador()
        var enCamino: Int? = null
        fun avanzar(fallos: Boolean) {
            val valor = enCamino
            if (valor == null) {
                enCamino = c.porEnviar
                if (enCamino != null) c = c.alEnviar()
                return
            }
            enCamino = null
            when (if (fallos) azar.nextInt(4) else 3) {
                0 -> c = c.alFallar()
                1 -> { servidor = valor; c = c.alFallar() }
                2 -> { servidor = valor; c = c.alReconectar(servidor) } // Se cierra la app antes de saberlo.
                else -> { servidor = valor; c = c.alConfirmar() }
            }
        }
        repeat(200) {
            if (azar.nextInt(3) > 0) {
                val cambio = if (azar.nextInt(4) == 0) -1 else 1
                esperado = (esperado + cambio).coerceAtLeast(0)
                c = c.pulsar(cambio)
                assertEquals(esperado, c.total, "El número de la pantalla no espera al servidor")
            }
            avanzar(fallos = true)
        }
        repeat(6) { avanzar(fallos = false) }
        assertEquals(esperado, servidor, "Semilla $semilla")
        assertFalse(c.pendiente)
    }
}
