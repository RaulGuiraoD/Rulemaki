import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

// Datos de la firma definitiva. El archivo no está en el repositorio: sin él solo se compila la versión de prueba.
val firma = rootProject.file("firma.properties").takeIf { it.exists() }?.let { archivo ->
    Properties().apply { archivo.inputStream().use { load(it) } }
}

android {
    namespace = "rulemaki.android"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "dev.rguirao.rulemaki"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 2
        versionName = "0.2.0"
    }

    if (firma != null) {
        signingConfigs.create("definitiva") {
            storeFile = file(firma.getProperty("archivo"))
            storePassword = firma.getProperty("clave")
            keyAlias = firma.getProperty("alias")
            keyPassword = firma.getProperty("clave")
        }
    }

    buildTypes {
        // La versión de prueba tiene otro identificador: puede convivir con la definitiva sin tocar sus datos.
        debug {
            applicationIdSuffix = ".prueba"
            versionNameSuffix = "-prueba"
            manifestPlaceholders["nombre"] = "Rulemaki prueba"
        }
        release {
            signingConfig = signingConfigs.findByName("definitiva")
            manifestPlaceholders["nombre"] = "Rulemaki"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.activity.compose)
    implementation(libs.coroutines.core)
}
