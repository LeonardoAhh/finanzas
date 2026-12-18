package com.leo.finanzas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Chip de selección: alto visible mínimo 36, área táctil 48, padding horizontal 12,
 * radius-sm, texto label. Con [leadingIcon], un icono de 18 a la izquierda en [leadingIconTint].
 *
 * Seleccionado: fondo selected, borde 1 primary y texto text en peso 500.
 * Sin seleccionar: fondo surface, borde 1 border-strong y texto en peso 400.
 * Los chips hermanos van en un contenedor con Modifier.selectableGroup(): en filtros, una fila
 * con desplazamiento horizontal; en categorías del formulario, filas que envuelven.
 */
@Composable
fun AppChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: Painter? = null,
    leadingIconTint: Color? = null,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val shape = AppShapes.Sm
    val interactionSource = remember { MutableInteractionSource() }

    val background by animateColorAsState(
        targetValue = if (selected) colors.selected else colors.surface,
        animationSpec = AppMotion.quick(),
        label = "fondoChip",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.border
            selected -> colors.primary
            else -> colors.borderStrong
        },
        animationSpec = AppMotion.quick(),
        label = "bordeChip",
    )
    val textColor = if (enabled) colors.text else colors.textMuted

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource)
            .defaultMinSize(minHeight = AppSizes.ChipMinHeight)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .background(background)
            .border(AppSizes.Border, borderColor, shape)
            .pressedLayer(interactionSource, textColor, shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = AppSpacing.Space12),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(
                    painter = leadingIcon,
                    contentDescription = null,
                    tint = if (enabled) leadingIconTint ?: colors.textMuted else colors.textMuted,
                    modifier = Modifier.size(AppSizes.IconXs),
                )
                Spacer(Modifier.width(AppSpacing.Space8))
            }
            Text(
                text = text,
                style = if (selected) typography.label else typography.labelRegular,
                color = textColor,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun AppChipPreview() {
    PreviewSurface {
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
        ) {
            AppChip(text = "Todos", selected = true, onClick = {})
            AppChip(text = "Gastos", selected = false, onClick = {})
            AppChip(text = "Ingresos", selected = false, onClick = {}, enabled = false)
        }
    }
}
