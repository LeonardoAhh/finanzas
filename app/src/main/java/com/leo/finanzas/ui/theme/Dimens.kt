package com.leo.finanzas.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Escala única de espaciado (DESIGN.md > Espaciado y padding). Unidad base 4. */
object AppSpacing {
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space24 = 24.dp
    val Space32 = 32.dp

    val ScreenHorizontal = Space16
    val SectionGap = Space24
    val CardPadding = Space16
    val RowVertical = Space12
    val RowHorizontal = Space16
    val IconTextGap = Space8
    val ButtonGap = Space12
}

/** Radios (DESIGN.md > Radius y bordes). */
object AppRadius {
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
}

object AppShapes {
    val Sm = RoundedCornerShape(AppRadius.Sm)
    val Md = RoundedCornerShape(AppRadius.Md)
    val Lg = RoundedCornerShape(AppRadius.Lg)

    /** Hojas inferiores: radius-lg solo arriba. */
    val LgTop = RoundedCornerShape(topStart = AppRadius.Lg, topEnd = AppRadius.Lg)

    /** Solo avatar, agarre de hoja y punto de estado. Nunca botones ni tarjetas. */
    val Full = CircleShape
}

/** Tamaños con nombre usados por los componentes. */
object AppSizes {
    /** Área táctil mínima y alto mínimo de botones e inputs. */
    val TouchTarget = 48.dp
    val RowMinHeight = 56.dp
    val TopBarMinHeight = 56.dp
    val BottomNavMinHeight = 64.dp
    val ChipMinHeight = 36.dp
    val SegmentOptionMinHeight = 40.dp

    /** Iconos: 20 en botones y filas, 24 en navegación y barra superior. */
    val IconSm = 20.dp
    val IconMd = 24.dp
    val IconContainer = 40.dp
    val IconContainerLg = 56.dp
    val IconXs = 18.dp

    // Interruptor: riel de 52 por 32; perilla de 16 apagado, 24 encendido y 28 al presionar.
    val SwitchWidth = 52.dp
    val SwitchHeight = 32.dp
    val SwitchThumbOff = 16.dp
    val SwitchThumbOn = 24.dp
    val SwitchThumbPressed = 28.dp

    val SheetHandleWidth = 32.dp
    val SheetHandleHeight = 4.dp

    // Barra de proporción: saldo en Inicio y categorías en Detalle del periodo.
    val ProportionBarHeight = 8.dp

    val Border = 1.dp
    val BorderFocus = 2.dp
    val FocusOffset = 2.dp
    val ProgressStroke = 2.dp

    /** Hoja inferior, diálogo, snackbar y botón flotante, solo en claro. */
    val Elevation = 6.dp

    /** Inicio del texto en una fila con icono: 16 + 40 + 12 = 68. Ahí empieza el divisor. */
    val RowTextInset = AppSpacing.RowHorizontal + IconContainer + AppSpacing.Space12
}
