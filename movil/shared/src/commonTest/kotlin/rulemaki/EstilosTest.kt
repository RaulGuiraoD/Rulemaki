package rulemaki

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import rulemaki.ui.estiloDe
import rulemaki.ui.estilos
import rulemaki.ui.mantelDe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EstilosTest {
    private fun contraste(a: Color, b: Color): Float {
        val (claro, oscuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (claro + 0.05f) / (oscuro + 0.05f)
    }

    @Test
    fun los_textos_se_leen_bien_en_todos_los_estilos() = estilos.forEach { e ->
        val parejas = mapOf(
            "sobreFondo" to (e.sobreFondo to e.fondo), "sobreFondo abajo" to (e.sobreFondo to e.fondoAbajo),
            "sobreFondoSuave" to (e.sobreFondoSuave to e.fondo), "sobreFondoSuave abajo" to (e.sobreFondoSuave to e.fondoAbajo),
            "titulo" to (e.titulo to e.fondo), "texto" to (e.texto to e.panel), "textoSuave" to (e.textoSuave to e.panel),
            "texto en hueco" to (e.texto to e.hueco), "principal" to (e.sobrePrincipal to e.principal),
        ) + e.manteles.flatMap { listOf("mantel ${it.nombre}" to (it.sobre to it.color), "adorno de ${it.nombre}" to (it.sobre to it.adorno)) }
        parejas.forEach { (nombre, colores) ->
            val valor = contraste(colores.first, colores.second)
            assertTrue(valor >= 4.5f, "${e.nombre}: $nombre tiene un contraste de $valor")
        }
    }

    @Test
    fun los_estilos_no_se_repiten_y_uno_desconocido_no_rompe_nada() {
        assertEquals(estilos.size, estilos.map { it.id }.toSet().size)
        assertEquals(estilos.first(), estiloDe("no existe"))
        estilos.forEach { e ->
            assertEquals(3, e.manteles.map { it.id }.toSet().size)
            assertEquals(e.manteles.first(), mantelDe(e, null))
        }
    }
}
