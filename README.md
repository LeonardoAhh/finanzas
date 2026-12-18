# Finanzas

App Android de finanzas personales, en pesos mexicanos. El diseño completo está en `DESIGN.md` v1.3 (guardado fuera de este repo). El nombre "Finanzas" es provisional y se cambia en `app/src/main/res/values/strings.xml` (`app_name`).

## Qué hay en esta versión (parte 1)

- **Tema y tokens** (`ui/theme`): colores claro y oscuro, tipografía, espaciado, radios, tamaños y movimiento. Los valores hex viven solo en `Primitives.kt`.
- **Componentes base** (`ui/components`): uno por archivo, cada uno con vista previa clara, oscura y con texto al 200 %.
- **Dominio** (`domain`): modelos `Movimiento` y `Categoria`, y el formateador de montos en centavos (`FormateadorMontos`) con su frase para lectores de pantalla.
- **Categorías base** (`data/CategoriasBase.kt`).
- **Catálogo temporal** (`ui/screens/catalogo`): pantalla de arranque que muestra todos los componentes. Se borra cuando existan Inicio, Movimientos y Ajustes.

Inicio, Movimientos, el formulario, Detalle del periodo y Ajustes todavía no están.

## Cómo abrirlo

1. Instala Android Studio (versión estable reciente, compatible con Android Gradle Plugin 9.5).
2. Abre la carpeta del repo con **File > Open**. Android Studio descarga Gradle 9.6 y las dependencias la primera vez.
3. Si te lo pide, instala el SDK de Android 37 desde el SDK Manager.

## Cómo compilar y probar

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

El APK de depuración queda en `app/build/outputs/apk/debug/`. Para correrla, elige un teléfono o emulador con Android 8.0 o más nuevo y pulsa **Run**.

## Versiones

- Android Gradle Plugin 9.5.3 con Kotlin integrado (Kotlin 2.5.0), Gradle 9.6.0, JDK 17.
- compileSdk y targetSdk 37, minSdk 26 (Android 8.0).
- Jetpack Compose BOM 2026.12.00 con Material 3.

## Notas

- Este código no se ha compilado todavía: se escribió en un entorno sin acceso a las descargas de Google (SDK de Android, AGP y AndroidX). Las pruebas del dominio sí corrieron en JVM y pasan (28 pruebas). La primera compilación en Android Studio puede pedir ajustes menores.
- Los iconos son Material Symbols Rounded, de [google/material-design-icons](https://github.com/google/material-design-icons), con licencia Apache 2.0.
- El icono de la app es provisional.
