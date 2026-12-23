@file:OptIn(ExperimentalWasmJsInterop::class)

package rulemaki.red

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private fun pedirJs(metodo: String, url: String, cuerpo: String?, alResponder: (Int, String) -> Unit): Unit = js(
    """{
        const opciones = { method: metodo, cache: 'no-store', signal: AbortSignal.timeout(15000) };
        if (cuerpo !== null && cuerpo !== undefined) {
            opciones.body = cuerpo;
            opciones.headers = { 'Content-Type': 'application/json' };
        }
        fetch(url, opciones)
            .then(async (respuesta) => alResponder(respuesta.status, await respuesta.text()))
            .catch((error) => alResponder(0, String(error)));
    }""",
)

/**
 * Abre la conexión y devuelve una función que la cierra. También la da por cortada al volver a la app tras un rato
 * fuera o al recuperar la cobertura: el iPhone congela las webs en segundo plano y la conexión se queda muerta.
 */
private fun escucharJs(url: String, alAvisar: (String, String) -> Unit, alCortarse: () -> Unit): () -> Unit = js(
    """{
        const fuente = new EventSource(url);
        for (const tipo of ['put', 'patch', 'keep-alive', 'cancel', 'auth_revoked']) {
            fuente.addEventListener(tipo, (evento) => alAvisar(tipo, evento.data));
        }
        let oculta = 0;
        const alCambiar = () => {
            if (document.visibilityState === 'hidden') oculta = Date.now();
            else if (oculta && Date.now() - oculta > 5000) alCortarse();
        };
        fuente.onerror = () => alCortarse();
        document.addEventListener('visibilitychange', alCambiar);
        window.addEventListener('online', alCortarse);
        window.addEventListener('offline', alCortarse);
        return () => {
            fuente.close();
            document.removeEventListener('visibilitychange', alCambiar);
            window.removeEventListener('online', alCortarse);
            window.removeEventListener('offline', alCortarse);
        };
    }""",
)

class TransporteWeb : Transporte {
    override suspend fun pedir(metodo: String, url: String, cuerpo: String?): String = suspendCancellableCoroutine { espera ->
        pedirJs(metodo, url, cuerpo) { estado, texto ->
            if (espera.isActive) {
                if (estado in 200..299) espera.resume(texto)
                else espera.resumeWithException(ErrorDeRed("Respuesta $estado", rechazado = estado in 400..499))
            }
        }
    }

    override fun escuchar(url: String): Flow<Aviso> = callbackFlow {
        val cerrar = escucharJs(url, { tipo, datos -> trySend(Aviso(tipo, datos)) }, { close(ErrorDeRed("Conexión cortada")) })
        awaitClose { cerrar() }
    }.buffer(Channel.UNLIMITED)
}
