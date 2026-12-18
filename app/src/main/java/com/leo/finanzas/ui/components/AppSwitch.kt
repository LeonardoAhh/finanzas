package com.leo.finanzas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/**
 * Interruptor de encendido y apagado. Idea tomada del Switch de shadcn/ui y adaptada a la paleta:
 * riel de 52 por 32 y perilla que crece al encenderse.
 *
 * - Apagado: riel transparente con borde 2 border-strong y perilla de 16 en border-strong.
 * - Encendido: riel primary y perilla de 24 en on-primary con una palomita en primary.
 * - Al presionar, la perilla crece a 28: responde al dedo antes de soltar.
 *
 * La perilla se desliza en 120 ms sin rebote. Si [onCheckedChange] es null, el interruptor solo
 * dibuja y la fila que lo contiene se encarga del toque (y le pasa su [interactionSource]).
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = AppTheme.colors
    val fuente = interactionSource ?: remember { MutableInteractionSource() }
    val presionado by fuente.collectIsPressedAsState()
    val animaciones = rememberAnimationsEnabled()
    val haptica = LocalHapticFeedback.current

    val tamanoPerilla by animateDpAsState(
        targetValue = when {
            presionado && enabled -> AppSizes.SwitchThumbPressed
            checked -> AppSizes.SwitchThumbOn
            else -> AppSizes.SwitchThumbOff
        },
        animationSpec = if (animaciones) AppMotion.quick() else snap(),
        label = "perilla",
    )
    val recorrido = AppSizes.SwitchWidth - AppSizes.SwitchHeight
    val posicion by animateDpAsState(
        targetValue = if (checked) recorrido else Dp(0f),
        animationSpec = if (animaciones) AppMotion.quick() else snap(),
        label = "posicionPerilla",
    )
    val riel by animateColorAsState(
        targetValue = when {
            !enabled -> colors.border
            checked -> colors.primary
            else -> colors.surface.copy(alpha = 0f)
        },
        animationSpec = if (animaciones) AppMotion.quick() else snap(),
        label = "riel",
    )
    val perilla by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textMuted
            checked -> colors.onPrimary
            else -> colors.borderStrong
        },
        animationSpec = if (animaciones) AppMotion.quick() else snap(),
        label = "colorPerilla",
    )

    val toque = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            interactionSource = fuente,
            indication = null,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = { nuevo ->
                haptica.performHapticFeedback(if (nuevo) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onCheckedChange(nuevo)
            },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(AppSizes.TouchTarget + AppSpacing.Space8, AppSizes.TouchTarget)
            .then(toque),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(AppSizes.SwitchWidth, AppSizes.SwitchHeight)
                .focusRing(AppShapes.Full, fuente)
                .clip(AppShapes.Full)
                .background(riel)
                .then(
                    if (checked && enabled) {
                        Modifier
                    } else {
                        Modifier.border(AppSizes.BorderFocus, if (enabled) colors.borderStrong else colors.border, AppShapes.Full)
                    },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = posicion)
                    .size(AppSizes.SwitchHeight),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(tamanoPerilla)
                        .clip(AppShapes.Full)
                        .background(perilla),
                    contentAlignment = Alignment.Center,
                ) {
                    if (checked && enabled && tamanoPerilla > AppSizes.SwitchThumbOff) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.padding(AppSpacing.Space4),
                        )
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun AppSwitchPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
            var encendido by remember { mutableStateOf(true) }
            AppSwitch(checked = encendido, onCheckedChange = { encendido = it })
            AppSwitch(checked = false, onCheckedChange = {})
            AppSwitch(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}
