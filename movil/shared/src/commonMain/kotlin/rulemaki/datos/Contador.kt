package rulemaki.datos

import kotlinx.serialization.Serializable

/**
 * Las piezas de alguien, en el único móvil que las cuenta. La pantalla enseña [total] sin esperar al servidor.
 *
 * Se envía el total y no "suma una": así, repetir un envío que quizá ya había llegado no duplica piezas. Hay un solo
 * envío a la vez, para que no puedan llegar desordenados; lo que se pulsa mientras tanto va junto en el siguiente.
 *
 * Los avisos en directo sobre uno mismo no cambian el total: pueden llegar tarde y traer un número viejo. Lo del servidor
 * solo cuenta al conectar, con [alReconectar].
 */
@Serializable
data class Contador(val total: Int = 0, val pendiente: Boolean = false, val enviando: Int? = null) {
    /** Lo que hay que enviar ahora, o null si no hay nada o ya hay un envío en marcha. */
    val porEnviar: Int? get() = total.takeIf { pendiente && enviando == null }

    fun pulsar(cambio: Int): Contador {
        val nuevo = (total + cambio).coerceIn(0, MAXIMO_PIEZAS)
        return if (nuevo == total) this else copy(total = nuevo, pendiente = true)
    }

    fun alEnviar() = copy(enviando = total)

    fun alConfirmar() = copy(pendiente = total != enviando, enviando = null)

    /** No se sabe si ha llegado. Se volverá a enviar el total. */
    fun alFallar() = copy(enviando = null)

    /** El servidor avisa de lo que tiene. Si no es el total, un envío viejo ha llegado con retraso: se manda otra vez. */
    fun alAvisar(servidor: Int) = if (servidor == total) this else copy(pendiente = true)

    /** Al volver a conectar o abrir la app: lo que quedó sin enviar manda sobre lo que tenga el servidor. */
    fun alReconectar(servidor: Int) = if (pendiente) copy(enviando = null) else Contador(servidor)
}
