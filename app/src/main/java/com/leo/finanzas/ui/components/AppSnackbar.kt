package com.leo.finanzas.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.annotation.DrawableRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled
import kotlin.math.abs
import kotlinx.coroutines.launch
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.appShadow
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
    icon: Painter? = null,
    iconTint: Color? = null,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .appShadow(AppElevation.Overlay, AppShapes.Md, colors.isDark)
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
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint ?: colors.textMuted,
                modifier = Modifier.size(AppSizes.IconSm),
            )
            Spacer(Modifier.width(AppSpacing.Space12))
        }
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

/** Tono del icono de un aviso: hecho en primary, borrado o aviso neutro en text-muted. */
enum class TonoAviso { HECHO, NEUTRO }

/**
 * Un aviso a mostrar. [id] distingue dos avisos con el mismo texto. [icon] es un drawable opcional
 * que va a la izquierda del texto, como en los avisos de Sonner que usa shadcn/ui.
 */
@Immutable
data class AppSnackbarMessage(
    val message: String,
    val actionText: String? = null,
    val onAction: () -> Unit = {},
    @param:DrawableRes val icon: Int? = null,
    val tono: TonoAviso = TonoAviso.NEUTRO,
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

    val animaciones = rememberAnimationsEnabled()
    val densidad = LocalDensity.current
    val subida = with(densidad) { AppSpacing.Space16.roundToPx() }

    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        // Entra subiendo 16 desde abajo con un fundido y sale igual, de regreso hacia abajo.
        enter = if (animaciones) {
            fadeIn(AppMotion.standard()) + slideInVertically(AppMotion.standard()) { subida }
        } else {
            EnterTransition.None
        },
        exit = if (animaciones) {
            fadeOut(AppMotion.quick()) + slideOutVertically(AppMotion.quick()) { subida }
        } else {
            ExitTransition.None
        },
    ) {
        lastShown?.let { shown ->
            // Se puede deslizar hacia un lado para quitarlo. Al pasar un tercio de su ancho se va;
            // si no, regresa a su lugar.
            val desplazamiento = remember(shown.id) { Animatable(0f) }
            val alcance = rememberCoroutineScope()
            var ancho by remember { mutableIntStateOf(1) }
            AppSnackbar(
                message = shown.message,
                icon = shown.icon?.let { painterResource(it) },
                iconTint = when (shown.tono) {
                    TonoAviso.HECHO -> AppTheme.colors.primary
                    TonoAviso.NEUTRO -> AppTheme.colors.textMuted
                },
                actionText = shown.actionText,
                onAction = {
                    shown.onAction()
                    state.dismiss(shown)
                },
                modifier = Modifier
                    .onSizeChanged { ancho = it.width.coerceAtLeast(1) }
                    .graphicsLayer {
                        translationX = desplazamiento.value
                        alpha = 1f - (abs(desplazamiento.value) / ancho).coerceIn(0f, 1f)
                    }
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            alcance.launch { desplazamiento.snapTo(desplazamiento.value + delta) }
                        },
                        onDragStopped = { velocidad ->
                            alcance.launch {
                                val lejos = abs(desplazamiento.value) > ancho / 3f || abs(velocidad) > ancho * 2f
                                if (lejos) {
                                    val haciaDerecha = desplazamiento.value + velocidad / 10f >= 0f
                                    val destino = if (haciaDerecha) ancho.toFloat() else -ancho.toFloat()
                                    desplazamiento.animateTo(destino, AppMotion.quick())
                                    state.dismiss(shown)
                                } else {
                                    desplazamiento.animateTo(0f, AppMotion.quick())
                                }
                            }
                        },
                    ),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun AppSnackbarPreview() {
    PreviewSurface {
        AppSnackbar(
            message = "Movimiento guardado",
            icon = painterResource(com.leo.finanzas.R.drawable.ic_check),
            iconTint = AppTheme.colors.primary,
            actionText = "Deshacer",
        )
    }
}
