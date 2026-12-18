package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.leo.finanzas.domain.model.TonoCategoria
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Barra horizontal simple que muestra una parte de un total. Alto 8, radio completo, pista en
 * border. El largo cambia en 200 ms al cambiar el dato, sin rebote.
 *
 * Es decorativa para lectores de pantalla: el número que representa siempre va en texto al lado.
 *
 * @param fraction de 0 a 1.
 */
@Composable
fun ProportionBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val largo by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = AppMotion.standard(),
        label = "largoBarra",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AppSizes.ProportionBarHeight)
            .clip(AppShapes.Full)
            .background(AppTheme.colors.border)
            .clearAndSetSemantics {},
    ) {
        if (largo > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(largo)
                    .clip(AppShapes.Full)
                    .background(color),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun ProportionBarPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16)) {
            ProportionBar(fraction = 0.62f, color = AppTheme.colors.expense)
            ProportionBar(fraction = 0.38f, color = AppTheme.colors.tono(TonoCategoria.OCRE).icono)
            ProportionBar(fraction = 0f, color = AppTheme.colors.expense)
        }
    }
}
