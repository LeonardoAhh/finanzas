package com.leo.finanzas.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.CompiTheme
import com.leo.finanzas.ui.theme.appShadow
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/**
 * Destino de la navegación inferior.
 *
 * @param badgeCount solo con conteo real; null o 0 no muestra insignia.
 */
@Immutable
data class AppBottomNavItem(
    val label: String,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int,
    val badgeCount: Int? = null,
)

/**
 * Navegación inferior flotante (v1.7): una píldora surface de 64 de alto, separada 12 de los
 * bordes y del inset de navegación, con sombra casi nula. El destino activo va sobre una píldora
 * fill que se desliza en 200 ms; su icono se rellena y su etiqueta pasa a text en peso 500.
 *
 * A la derecha, separado, el botón redondo de registrar ([onAction]): la acción principal de la
 * app al alcance desde cualquier pestaña, en lugar de la barra verde a todo lo ancho.
 */
@Composable
fun AppBottomNav(
    items: List<AppBottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    actionIcon: Painter? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val densidad = LocalDensity.current
    val animaciones = rememberAnimationsEnabled()
    var anchoFila by remember { mutableIntStateOf(0) }
    val anchoDestino = with(densidad) { (anchoFila / items.size.coerceAtLeast(1)).toDp() }
    val posicion by animateDpAsState(
        targetValue = anchoDestino * selectedIndex,
        animationSpec = if (animaciones) AppMotion.standard() else snap(),
        label = "pildoraDestino",
    )
    val pildora = AppShapes.Full
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.ScreenHorizontal),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space12),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(AppSizes.FloatingNavHeight)
                .appShadow(AppElevation.Overlay, pildora, colors.isDark)
                .clip(pildora)
                .background(colors.surfaceRaised)
                .padding(AppSpacing.Space4),
        ) {
            if (anchoFila > 0 && selectedIndex in items.indices) {
                Box(
                    modifier = Modifier
                        .offset(x = posicion)
                        .width(anchoDestino)
                        .fillMaxHeight()
                        .clip(pildora)
                        .background(colors.fill),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .onSizeChanged { anchoFila = it.width }
                    .selectableGroup(),
            ) {
                items.forEachIndexed { index, item ->
                    BottomNavDestination(
                        item = item,
                        selected = index == selectedIndex,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (onAction != null && actionIcon != null) {
            BotonAccion(icon = actionIcon, label = actionLabel, onClick = onAction)
        }
    }
}

/** El botón redondo de registrar: círculo primary de 64 con un + de 24. */
@Composable
private fun BotonAccion(icon: Painter, label: String?, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val haptica = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val forma = AppShapes.Full
    Box(
        modifier = Modifier
            .size(AppSizes.FloatingNavHeight)
            .pressScale(interactionSource)
            .appShadow(AppElevation.Overlay, forma, colors.isDark)
            .focusRing(forma, interactionSource)
            .clip(forma)
            .background(colors.primary)
            .pressedLayer(interactionSource, colors.onPrimary, forma)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = label,
                role = Role.Button,
            ) {
                haptica.performHapticFeedback(HapticFeedbackType.ContextClick)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painter = icon, contentDescription = label, tint = colors.onPrimary, modifier = Modifier.size(AppSizes.IconMd))
    }
}

@Composable
private fun BottomNavDestination(
    item: AppBottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val caption = AppTheme.typography.caption
    val color by animateColorAsState(
        targetValue = if (selected) colors.text else colors.textMuted,
        animationSpec = AppMotion.quick(),
        label = "colorDestino",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val shape = AppShapes.Full
    val badge = item.badgeCount?.takeIf { it > 0 }
    val badgeDescription = badge?.let { pluralStringResource(R.plurals.a11y_insignia, it, it) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .focusRing(shape, interactionSource)
            .clip(shape)
            .pressedLayer(interactionSource, color, shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { if (badgeDescription != null) stateDescription = badgeDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            // El relleno del icono entra con un fundido corto, junto con el color.
            Crossfade(targetState = selected, animationSpec = AppMotion.quick(), label = "iconoDestino") { activo ->
                Icon(
                    painter = painterResource(if (activo) item.selectedIcon else item.icon),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(AppSizes.IconMd),
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(AppShapes.Full)
                        .background(colors.accent)
                        .padding(horizontal = AppSpacing.Space4)
                        .clearAndSetSemantics {},
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = badge.toString(), style = caption, color = colors.surface)
                }
            }
        }
        Text(
            text = item.label,
            style = if (selected) caption.copy(fontWeight = FontWeight.Medium) else caption,
            color = color,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@ComponentPreviews
@Composable
private fun AppBottomNavPreview() {
    CompiTheme {
        AppBottomNav(
            items = listOf(
                AppBottomNavItem("Inicio", R.drawable.ic_home, R.drawable.ic_home_filled),
                AppBottomNavItem("Movimientos", R.drawable.ic_receipt_long, R.drawable.ic_receipt_long_filled, badgeCount = 3),
                AppBottomNavItem("Plan", R.drawable.ic_savings, R.drawable.ic_savings_filled),
                AppBottomNavItem("Ajustes", R.drawable.ic_settings, R.drawable.ic_settings_filled),
            ),
            selectedIndex = 0,
            onSelect = {},
            actionIcon = painterResource(R.drawable.ic_add),
            actionLabel = "Registrar",
            onAction = {},
        )
    }
}
