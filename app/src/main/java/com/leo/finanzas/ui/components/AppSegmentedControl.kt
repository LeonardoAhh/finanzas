package com.leo.finanzas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

private const val MaxOptions = 3

/**
 * Control segmentado: contenedor surface, borde 1 border, radius-md, padding 4. Opciones de igual
 * ancho, alto mínimo 40, radius-sm, texto label. Máximo 3 opciones.
 *
 * Seleccionada: fondo selected, borde 1 primary, texto text en peso 500.
 * Sin seleccionar: transparente, texto text-muted. El fondo anima en 120 ms, sin rebote.
 * Se usa para tipo de periodo (Semana, Mes y Año) y tipo de movimiento (Gasto e Ingreso).
 */
@Composable
fun AppSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(options.size in 2..MaxOptions) { "AppSegmentedControl lleva de 2 a 3 opciones." }
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Md)
            .background(colors.surface)
            .border(AppSizes.Border, colors.border, AppShapes.Md)
            .padding(AppSpacing.Space4)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
    ) {
        options.forEachIndexed { index, option ->
            SegmentOption(
                text = option,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SegmentOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val shape = AppShapes.Sm
    val interactionSource = remember { MutableInteractionSource() }

    val background by animateColorAsState(
        targetValue = if (selected) colors.selected else Color.Transparent,
        animationSpec = AppMotion.quick(),
        label = "fondoSegmento",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.primary else Color.Transparent,
        animationSpec = AppMotion.quick(),
        label = "bordeSegmento",
    )
    val textColor = if (selected) colors.text else colors.textMuted

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = AppSizes.SegmentOptionMinHeight)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .background(background)
            .border(AppSizes.Border, borderColor, shape)
            .pressedLayer(interactionSource, textColor, shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = AppSpacing.Space8),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = if (selected) typography.label else typography.labelRegular,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

@ComponentPreviews
@Composable
private fun AppSegmentedControlPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16)) {
            AppSegmentedControl(options = listOf("Semana", "Mes", "Año"), selectedIndex = 1, onSelect = {})
            AppSegmentedControl(options = listOf("Gasto", "Ingreso"), selectedIndex = 0, onSelect = {})
        }
    }
}
