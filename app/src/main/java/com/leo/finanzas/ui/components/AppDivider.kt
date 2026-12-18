package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Divisor de 1 en color border. Decorativo: no se anuncia.
 * Entre filas con icono se usa startInset = AppSizes.RowTextInset, alineado con el texto.
 */
@Composable
fun AppDivider(
    modifier: Modifier = Modifier,
    startInset: Dp = 0.dp,
) {
    Box(
        modifier = modifier
            .padding(start = startInset)
            .fillMaxWidth()
            .height(AppSizes.Border)
            .background(AppTheme.colors.border),
    )
}
