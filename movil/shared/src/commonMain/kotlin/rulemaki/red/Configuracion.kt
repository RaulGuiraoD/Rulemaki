package rulemaki.red

import kotlin.random.Random
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Datos del proyecto de Firebase (ver servidor/README.md). No son secretos: van dentro de cualquier app.
 * Lo que protege las mesas son las reglas de servidor/reglas.json.
 */
const val DIRECCION_SERVIDOR = "https://rulemaki-default-rtdb.europe-west1.firebasedatabase.app/"
const val CLAVE_API = "AIzaSyCvum-X-wP294V03dkXTW1CUu1iDYfs03c"

const val DIRECCION_ALTA = "https://identitytoolkit.googleapis.com/v1/accounts:signUp"
const val DIRECCION_RENOVAR = "https://securetoken.googleapis.com/v1/token"

/** Azar imprevisible en Android y en el navegador: los identificadores UUID salen del generador seguro del sistema. */
object AzarSeguro : Random() {
    @OptIn(ExperimentalUuidApi::class)
    override fun nextBits(bitCount: Int): Int =
        if (bitCount == 0) 0 else Uuid.random().toLongs { _, bajos -> bajos.toInt() } ushr (32 - bitCount)
}
