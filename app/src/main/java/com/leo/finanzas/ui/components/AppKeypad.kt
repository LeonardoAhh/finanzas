package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.leo.finanzas.R
import com.leo.finanzas.domain.plan.TecladoMonto
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

private val filas = listOf("123", "456", "789", ".0" + TecladoMonto.BORRAR)

/**
 * Teclado numérico grande del registro rápido: 4 filas de 3 teclas de 56 de alto, fondo bg sobre
 * la hoja, radius-md. Cada tecla se encoge apenas al presionarla y da un toque de vibración.
 * Mantener presionado borrar limpia todo el monto.
 */
@Composable
fun AppKeypad(
    onKey: (Char) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
        filas.forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                fila.forEach { tecla ->
                    Tecla(
                        tecla = tecla,
                        onClick = { onKey(tecla) },
                        onLongClick = if (tecla == TecladoMonto.BORRAR) onClear else null,
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Tecla(
    tecla: Char,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val haptica = LocalHapticFeedback.current
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    val animaciones = rememberAnimationsEnabled()
    val escala by animateFloatAsState(
        targetValue = if (presionada) TECLA_PRESIONADA else 1f,
        animationSpec = if (animaciones) AppMotion.pressSpring() else snap(),
        label = "escalaTecla",
    )
    val descripcion = when (tecla) {
        TecladoMonto.BORRAR -> stringResource(R.string.teclado_borrar)
        '.' -> stringResource(R.string.teclado_punto)
        else -> tecla.toString()
    }
    Box(
        modifier = modifier
            .height(AppSizes.KeyHeight)
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .focusRing(AppShapes.Lg, interaccion)
            .clip(AppShapes.Lg)
            .background(colors.fill)
            .pressedLayer(interaccion, colors.text, AppShapes.Lg)
            .combinedClickable(
                interactionSource = interaccion,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = descripcion,
                onLongClickLabel = if (onLongClick != null) stringResource(R.string.teclado_limpiar) else null,
                onLongClick = onLongClick?.let {
                    {
                        haptica.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                },
                onClick = {
                    haptica.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (tecla == TecladoMonto.BORRAR) {
            Icon(
                painter = painterResource(R.drawable.ic_backspace),
                contentDescription = descripcion,
                tint = if (enabled) colors.text else colors.textMuted,
                modifier = Modifier.size(AppSizes.IconMd),
            )
        } else {
            Text(
                text = tecla.toString(),
                style = AppTheme.typography.title,
                color = if (enabled) colors.text else colors.textMuted,
            )
        }
    }
}

private const val TECLA_PRESIONADA = 0.94f

@ComponentPreviews
@Composable
private fun AppKeypadPreview() {
    PreviewSurface {
        AppKeypad(onKey = {}, onClear = {})
    }
}
