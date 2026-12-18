package com.leo.finanzas.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Escala tipográfica (DESIGN.md > Tipografía). Fuente del sistema, 7 tamaños, 3 pesos
 * (400, 500 y 700) y letter-spacing 0 en todo.
 *
 * [labelRegular] es label con peso 400: lo usan las opciones sin seleccionar de chip y segmento,
 * para que el estado se note también por peso (Patrón de seleccionado). No es un tamaño nuevo.
 */
@Immutable
data class AppTypography(
    val caption: TextStyle,
    val label: TextStyle,
    val labelRegular: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val title: TextStyle,
    val amount: TextStyle,
    /** Título de pantalla: grande y en negritas, como encabezado de la pestaña. */
    val display: TextStyle,
    /** La cifra protagonista: el saldo de Inicio y el monto del registro rápido. */
    val hero: TextStyle,
)

private fun estilo(tamanoSp: Int, lineaSp: Int, peso: FontWeight) = TextStyle(
    fontFamily = FontFamily.Default,
    fontSize = tamanoSp.sp,
    lineHeight = lineaSp.sp,
    fontWeight = peso,
    letterSpacing = 0.sp,
)

internal val DefaultAppTypography = AppTypography(
    caption = estilo(12, 16, FontWeight.Normal),
    label = estilo(14, 20, FontWeight.Medium),
    labelRegular = estilo(14, 20, FontWeight.Normal),
    body = estilo(16, 24, FontWeight.Normal),
    bodyStrong = estilo(16, 24, FontWeight.Medium),
    title = estilo(20, 28, FontWeight.Bold),
    amount = estilo(28, 36, FontWeight.Bold),
    display = estilo(32, 40, FontWeight.Bold),
    hero = estilo(48, 56, FontWeight.Bold),
)

/** Cifras tabulares para que los montos alineen en columna. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
