package com.leo.finanzas.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.ParTono

/**
 * Fila de movimiento. Alto mínimo 56, padding 12 por 16. Tocar abre el detalle.
 *
 * Izquierda: icono de categoría de 20 en un contenedor de 40 con el tono suave de la categoría
 * ([iconTone]); sin tono, fondo bg e icono text-muted. Con [highlighted], fondo selected: marca
 * la última fila que se abrió, para que al volver se vea dónde ibas.
 * Centro: título label y subtítulo caption (categoría y fecha). Derecha: monto body-strong
 * con signo y color. Se anuncia como una sola unidad con [accessibilityLabel]; ver
 * [movementRowDescription].
 *
 * Entre filas va AppDivider(startInset = AppSizes.RowTextInset).
 */
@Composable
fun MovementRow(
    title: String,
    subtitle: String,
    icon: Painter,
    amountCentavos: Long,
    tipo: TipoMovimiento,
    accessibilityLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTone: ParTono? = null,
    highlighted: Boolean = false,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RectangleShape
    val fondo by animateColorAsState(
        targetValue = if (highlighted) colors.selected else Color.Transparent,
        animationSpec = AppMotion.standard(),
        label = "filaResaltada",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(fondo)
            .defaultMinSize(minHeight = AppSizes.RowMinHeight)
            .focusRing(shape, interactionSource)
            .pressedLayer(interactionSource, colors.text, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                contentDescription = accessibilityLabel
                role = Role.Button
                this.onClick(label = null) { onClick(); true }
            }
            .padding(rowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(AppSizes.IconContainer)
                .clip(AppShapes.Full)
                .background(iconTone?.fondo ?: colors.bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTone?.icono ?: colors.textMuted,
                modifier = Modifier.size(AppSizes.IconSm),
            )
        }
        Spacer(Modifier.width(AppSpacing.Space12))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typography.label, color = colors.text)
            Text(text = subtitle, style = typography.caption, color = colors.textMuted)
        }
        Spacer(Modifier.width(AppSpacing.Space12))
        AmountText(
            centavos = amountCentavos,
            tipo = if (tipo == TipoMovimiento.INGRESO) TipoMonto.INGRESO else TipoMonto.GASTO,
            size = AmountSize.Row,
        )
    }
}

private val rowPadding = PaddingValues(
    horizontal = AppSpacing.RowHorizontal,
    vertical = AppSpacing.RowVertical,
)

/**
 * Frase de una fila para lectores de pantalla: "Gasto de 450 pesos en Comida, 18 de diciembre".
 * Nunca lee símbolos sueltos.
 */
@Composable
fun movementRowDescription(
    tipo: TipoMovimiento,
    amountCentavos: Long,
    categoryName: String,
    dateText: String,
): String {
    val monto = FormateadorMontos.formatear(
        amountCentavos,
        if (tipo == TipoMovimiento.INGRESO) TipoMonto.INGRESO else TipoMonto.GASTO,
    )
    val amount = amountAccessibilityPhrase(monto, withSign = false)
    val template = if (tipo == TipoMovimiento.INGRESO) {
        R.string.a11y_movimiento_ingreso
    } else {
        R.string.a11y_movimiento_gasto
    }
    return stringResource(template, amount, categoryName, dateText)
}

/** Skeleton gemelo: bloque de 40, dos barras de texto y una de monto, en los mismos lugares. */
@Composable
fun MovementRowSkeleton(modifier: Modifier = Modifier) {
    val typography = AppTheme.typography
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = AppSizes.RowMinHeight)
            .padding(rowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        SkeletonBox(Modifier.size(AppSizes.IconContainer))
        Spacer(Modifier.width(AppSpacing.Space12))
        Column(modifier = Modifier.weight(1f)) {
            SkeletonTextLine(typography.label, Modifier.fillMaxWidth(SkeletonTitleFraction))
            Spacer(Modifier.height(AppSpacing.Space4))
            SkeletonTextLine(typography.caption, Modifier.fillMaxWidth(SkeletonSubtitleFraction))
        }
        Spacer(Modifier.width(AppSpacing.Space12))
        SkeletonTextLine(typography.bodyStrong, Modifier.width(AppSizes.RowTextInset))
    }
}

private const val SkeletonTitleFraction = 0.6f
private const val SkeletonSubtitleFraction = 0.4f

@ComponentPreviews
@Composable
private fun MovementRowPreview() {
    PreviewSurface {
        AppCard(contentPadding = PaddingValues()) {
            MovementRow(
                title = "Súper",
                subtitle = "Comida · Hoy",
                icon = painterResource(R.drawable.ic_restaurant),
                amountCentavos = 45_000,
                tipo = TipoMovimiento.GASTO,
                accessibilityLabel = "Gasto de 450 pesos en Comida, 18 de diciembre",
                onClick = {},
            )
            AppDivider(startInset = AppSizes.RowTextInset)
            MovementRow(
                title = "Nómina semanal",
                subtitle = "Nómina · Ayer",
                icon = painterResource(R.drawable.ic_payments),
                amountCentavos = 850_000,
                tipo = TipoMovimiento.INGRESO,
                accessibilityLabel = "Ingreso de 8,500 pesos en Nómina, 17 de diciembre",
                onClick = {},
            )
            AppDivider(startInset = AppSizes.RowTextInset)
            SkeletonGroup { MovementRowSkeleton() }
        }
    }
}
