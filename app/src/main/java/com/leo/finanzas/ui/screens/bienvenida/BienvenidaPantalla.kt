package com.leo.finanzas.ui.screens.bienvenida

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.IlustracionCompi
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/**
 * Bienvenida: se ve una sola vez. Compi se presenta, dice en tres puntos qué hace y que todo se
 * queda en el teléfono, y deja empezar.
 */
@Composable
fun BienvenidaPantalla(onEmpezar: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val animaciones = rememberAnimationsEnabled()
    val entrada = remember { Animatable(if (animaciones) 0f else 1f) }
    LaunchedEffect(Unit) { entrada.animateTo(1f, tween(durationMillis = AppMotion.Standard * 2, easing = AppMotion.Enter)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.ScreenHorizontal),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    alpha = entrada.value
                    translationY = (1f - entrada.value) * AppSpacing.Space24.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(AppSpacing.Space32))
            IlustracionCompi()
            Spacer(Modifier.height(AppSpacing.Space24))
            Text(
                text = stringResource(R.string.bienvenida_titulo),
                style = AppTheme.typography.display,
                color = colors.text,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(AppSpacing.Space8))
            Text(
                text = stringResource(R.string.bienvenida_cuerpo),
                style = AppTheme.typography.body,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(AppSpacing.Space32))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.Xl)
                    .background(colors.surface)
                    .padding(AppSpacing.CardPadding),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16),
            ) {
                Punto(R.drawable.ic_add, R.string.bienvenida_punto_registrar)
                Punto(R.drawable.ic_savings, R.string.bienvenida_punto_plan)
                Punto(R.drawable.ic_lock, R.string.bienvenida_punto_privado)
            }
            Spacer(Modifier.height(AppSpacing.Space24))
        }
        AppButton(
            text = stringResource(R.string.bienvenida_empezar),
            onClick = onEmpezar,
            fullWidth = true,
            modifier = Modifier.padding(vertical = AppSpacing.Space16),
        )
    }
}

@Composable
private fun Punto(icono: Int, texto: Int) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(AppSizes.IconContainer)
                .clip(AppShapes.Full)
                .background(colors.fill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = colors.text,
                modifier = Modifier.size(AppSizes.IconSm),
            )
        }
        Spacer(Modifier.width(AppSpacing.Space12))
        Text(
            text = stringResource(texto),
            style = AppTheme.typography.body,
            color = colors.text,
            modifier = Modifier.weight(1f),
        )
    }
}
