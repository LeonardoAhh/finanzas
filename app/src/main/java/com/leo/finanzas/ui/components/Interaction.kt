package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.leo.finanzas.ui.theme.AppAlpha
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/*
 * Estados de interacción compartidos por todos los componentes tocables.
 * Se usa indication = null en clickable y se dibujan a mano la capa pressed y el foco visible,
 * como pide DESIGN.md (Compose no trae el contorno de foco por defecto).
 */

/**
 * Foco visible: contorno de 2 en primary, separado 2 del elemento.
 * Va antes de clip() en la cadena de modificadores para que no se recorte.
 */
internal fun Modifier.focusRing(shape: Shape, interactionSource: InteractionSource): Modifier =
    composed {
        val focused by interactionSource.collectIsFocusedAsState()
        val color = AppTheme.colors.primary
        drawWithContent {
            drawContent()
            if (focused) {
                val stroke = AppSizes.BorderFocus.toPx()
                val inset = AppSizes.FocusOffset.toPx() + stroke / 2f
                val ringSize = Size(size.width + inset * 2f, size.height + inset * 2f)
                val outline = shape.createOutline(ringSize, layoutDirection, this)
                translate(left = -inset, top = -inset) {
                    drawOutline(outline = outline, color = color, style = Stroke(width = stroke))
                }
            }
        }
    }

/** Capa pressed: el color del contenido del elemento al 10 %, con fundido de 120 ms. */
internal fun Modifier.pressedLayer(
    interactionSource: InteractionSource,
    contentColor: Color,
    shape: Shape,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed) AppAlpha.Pressed else 0f,
        animationSpec = AppMotion.quick(),
        label = "capaPressed",
    )
    drawWithContent {
        drawContent()
        if (alpha > 0f) {
            drawOutline(
                outline = shape.createOutline(size, layoutDirection, this),
                color = contentColor.copy(alpha = alpha),
            )
        }
    }
}

/**
 * Al presionar, el elemento se hunde apenas ([scale]) en 120 ms y vuelve igual, sin rebote.
 * Con animaciones del sistema apagadas no se mueve. Va al inicio de la cadena para escalar todo.
 */
internal fun Modifier.pressScale(
    interactionSource: InteractionSource,
    scale: Float = AppMotion.PressScale,
): Modifier = composed {
    val animaciones = rememberAnimationsEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val valor by animateFloatAsState(
        targetValue = if (pressed && animaciones) scale else 1f,
        animationSpec = AppMotion.quick(),
        label = "escalaPressed",
    )
    graphicsLayer {
        scaleX = valor
        scaleY = valor
    }
}
