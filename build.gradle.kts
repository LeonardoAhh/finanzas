// Archivo de compilación raíz. Las versiones viven en gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    // Declarar el plugin de Compose en 2.5.0 alinea también la versión de Kotlin integrada en AGP 9.
    alias(libs.plugins.kotlin.compose) apply false
}
