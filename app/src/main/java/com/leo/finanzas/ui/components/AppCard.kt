package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.appShadow
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Tarjeta: fondo surface, borde 1 border, radius-md, padding 16 y sombra tenue de 2 en claro
 * ([AppElevation.Card]); la de Inicio usa [AppElevation.Raised]. Al presionar se hunde.
 *
 * Tocable solo si abre un detalle: entonces lleva capa pressed y [onClickLabel] dice a dónde lleva.
 * Sin tarjetas dentro de tarjetas: adentro van filas, textos y divisores.
 * Para listas de filas se pasa contentPadding = PaddingValues() y las filas ponen su padding.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(AppSpacing.CardPadding),
    elevation: Dp = AppElevation.Card,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    val shape = AppShapes.Md
    val interactionSource = remember { MutableInteractionSource() }
    // Una tarjeta tocable se hunde al presionarla: pierde su sombra en 120 ms y vuelve al soltar.
    val presionada by interactionSource.collectIsPressedAsState()
    val sombra by animateDpAsState(
        targetValue = if (onClick != null && presionada) AppElevation.Flat else elevation,
        animationSpec = AppMotion.quick(),
        label = "sombraTarjeta",
    )

    val clickModifier = if (onClick != null) {
        Modifier
            .pressedLayer(interactionSource, colors.text, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.pressScale(interactionSource, AppMotion.PressScaleCard) else Modifier)
            .focusRing(shape, interactionSource)
            .appShadow(sombra, shape, colors.isDark)
            .clip(shape)
            .background(colors.surface)
            .border(AppSizes.Border, colors.border, shape)
            .then(clickModifier)
            .padding(contentPadding),
        content = content,
    )
}

@ComponentPreviews
@Composable
private fun AppCardPreview() {
    PreviewSurface {
        AppCard(onClick = {}, onClickLabel = "Abrir detalle del periodo") {
            Text("Saldo del periodo", style = AppTheme.typography.caption, color = AppTheme.colors.textMuted)
            AmountText(centavos = 1_250_000, tipo = TipoMonto.SALDO, size = AmountSize.Main)
        }
    }
}
