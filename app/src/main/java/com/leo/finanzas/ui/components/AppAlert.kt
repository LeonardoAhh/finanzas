package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Nota informativa: algo que conviene saber y no pide nada. Idea tomada del Alert de shadcn/ui.
 * Fondo selected, borde 1 border, radius-md, padding 12 por 16. Icono de 20 en primary arriba a
 * la izquierda, título label en text y cuerpo caption en text-muted. Plana, sin sombra ni toque.
 */
@Composable
fun AppAlert(
    title: String,
    body: String,
    icon: Painter,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.Md)
            .background(colors.selected)
            .border(AppSizes.Border, colors.border, AppShapes.Md)
            .padding(horizontal = AppSpacing.Space16, vertical = AppSpacing.Space12)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(AppSizes.IconSm),
        )
        Spacer(Modifier.width(AppSpacing.Space12))
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space4)) {
            Text(text = title, style = typography.label, color = colors.text)
            Text(text = body, style = typography.caption, color = colors.textMuted)
        }
    }
}

@ComponentPreviews
@Composable
private fun AppAlertPreview() {
    PreviewSurface {
        AppAlert(
            title = "Tus datos viven en este teléfono",
            body = "No salen de aquí ni se respaldan en la nube.",
            icon = painterResource(R.drawable.ic_lock),
        )
    }
}
