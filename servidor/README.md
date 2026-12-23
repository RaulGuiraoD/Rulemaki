# Servidor de las mesas

Es una base de datos de Firebase (Realtime Database, plan gratuito Spark). No hay programa propio que mantener: los móviles hablan con ella directamente y [`reglas.json`](reglas.json) dice qué puede hacer cada uno.

## Crearlo

1. Entra en [console.firebase.google.com](https://console.firebase.google.com) y crea un proyecto separado de los de otras apps. Google Analytics no hace falta.
2. En **Authentication**, pulsa **Comenzar** y, en **Método de acceso**, activa **Anónimo**. No actives ningún otro.
3. En **Realtime Database**, pulsa **Crear base de datos**. Elige **Bélgica (europe-west1)** y el **modo bloqueado**.
4. Copia dos datos en [`Configuracion.kt`](../movil/shared/src/commonMain/kotlin/rulemaki/red/Configuracion.kt): la dirección de la pestaña **Datos** y la **clave de API web**, que está en **Configuración del proyecto > General**.
5. Publica las reglas, como se explica abajo.

Los dos datos van dentro de la app y no son secretos: por eso pueden estar en GitHub. Lo que nunca se sube es una **cuenta de servicio** (un archivo `.json` con `private_key`). Esta app no la necesita.

## Publicar las reglas

Hay que hacerlo la primera vez y siempre que cambie `reglas.json`. GitHub no lo hace.

1. Copia el archivo entero. Desde la carpeta del proyecto, en PowerShell: `Get-Content servidor\reglas.json -Raw -Encoding UTF8 | Set-Clipboard`
2. En la consola de Firebase, entra en **Realtime Database > Reglas**, borra lo que hay, pega y pulsa **Publicar**.
3. Comprueba que funcionan: `python servidor/probar_reglas.py`. Tarda medio minuto y tiene que acabar en «Todo correcto».

## Qué protege las mesas

- Cada móvil tiene una identidad anónima. No se guarda ningún correo ni contraseña.
- Hace falta el código para ver una mesa. Nadie puede ver la lista de mesas.
- Cada uno solo cambia su nombre, su aspecto, sus piezas, sus retos y sus gestos.
- El anfitrión, además, lleva a los invitados, quita jugadores, da a alguien por terminado, elige qué retos de la app pueden salir y empieza la partida. No puede cambiar las piezas de quien tiene móvil.
- Los retos de los demás no se pueden leer hasta que se abre la ruleta.
- El recuento solo se cierra si todos terminaron hace 10 segundos, y cada perdedor gira una vez.
- No caben más de 12: hay 12 sitios numerados y cada persona ocupa uno.
- A las 24 horas la mesa deja de poder leerse.

Los límites conocidos están en [el diseño](../docs/diseno.md#seguridad).

## Mantenimiento

- Sin tarjeta asociada no puede haber cargos: si se pasa el límite gratuito, deja de responder hasta que se renueva.
- Una mesa caducada la borra el primer móvil que la recuerde. Si no vuelve ninguno, sus datos se quedan guardados aunque nadie pueda leerlos. Para borrarlos: pestaña **Datos**, `mesas` y `retos`.
