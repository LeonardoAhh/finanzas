package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Barra superior: alto mínimo 56 más el inset de la barra de estado, fondo bg, sin sombra.
 * En una pestaña, título display (32, negritas) a la izquierda; en detalle, title junto a volver.
 * Máximo 2 AppIconButton en [actions].
 * En detalle, [onBack] agrega el botón de volver a la izquierda.
 * [showDivider] se activa solo cuando el contenido se desplaza bajo la barra.
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    showDivider: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = AppSizes.TopBarMinHeight)
                .padding(
                    start = if (onBack != null) AppSpacing.Space4 else AppSpacing.ScreenHorizontal,
                    end = if (onBack != null) AppSpacing.Space4 else AppSpacing.Space12,
                    top = if (onBack != null) 0.dp else AppSpacing.Space8,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                AppIconButton(
                    icon = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.accion_volver),
                    onClick = onBack,
                )
            }
            // Pestaña (sin volver): título display grande, como encabezado. Detalle: title.
            Text(
                text = title,
                style = if (onBack == null) AppTheme.typography.display else AppTheme.typography.title,
                color = colors.text,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            actions()
        }
        if (showDivider) AppDivider()
    }
}

@ComponentPreviews
@Composable
private fun AppTopBarPreview() {
    PreviewSurface {
        Column {
            AppTopBar(title = "Movimientos") {
                AppIconButton(painterResource(R.drawable.ic_search), "Buscar", onClick = {})
            }
            AppTopBar(title = "Detalle", onBack = {}, showDivider = true)
        }
    }
}
