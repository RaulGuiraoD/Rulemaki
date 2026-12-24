package rulemaki.ui

import androidx.compose.ui.graphics.Color

/** Qué se dibuja sobre la mesa, con el color [Mantel.adorno]. */
enum class Motivo { LISO, CUADROS, LUNARES, OLAS, TATAMI }

/** Lo que cubre la mesa. Cada estilo tiene los suyos. [sobre] es el color del texto: se tiene que leer también encima del adorno. */
class Mantel(
    val id: String,
    val nombre: String,
    val color: Color,
    val canto: Color,
    val sobre: Color,
    val motivo: Motivo = Motivo.LISO,
    val adorno: Color = color,
)
