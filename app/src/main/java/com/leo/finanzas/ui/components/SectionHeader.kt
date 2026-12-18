package com.leo.finanzas.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Encabezado de sección: título label en text y acción ghost opcional a la derecha con verbo
 * concreto, como Ver todos. Con acción, alto mínimo 48; sin acción, padding vertical de 8.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    val hasAction = actionText != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (hasAction) {
                    Modifier.defaultMinSize(minHeight = AppSizes.TouchTarget)
                } else {
                    Modifier.padding(vertical = AppSpacing.Space8)
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = AppTheme.typography.label,
            color = AppTheme.colors.text,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (actionText != null) {
            AppButton(text = actionText, onClick = onAction, variant = AppButtonVariant.Ghost)
        }
    }
}

@ComponentPreviews
@Composable
private fun SectionHeaderPreview() {
    PreviewSurface {
        Column {
            SectionHeader(title = "Movimientos recientes", actionText = "Ver todos")
            SectionHeader(title = "Gastos por categoría")
        }
    }
}
