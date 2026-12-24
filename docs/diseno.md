# Rulemaki: diseño

Diseño del 23 de diciembre de 2026, aprobado por Raúl.

## Qué se quiere y por qué

En una cena de sushi, cada uno cuenta en su móvil las piezas que come y todos lo ven en directo en una mesa virtual. Al acabar, quien menos ha comido se lleva un reto al azar de una ruleta. Es un encargo del hermano de Raúl, para jugar entre amigos.

**Se busca**

- Contar sin pensar: un botón grande que responde al momento, aunque falle la cobertura.
- Una mesa divertida y viva, con personajes, gestos y piques.
- Que entre cualquiera: sin cuentas, sin anuncios y sin coste.

**Queda fuera de la 1.0**

- Google Play y App Store.
- Sonido.
- Las ideas del final de este documento.

**Sería un fracaso si** se perdieran o duplicaran piezas, si alguien pudiera leer los retos antes de tiempo, si dos móviles vieran un resultado distinto en la ruleta o si las animaciones estorbaran al contar.

## Opciones valoradas

| Opción | A favor | En contra |
|---|---|---|
| **Kotlin para Android y web, con Firebase (elegida)** | Un solo código, sin coste y sin servidor propio. Ya probada en MarketList y BinGO | La versión web de Compose está en beta |
| Servidor propio | Haría él el sorteo y los cierres | Hay que pagarlo y mantenerlo |
| Wifi local | Sin Internet | No funciona desde la web del iPhone |

## Cómo se juega

1. **Inicio.** Nombre, sushi, accesorio y estilo. Se recuerdan en el móvil. Después, crear mesa o unirse con un código de 6 caracteres.
2. **Sala de espera.** Código grande, botón de compartir y jugadores sentados. De 2 a 12 personas. El anfitrión puede añadir invitados sin móvil y elegir qué retos de la app pueden salir.
3. **Retos.** Al empezar, cada uno escribe de 0 a 5 retos. Nadie espera a nadie: al pulsar «Listo» se pasa a la mesa.
4. **Mesa.** Redonda, con los sushis sentados alrededor y botones grandes de +1 y –1. Todos ven en directo lo que suma y resta cada uno.
5. **He terminado.** Esa persona deja de comer y los demás siguen. Puede volver mientras no se cierre el recuento.
6. **Cierre.** Cuando todos han terminado hay una cuenta atrás de 10 segundos. Si alguien vuelve a comer, se cancela.
7. **Clasificación.** Podio y lista completa.
8. **Ruleta.** Gira quien menos ha comido. Con empate, cada uno gira la suya.
9. **Jugar otra vez.** Misma mesa y jugadores, contadores a cero y retos nuevos.

### Reglas

- El contador va de 0 a 999.
- Pierden todos los que tengan el número más bajo, aunque sea 0 y aunque estén todos empatados.
- Los nombres tienen hasta 14 letras y no se repiten en la mesa. Los retos, hasta 100.
- En la ruleta entran los retos escritos y los de la app que haya dejado el anfitrión. Al principio están los 24, y su móvil recuerda los que quitó. Si no queda ninguno, no hay ruleta y decide la mesa.
- Una mesa caduca a las 24 horas.

**Casos menos evidentes**

- **Salir a mitad de partida** cuenta como haber terminado: la persona sigue en la clasificación con sus piezas. Si desapareciera, salir sería la forma de librarse del reto. A la partida siguiente ya no pasa. En la sala de espera, salir sí libera el sitio.
- **Quien llega tarde** empieza en 0 y compite como los demás. Si ya había comido, suma sus piezas.
- **Con la clasificación en pantalla** no se puede entrar: hay que esperar a la siguiente partida.
- **El anfitrión toca a alguien** en la mesa para darlo por terminado, quitarlo (por ejemplo, si ha entrado dos veces) o pasarle el mando. Quitar pide confirmación, porque se pierden sus piezas y sus retos.
- **La mesa redonda** se ve en cada móvil desde el sitio de su dueño, que siempre está abajo. Los sushis son tan grandes como quepan sin taparse. En el centro, lo que lleváis entre todos y la cuenta atrás. Contar es lo principal: los botones no se mueven.
- **Invitados sin móvil:** el anfitrión cuenta por ellos con una fila de botones por persona, encima de los suyos. También gira su ruleta. No escriben retos.
- **El mando:** si el anfitrión sale, pasa a la persona con móvil que haya dado señal más recientemente. Si lleva 5 minutos sin señal, a los demás les sale un aviso para cogerlo. No vuelve solo al anterior, pero se puede pasar a otra persona.
- **Si se va la última persona con móvil,** la mesa se borra.
- **Retos en un empate:** no se repite el mismo mientras queden otros. No se enseña quién escribió cada uno.
- **Ruleta con muchos retos:** pueden ser hasta 60 y no se leerían. Se sortea entre todos, pero se dibujan 12 como mucho, con el elegido entre ellos.
- **Estados del sushi:** contento hasta 11 piezas, lleno desde 12, a punto de explotar desde 24 y dormido al terminar. Un plato cada 5 piezas.

## Cómo se construye

La estructura es la de BinGO:

- `movil/shared`: reglas (`datos`), conexión (`red`) y pantallas (`ui`), comunes a Android y web.
- `movil/androidApp` y `movil/webApp`: lo mínimo para arrancar en cada sitio.
- `servidor`: reglas de seguridad de Firebase y su comprobación.

De BinGO se reutilizan el transporte (REST y avisos en directo), la identidad anónima, los códigos, el azar seguro, el uso sin conexión de la web, la política de contenido (CSP) y la publicación con GitHub Actions. De MarketList, la guía de uso y la forma del `CLAUDE.md`.

### Datos

```
mesas/<código>/
  info/       version, anfitrion, creadaEn, partida, estado, minimo, quitados
  asientos/   <s0 a s11>: id de quien se sienta
  jugadores/  <id>: nombre, sushi, accesorio, asiento, entrada, aMano
  visto/      <id>: última señal de ese móvil
  marcador/   <id>: piezas, listo, terminado (hora)
  gestos/     <id>: tipo, momento
  ruleta/     <id>: autor, reto, texto, momento
retos/<código>/<id>/  partida, r1 … r5
```

`quitados` son los retos de la app que no salen (`s1,s7`). Se reconocen por su puesto en la lista de `Ruleta.kt`, así que los nuevos se añaden al final.

`estado` pasa por `espera`, `jugando`, `clasificacion` y `ruleta`.

**Por qué los retos van aparte.** En Firebase, quien puede leer una carpeta puede leer todo lo que hay dentro. Como la mesa se lee entera, unos retos guardados en ella los vería cualquiera aunque la app no los enseñara.

**Por qué hay asientos numerados.** Las reglas de Firebase no saben contar ni recorrer una lista. Con 12 asientos fijos, el servidor sí puede impedir que entre el número 13 y comprobar uno por uno que todos han terminado.

### Contar sin perder ni duplicar

- Cada contador lo escribe un solo móvil: el de su dueño, o el del anfitrión si es un invitado.
- El móvil suma al instante, lo guarda y envía el **total**, no «súmame uno». Repetir un envío que quizá ya había llegado no cambia nada.
- Si se pulsa muy deprisa hay un solo envío a la vez, con el último total. Los demás ven «+3» en lugar de tres avisos.
- Si un envío viejo llega con retraso y pisa al nuevo, el móvil lo ve en el aviso del servidor y manda otra vez el total. Los avisos nunca cambian el número de tu propia pantalla.
- Sin conexión se sigue contando. Al volver, se envía el total pendiente.
- Si el anfitrión da por terminado a alguien que estaba sin cobertura, las piezas pendientes no se pierden: se envían si pulsa «Volver a comer» antes del cierre.

### Cierre del recuento

No hay un programa en el servidor que cierre la partida. Lo pide cualquier móvil de la mesa, y Firebase solo lo acepta si todos los asientos ocupados terminaron hace 10 segundos o más. Si están todos apagados, se cierra cuando alguien vuelve a abrir la app.

### Ruleta

El móvil de quien gira elige con el azar seguro del sistema y guarda el resultado. El servidor solo admite uno por persona y no deja cambiarlo. Los demás reciben ese resultado y cada móvil dibuja el mismo giro: el orden de los retos y el punto donde se para salen de la hora del giro, sin enviar nada más. Quien entra con el giro acabado ve directamente el reto.

### Señal de los móviles

Cada móvil apunta la hora del servidor una vez por minuto mientras la app está a la vista. Sirve para saber si el anfitrión sigue ahí y quién está ausente. Con el móvil bloqueado no hay señal. A los 2 minutos y medio se le da por ausente y el anfitrión puede girar por esa persona. Quien sale de la mesa borra su señal.

### Versiones nuevas

El aviso sale solo en Inicio, para no molestar en una partida.

- **Android** pregunta a GitHub cuál es la última versión al abrir la app, como mucho cada 10 minutos. El botón descarga el APK, comprueba que es Rulemaki y la versión anunciada, y abre el instalador. Android siempre pide confirmar y solo acepta la misma firma.
- **La web** se descarga sola la versión nueva y espera. El botón la activa y recarga; si no se pulsa, se usa al cerrar y volver a abrir.

### Compartir

Se envía un enlace con el código detrás de `#`, que rellena la casilla al abrirlo, y el código escrito. Lo que va detrás de `#` no llega al servidor de la web. El enlace abre siempre la web, también en un Android con la app instalada: en ese caso se escribe el código en la app.

## Dibujos

Todo se dibuja con código, sin imágenes de Internet ni personajes ajenos.

- **Capas:** cuerpo, cara y accesorio, por separado. Cada sushi indica dónde van la cara, el gorro, la cinta y la pajarita, así que las combinaciones salen solas.
- **La cara** depende del estado y del gesto, no del sushi.
- **Chibi y anime** se dibujan con formas vectoriales. **Pixel art,** con cuadrículas de letras y una paleta, sin suavizar.
- **Cada estilo** reúne sushis, caras, accesorios, fondo, manteles, platos, ruleta, letra y colores.
- **Para añadir un sushi** se crea su cuerpo en cada estilo y se apunta en la lista. Una prueba comprueba que no falte ninguno en ningún estilo.

Sushis: nigiri de salmón, nigiri de atún, gamba, tamago, anguila, pulpo, maki de pepino, california roll, uramaki de salmón, temaki, gunkan de ikura, onigiri, inari y dragon roll.

Accesorios: ninguno, gorro de chef, cinta japonesa, gafas, gafas de sol, corona, pajarita, flor y bigote.

**Letras:** Mochiy Pop One en chibi, Jersey 10 en pixel, y Dela Gothic One con RocknRoll One en anime. Cada estilo ajusta su tamaño para que se lean igual. Van dentro de la app, recortadas al alfabeto latino.

El estilo y el mantel se quedan en cada móvil. El sushi y el accesorio se comparten.

**Manteles:** tres por estilo, y cada estilo recuerda el suyo. Chibi: madera, cuadros y lunares. Pixel: madera, tablero y noche. Anime: madera, olas y tatami. Son un color y un dibujo encima; una prueba comprueba que el texto se lea sobre los dos.

**Carrusel:** el sushi y el accesorio del centro son los tuyos. Se envían al pararse, no al pasar por ellos, y lo elegido espera si hay otro envío en marcha. Con ratón no se puede arrastrar, por eso hay flechas y también vale tocar otro.

## La mesa

- Tu sushi va abajo, más grande, junto a los botones. Los demás, alrededor.
- La pieza vuela del centro de la mesa al sushi, mastica y sale el +1. Los platos se apilan delante de cada uno, sin tapar a nadie ni el total.
- Gestos: «¿Ya está?», «Voy a por ti», reír, sudar y aplaudir. El servidor no admite más de uno cada 2 segundos por persona, y el nuevo sustituye al anterior. Salen al tocar tu sushi, en un panel dentro de la mesa: un menú normal se traga la siguiente pulsación, y +1 tiene que funcionar siempre.
- En «Estilo» se pueden quitar las animaciones y, en Android, la vibración. Los sushis se mueven a unas 20 imágenes por segundo para gastar menos batería.
- **Las animaciones se deducen** comparando la mesa de antes con la de ahora, como en BinGO. Por el servidor solo pasan el total y el gesto.
- **Nunca bloquean.** El número cambia al pulsar. Si llega otra pieza a mitad de un vuelo, no hace cola.
- Se pueden quitar. Al entrar en una mesa empezada no se repite lo que ya ha pasado.
- La pantalla no se apaga en la mesa.

## Seguridad

- **Identidad anónima** de Firebase. No se piden correo ni contraseña.
- **Cada uno** solo cambia su nombre, su aspecto, su contador, sus retos y sus gestos.
- **El anfitrión,** además, los invitados, quién ha terminado, el inicio y la partida nueva. No puede cambiar el contador de quien tiene móvil.
- **El mando** solo cambia si lo cede el anfitrión o si lleva 5 minutos sin señal.
- **Los retos ajenos** no se pueden leer hasta que el estado es `ruleta`.
- **Caducidad:** a las 24 horas la mesa deja de poder leerse. El móvil que la recuerde la borra al abrirse.
- **La web** solo puede ejecutar su propio código y hablar con Firebase. La excepción son los emojis: si aparece alguno, el navegador pide su dibujo a Google, que ve la conexión pero no los nombres ni los retos. Lo aprobó Raúl.
- **Android:** sin copias de seguridad de la identidad y solo conexiones cifradas.

Todo esto lo comprueba `servidor/probar_reglas.py` contra el Firebase de verdad, también intentando hacer trampas.

**Límites conocidos**

- Cada uno cuenta lo suyo: la app no sabe si es verdad.
- Alguien que modificara la app podría elegir su reto. Es el mismo límite que las bolas de BinGO.
- Quien tenga el código puede entrar.
- El plan gratuito admite 100 móviles conectados a la vez entre todas las mesas.
- **El iPhone no deja vibrar a las webs.** La vibración solo funciona en Android.
- **En el iPhone, Safari y la app instalada no comparten datos.** Quien la instale a mitad de la cena entra como otra persona. La guía dirá que se instale antes.

## Pruebas

- **Reglas del juego,** sin móvil ni conexión: empates, volver a comer, anfitrión que se va, reconexión y pulsaciones muy seguidas.
- **Conexión,** con un Firebase de mentira como el de BinGO: cortes, respuestas perdidas y envíos repetidos.
- **Seguridad,** con el script y el Firebase de verdad.
- **Web,** con varios navegadores en la misma mesa.
- **Android,** en el emulador. **iPhone y móviles reales,** los prueba Raúl.

## Página de instalación y guía

`instalar.html` y `guia.html` van junto a la web, enlazadas entre sí, y la app abre la guía desde Inicio.

- **Llevan el estilo chibi,** que es el de la app al abrirla por primera vez: mismos colores, misma letra y los mismos sushis. Comparten `paginas.css`.
- **La de instalación** reconoce el móvil y enseña solo sus pasos. Los avisos de Android se dibujan simplificados: cambian según la marca y la versión.
- **Las capturas** son de la app de verdad, con nombres inventados. Las mesas que salen ya no existen.
- **No se guardan en el móvil** ni cuentan como versión nueva de la app, así que se pueden corregir sin avisar a nadie.

## Fases

Cada una es una rama y un pull request.

0. Repositorio y documentación.
1. Proyecto base para Android y web, con pruebas y publicación.
2. Muestra de 3 sushis en los 3 estilos. **Se para hasta tener la opinión de Raúl.**
3. Reglas del juego.
4. Conexión con Firebase y reglas de seguridad.
5. Partida completa, con los sushis de la muestra, y firma del APK.
6. Mesa viva: vuelo de piezas, platos, gestos y vibración.
7. Actualizar desde la app, una letra por estilo, retos de la app a elegir y emojis en la web (0.3.0).
8. Los 14 sushis y los 8 accesorios en los tres estilos, elegidos en un carrusel, y los manteles (0.4.0).
9. Página de instalación y guía de uso enlazadas entre sí, README con los enlaces y versión 1.0.

## Ideas para más adelante

- Premios: el más rápido, la remontada.
- Imagen para compartir el resultado.
- Historial entre cenas, con corona para el campeón.
- Modo por equipos.
