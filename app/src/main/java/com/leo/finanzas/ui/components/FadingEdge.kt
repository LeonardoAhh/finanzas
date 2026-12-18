package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing

/**
 * Mientras haya más contenido abajo ([visible]), el borde inferior del área desplazable se
 * desvanece en 12, para que la lista no termine en un corte seco contra la barra fija.
 * Al llegar al final el borde vuelve a ser sólido. Es decorativo: no cambia el tamaño ni el orden.
 */
fun Modifier.fadingBottomEdge(visible: Boolean): Modifier = composed {
    val fuerza by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = AppMotion.quick(),
        label = "bordeDesvanecido",
    )
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            if (fuerza > 0f) {
                val alto = AppSpacing.Space12.toPx()
                val inicio = size.height - alto
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black, Color.Black.copy(alpha = 1f - fuerza)),
                        startY = inicio,
                        endY = size.height,
                    ),
                    topLeft = Offset(0f, inicio),
                    size = Size(size.width, alto),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
}
