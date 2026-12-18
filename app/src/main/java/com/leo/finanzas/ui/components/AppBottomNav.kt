package com.leo.finanzas.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.FinanzasTheme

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
 * Navegación inferior: alto mínimo 64 más el inset de navegación, fondo surface y divisor arriba.
 * 3 destinos con icono de 24 y etiqueta caption. Activo: icono relleno y texto primary en peso 500.
 * Inactivo: text-muted. Sin indicador en píldora: una línea de 2 en primary, de 32 de ancho, va
 * sobre el divisor y se desliza al destino activo en 200 ms (idea de las pestañas animadas que
 * se ven en 21st.dev, llevada a una línea).
 */
@Composable
fun AppBottomNav(
    items: List<AppBottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val densidad = LocalDensity.current
    val animaciones = rememberAnimationsEnabled()
    var anchoFila by remember { mutableIntStateOf(0) }
    val anchoDestino = with(densidad) { (anchoFila / items.size.coerceAtLeast(1)).toDp() }
    val posicionLinea by animateDpAsState(
        targetValue = anchoDestino * selectedIndex + (anchoDestino - AppSizes.NavIndicatorWidth) / 2,
        animationSpec = if (animaciones) AppMotion.standard() else snap(),
        label = "lineaDestino",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .onSizeChanged { anchoFila = it.width },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AppDivider()
            if (anchoFila > 0 && selectedIndex in items.indices) {
                Box(
                    modifier = Modifier
                        .offset(x = posicionLinea)
                        .size(AppSizes.NavIndicatorWidth, AppSizes.BorderFocus)
                        .clip(AppShapes.Full)
                        .background(colors.primary),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .defaultMinSize(minHeight = AppSizes.BottomNavMinHeight)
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
        targetValue = if (selected) colors.primary else colors.textMuted,
        animationSpec = AppMotion.quick(),
        label = "colorDestino",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RectangleShape
    val badge = item.badgeCount?.takeIf { it > 0 }
    val badgeDescription = badge?.let { pluralStringResource(R.plurals.a11y_insignia, it, it) }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = AppSizes.BottomNavMinHeight)
            .focusRing(shape, interactionSource)
            .pressedLayer(interactionSource, color, shape)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { if (badgeDescription != null) stateDescription = badgeDescription }
            .padding(vertical = AppSpacing.Space8),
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
            // DESIGN.md > AppBottomNav: el destino activo lleva peso 500 sobre caption.
            style = if (selected) caption.copy(fontWeight = FontWeight.Medium) else caption,
            color = color,
            textAlign = TextAlign.Center,
        )
    }
}

@ComponentPreviews
@Composable
private fun AppBottomNavPreview() {
    FinanzasTheme {
        AppBottomNav(
            items = listOf(
                AppBottomNavItem("Inicio", R.drawable.ic_home, R.drawable.ic_home_filled),
                AppBottomNavItem("Movimientos", R.drawable.ic_receipt_long, R.drawable.ic_receipt_long_filled, badgeCount = 3),
                AppBottomNavItem("Ajustes", R.drawable.ic_settings, R.drawable.ic_settings_filled),
            ),
            selectedIndex = 0,
            onSelect = {},
        )
    }
}
