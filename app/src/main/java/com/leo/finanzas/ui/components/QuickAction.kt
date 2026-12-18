package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Acción redonda (v1.7): círculo surface de 56 con icono de 24 y etiqueta caption debajo, en dos
 * líneas como máximo. Van de 3 a 4 en una fila, bajo el saldo de Inicio. Todo el bloque es el
 * área táctil; al presionar, el círculo se encoge un poco.
 */
@Composable
fun QuickAction(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
) {
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val circulo = AppShapes.Full
    Column(
        modifier = modifier
            .widthIn(min = AppSizes.TouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
    ) {
        Box(
            modifier = Modifier
                .size(AppSizes.QuickAction)
                .pressScale(interactionSource)
                .focusRing(circulo, interactionSource)
                .clip(circulo)
                .background(colors.surface)
                .pressedLayer(interactionSource, colors.text, circulo),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint ?: colors.text,
                modifier = Modifier.size(AppSizes.IconMd),
            )
        }
        Text(
            text = label,
            style = AppTheme.typography.label,
            color = colors.text,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@ComponentPreviews
@Composable
private fun QuickActionPreview() {
    PreviewSurface {
        Row {
            QuickAction(painterResource(R.drawable.ic_trending_down), "Gasto", {}, Modifier.weight(1f))
            QuickAction(painterResource(R.drawable.ic_trending_up), "Ingreso", {}, Modifier.weight(1f))
            QuickAction(painterResource(R.drawable.ic_calendar_month), "Calendario", {}, Modifier.weight(1f))
            QuickAction(painterResource(R.drawable.ic_flag), "Metas", {}, Modifier.weight(1f))
        }
    }
}
