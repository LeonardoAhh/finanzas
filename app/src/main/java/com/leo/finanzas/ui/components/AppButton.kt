package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppColors
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppRadius
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/** Variantes de botón (DESIGN.md > Botones). */
enum class AppButtonVariant {
    /** Una por pantalla: la acción principal. */
    Primary,

    /** Acción alternativa. */
    Secondary,

    /** Acción menor, sin caja. */
    Ghost,

    /** Confirmar algo destructivo. */
    Danger,

    /** Abrir una acción destructiva sin que grite, como Borrar movimiento. */
    DangerGhost,
}

/** Mitad del alto mínimo: con 48 de alto las esquinas quedan en semicírculo. */
private val RadioPildora = AppSizes.TouchTarget / 2

@Immutable
private data class ButtonColors(
    val container: Color,
    val content: Color,
    val border: Color?,
)

private fun buttonColors(variant: AppButtonVariant, enabled: Boolean, colors: AppColors): ButtonColors {
    val boxed = variant == AppButtonVariant.Primary ||
        variant == AppButtonVariant.Secondary ||
        variant == AppButtonVariant.Danger
    if (!enabled) {
        // Deshabilitado: fondo border y texto text-muted; en ghost, solo texto text-muted.
        return ButtonColors(
            container = if (boxed) colors.fill else Color.Transparent,
            content = colors.textMuted,
            border = null,
        )
    }
    return when (variant) {
        AppButtonVariant.Primary -> ButtonColors(colors.primary, colors.onPrimary, null)
        AppButtonVariant.Secondary -> ButtonColors(colors.fill, colors.text, null)
        AppButtonVariant.Ghost -> ButtonColors(Color.Transparent, colors.primary, null)
        AppButtonVariant.Danger -> ButtonColors(colors.danger, colors.onDanger, null)
        AppButtonVariant.DangerGhost -> ButtonColors(Color.Transparent, colors.danger, null)
    }
}

/**
 * Botón de la app en píldora (v1.7). Alto mínimo 48, padding horizontal 20, texto label,
 * icono opcional de 20 con gap de 8.
 *
 * Cargando: conserva ancho y alto, muestra un indicador de 20 en el color del texto y no acepta
 * toques. Texto siempre con verbo concreto: Registrar gasto, Borrar movimiento.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
    icon: Painter? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
) {
    val colors = buttonColors(variant, enabled, AppTheme.colors)
    val interactionSource = remember { MutableInteractionSource() }
    // Píldora en reposo; al presionar, las esquinas se cierran a radius-md con un resorte rápido.
    val presionado by interactionSource.collectIsPressedAsState()
    val animaciones = rememberAnimationsEnabled()
    val radio by animateDpAsState(
        targetValue = if (presionado && enabled && !loading) AppRadius.Md else RadioPildora,
        animationSpec = if (animaciones) AppMotion.pressSpring<Dp>() else snap<Dp>(),
        label = "radioBoton",
    )
    val shape = RoundedCornerShape(radio)
    val loadingDescription = stringResource(R.string.a11y_cargando)

    Box(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = AppSizes.TouchTarget, minHeight = AppSizes.TouchTarget)
            .focusRing(shape, interactionSource)
            .clip(shape)
            .background(colors.container)
            .then(
                if (colors.border != null) {
                    Modifier.border(AppSizes.Border, colors.border, shape)
                } else {
                    Modifier
                },
            )
            .pressedLayer(interactionSource, colors.content, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { if (loading) stateDescription = loadingDescription }
            .padding(horizontal = AppSpacing.Space16 + AppSpacing.Space4),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.alpha(if (loading) 0f else 1f),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.IconTextGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = colors.content,
                    modifier = Modifier.size(AppSizes.IconSm),
                )
            }
            Text(
                text = text,
                style = AppTheme.typography.label,
                color = colors.content,
                textAlign = TextAlign.Center,
            )
        }
        if (loading) {
            CircularProgressIndicator(
                color = colors.content,
                strokeWidth = AppSizes.ProgressStroke,
                modifier = Modifier.size(AppSizes.IconSm),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun AppButtonPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.ButtonGap)) {
            AppButton(
                text = "Registrar movimiento",
                onClick = {},
                icon = painterResource(R.drawable.ic_add),
                fullWidth = true,
            )
            AppButton(text = "Editar movimiento", onClick = {}, variant = AppButtonVariant.Secondary)
            AppButton(text = "Ver todos", onClick = {}, variant = AppButtonVariant.Ghost)
            AppButton(text = "Borrar", onClick = {}, variant = AppButtonVariant.Danger)
            AppButton(text = "Borrar movimiento", onClick = {}, variant = AppButtonVariant.DangerGhost)
            AppButton(text = "Guardar gasto", onClick = {}, enabled = false)
            AppButton(text = "Guardar gasto", onClick = {}, loading = true)
        }
    }
}
