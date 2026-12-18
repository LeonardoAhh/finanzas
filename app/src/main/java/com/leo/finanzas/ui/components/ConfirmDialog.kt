package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppAlpha
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.appShadow
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Diálogo de confirmación. Solo para acciones destructivas o irreversibles.
 * Fondo surface-raised, radius-lg, padding 24, velo scrim. Título title y cuerpo body en text-muted.
 * Acciones a la derecha: ghost para cancelar y danger (o primary si [destructive] es false)
 * para confirmar, con verbos concretos.
 */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
    confirmLoading: Boolean = false,
) {
    Dialog(onDismissRequest = onDismiss) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(AppAlpha.Scrim) }
        ConfirmDialogContent(
            title = title,
            body = body,
            confirmText = confirmText,
            dismissText = dismissText,
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            destructive = destructive,
            confirmLoading = confirmLoading,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfirmDialogContent(
    title: String,
    body: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean,
    confirmLoading: Boolean,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .appShadow(AppElevation.Overlay, AppShapes.Lg, colors.isDark)
            .clip(AppShapes.Lg)
            .background(colors.surfaceRaised)
            .padding(AppSpacing.Space24),
    ) {
        Text(
            text = title,
            style = typography.title,
            color = colors.text,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(AppSpacing.Space8))
        Text(text = body, style = typography.body, color = colors.textMuted)
        Spacer(Modifier.height(AppSpacing.Space24))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.ButtonGap, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
        ) {
            AppButton(
                text = dismissText,
                onClick = onDismiss,
                variant = AppButtonVariant.Ghost,
                enabled = !confirmLoading,
            )
            AppButton(
                text = confirmText,
                onClick = onConfirm,
                variant = if (destructive) AppButtonVariant.Danger else AppButtonVariant.Primary,
                loading = confirmLoading,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun ConfirmDialogPreview() {
    PreviewSurface {
        ConfirmDialogContent(
            title = "Borrar este gasto de $450.00 en Comida",
            body = "Esta acción no se puede deshacer.",
            confirmText = "Borrar",
            dismissText = "Cancelar",
            onConfirm = {},
            onDismiss = {},
            destructive = true,
            confirmLoading = false,
        )
    }
}
