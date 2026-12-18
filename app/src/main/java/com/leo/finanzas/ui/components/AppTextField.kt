package com.leo.finanzas.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Campo de texto. Etiqueta arriba en label, campo con alto mínimo 48, padding 12 por 16,
 * radius-md, fondo surface, borde 1 border-strong y texto body. Ayuda o error abajo en caption.
 *
 * - Foco: borde de 2 en primary. El borde se dibuja hacia adentro y el padding es fijo,
 *   así que el contenido no se mueve al enfocar.
 * - Error: borde danger y mensaje en danger que dice qué corregir.
 * - La línea de ayuda o error siempre reserva su espacio para que el layout no salte.
 * - Etiqueta, ayuda y error se anuncian junto con el campo.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helper: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    textStyle: TextStyle = AppTheme.typography.body,
    prefix: String? = null,
    onFocusChange: (Boolean) -> Unit = {},
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = AppShapes.Md

    val borderColor = when {
        !enabled -> colors.border
        error != null -> colors.danger
        focused -> colors.primary
        else -> colors.borderStrong
    }
    val borderWidth = if (focused && enabled) AppSizes.BorderFocus else AppSizes.Border
    val contentColor = if (enabled) colors.text else colors.textMuted
    val errorMessage = error

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { onFocusChange(it.isFocused) }
            .semantics { if (errorMessage != null) this.error(errorMessage) },
        enabled = enabled,
        textStyle = textStyle.copy(color = contentColor),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.primary),
        decorationBox = { innerTextField ->
            Column {
                Text(text = label, style = typography.label, color = colors.text)
                Spacer(Modifier.height(AppSpacing.Space4))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = AppSizes.TouchTarget)
                        .background(colors.surface, shape)
                        .border(borderWidth, borderColor, shape)
                        .padding(horizontal = AppSpacing.Space16, vertical = AppSpacing.Space12),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (prefix != null) {
                        Text(text = prefix, style = textStyle, color = contentColor)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(text = placeholder, style = textStyle, color = colors.textMuted)
                        }
                        innerTextField()
                    }
                }
                Spacer(Modifier.height(AppSpacing.Space4))
                Text(
                    text = error ?: helper.orEmpty(),
                    style = typography.caption,
                    color = if (error != null) colors.danger else colors.textMuted,
                    minLines = 1,
                )
            }
        },
    )
}

@ComponentPreviews
@Composable
private fun AppTextFieldPreview() {
    PreviewSurface {
        Column {
            AppTextField(
                value = "",
                onValueChange = {},
                label = "Nota",
                placeholder = "Súper",
                helper = "Opcional, máximo 80 caracteres.",
            )
            AppTextField(
                value = "Comida con el equipo",
                onValueChange = {},
                label = "Nota",
                error = "Usa máximo 80 caracteres.",
            )
            AppTextField(value = "Nómina", onValueChange = {}, label = "Nota", enabled = false)
        }
    }
}
