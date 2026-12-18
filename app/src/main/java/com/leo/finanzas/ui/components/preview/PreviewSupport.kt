package com.leo.finanzas.ui.components.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.FinanzasTheme

/** Cada componente se revisa en claro, en oscuro y con texto al 200 %. */
@Preview(name = "Claro", uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Texto al 200 %", fontScale = 2f)
annotation class ComponentPreviews

/** Fondo bg y padding de pantalla para previews. Solo previews: nunca en la app. */
@Composable
internal fun PreviewSurface(content: @Composable () -> Unit) {
    FinanzasTheme {
        Box(
            modifier = Modifier
                .background(AppTheme.colors.bg)
                .padding(AppSpacing.ScreenHorizontal),
        ) {
            content()
        }
    }
}
