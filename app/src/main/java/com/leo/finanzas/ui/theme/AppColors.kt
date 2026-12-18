package com.leo.finanzas.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Tokens semánticos de color (DESIGN.md > Color > Tokens semánticos).
 * Cada token apunta a una primitiva. El token pressed no vive aquí: es el color del contenido
 * del elemento con [AppAlpha.Pressed], y lo aplica el modificador de capa presionada.
 */
@Immutable
data class AppColors(
    val bg: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val text: Color,
    val textMuted: Color,
    val border: Color,
    val borderStrong: Color,
    val selected: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val income: Color,
    val expense: Color,
    val danger: Color,
    val onDanger: Color,
    val scrim: Color,
    /** En oscuro la sombra casi no se ve: hojas y diálogos se distinguen con surfaceRaised. */
    val isDark: Boolean,
)

/** Opacidades con nombre. */
object AppAlpha {
    /** Capa al presionar: contenido al 10 %. */
    const val Pressed = 0.10f

    /** Velo detrás de hojas y diálogos: black al 40 %. */
    const val Scrim = 0.40f

    /** Mínimo del pulso de skeleton (40 % a 100 %). */
    const val SkeletonMin = 0.40f
}

internal val LightAppColors = AppColors(
    bg = Primitives.Paper50,
    surface = Primitives.White,
    surfaceRaised = Primitives.White,
    text = Primitives.Ink900,
    textMuted = Primitives.Ink600,
    border = Primitives.Mist200,
    borderStrong = Primitives.Ink400,
    selected = Primitives.Mist100,
    primary = Primitives.Green700,
    onPrimary = Primitives.White,
    accent = Primitives.Amber700,
    income = Primitives.Green700,
    expense = Primitives.Red700,
    danger = Primitives.Red700,
    onDanger = Primitives.White,
    scrim = Primitives.Black.copy(alpha = AppAlpha.Scrim),
    isDark = false,
)

internal val DarkAppColors = AppColors(
    bg = Primitives.Night900,
    surface = Primitives.Night800,
    surfaceRaised = Primitives.Night700,
    text = Primitives.Mist100,
    textMuted = Primitives.Mist400,
    border = Primitives.Night600,
    borderStrong = Primitives.Mist600,
    selected = Primitives.Night600,
    primary = Primitives.Green400,
    onPrimary = Primitives.Green950,
    accent = Primitives.Amber400,
    income = Primitives.Green400,
    expense = Primitives.Red300,
    danger = Primitives.Red300,
    onDanger = Primitives.Night900,
    scrim = Primitives.Black.copy(alpha = AppAlpha.Scrim),
    isDark = true,
)
