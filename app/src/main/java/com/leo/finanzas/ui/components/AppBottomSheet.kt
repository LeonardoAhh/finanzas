package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.R
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import kotlinx.coroutines.launch

/**
 * Hoja inferior: fondo surface-raised, radius-lg solo arriba, padding 16 más el inset inferior,
 * agarre de 32 por 4 en border y velo scrim. Se cierra deslizando, tocando fuera o con volver.
 *
 * Si la hoja pide decidir, termina con un AppButton primary de ancho completo dentro de [content].
 * [content] recibe `cerrar`, que baja la hoja con su animación y luego llama a [onDismissRequest].
 *
 * @param showClose agrega el botón de cerrar a la derecha del título.
 * @param fillHeight ocupa toda la altura disponible, para formularios.
 * @param canDismiss si devuelve false, deslizar, tocar fuera o volver no cierran la hoja y se
 *   llama a [onDismissBlocked], por ejemplo para preguntar si se descartan cambios.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    showClose: Boolean = false,
    fillHeight: Boolean = false,
    canDismiss: () -> Boolean = { true },
    onDismissBlocked: () -> Unit = {},
    content: @Composable ColumnScope.(cerrar: () -> Unit) -> Unit,
) {
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val currentCanDismiss by rememberUpdatedState(canDismiss)
    val currentOnBlocked by rememberUpdatedState(onDismissBlocked)
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    var forced by remember { mutableStateOf(false) }

    // El estado de la hoja es API experimental de Material 3: se queda adentro del componente
    // para que las pantallas no tengan que aceptarla.
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { value ->
            if (value == SheetValue.Hidden && !forced && !currentCanDismiss()) {
                currentOnBlocked()
                false
            } else {
                true
            }
        },
    )
    val close: () -> Unit = {
        forced = true
        scope.launch { sheetState.hide() }.invokeOnCompletion { currentOnDismiss() }
    }
    val askToClose: () -> Unit = {
        if (currentCanDismiss()) close() else currentOnBlocked()
    }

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
        contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(
                    start = AppSpacing.Space16,
                    end = AppSpacing.Space16,
                    bottom = AppSpacing.Space16,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16),
        ) {
            if (title != null || showClose) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title.orEmpty(),
                        style = AppTheme.typography.title,
                        color = colors.text,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                    )
                    if (showClose) {
                        AppIconButton(
                            icon = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.accion_cerrar),
                            onClick = askToClose,
                        )
                    }
                }
            }
            content(close)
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
