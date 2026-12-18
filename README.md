# Compi

App Android de finanzas personales, en pesos mexicanos. El diseño completo está en `DESIGN.md` v1.7 (guardado fuera de este repo). El nombre visible está en `app/src/main/res/values/strings.xml` (`app_name`). El paquete sigue siendo `com.leo.finanzas` para que cada APK nuevo se instale encima del anterior sin perder datos.

## Qué hay

- **Navegación** (`ui/app`): barra flotante en píldora con Inicio, Movimientos, Plan y Ajustes, y un botón redondo para registrar desde cualquier pestaña. Los detalles entran desde la derecha y el botón atrás los cierra.
- **Periodo**: arranca en la semana actual (viernes a jueves). Se cambia con el chip de rango de Inicio o Movimientos, que abre una hoja con semana, mes o año.
- **Inicio**: saldo grande al centro, acciones rápidas (gasto, ingreso, calendario, plan), avisos de topes, tarjeta de lo gastado con su línea de tendencia y los recientes.
- **Registro rápido**: teclado numérico propio, frecuentes en un toque y "Más detalles" para el formulario completo con fecha y nota.
- **Plan**: topes semanales por categoría con aviso al 80 % y al 100 %, movimientos fijos (semanales, quincenales o mensuales) que se anotan solos al abrir la app, y metas de ahorro que no tocan el saldo.
- **Calendario**: el mes empezando en viernes, con color más fuerte en los días de más gasto.
- **Movimientos**: lista agrupada por día con subtotal, chips de tipo, búsqueda, detalle con editar y borrar (con deshacer), y **Detalle del periodo** con totales por categoría.
- **Bienvenida** la primera vez y estados vacíos ilustrados.
- **Ajustes**: tema, bloqueo con huella, ocultar en recientes, moneda, tus datos, borrar todo y versión.
- **Base**: tema y tokens (`ui/theme`), componentes (`ui/components`), dominio con pruebas (`domain`, `presentacion`) y base local SQLite (`data`).

Todo funciona sin internet: los fijos y los avisos se calculan en el teléfono cuando abres la app, sin trabajos en segundo plano ni notificaciones.

## Cómo obtener el APK sin Android Studio

GitHub compila la app en la nube con el workflow `.github/workflows/compilar-apk.yml`. No hace falta instalar nada en la computadora.

- **En cada pull request:** compila un APK de prueba. Está en la pestaña **Actions**, dentro de la ejecución del PR, en la sección **Artifacts** (se guarda 14 días y baja como .zip).
- **En cada cambio que entra a main:** publica un pre-release con el APK adjunto en la página **Releases** del repo. Este es el que se descarga en el teléfono.

### Paso único: la frase de firma

Android solo instala una versión encima de otra si las dos están firmadas con la misma llave. La llave se arma en cada compilación a partir de una frase secreta, así que nunca vive en el repo.

1. En GitHub, abre el repo y ve a **Settings > Secrets and variables > Actions**.
2. Pulsa **New repository secret**, ponle de nombre `FIRMA_FRASE` y como valor una frase larga que solo tú conozcas (mínimo 20 caracteres).
3. Guarda esa misma frase en un lugar seguro. Si un día se pierde y hay que poner otra, la siguiente versión no se instalará encima: habrá que desinstalar la app una vez, y se pierden los datos guardados en el teléfono.

Sin ese secreto, los APK de prueba se firman con una llave temporal y no se instalan encima de otra versión, y la publicación en Releases falla a propósito.

### Instalar en el teléfono

1. En el teléfono, abre la página **Releases** del repo y descarga el archivo `finanzas-N.apk` de la versión más nueva.
2. Ábrelo desde las descargas. La primera vez, Android pide permiso para instalar apps de origen desconocido: toca **Configuración**, activa **Permitir de esta fuente** para el navegador que usaste y regresa.
3. Toca **Instalar**. Las siguientes versiones se instalan igual, encima de la anterior y sin perder datos.

## Cómo abrirlo en Android Studio (opcional)

1. Abre la carpeta del repo con **File > Open**. Android Studio descarga Gradle 9.6 y las dependencias la primera vez.
2. Si te lo pide, instala el SDK de Android 37 desde el SDK Manager.
3. Para compilar y probar desde la terminal:

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Privacidad

- **Sin internet:** la app no tiene permiso de red, así que Android no la deja conectarse a nada. Se puede comprobar en el teléfono, en la información de la app, sección Permisos. El workflow revisa el manifiesto final en cada compilación y falla si alguna dependencia agrega ese permiso.
- **Sin respaldo automático:** los datos no se copian a Google Drive ni pasan a otro teléfono al migrar. Si pierdes el teléfono, pierdes los datos; más adelante se puede agregar exportar a un archivo.
- **Sin cuenta, analítica ni reportes de errores remotos.** La app solo guarda monto, categoría, fecha y nota.

## Versiones

- Android Gradle Plugin 9.5.3 con Kotlin integrado (Kotlin 2.5.0), Gradle 9.6.0, JDK 17.
- compileSdk 37.2, targetSdk 37, minSdk 26 (Android 8.0).
- Jetpack Compose BOM 2026.12.00 con Material 3.

## Notas

- Los iconos son Material Symbols Rounded, de [google/material-design-icons](https://github.com/google/material-design-icons), con licencia Apache 2.0.
- El icono de la app es una moneda con una sonrisa, dibujada a mano en vectores.
