package rulemaki.datos

/** Los que se pueden elegir. Para añadir uno se apunta aquí, y el compilador pide su dibujo en cada estilo. */
enum class Sushi(val nombre: String) {
    NIGIRI_SALMON("Nigiri de salmón"),
    ONIGIRI("Onigiri"),
    MAKI_PEPINO("Maki de pepino"),
}

enum class Accesorio(val nombre: String) {
    NINGUNO("Ninguno"),
    GORRO_CHEF("Gorro de chef"),
    GAFAS("Gafas"),
}

/** Cómo está cada uno según lo que lleva comido. */
enum class Animo(val nombre: String) {
    CONTENTO("Contento"),
    LLENO("Lleno"),
    EXPLOTANDO("A punto de explotar"),
    DORMIDO("Dormido"),
}
