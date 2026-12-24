package rulemaki.datos

/** Los que se pueden elegir. Para añadir uno se apunta aquí, y el compilador pide su dibujo en cada estilo. */
enum class Sushi(val nombre: String) {
    NIGIRI_SALMON("Nigiri de salmón"),
    NIGIRI_ATUN("Nigiri de atún"),
    GAMBA("Gamba"),
    TAMAGO("Tamago"),
    ANGUILA("Anguila"),
    PULPO("Pulpo"),
    MAKI_PEPINO("Maki de pepino"),
    CALIFORNIA_ROLL("California roll"),
    URAMAKI_SALMON("Uramaki de salmón"),
    TEMAKI("Temaki"),
    GUNKAN_IKURA("Gunkan de ikura"),
    ONIGIRI("Onigiri"),
    INARI("Inari"),
    DRAGON_ROLL("Dragon roll"),
}

enum class Accesorio(val nombre: String) {
    NINGUNO("Ninguno"),
    GORRO_CHEF("Gorro de chef"),
    CINTA("Cinta japonesa"),
    GAFAS("Gafas"),
    GAFAS_DE_SOL("Gafas de sol"),
    CORONA("Corona"),
    PAJARITA("Pajarita"),
    FLOR("Flor"),
    BIGOTE("Bigote"),
}

/** Si llega uno que esta versión no conoce, se usa el primero. */
fun sushiDe(texto: String?): Sushi = Sushi.entries.find { it.name == texto } ?: Sushi.entries.first()
fun accesorioDe(texto: String?): Accesorio = Accesorio.entries.find { it.name == texto } ?: Accesorio.NINGUNO

/** Cómo está cada uno según lo que lleva comido. */
enum class Animo(val nombre: String) {
    CONTENTO("Contento"),
    LLENO("Lleno"),
    EXPLOTANDO("A punto de explotar"),
    DORMIDO("Dormido"),
}
