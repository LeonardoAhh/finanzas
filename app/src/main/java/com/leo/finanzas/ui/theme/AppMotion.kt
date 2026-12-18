package com.leo.finanzas.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Duraciones y curvas cerradas (DESIGN.md > Movimiento y microinteracciones). */
object AppMotion {
    /** Respuesta al toque, cambio de chip y segmento, fundido de montos. */
    const val Quick = 120

    /** Hojas, diálogos y cambio de pantalla. */
    const val Standard = 200

    /** Un ciclo completo del pulso de skeleton. */
    const val SkeletonPulse = 1200

    /** Tiempo que AppSnackbar queda visible antes de irse sola. */
    const val SnackbarVisibleMillis = 4000L

    /** Escala al presionar botones y chips: se hunde apenas, sin rebote. */
    const val PressScale = 0.97f

    /** Escala al presionar tarjetas: más sutil, porque son grandes. */
    const val PressScaleCard = 0.99f

    /** Desaceleración al entrar. */
    val Enter = LinearOutSlowInEasing

    /** Aceleración al salir. */
    val Exit = FastOutLinearInEasing

    /**
     * Resorte rápido para el cambio de forma al presionar (M3 Expressive): rigidez 800 y
     * amortiguación 0.6, un sobrepaso apenas visible en las esquinas, nunca en posición.
     */
    fun <T> pressSpring(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> quick(): TweenSpec<T> = tween(durationMillis = Quick, easing = Enter)

    fun <T> standard(): TweenSpec<T> = tween(durationMillis = Standard, easing = Enter)
}

/**
 * false si el sistema tiene las animaciones desactivadas (escala de animación en 0).
 * Con animaciones desactivadas: transiciones en 0 y skeleton sin pulso.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) != 0f
    }
}
