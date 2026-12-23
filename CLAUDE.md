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
- La firma (`firma.properties`, `*.jks`) no se sube nunca, ni se pide ni se pega en el chat. En GitHub va en los secretos `FIRMA_BASE64` y `FIRMA_CLAVE`.

## Reglas del código

- Código, textos y nombres en español.
- Las reglas del juego van en `datos/`, separadas de las pantallas y con prueba.
- La seguridad está en `servidor/reglas.json`, no en esconder botones. Si cambia, hay que añadir el caso a `probar_reglas.py` y avisar a Raúl: se publica a mano en la consola de Firebase.
- Las animaciones solo adornan: nunca bloquean botones ni retrasan el contador, y no se envían al servidor.
- Todos los dibujos son propios y se hacen con código. Nada de imágenes de Internet ni personajes de series o marcas.
- No añadas librerías sin necesidad, y comprueba antes que funcionan en Android y en Kotlin/Wasm.

## Estado

Fase 0 de 10: diseño aprobado, sin código todavía.
