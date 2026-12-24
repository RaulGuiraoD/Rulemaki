<p align="center">
  <a href="https://raulguiraod.github.io/Rulemaki/instalar.html"><img src="movil/webApp/src/wasmJsMain/resources/guia/portada.jpg" width="760" alt="Rulemaki. Cuenta tus piezas de sushi entre amigos. Quien menos coma, se lleva el reto."></a>
</p>

<p align="center">
  <a href="https://github.com/RaulGuiraoD/Rulemaki/releases/latest"><img src="https://img.shields.io/github/v/release/RaulGuiraoD/Rulemaki?label=versi%C3%B3n&color=c93f4b" alt="Última versión"></a>
  <a href="https://github.com/RaulGuiraoD/Rulemaki/actions/workflows/movil.yml"><img src="https://github.com/RaulGuiraoD/Rulemaki/actions/workflows/movil.yml/badge.svg?branch=main" alt="Estado de la compilación"></a>
</p>

App para contar las piezas de sushi que se come cada uno en una cena. Todos lo ven en directo en una mesa virtual y, al acabar, quien menos ha comido gira una ruleta y se lleva un reto. Gratis, sin registro y sin anuncios.

## Descárgala

| | |
|---|---|
| **Android** (8 o posterior) | [**Descargar el APK**](https://github.com/RaulGuiraoD/Rulemaki/releases/latest/download/Rulemaki.apk) |
| **iPhone** (iOS 18.2 o posterior) | [**Abrir en Safari**](https://raulguiraod.github.io/Rulemaki/) y elegir Compartir > Añadir a pantalla de inicio |
| **Ordenador** | [**Abrir en el navegador**](https://raulguiraod.github.io/Rulemaki/) |
| **Cómo se instala** | [**Página de instalación**](https://raulguiraod.github.io/Rulemaki/instalar.html), con los pasos para cada móvil |
| **Cómo se juega** | [**Guía de uso**](https://raulguiraod.github.io/Rulemaki/guia.html), con capturas |

Para invitar a alguien, envíale la página de instalación: `https://raulguiraod.github.io/Rulemaki/instalar.html`

<p align="center">
  <img src="movil/webApp/src/wasmJsMain/resources/guia/mesa.webp" width="230" alt="Mesa redonda en estilo chibi, con siete sushis y sus piezas">
  <img src="movil/webApp/src/wasmJsMain/resources/guia/mesa-pixel.webp" width="230" alt="La misma mesa en estilo pixel">
  <img src="movil/webApp/src/wasmJsMain/resources/guia/mesa-anime.webp" width="230" alt="La misma mesa en estilo anime">
</p>

## Cómo se juega

1. Una persona crea la mesa y pasa el código. Caben 12, y se puede apuntar a quien no tiene móvil.
2. Cada uno escribe, si quiere, hasta 5 retos secretos. La app trae otros 24, que se pueden quitar.
3. Con cada pieza se toca **+1**. Sin conexión se sigue contando y se envía al volver.
4. Cuando todos terminan, sale la clasificación y quien menos ha comido gira la ruleta.

Cada persona es un sushi: hay 14, con 8 accesorios, tres estilos de dibujo y tres manteles por estilo. En Android, las versiones nuevas se instalan desde la propia app.

## Cómo está hecha

| Parte | Tecnología |
|---|---|
| Lenguaje e interfaz | Kotlin y Compose Multiplatform, con un solo código |
| Android | APK firmado, en [Releases](https://github.com/RaulGuiraoD/Rulemaki/releases) |
| iPhone y navegador | Kotlin/Wasm, como web instalable en GitHub Pages |
| Mesas en directo | Firebase Realtime Database, con identidad anónima |
| Publicación | GitHub Actions: pruebas, compilación, web y APK |

- **Contar no falla.** Cada móvil envía su total, no «suma una», así que un corte no pierde ni duplica piezas.
- **La seguridad está en el servidor.** Las reglas de Firebase impiden tocar las piezas de otro o leer sus retos antes de tiempo, y un programa lo comprueba.
- **Los dibujos se hacen con código.** No hay ni una imagen de sushi dentro de la app.

| Carpeta | Contenido |
|---|---|
| [`movil/`](movil) | La app y las páginas web. Cómo compilarla y publicarla, en su [README](movil/README.md) |
| [`servidor/`](servidor) | Reglas de seguridad de Firebase y su comprobación |
| [`docs/`](docs) | [Diseño](docs/diseno.md), con el porqué de cada decisión, y licencias |

## Autor

Raúl Guirao Díaz, [@RaulGuiraoD](https://github.com/RaulGuiraoD)

Letras, con licencia SIL OFL 1.1 ([textos completos](docs/licencias)): [Mochiy Pop One](https://github.com/fontdasu/Mochiypop), [Jersey 10](https://github.com/scfried/soft-type-jersey), [Dela Gothic One](https://github.com/syakuzen/DelaGothic) y [RocknRoll One](https://github.com/fontworks-fonts/RocknRoll), recortadas al alfabeto latino.
