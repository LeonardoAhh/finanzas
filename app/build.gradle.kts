plugins {
    alias(libs.plugins.android.application)
    // AGP 9 ya trae Kotlin integrado: no se aplica org.jetbrains.kotlin.android.
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.leo.finanzas"
    // Compose 1.13 pide compilar contra Android 37.1 o más nuevo.
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.leo.finanzas"
        minSdk = 26
        targetSdk = 37
        // En GitHub Actions el número de compilación sube en cada build, para que cada APK
        // se instale encima del anterior. En local queda en 1.
        versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1
        versionName = "0.1.0"
    }

    // Llave compartida: la arma el workflow desde el secreto FIRMA_FRASE (ver README).
    // Sin ella, Gradle firma con la llave de depuración de la máquina que compila.
    val firmaArchivo = providers.environmentVariable("FIRMA_ARCHIVO").orNull
    val firmaFrase = providers.environmentVariable("FIRMA_FRASE").orNull
    if (firmaArchivo != null && firmaFrase != null) {
        signingConfigs {
            create("compartida") {
                storeFile = file(firmaArchivo)
                storeType = "pkcs12"
                storePassword = firmaFrase
                keyAlias = "finanzas"
                keyPassword = firmaFrase
            }
        }
    }

    buildTypes {
        debug {
            signingConfigs.findByName("compartida")?.let { signingConfig = it }
        }
        release {
            signingConfig = signingConfigs.findByName("compartida") ?: signingConfigs.getByName("debug")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
