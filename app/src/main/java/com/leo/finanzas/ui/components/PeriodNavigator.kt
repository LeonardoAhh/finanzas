package com.leo.finanzas.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Navegador de periodo: anterior, nombre del periodo en label centrado y siguiente.
 *
 * - [nextEnabled] lo decide domain con la regla de Periodos y saldo (deshabilitado en el periodo
 *   actual, salvo movimientos con fecha futura).
 * - Si el periodo mostrado no es el actual ([showToday]), aparece Hoy en ghost a la derecha.
 * - El nombre del periodo se anuncia al cambiar.
 */
@Composable
fun PeriodNavigator(
    periodLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    nextEnabled: Boolean,
    showToday: Boolean,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconButton(
            icon = painterResource(R.drawable.ic_chevron_left),
            contentDescription = stringResource(R.string.periodo_anterior),
            onClick = onPrevious,
        )
        // El nombre cambia con un fundido corto, igual que los montos del periodo.
        Crossfade(
            targetState = periodLabel,
            animationSpec = AppMotion.quick(),
            modifier = Modifier
                .weight(1f)
                .semantics { liveRegion = LiveRegionMode.Polite },
            label = "nombrePeriodo",
        ) { nombre ->
            Text(
                text = nombre,
                style = AppTheme.typography.label,
                color = AppTheme.colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        AppIconButton(
            icon = painterResource(R.drawable.ic_chevron_right),
            contentDescription = stringResource(R.string.periodo_siguiente),
            onClick = onNext,
            enabled = nextEnabled,
        )
        // Hoy aparece y se va con un fundido corto, sin empujar de golpe el nombre del periodo.
        AnimatedVisibility(
            visible = showToday,
            enter = fadeIn(AppMotion.quick()) + expandHorizontally(AppMotion.quick()),
            exit = fadeOut(AppMotion.quick()) + shrinkHorizontally(AppMotion.quick()),
        ) {
            AppButton(
                text = stringResource(R.string.periodo_hoy),
                onClick = onToday,
                variant = AppButtonVariant.Ghost,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun PeriodNavigatorPreview() {
    PreviewSurface {
        Column {
            PeriodNavigator("Diciembre 2026", {}, {}, nextEnabled = false, showToday = false, onToday = {})
            PeriodNavigator("Noviembre 2026", {}, {}, nextEnabled = true, showToday = true, onToday = {})
        }
    }
}
