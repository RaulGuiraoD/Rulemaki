// Guarda la app en el móvil para que abra rápido. Jugar necesita conexión.
// Al compilar, Gradle sustituye los dos valores siguientes (ver webApp/build.gradle.kts).
const VERSION = '__VERSION__';
const ARCHIVOS = ['__ARCHIVOS__'];
const CACHE = 'rulemaki-' + VERSION;

self.addEventListener('install', (evento) => {
    // La versión nueva espera a que se cierre la app o a que se pulse "Actualizar": así no se corta una partida.
    evento.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(ARCHIVOS.map((archivo) => new Request(archivo, { cache: 'reload' })))));
});

self.addEventListener('message', (evento) => {
    if (evento.data === 'actualizar') self.skipWaiting();
});

self.addEventListener('activate', (evento) => {
    evento.waitUntil((async () => {
        // Solo las versiones antiguas de esta app: el dominio puede tener otras webs.
        for (const clave of await caches.keys()) {
            if (clave.startsWith('rulemaki-') && clave !== CACHE) await caches.delete(clave);
        }
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', (evento) => {
    if (evento.request.method !== 'GET' || !evento.request.url.startsWith(self.registration.scope)) return;
    // Al abrir la app se ignora lo que lleve la dirección detrás; las demás páginas (instalar.html) se sirven tal cual.
    const esLaApp = evento.request.mode === 'navigate' && new URL(evento.request.url).pathname === new URL(self.registration.scope).pathname;
    const buscado = esLaApp ? './' : evento.request;
    evento.respondWith(caches.open(CACHE)
        .then((cache) => cache.match(buscado, { ignoreVary: true }))
        .then((guardado) => guardado || fetch(evento.request)));
});
