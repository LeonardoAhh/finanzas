package com.leo.finanzas.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.ResultadoMonto
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.tabular

/**
 * Campo de monto. Envuelve a [AppTextField] con prefijo $ fijo, teclado decimal y cifras tabulares.
 *
 * - Mientras se escribe no se reformatea, para no pelear con el cursor.
 * - Al perder el foco, si el valor es válido, se reescribe en formato MXN ("1,234.50").
 * - Acepta punto o coma como decimal. Solo deja escribir dígitos, punto y coma.
 * - La validación con mensaje la hace quien lo usa con [FormateadorMontos.parsear].
 *
 * @param large true para el monto principal de un formulario: texto amount.
 */
@Composable
fun AppAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    helper: String? = null,
    error: String? = null,
    large: Boolean = false,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onFocusChange: (Boolean) -> Unit = {},
) {
    val typography = AppTheme.typography
    val textStyle = (if (large) typography.amount else typography.body).tabular()
    var wasFocused by remember { mutableStateOf(false) }

    AppTextField(
        value = value,
        onValueChange = { nuevo -> onValueChange(nuevo.filter { it in '0'..'9' || it == '.' || it == ',' }) },
        label = label,
        modifier = modifier,
        helper = helper,
        error = error,
        keyboardType = KeyboardType.Decimal,
        imeAction = imeAction,
        keyboardActions = keyboardActions,
        enabled = enabled,
        singleLine = true,
        textStyle = textStyle,
        prefix = FormateadorMontos.SIMBOLO,
        onFocusChange = { focused ->
            if (wasFocused && !focused) {
                val resultado = FormateadorMontos.parsear(value)
                if (resultado is ResultadoMonto.Valido) {
                    val formateado = FormateadorMontos.formatearParaCampo(resultado.centavos)
                    if (formateado != value) onValueChange(formateado)
                }
            }
            wasFocused = focused
            onFocusChange(focused)
        },
    )
}

@ComponentPreviews
@Composable
private fun AppAmountFieldPreview() {
    PreviewSurface {
        Column {
            AppAmountField(value = "1,234.50", onValueChange = {}, label = "Monto", large = true)
            AppAmountField(
                value = "0",
                onValueChange = {},
                label = "Monto",
                error = "El monto debe ser mayor a cero.",
            )
        }
    }
}
