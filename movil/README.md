# Rulemaki móvil

Un solo código en Kotlin con Compose Multiplatform para Android (APK) y para iPhone y navegador (web instalable).

| Carpeta | Contenido |
|---|---|
| `shared` | Reglas (`datos`) y pantallas (`ui`), comunes a todo |
| `androidApp` | Arranque en Android |
| `webApp` | Arranque en el navegador, icono, página de instalación y guía de uso |

## Probarla

Hace falta Android Studio actualizado. Se abre la carpeta `movil`, no la raíz del repositorio, y se ejecuta `androidApp`.

Desde la terminal, dentro de `movil` (en Windows, `.\gradlew.bat` en lugar de `./gradlew`):

```
./gradlew :shared:testAndroidHostTest          # pruebas
./gradlew :androidApp:assembleDebug            # APK
./gradlew :webApp:wasmJsBrowserDevelopmentRun  # versión web en el navegador
```

`androidApp:assembleDebug` genera "Rulemaki prueba", que se instala junto a la definitiva sin tocar sus datos.

## Firma del APK

Se crea una sola vez, dentro de `movil`. Guarda una copia del archivo y de la clave en un sitio seguro: sin ellos, nadie podría actualizar la app. En la clave usa solo letras y números: otros signos pueden fallar al compilar.

```
keytool -genkeypair -keystore rulemaki.jks -alias rulemaki -keyalg RSA -keysize 4096 -validity 10000
```

En GitHub, en **Settings > Secrets and variables > Actions**, hacen falta dos secretos:

| Secreto | Valor |
|---|---|
| `FIRMA_BASE64` | El archivo `rulemaki.jks` en base64 |
| `FIRMA_CLAVE` | Su clave |

También se pueden guardar desde PowerShell, dentro de `movil`. El segundo pide la clave sin mostrarla:

```
gh secret set FIRMA_BASE64 --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\rulemaki.jks")))
gh secret set FIRMA_CLAVE
```

`*.jks` y `firma.properties` están en `.gitignore`. No los subas nunca. Mientras falten los secretos se publica la web, pero no el APK.

## Publicar una versión

1. En una rama, sube `versionCode` y `versionName` en `androidApp/build.gradle.kts` y cuenta los cambios en `NOVEDADES.md`.
2. Abre un pull request hacia `main`. GitHub pasa las pruebas y compila.
3. Si ha cambiado `servidor/reglas.json`, publícalo en Firebase **antes** de fusionar ([cómo](../servidor/README.md#publicar-las-reglas)).
4. Al fusionarlo se publican solos la web y el APK firmado, en Releases. Todos los móviles ven un aviso en Inicio con el botón «Actualizar»: en Android descarga el APK y abre el instalador, y en la web recarga la app.

Si cambia alguna pantalla, actualiza también su texto y su captura en `webApp/src/wasmJsMain/resources/guia.html`.

El APK tiene que llamarse `Rulemaki.apk` y llevar la firma definitiva, o los móviles no podrán instalarlo.

## Créditos

Letras, con licencia SIL OFL 1.1 ([textos completos](../docs/licencias)): [Mochiy Pop One](https://github.com/fontdasu/Mochiypop) (chibi), [Jersey 10](https://github.com/scfried/soft-type-jersey) (pixel), y [Dela Gothic One](https://github.com/syakuzen/DelaGothic) y [RocknRoll One](https://github.com/fontworks-fonts/RocknRoll) (anime). Están recortadas al alfabeto latino.
