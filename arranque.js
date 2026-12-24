// Lo que la app necesita del navegador. Va en un archivo aparte porque la web no permite código dentro del HTML.

function falloAlAbrir() {
    if (document.getElementById('carga')) {
        document.getElementById('carga-texto').textContent =
            'No se ha podido abrir. Actualiza el sistema y el navegador (en iPhone, iOS 18.2 o posterior) y vuelve a intentarlo.';
    }
}
window.addEventListener('error', falloAlAbrir);
window.addEventListener('unhandledrejection', falloAlAbrir);

let bloqueo = null;
let encendida = false;
async function pedirBloqueo() {
    if (!encendida || bloqueo || document.visibilityState !== 'visible') return;
    try {
        bloqueo = await navigator.wakeLock?.request('screen') ?? null;
        bloqueo?.addEventListener('release', () => { bloqueo = null; });
    } catch { /* Con poca batería el móvil puede negarse. Se juega igual. */ }
}
document.addEventListener('visibilitychange', pedirBloqueo);

window.navegador = {
    // El código que va detrás de # en los enlaces compartidos. Se quita de la dirección para que recargar no lo repita.
    codigoDelEnlace() {
        const codigo = location.hash.slice(1, 20);
        if (codigo) history.replaceState(null, '', location.pathname + location.search);
        return codigo;
    },
    // Menú de compartir del móvil. En un ordenador sin él, copia el texto.
    compartir(texto) {
        const copiar = () => navigator.clipboard?.writeText(texto).then(() => alert('Copiado. Ya puedes pegarlo en un mensaje.'));
        if (navigator.share) navigator.share({ text: texto }).catch((error) => { if (error.name !== 'AbortError') copiar(); });
        else copiar();
    },
    // Colores del estilo elegido en la barra del navegador y en los bordes de la pantalla.
    pintarFondo(arriba, abajo) {
        document.querySelector('meta[name="theme-color"]').content = arriba;
        document.documentElement.style.background = arriba;
        document.body.style.background = abajo;
    },
    // Evita que la pantalla se apague durante la partida.
    mantenerEncendida(valor) {
        encendida = valor;
        if (valor) pedirBloqueo();
        else bloqueo?.release();
    },
};

// Lo que la app necesita saber de las versiones. Lo usa Main.kt.
window.versiones = { instalada: document.documentElement.dataset.version, hayNueva: false, alHaberNueva: null, actualizar: () => location.reload() };
if ('serviceWorker' in navigator && location.hostname !== 'localhost') {
    const servicio = navigator.serviceWorker;
    const avisar = () => { versiones.hayNueva = true; versiones.alHaberNueva?.(); };
    servicio.register('sw.js').then((registro) => {
        versiones.actualizar = () => {
            if (!registro.waiting) return location.reload();
            // Se recarga al activarse la nueva, y solo si se ha pedido: otra pestaña puede estar en una partida.
            servicio.addEventListener('controllerchange', () => location.reload(), { once: true });
            registro.waiting.postMessage('actualizar');
            setTimeout(() => location.reload(), 5000); // Por si el navegador no avisa del cambio.
        };
        if (registro.waiting && servicio.controller) avisar();
        registro.addEventListener('updatefound', () => {
            const nuevo = registro.installing;
            // Sin controlador es la primera visita, no una actualización.
            nuevo.addEventListener('statechange', () => { if (nuevo.state === 'installed' && servicio.controller) avisar(); });
        });
        // En el iPhone la app puede pasar días abierta: se mira al volver a ella, como mucho cada 10 minutos.
        let ultima = Date.now();
        document.addEventListener('visibilitychange', () => {
            if (document.visibilityState !== 'visible' || Date.now() - ultima < 600000) return;
            ultima = Date.now();
            registro.update().catch(() => {});
        });
    }).catch(() => {}); // Si el navegador no deja guardar la app (por ejemplo, en modo privado), se juega igual.
}

// Al escribir encima de un texto seleccionado, Compose puede pedir una selección más larga que el texto
// que queda. El navegador da error y la app se congela, así que se recorta al largo real.
const seleccionar = Selection.prototype.setBaseAndExtent;
const largo = (nodo) => nodo.nodeType === Node.TEXT_NODE ? nodo.length : nodo.childNodes.length;
const dentro = (nodo, posicion) => nodo ? Math.min(posicion, largo(nodo)) : posicion;
Selection.prototype.setBaseAndExtent = function (nodo, inicio, otroNodo, fin) {
    return seleccionar.call(this, nodo, dentro(nodo, inicio), otroNodo, dentro(otroNodo, fin));
};

// Abrir otro enlace con la app ya abierta solo cambia lo que va detrás de #, y eso no recarga la página.
window.addEventListener('hashchange', () => { if (location.hash.length > 1) location.reload(); });
