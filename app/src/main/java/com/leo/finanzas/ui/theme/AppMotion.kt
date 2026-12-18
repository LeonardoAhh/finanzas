package com.leo.finanzas.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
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

    /** Desaceleración al entrar. */
    val Enter = LinearOutSlowInEasing

    /** Aceleración al salir. */
    val Exit = FastOutLinearInEasing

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
