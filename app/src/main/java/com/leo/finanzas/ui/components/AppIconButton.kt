package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Botón de solo icono: círculo de 48, icono de 24, sin fondo en reposo. Con [filled], círculo
 * surface sobre el fondo gris, como los botones de la barra superior de las pestañas.
 * Seleccionado: icono relleno ([selectedIcon]) en primary. Deshabilitado: icono text-muted.
 *
 * @param contentDescription obligatoria: dice qué hace el botón.
 */
@Composable
fun AppIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    selectedIcon: Painter? = null,
    filled: Boolean = false,
) {
    val colors = AppTheme.colors
    val tint = when {
        !enabled -> colors.textMuted
        selected -> colors.primary
        else -> colors.text
    }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = AppShapes.Full

    Box(
        modifier = modifier
            .size(AppSizes.TouchTarget)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .then(if (filled) Modifier.background(colors.surface) else Modifier)
            .pressedLayer(interactionSource, tint, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { if (selected) this.selected = true },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = if (selected && selectedIcon != null) selectedIcon else icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(AppSizes.IconMd),
        )
    }
}

@ComponentPreviews
@Composable
private fun AppIconButtonPreview() {
    PreviewSurface {
        Row {
            AppIconButton(painterResource(R.drawable.ic_search), "Buscar", onClick = {})
            AppIconButton(
                icon = painterResource(R.drawable.ic_home),
                selectedIcon = painterResource(R.drawable.ic_home_filled),
                contentDescription = "Inicio",
                onClick = {},
                selected = true,
            )
            AppIconButton(painterResource(R.drawable.ic_chevron_right), "Periodo siguiente", onClick = {}, enabled = false)
        }
    }
}
