package com.leo.finanzas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
 * Chip de selección en píldora, sin borde: alto visible mínimo 36, área táctil 48, padding
 * horizontal 12, texto label. Con [leadingIcon], un icono de 18 a la izquierda en [leadingIconTint].
 *
 * Seleccionado: fondo inverse y texto on-inverse en peso 500 (icono también on-inverse).
 * Sin seleccionar: fondo fill y texto text en peso 400.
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
    val shape = AppShapes.Full
    val interactionSource = remember { MutableInteractionSource() }

    val background by animateColorAsState(
        targetValue = if (selected) colors.inverse else colors.fill,
        animationSpec = AppMotion.quick(),
        label = "fondoChip",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textMuted
            selected -> colors.onInverse
            else -> colors.text
        },
        animationSpec = AppMotion.quick(),
        label = "textoChip",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource)
            .defaultMinSize(minHeight = AppSizes.ChipMinHeight)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .background(background)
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
                    tint = when {
                        !enabled -> colors.textMuted
                        selected -> colors.onInverse
                        else -> leadingIconTint ?: colors.textMuted
                    },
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

/**
 * Píldora de acción: fondo fill, alto 40, texto label, con icono opcional a cada lado. Abre algo
 * (el selector de periodo, por ejemplo); no es una opción elegida, así que no tiene estado.
 */
@Composable
fun AppPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    leadingIcon: Painter? = null,
    trailingIcon: Painter? = null,
) {
    val colors = AppTheme.colors
    val shape = AppShapes.Full
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .pressScale(interactionSource)
            .defaultMinSize(minHeight = AppSizes.SegmentOptionMinHeight)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .background(colors.fill)
            .pressedLayer(interactionSource, colors.text, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = AppSpacing.Space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = colors.text, modifier = Modifier.size(AppSizes.IconXs))
        }
        Text(text = text, style = AppTheme.typography.label, color = colors.text)
        if (trailingIcon != null) {
            Icon(trailingIcon, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(AppSizes.IconXs))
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
