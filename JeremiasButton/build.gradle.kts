plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
    namespace = "com.jeremiascortes.jeremiasbutton"
    compileSdk = 35 // He puesto 35 para asegurar estabilidad (36 aun es experimental)

    defaultConfig {
        minSdk = 31
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // CAMBIO IMPORTANTE: Usamos Java 17 para que sea compatible con JitPack y Gradle 8
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Esto habilita la creación de la librería para publicar
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

// ESTE ES EL BLOQUE QUE FALTABA (Configuración para JitPack)
afterEvaluate {
    publishing {
        publications {
            register<MavenPublication>("release") {
                groupId = "com.github.JeremiasCortes"
                artifactId = "MyButtonAndroid"
                version = "1.0.4" // Esta versión debe coincidir con el TAG que crees en GitHub

                from(components["release"])
            }
        }
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}