package com.leo.finanzas.ui.screens.bloqueo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Pantalla de bloqueo: tapa toda la app mientras no se confirme huella, rostro o PIN.
 * Mismo esqueleto que EstadoVacio, centrado, con candado en el círculo de 56 en selected y una sola
 * acción primaria. No muestra ningún dato: ni saldo ni movimientos.
 */
@Composable
fun PantallaBloqueo(onDesbloquear: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val nombre = stringResource(R.string.app_name)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(AppSpacing.Space32),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
        ) {
            Box(
                modifier = Modifier
                    .size(AppSizes.IconContainerLg)
                    .clip(AppShapes.Full)
                    .background(colors.selected)
                    .border(AppSizes.Border, colors.border, AppShapes.Full),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(AppSizes.IconMd),
                )
            }
            Spacer(Modifier.height(AppSpacing.Space8))
            Text(
                text = stringResource(R.string.bloqueo_titulo, nombre),
                style = typography.title,
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.bloqueo_cuerpo),
                style = typography.body,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(AppSpacing.Space16))
            AppButton(
                text = stringResource(R.string.bloqueo_desbloquear),
                onClick = onDesbloquear,
                icon = painterResource(R.drawable.ic_fingerprint),
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun PantallaBloqueoPreview() {
    PreviewSurface {
        PantallaBloqueo(onDesbloquear = {})
    }
}
