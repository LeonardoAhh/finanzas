package com.leo.finanzas.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberTouchExplorationEnabled
import kotlinx.coroutines.delay

/**
 * Aviso que confirma una acción ya hecha, como movimiento guardado o borrado con deshacer.
 * No pide decisiones. Fondo surface-raised, borde 1 border, texto label, radius-md, padding 12 por 16.
 * Una acción ghost opcional, como Deshacer.
 */
@Composable
fun AppSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(if (colors.isDark) 0.dp else AppSizes.Elevation, AppShapes.Md)
            .clip(AppShapes.Md)
            .background(colors.surfaceRaised)
            .border(AppSizes.Border, colors.border, AppShapes.Md)
            .defaultMinSize(minHeight = AppSizes.TouchTarget)
            .padding(
                start = AppSpacing.Space16,
                end = if (actionText != null) AppSpacing.Space4 else AppSpacing.Space16,
                top = if (actionText != null) 0.dp else AppSpacing.Space12,
                bottom = if (actionText != null) 0.dp else AppSpacing.Space12,
            )
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = AppTheme.typography.label,
            color = colors.text,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = AppSpacing.Space12),
        )
        if (actionText != null) {
            Spacer(Modifier.width(AppSpacing.Space8))
            AppButton(text = actionText, onClick = onAction, variant = AppButtonVariant.Ghost)
        }
    }
}

/** Un aviso a mostrar. [id] distingue dos avisos con el mismo texto. */
@Immutable
data class AppSnackbarMessage(
    val message: String,
    val actionText: String? = null,
    val onAction: () -> Unit = {},
    val id: Long = System.nanoTime(),
)

/** Estado del aviso: uno a la vez. Mostrar uno nuevo reemplaza al anterior. */
@Stable
class AppSnackbarState {
    var current: AppSnackbarMessage? by mutableStateOf(null)
        private set

    fun show(message: AppSnackbarMessage) {
        current = message
    }

    fun dismiss(message: AppSnackbarMessage? = current) {
        if (message != null && current?.id == message.id) current = null
    }
}

@Composable
fun rememberAppSnackbarState(): AppSnackbarState = remember { AppSnackbarState() }

/**
 * Muestra el aviso actual. Dura 4 segundos y se va solo, salvo si tiene acción y TalkBack está
 * activo: entonces espera a que se use. La pantalla lo coloca 16 por encima de su barra fija
 * más alta.
 */
@Composable
fun AppSnackbarHost(
    state: AppSnackbarState,
    modifier: Modifier = Modifier,
) {
    val message = state.current
    val touchExploration = rememberTouchExplorationEnabled()
    LaunchedEffect(message, touchExploration) {
        if (message != null && !(touchExploration && message.actionText != null)) {
            delay(AppMotion.SnackbarVisibleMillis)
            state.dismiss(message)
        }
    }
    var lastShown by remember { mutableStateOf<AppSnackbarMessage?>(null) }
    if (message != null) lastShown = message

    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = fadeIn(AppMotion.standard()),
        exit = fadeOut(AppMotion.standard()),
    ) {
        lastShown?.let { shown ->
            AppSnackbar(
                message = shown.message,
                actionText = shown.actionText,
                onAction = {
                    shown.onAction()
                    state.dismiss(shown)
                },
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun AppSnackbarPreview() {
    PreviewSurface {
        AppSnackbar(message = "Movimiento guardado", actionText = "Deshacer")
    }
}
