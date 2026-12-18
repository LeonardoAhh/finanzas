package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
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
 * Estado vacío compacto (v1.7): centrado, padding 24. Una ilustración propia ([illustration]) o,
 * sin ella, un icono de 24 en un círculo fill de 56. Título bodyStrong, cuerpo caption en
 * text-muted y una acción opcional. Dice qué falta en una frase amable, sin datos de ejemplo.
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
    illustration: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Space24, vertical = AppSpacing.Space24),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
    ) {
        if (illustration != null) {
            illustration()
        } else {
            Box(
                modifier = Modifier
                    .size(AppSizes.IconContainerLg)
                    .clip(AppShapes.Full)
                    .background(colors.fill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(AppSizes.IconMd),
                )
            }
        }
        Spacer(Modifier.height(AppSpacing.Space4))
        Text(text = title, style = typography.bodyStrong, color = colors.text, textAlign = TextAlign.Center)
        Text(text = body, style = typography.caption, color = colors.textMuted, textAlign = TextAlign.Center)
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
