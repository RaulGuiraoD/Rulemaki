# Rulemaki

App para contar piezas de sushi entre amigos, de Raúl Guirao. Se la ha pedido su hermano. Gratis, sin anuncios ni cuentas. Un solo código en Kotlin con Compose Multiplatform:

- **Android:** APK firmado, publicado en GitHub Releases como `Rulemaki.apk`. No está en Google Play.
- **iPhone y navegador:** web instalable (PWA) en GitHub Pages: https://raulguiraod.github.io/Rulemaki/

El diseño completo, con el porqué de cada decisión y las fases, está en [`docs/diseno.md`](docs/diseno.md). Léelo antes de tocar nada.

Sigue la forma de trabajar de dos apps suyas: [BinGO](https://github.com/RaulGuiraoD/BinGO) (salas con código, Firebase, estilos) y [MarketList](https://github.com/RaulGuiraoD/MarketList) (guía de uso y página de instalación). Se pueden leer y copiar partes, pero nunca modificar.

## Cómo trabajar con Raúl

- Habla en español, claro y sin jerga innecesaria. Raúl estudia 2º de DAM.
- **Antes de un cambio mediano o grande,** explica el plan en pocas líneas y espera su visto bueno. Lo pequeño y claro, hazlo directamente.
- **Al terminar cada bloque,** resume en corto: qué cambia, qué se ha comprobado, qué no, y qué tiene que hacer él.
- Si algo solo se puede comprobar en un móvil real, dilo y explica qué tiene que mirar.
- Cuando le toque hacer algo a mano, guíalo paso a paso con comandos para Windows.

## Git y publicación

- Trabaja siempre en una rama nueva desde `main` actualizado. Commits pequeños o medianos, en español.
- Puedes subir la rama y abrir el pull request. **Nunca fusiones con `main` ni hagas push a `main`:** lo acepta Raúl.
- El autor de los commits es siempre `Raúl Guirao Díaz <raulguiraodiaz@gmail.com>`. Compruébalo con `git config user.name` y `git config user.email`. No añadas a Claude como autor ni como coautor.
- Al fusionar, GitHub Actions (`.github/workflows/movil.yml`) publica la web en `gh-pages` y, si `versionName` es nueva y está la firma, el APK en Releases.
- La firma (`firma.properties`, `*.jks`) no se sube nunca, ni se pide ni se pega en el chat. En GitHub va en los secretos `FIRMA_BASE64` y `FIRMA_CLAVE`.

## Reglas del código

- Código, textos y nombres en español.
- Las reglas del juego van en `datos/`, separadas de las pantallas y con prueba.
- La seguridad está en `servidor/reglas.json`, no en esconder botones. Si cambia, hay que añadir el caso a `probar_reglas.py` y avisar a Raúl: se publica a mano en la consola de Firebase.
- Las animaciones solo adornan: nunca bloquean botones ni retrasan el contador, y no se envían al servidor.
- Todos los dibujos son propios y se hacen con código. Nada de imágenes de Internet ni personajes de series o marcas.
- **El contador envía el total, nunca "suma una",** y hay un solo envío a la vez. Es lo que evita perder o duplicar piezas: no lo cambies sin pasar `ContadorTest`.
- **Para añadir un sushi o un accesorio** se apunta en `datos/Aspecto.kt`; el compilador señala lo que falta en cada estilo. Los vectoriales miden 100 x 100; los de pixel art, 24 x 24 letras. La cara y los accesorios se colocan con las anclas de cada sushi (`Anclas`, y `CuerpoPixel` en pixel).
- **Para añadir un mantel** se apunta en su estilo, en `Estilos.kt`. Si lleva un dibujo nuevo, va en `Motivo` y se pinta en `Avatar.kt` y en `Pixel.kt`.
- No añadas librerías sin necesidad, y comprueba antes que funcionan en Android y en Kotlin/Wasm.

## Estructura

| Ruta | Qué hay |
|---|---|
| `movil/shared/.../datos/` | La mesa (`Mesa.kt`), las reglas (`Reglas.kt`), la ruleta (`Ruleta.kt`), el contador (`Contador.kt`), los aspectos y lo que recuerda el móvil |
| `movil/shared/.../red/` | La conexión: `Partida.kt` une las pantallas con Firebase; `Configuracion.kt` tiene la dirección y la clave pública |
| `movil/shared/.../ui/` | Pantallas en Compose y estilos (`Estilos.kt`). `App.kt` elige la pantalla según el estado de la mesa. `Sitios.kt` reparte a la gente y los platos alrededor de la mesa redonda. `MesaViva.kt` tiene las animaciones de la mesa y los gestos |
| `movil/shared/.../ui/dibujos/` | Los sushis: `Vectorial.kt` (parte común), `Chibi.kt`, `Anime.kt` y `Pixel.kt` |
| `movil/androidApp/` | Arranque en Android y `Actualizador.kt`, que descarga e instala la versión nueva |
| `movil/webApp/` | Arranque web, `index.html`, `arranque.js` (lo que se pide al navegador) y `sw.js` (guarda la app en el móvil). También `instalar.html` y `guia.html`, con el estilo chibi en `paginas.css` y las capturas en `guia/` |
| `servidor/` | `reglas.json` (seguridad de Firebase) y `probar_reglas.py` |
| `docs/` | Diseño y decisiones |

## Comandos

Desde `movil/`. En Windows, `.\gradlew.bat` en lugar de `./gradlew`.

```
./gradlew :shared:testAndroidHostTest                  # pruebas: pásalas siempre antes de un commit
./gradlew :androidApp:assembleDebug                    # APK de prueba ("Rulemaki prueba", se instala aparte)
./gradlew :webApp:wasmJsBrowserDevelopmentRun          # web en el navegador
./gradlew :webApp:wasmJsBrowserDistribution            # web de producción (la que se publica)
```

La compilación web tarda varios minutos y pide bastante memoria. Hace falta `movil/local.properties` con la ruta del SDK de Android (`sdk.dir=…`); no se sube.

Con las reglas publicadas, desde la raíz: `python servidor/probar_reglas.py`. Usa el Firebase de verdad y borra lo que crea.

Para sacar una versión, sigue `movil/README.md`. El número está solo en `movil/androidApp/build.gradle.kts`.

## Cuidado con

- **Pantalla en blanco en iPhone (iOS 27.2).** `webApp/build.gradle.kts` reescribe las llamadas de Skiko para esquivar un fallo de Safari (WebKit 329421, Compose CMP-10986). Si al actualizar Compose la compilación falla con "Skiko ha cambiado", no quites la comprobación: adapta la expresión.
- **Selección de texto en la web.** `arranque.js` corrige `setBaseAndExtent` porque Compose podía congelar la app al escribir sobre texto seleccionado. No lo quites.
- **Si cambia una pantalla,** repasa su texto y su captura en `guia.html`. El README usa las mismas imágenes de `guia/`.
- **La web no permite código dentro del HTML** (CSP de `index.html`). Todo el JavaScript va en archivos aparte.
- **`sw.js`** calcula su versión con el contenido. `instalar.html`, `guia.html`, `paginas.css` y `guia/` quedan fuera a propósito para que cambiarlas no avise de una versión nueva.
- **El dominio se comparte** con BinGO y MarketList: las claves de `localStorage` y las cachés llevan `rulemaki` delante.
- **Cada función de `Partida.kt` que escribe tiene su regla en `reglas.json`.** El Firebase de las pruebas no aplica las reglas: si cambias qué se envía, cambia también `probar_reglas.py`.
- **Letras que faltan en la web.** Las de la app solo traen el alfabeto latino. Lo que falta, como los emojis, Compose lo baja de Google (`fonts.gstatic.com`, permitido en la CSP) y tarda un momento. No uses signos raros en los textos de la app: así, sin emojis, no se pide nada a Google.
- **Una letra nueva** se recorta al alfabeto latino. La de `letraFuerte` tiene que declarar peso 700 en el archivo o la web la engorda por su cuenta, y su licencia va en `docs/licencias/`.
- **El carrusel** (`ElegirAspecto.kt`) guarda lo elegido por delante de lo que diga la mesa: `Partida` descarta lo que llega con otro envío en marcha y, sin eso, se perderían cambios.
- **Los nombres de `Sushi` y `Accesorio`** viajan a Firebase: no se cambian. Las versiones viejas enseñan el primero de la lista si no conocen uno.
- **Las ventanas** se hacen con `Ventana` (`Componentes.kt`), no con `AlertDialog`: si no, pierden el tamaño de letra del estilo.
- **Los retos de la app** (`Ruleta.kt`) se reconocen por su puesto: los nuevos, al final, y ninguno se borra ni cambia de orden.
- **El APK publicado se llama `Rulemaki.apk`** y la etiqueta de la versión es `v` y el número: el botón «Actualizar» los busca así.
- **Nada de menús ni ventanas sobre la mesa al jugar.** Abiertos o mientras se desvanecen se tragan las pulsaciones de +1. Los gestos van en un panel dentro de la mesa por eso.
- **Nada de `Path` al arrancar.** Las pruebas se ejecutan sin móvil y ahí no existe: créalos al dibujar o con `by lazy`.
- **Si GitHub falla con "Plugin … was not found",** suele ser un corte al descargar: vuelve a lanzar la ejecución antes de tocar nada.
- **Para probar varios jugadores en un ordenador,** sirve la web en puertos distintos de `localhost`: cada puerto es otra persona. Dos pestañas del mismo puerto son la misma.
- **`gh-pages`** es la web publicada. No se toca a mano ni se borra.

## Estado

Las 9 fases terminadas (1.0.0): la app completa, la página de instalación, la guía de uso y el README con los enlaces. Lo que se podría hacer después está en «Ideas para más adelante», en el diseño.

Los tres estilos de la muestra están aprobados por Raúl (23 de diciembre de 2026).
