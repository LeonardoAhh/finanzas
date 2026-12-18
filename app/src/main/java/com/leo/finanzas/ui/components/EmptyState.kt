package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Estado vacío: centrado, padding 32. Icono de 24 en text-muted dentro de un círculo de 56 en bg
 * con borde, título label en text, cuerpo body
 * en text-muted y una acción ghost o primary. Dice qué falta y qué hacer, sin ilustraciones
 * genéricas ni datos de ejemplo disfrazados.
 */
@Composable
fun EmptyState(
    icon: Painter,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
    actionVariant: AppButtonVariant = AppButtonVariant.Ghost,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppSpacing.Space32),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
    ) {
        Box(
            modifier = Modifier
                .size(AppSizes.IconContainerLg)
                .clip(AppShapes.Full)
                .background(colors.bg)
                .border(AppSizes.Border, colors.border, AppShapes.Full),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(AppSizes.IconMd),
            )
        }
        Spacer(Modifier.height(AppSpacing.Space4))
        Text(text = title, style = typography.label, color = colors.text, textAlign = TextAlign.Center)
        Text(text = body, style = typography.body, color = colors.textMuted, textAlign = TextAlign.Center)
        if (actionText != null) {
            Spacer(Modifier.height(AppSpacing.Space8))
            AppButton(text = actionText, onClick = onAction, variant = actionVariant)
        }
    }
}

@ComponentPreviews
@Composable
private fun EmptyStatePreview() {
    PreviewSurface {
        EmptyState(
            icon = painterResource(R.drawable.ic_receipt_long),
            title = "Aún no hay movimientos en este periodo",
            body = "Registra el primero desde Inicio.",
            actionText = "Ir a Inicio",
        )
    }
}
