package com.leo.finanzas.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppAlpha
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

/**
 * Bloque de skeleton: color border, radius-sm y pulso de opacidad entre 40 % y 100 % en 1200 ms.
 * Con animaciones del sistema desactivadas queda fijo. No lleva texto ni cifras.
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = AppShapes.Sm,
) {
    val alpha = if (rememberAnimationsEnabled()) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        transition.animateFloat(
            initialValue = AppAlpha.SkeletonMin,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = AppMotion.SkeletonPulse / 2),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulso",
        ).value
    } else {
        1f
    }
    Box(
        modifier = modifier
            .alpha(alpha)
            .clip(shape)
            .background(AppTheme.colors.border),
    )
}

/** Barra que ocupa el alto de una línea del estilo dado, para que el skeleton no salte. */
@Composable
fun SkeletonTextLine(
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val height = with(LocalDensity.current) { style.lineHeight.toDp() }
    SkeletonBox(modifier = modifier.height(height))
}

/**
 * Agrupa un skeleton: lo oculta a lectores de pantalla y en su lugar anuncia "Cargando".
 */
@Composable
fun SkeletonGroup(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val loading = stringResource(R.string.a11y_cargando)
    Box(modifier = modifier.clearAndSetSemantics { contentDescription = loading }) {
        content()
    }
}

@ComponentPreviews
@Composable
private fun SkeletonPreview() {
    PreviewSurface {
        SkeletonGroup {
            Column {
                SkeletonBox(Modifier.size(AppSizes.IconContainer))
                Spacer(Modifier.height(AppSpacing.Space8))
                SkeletonTextLine(AppTheme.typography.label, Modifier.fillMaxWidth())
                Spacer(Modifier.height(AppSpacing.Space4))
                SkeletonTextLine(AppTheme.typography.caption, Modifier.width(AppSizes.RowTextInset))
            }
        }
    }
}
