package rulemaki.datos

import kotlin.random.Random

const val AUTOR_SUGERENCIAS = "sugerencias"
const val MAXIMO_SECTORES = 12

/** Los retos de la app. Los nuevos se añaden al final: los móviles los reconocen por su puesto en la lista. */
private val textos = listOf(
    "Paga la próxima ronda de té o de refrescos",
    "Haz de camarero hasta que acabe la cena",
    "Cuenta tu momento más vergonzoso",
    "Imita a alguien de la mesa hasta que adivinen quién es",
    "Habla en rima durante cinco minutos",
    "Canta el estribillo que elija la mesa",
    "Come la próxima pieza con la mano contraria",
    "Pon de foto de perfil la que elija la mesa durante un día",
    "Di algo bonito de cada persona de la mesa",
    "Baila sin música durante treinta segundos",
    "Cuenta un chiste y, si nadie se ríe, cuenta otro",
    "Narra la cena como un partido de fútbol durante dos minutos",
    "Termina cada frase con «y soy un maki» hasta el postre",
    "Organiza la próxima cena",
    "Haz una reverencia cada vez que alguien diga «sushi»",
    "Vende un trozo de jengibre como si fuera un anuncio de la tele",
    "Habla como un robot hasta que alguien te dé permiso para parar",
    "Haz tu mejor cara de pez para una foto de grupo",
    "Deja que la mesa te cambie el fondo de pantalla durante un día",
    "Inventa un nombre en japonés para cada persona de la mesa",
    "Cuenta una película sin decir palabras hasta que la acierten",
    "No puedes decir «sí» ni «no» durante diez minutos",
    "Ponte de pie y da un discurso de agradecimiento por tu derrota",
    "Reparte la salsa de soja a quien te la pida toda la noche",
)

val sugerencias: List<Reto> = textos.mapIndexed { i, texto -> Reto(AUTOR_SUGERENCIAS, "s${i + 1}", texto) }

/** Las que ha dejado el anfitrión. */
fun sugerenciasEnJuego(quitados: Set<String>): List<Reto> = sugerencias.filter { it.clave !in quitados }

/** Lo que puede salir en la ruleta: lo que ha escrito la mesa y las sugerencias que ha dejado el anfitrión. Puede no haber nada. */
fun retosEnJuego(escritos: List<Reto>, quitados: Set<String>): List<Reto> = escritos + sugerenciasEnJuego(quitados)

/** Elige un reto al azar. En un empate no repite uno que ya haya salido mientras queden otros. */
fun sortearReto(todos: List<Reto>, salidos: Collection<Giro>, azar: Random): Reto {
    val usados = salidos.map { it.reto.texto.lowercase() }.toSet()
    return todos.filter { it.texto.lowercase() !in usados }.ifEmpty { todos }.random(azar)
}

/**
 * Los retos que se dibujan en la ruleta, con el elegido entre ellos: con más de [MAXIMO_SECTORES] no se leerían.
 * El orden sale de la hora del giro, así que todos los móviles dibujan lo mismo sin enviarse nada más.
 */
fun sectoresDe(todos: List<Reto>, giro: Giro): List<Reto> {
    val azar = Random(giro.momento)
    val otros = todos.filter { it != giro.reto }.sortedWith(compareBy({ it.autor }, { it.clave })).shuffled(azar)
    return (otros.take(MAXIMO_SECTORES - 1) + giro.reto).shuffled(azar)
}

/**
 * Cuántos grados se gira la ruleta para que el reto elegido quede bajo la flecha, que está arriba. No cae siempre en el
 * centro del sector, pero sí en el mismo punto en todos los móviles.
 */
fun anguloDe(todos: List<Reto>, giro: Giro): Float {
    val sectores = sectoresDe(todos, giro)
    val barrido = 360f / sectores.size
    return -(sectores.indexOf(giro.reto) + 0.5f + (Random(giro.momento).nextFloat() - 0.5f) * 0.7f) * barrido
}

/** Cada perdedor gira la suya. El anfitrión gira además por los invitados y por quien no está. */
fun puedeGirar(mesa: Mesa, quien: String, por: String, ahora: Long): Boolean {
    if (mesa.estado != Estado.RULETA || por in mesa.ruleta) return false
    val perdedor = perdedores(mesa).find { it.id == por } ?: return false
    return quien == por || (quien == mesa.anfitrion && (perdedor.aMano || estaAusente(mesa, por, ahora)))
}
