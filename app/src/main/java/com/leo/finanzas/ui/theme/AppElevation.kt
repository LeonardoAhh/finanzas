package com.leo.finanzas.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Elevación en tres niveles (DESIGN.md > Iconos, barras del sistema y elevación).
 *
 * Desde la v1.7 las tarjetas no llevan borde: las separa el contraste entre surface y el fondo
 * gris, y la sombra es casi nula, teñida de tinta en lugar de negra. En oscuro la sombra casi no se ve: ahí la profundidad la da surface-raised.
 */
object AppElevation {
    /** Plano: filas, controles y lo que va dentro de una tarjeta. */
    val Flat = 0.dp

    /** Tarjetas. Al presionar una tarjeta tocable baja a [Flat], como si se hundiera. */
    val Card = 1.dp

    /** La tarjeta principal de Inicio, la que más importa de la pantalla. */
    val Raised = 2.dp

    /** Hoja inferior, diálogo y aviso: lo que flota sobre todo lo demás. */
    val Overlay = 6.dp
}

/**
 * Sombra de la app: color de tinta Ink900 en lugar de negro, y nada en oscuro.
 * Va antes de clip() para que la sombra no se recorte.
 */
fun Modifier.appShadow(elevation: Dp, shape: Shape, dark: Boolean): Modifier =
    if (dark || elevation <= 0.dp) {
        this
    } else {
        shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Primitives.Ink900,
            spotColor = Primitives.Ink900,
        )
    }
