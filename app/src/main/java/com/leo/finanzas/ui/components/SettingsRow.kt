package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/** Variantes de fila de ajustes. */
enum class SettingsRowVariant {
    /** Abre algo: capa pressed y se anuncia como botón. */
    Navigation,

    /** Opción de una lista: marca de seleccionado a la derecha y se anuncia como seleccionada. */
    Option,

    /** Solo lectura: sin capa pressed y no se anuncia como botón. */
    ReadOnly,

    /** Encender o apagar: AppSwitch a la derecha y toda la fila se toca. Se anuncia como interruptor. */
    Toggle,
}

/**
 * Fila de ajustes. Mismo esqueleto que MovementRow sin monto: alto mínimo 56, padding 12 por 16,
 * icono opcional de 20 en contenedor de 40, título label en text y valor caption en text-muted.
 *
 * La variante Option es el patrón único para cualquier lista de opciones en hoja: las filas
 * hermanas van dentro de un contenedor con Modifier.selectableGroup().
 */
@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    icon: Painter? = null,
    iconTint: Color? = null,
    variant: SettingsRowVariant = SettingsRowVariant.ReadOnly,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val haptica = LocalHapticFeedback.current
    val shape = RectangleShape

    val interaction = when (variant) {
        SettingsRowVariant.Navigation -> Modifier
            .focusRing(shape, interactionSource)
            .pressedLayer(interactionSource, colors.text, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
        SettingsRowVariant.Option -> Modifier
            .focusRing(shape, interactionSource)
            .pressedLayer(interactionSource, colors.text, shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
        SettingsRowVariant.ReadOnly -> Modifier.semantics(mergeDescendants = true) {}
        SettingsRowVariant.Toggle -> Modifier
            .focusRing(shape, interactionSource)
            .pressedLayer(interactionSource, colors.text, shape)
            .toggleable(
                value = selected,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { nuevo ->
                    haptica.performHapticFeedback(
                        if (nuevo) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                    )
                    onClick()
                },
            )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = AppSizes.RowMinHeight)
            .then(interaction)
            .padding(
                PaddingValues(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.RowVertical),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(AppSizes.IconContainer)
                    .clip(AppShapes.Full)
                    .background(colors.fill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = iconTint ?: colors.textMuted,
                    modifier = Modifier.size(AppSizes.IconSm),
                )
            }
            Spacer(Modifier.width(AppSpacing.Space12))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typography.label, color = if (enabled) colors.text else colors.textMuted)
            if (value != null) {
                Text(text = value, style = typography.caption, color = colors.textMuted)
            }
        }
        if (variant == SettingsRowVariant.Toggle) {
            Spacer(Modifier.width(AppSpacing.Space8))
            AppSwitch(
                checked = selected,
                onCheckedChange = null,
                enabled = enabled,
                interactionSource = interactionSource,
                modifier = Modifier.size(AppSizes.SwitchWidth, AppSizes.SwitchHeight),
            )
        }
        if (variant == SettingsRowVariant.Option && selected) {
            Spacer(Modifier.width(AppSpacing.Space12))
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(AppSizes.IconSm),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun SettingsRowPreview() {
    PreviewSurface {
        AppCard(contentPadding = PaddingValues()) {
            SettingsRow(title = "Tema", value = "Sistema", variant = SettingsRowVariant.Navigation)
            AppDivider()
            Column(Modifier.selectableGroup()) {
                SettingsRow(title = "Sistema", variant = SettingsRowVariant.Option, selected = true)
                SettingsRow(title = "Oscuro", variant = SettingsRowVariant.Option)
            }
            AppDivider()
            SettingsRow(
                title = "Moneda",
                value = "MXN",
                icon = painterResource(R.drawable.ic_payments),
            )
        }
    }
}
