# Rulemaki

**Cuenta las piezas de sushi que os coméis entre amigos.** Cada uno suma en su móvil, todos lo ven en directo en una mesa virtual y, al acabar, quien menos haya comido se lleva un reto al azar de una ruleta. Gratis, sin registro y sin anuncios.

> En construcción: ya se puede jugar una partida completa. Faltan las animaciones de la mesa y la mayoría de los sushis.

## Cómo será

- **Una mesa en directo.** Se entra con un código de 6 caracteres y caben hasta 12 personas, también quien no tiene móvil.
- **Cada persona es su sushi.** 14 sushis con accesorios y tres estilos: chibi, pixel art y anime.
- **Retos secretos.** Los escribís vosotros y nadie los ve hasta la ruleta.
- **Android y iPhone.** APK para Android y web instalable para iPhone y navegador.

Está hecha con Kotlin y Compose Multiplatform, con un solo código, y las mesas van por Firebase.

## Estructura

| Carpeta | Contenido |
|---|---|
| [`movil/`](movil) | La app. Cómo compilarla y publicarla, en su [README](movil/README.md) |
| [`servidor/`](servidor) | Las reglas de seguridad de Firebase y su comprobación |
| [`docs/`](docs) | [Diseño](docs/diseno.md) |

## Autor

Raúl Guirao Díaz, [@RaulGuiraoD](https://github.com/RaulGuiraoD)

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1).
