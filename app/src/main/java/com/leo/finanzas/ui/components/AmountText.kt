package com.leo.finanzas.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.MontoFormateado
import com.leo.finanzas.domain.formato.SignoMonto
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.ui.components.preview.ComponentPreviews
import com.leo.finanzas.ui.components.preview.PreviewSurface
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.tabular

/** Tamaños permitidos para montos. */
enum class AmountSize {
    /** body-strong, en filas. */
    Row,

    /** title, en resúmenes. */
    Summary,

    /** amount (28), solo el saldo o monto principal de la pantalla. */
    Main,

    /** hero (48), la cifra protagonista: el saldo centrado de Inicio. */
    Hero,
}

/**
 * Único lugar que pinta montos: formato MXN, signo, color, cifras tabulares y frase para
 * lectores de pantalla.
 *
 * - Ingreso: +$250.00 en income. Gasto: -$250.00 en expense.
 * - Saldo: color text si es cero o positivo; signo - y color expense si es negativo.
 * - Nunca se trunca: si no cabe en amount baja a title, y si tampoco cabe ocupa más líneas.
 * - Al cambiar de valor hace fundido de 120 ms.
 *
 * @param centavos ingreso y gasto en valor absoluto; saldo con signo.
 */
@Composable
fun AmountText(
    centavos: Long,
    tipo: TipoMonto,
    modifier: Modifier = Modifier,
    size: AmountSize = AmountSize.Row,
    textAlign: TextAlign? = null,
) {
    val monto = FormateadorMontos.formatear(centavos, tipo)
    val phrase = amountAccessibilityPhrase(monto)
    val color = amountColor(monto, tipo)
    val typography = AppTheme.typography
    val style = when (size) {
        AmountSize.Row -> typography.bodyStrong
        AmountSize.Summary -> typography.title
        AmountSize.Main -> typography.amount
        AmountSize.Hero -> typography.hero
    }.tabular()
    val fallbackStyle = when (size) {
        AmountSize.Main -> typography.title.tabular()
        AmountSize.Hero -> typography.amount.tabular()
        else -> style
    }

    Crossfade(
        targetState = monto.texto,
        animationSpec = AppMotion.quick(),
        modifier = modifier.clearAndSetSemantics { contentDescription = phrase },
        label = "monto",
    ) { texto ->
        AmountLine(
            text = texto,
            style = style,
            fallbackStyle = fallbackStyle,
            color = color,
            textAlign = textAlign,
        )
    }
}

/** Primero intenta una línea con el estilo principal; si no cabe, baja de estilo y permite varias. */
@Composable
private fun AmountLine(
    text: String,
    style: TextStyle,
    fallbackStyle: TextStyle,
    color: Color,
    textAlign: TextAlign?,
) {
    var fits by remember(text, style) { mutableStateOf(true) }
    Column {
        Text(
            text = text,
            style = if (fits) style else fallbackStyle,
            color = color,
            textAlign = textAlign,
            maxLines = if (fits) 1 else Int.MAX_VALUE,
            softWrap = !fits,
            onTextLayout = { result -> if (fits && result.hasVisualOverflow) fits = false },
        )
    }
}

@Composable
private fun amountColor(monto: MontoFormateado, tipo: TipoMonto): Color {
    val colors = AppTheme.colors
    return when {
        monto.signo == SignoMonto.NINGUNO -> colors.text
        tipo == TipoMonto.INGRESO -> colors.income
        else -> colors.expense
    }
}

/**
 * Frase completa para lectores de pantalla, sin símbolos sueltos:
 * "menos 1,200 pesos con 50 centavos". Con [withSign] false omite "más" o "menos",
 * para frases que ya nombran el tipo, como "Gasto de 450 pesos en Comida".
 */
@Composable
fun amountAccessibilityPhrase(monto: MontoFormateado, withSign: Boolean = true): String {
    val pesosCount = monto.pesos.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val pesos = pluralStringResource(R.plurals.a11y_pesos, pesosCount, monto.pesosAgrupados)
    val centavos = pluralStringResource(R.plurals.a11y_centavos, monto.centavos, monto.centavos)
    val body = when {
        monto.centavos == 0 -> pesos
        monto.pesos == 0L -> centavos
        else -> stringResource(R.string.a11y_pesos_con_centavos, pesos, centavos)
    }
    if (!withSign) return body
    return when (monto.signo) {
        SignoMonto.POSITIVO -> stringResource(R.string.a11y_monto_mas, body)
        SignoMonto.NEGATIVO -> stringResource(R.string.a11y_monto_menos, body)
        SignoMonto.NINGUNO -> body
    }
}

@ComponentPreviews
@Composable
private fun AmountTextPreview() {
    PreviewSurface {
        Column {
            AmountText(centavos = -120_050, tipo = TipoMonto.SALDO, size = AmountSize.Main)
            AmountText(centavos = 1_250_000, tipo = TipoMonto.INGRESO, size = AmountSize.Summary)
            AmountText(centavos = 45_000, tipo = TipoMonto.GASTO)
            AmountText(centavos = 0, tipo = TipoMonto.SALDO)
        }
    }
}
