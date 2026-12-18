package com.leo.finanzas.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.leo.finanzas.domain.model.TonoCategoria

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
    /** Relleno suave: píldoras, chips sin elegir, acciones redondas, teclas y riel del segmentado. */
    val fill: Color,
    /** Fondo fuerte de lo elegido en un chip (tinta en claro, niebla en oscuro). */
    val inverse: Color,
    val onInverse: Color,
    /** Fondo suave e icono de cada tono de categoría. */
    val tonos: Map<TonoCategoria, ParTono>,
    /** En oscuro la sombra casi no se ve: hojas y diálogos se distinguen con surfaceRaised. */
    val isDark: Boolean,
) {
    fun tono(tono: TonoCategoria): ParTono = tonos.getValue(tono)
}

/** Un tono de categoría: [fondo] para el contenedor del icono e [icono] para el icono y su barra. */
@Immutable
data class ParTono(val fondo: Color, val icono: Color)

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
    bg = Primitives.Paper100,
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
    fill = Primitives.Gray150,
    inverse = Primitives.Ink900,
    onInverse = Primitives.White,
    tonos = mapOf(
        TonoCategoria.OCRE to ParTono(Primitives.Ocre100, Primitives.Ocre700),
        TonoCategoria.AZUL to ParTono(Primitives.Azul100, Primitives.Azul700),
        TonoCategoria.TURQUESA to ParTono(Primitives.Turquesa100, Primitives.Turquesa700),
        TonoCategoria.VIOLETA to ParTono(Primitives.Violeta100, Primitives.Violeta700),
        TonoCategoria.ROSA to ParTono(Primitives.Rosa100, Primitives.Rosa700),
        TonoCategoria.CIRUELA to ParTono(Primitives.Ciruela100, Primitives.Ciruela700),
        TonoCategoria.SALVIA to ParTono(Primitives.Salvia100, Primitives.Salvia700),
        TonoCategoria.PIZARRA to ParTono(Primitives.Pizarra100, Primitives.Pizarra700),
    ),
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
    fill = Primitives.Night700,
    inverse = Primitives.Mist100,
    onInverse = Primitives.Night900,
    tonos = mapOf(
        TonoCategoria.OCRE to ParTono(Primitives.Ocre900, Primitives.Ocre300),
        TonoCategoria.AZUL to ParTono(Primitives.Azul900, Primitives.Azul300),
        TonoCategoria.TURQUESA to ParTono(Primitives.Turquesa900, Primitives.Turquesa300),
        TonoCategoria.VIOLETA to ParTono(Primitives.Violeta900, Primitives.Violeta300),
        TonoCategoria.ROSA to ParTono(Primitives.Rosa900, Primitives.Rosa300),
        TonoCategoria.CIRUELA to ParTono(Primitives.Ciruela900, Primitives.Ciruela300),
        TonoCategoria.SALVIA to ParTono(Primitives.Salvia900, Primitives.Salvia300),
        TonoCategoria.PIZARRA to ParTono(Primitives.Pizarra900, Primitives.Pizarra300),
    ),
    isDark = true,
)
