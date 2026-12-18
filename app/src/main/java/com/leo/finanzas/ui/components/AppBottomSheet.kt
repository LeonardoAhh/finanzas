package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Hoja inferior: fondo surface-raised, radius-lg solo arriba, padding 16 más el inset inferior,
 * agarre de 32 por 4 en border y velo scrim. Se cierra deslizando, tocando fuera o con volver.
 *
 * Si la hoja pide decidir, termina con un AppButton primary de ancho completo dentro de [content].
 * No tiene preview estática: una hoja modal no se dibuja en el panel de previews. Se revisa en el
 * catálogo temporal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AppTheme.colors
    // El estado de la hoja es API experimental de Material 3: se queda adentro del componente
    // para que las pantallas no tengan que aceptarla.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = AppShapes.LgTop,
        containerColor = colors.surfaceRaised,
        contentColor = colors.text,
        tonalElevation = 0.dp,
        scrimColor = colors.scrim,
        dragHandle = { SheetHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.Space16,
                    end = AppSpacing.Space16,
                    bottom = AppSpacing.Space16,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = AppTheme.typography.title,
                    color = colors.text,
                    modifier = Modifier.semantics { heading() },
                )
            }
            content()
        }
    }
}

/** Agarre: 32 por 4, radius-full, color border, centrado con padding vertical de 8. */
@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.Space8),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = AppSizes.SheetHandleWidth, height = AppSizes.SheetHandleHeight)
                .clip(AppShapes.Full)
                .background(AppTheme.colors.border),
        )
    }
}
