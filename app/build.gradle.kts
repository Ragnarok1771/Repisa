plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.repisa.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.repisa.app"
        minSdk = 30
        targetSdk = 35
        versionCode = 78
        versionName = "0.15.11"
    }

    // Clave de firma privada de Repisa (desde la 0.13.0). No está en el repositorio: se pasa con variables de
    // entorno (en GitHub, desde los secretos REPISA_KEYSTORE_BASE64 y REPISA_KEYSTORE_PASSWORD).
    // Sin ellas, la versión release se firma con la clave debug de quien compila (solo para pruebas).
    val releaseKeystore = System.getenv("REPISA_KEYSTORE")?.let { file(it) }?.takeIf { it.exists() }
    signingConfigs {
        if (releaseKeystore != null) create("repisa") {
            storeFile = releaseKeystore
            storePassword = System.getenv("REPISA_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("REPISA_KEY_ALIAS") ?: "repisa"
            keyPassword = System.getenv("REPISA_KEYSTORE_PASSWORD")
        }
    }

    buildTypes {
        release {
            // APK de prueba de «Compilar APK»: la versión actual con «-prueba.N» (la siguiente publicada se ofrece encima).
            versionNameSuffix = System.getenv("REPISA_VERSION_SUFFIX")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // -Prepisa.unsigned: APK de producción SIN firmar, para firmarlo tú en tu ordenador (tools/firma-windows).
            signingConfig = when {
                project.hasProperty("repisa.unsigned") -> null
                releaseKeystore != null -> signingConfigs.getByName("repisa")
                else -> signingConfigs.getByName("debug")
            }
        }
        // Repisa Beta: otra app (com.repisa.app.beta) que se instala junto a Repisa sin tocar sus datos, para probar
        // cambios en la consola. Firma de desarrollo, nombre «Repisa Beta» (src/beta) y sin buscar actualizaciones.
        create("beta") {
            initWith(getByName("release"))
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
    // Solo los idiomas de Repisa: las librerías traen textos en ~80 idiomas que la app nunca muestra.
    androidResources {
        localeFilters += listOf("en", "en-rGB", "es", "b+es+419", "fr", "de", "it", "pt", "pt-rBR", "pt-rPT")
    }
    // Fuera del APK lo que el móvil no usa: licencias de las librerías, metadatos de Kotlin y de depuración.
    packaging {
        resources {
            excludes += listOf(
                "META-INF/**/LICENSE*", "META-INF/*.version", "META-INF/*.kotlin_module", "META-INF/androidx/**",
                "kotlin/**.kotlin_builtins", "DebugProbesKt.bin", "kotlin-tooling-metadata.json",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // Pruebas que dibujan pantallas en el ordenador (Robolectric), para revisar los dibujos sin emulador.
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { t ->
                // Opciones de las pruebas de dibujo (-Drender.out=..., -Drender.ids=..., -Drender.big=1...).
                System.getProperties().stringPropertyNames().filter { it.startsWith("render.") || it.startsWith("genres.") }
                    .forEach { k -> t.systemProperty(k, System.getProperty(k)) }
                // Robolectric descarga su Android de prueba: de la copia de Google de Maven Central.
                t.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
                t.systemProperty("robolectric.dependency.repo.id", "google-central")
            }
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.documentfile:documentfile:1.1.0")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt.coil3:coil-compose:3.2.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.2.0")
    implementation("com.google.zxing:core:3.5.3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
