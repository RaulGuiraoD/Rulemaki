import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.security.MessageDigest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("rulemaki")
        browser {
            commonWebpackConfig { outputFileName = "rulemaki.js" }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
        }
    }
}

// El número de versión es el de Android. Se escribe en index.html.
val versionDeLaApp = Regex("versionName = \"(.+)\"")
    .find(rootProject.file("androidApp/build.gradle.kts").readText())!!.groupValues[1]
tasks.named<ProcessResources>("wasmJsProcessResources") {
    val version = versionDeLaApp
    inputs.property("version", version)
    filesMatching("index.html") { filter { it.replace("__VERSION_APP__", version) } }
}

// Páginas para leer en el navegador. No se guardan en el móvil, y cambiarlas no avisa de una versión nueva de la app.
val paginasSueltas = setOf("instalar.html", "instalar.js", "guia.html", "guia", "paginas.css")

/**
 * Safari 27.2 (iOS 27.2) pierde números cuando una función termina llamando a otra de WebAssembly, y la app se queda en
 * blanco. Skiko, que dibuja la pantalla, llama así a todas las suyas. Dentro de un `try` la llamada deja de ser la última.
 * Fallo de WebKit 329421 y de Compose CMP-10986. Se puede quitar cuando esté corregido en los iPhone de la gente.
 */
fun evitarPantallaEnBlancoEnSafari(archivo: File) {
    val original = archivo.readText()
    val llamada = Regex("""\(\.\.\.([\w$]+)\)=>(\([\w$]+=loadedWasm\._\.[\w$]+\)\(\.\.\.\1\))""")
    val total = original.split("=loadedWasm._.").size - 1
    val cambiadas = llamada.findAll(original).count()
    check(cambiadas > 0 && cambiadas == total) {
        "Skiko ha cambiado y la app se vería en blanco en Safari 27.2: $cambiadas llamadas arregladas de $total"
    }
    archivo.writeText(llamada.replace(original) { "(...${it.groupValues[1]})=>{try{return${it.groupValues[2]}}catch(error){throw error}}" })
}

// Escribe en sw.js la lista de archivos que se guardan en el móvil y una versión que cambia con su contenido.
tasks.named("wasmJsBrowserDistribution") {
    val fuera = paginasSueltas
    val carpeta = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
    doLast {
        val raiz = carpeta.get().asFile
        evitarPantallaEnBlancoEnSafari(raiz.resolve("rulemaki.js"))
        val archivos = raiz.walkTopDown()
            .filter { it.isFile && it.name != "sw.js" && it.extension !in setOf("map", "txt") }
            .filter { it.relativeTo(raiz).invariantSeparatorsPath.substringBefore('/') !in fuera }
            .sortedBy { it.relativeTo(raiz).invariantSeparatorsPath }
            .toList()
        val resumen = MessageDigest.getInstance("SHA-256")
        archivos.forEach {
            resumen.update(it.relativeTo(raiz).invariantSeparatorsPath.encodeToByteArray())
            resumen.update(it.readBytes())
        }
        val version = resumen.digest().take(6).joinToString("") { "%02x".format(it) }
        val rutas = listOf("./") + archivos.map { it.relativeTo(raiz).invariantSeparatorsPath }
        val sw = raiz.resolve("sw.js")
        sw.writeText(
            sw.readText()
                .replace("__VERSION__", version)
                .replace("'__ARCHIVOS__'", rutas.joinToString(", ") { "'$it'" }),
        )
    }
}
