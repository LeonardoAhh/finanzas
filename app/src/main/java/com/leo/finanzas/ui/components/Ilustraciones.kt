package com.leo.finanzas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.leo.finanzas.domain.model.TonoCategoria
import com.leo.finanzas.ui.theme.AppColors
import com.leo.finanzas.ui.theme.AppTheme

/*
 * Ilustraciones de estados vacíos y bienvenida (v1.7). Se dibujan con Canvas y los tokens del
 * tema, así se ven bien en claro y en oscuro y no pesan nada. Formas simples y redondeadas, un
 * círculo de fondo fill y uno o dos acentos de color. Son decoración: no se anuncian.
 */

private val TamanoIlustracion = 96.dp

@Composable
private fun Ilustracion(tamano: Dp = TamanoIlustracion, dibujo: DrawScope.(AppColors) -> Unit) {
    val colors = AppTheme.colors
    Canvas(modifier = Modifier.size(tamano).clearAndSetSemantics {}) {
        drawCircle(colors.fill, radius = size.minDimension / 2)
        dibujo(colors)
    }
}

/** Un recibo con renglones y una moneda: aún no hay movimientos. */
@Composable
fun IlustracionRecibo() = Ilustracion { c ->
    val w = size.width
    val papel = Size(w * 0.42f, w * 0.52f)
    val esquina = Offset(w * 0.26f, w * 0.22f)
    drawRoundRect(c.surface, esquina, papel, CornerRadius(w * 0.05f))
    val renglon = c.border
    for (i in 0..2) {
        val y = esquina.y + papel.height * (0.25f + i * 0.2f)
        drawLine(renglon, Offset(esquina.x + papel.width * 0.18f, y), Offset(esquina.x + papel.width * (if (i == 2) 0.55f else 0.82f), y), w * 0.03f, StrokeCap.Round)
    }
    val moneda = Offset(w * 0.68f, w * 0.68f)
    drawCircle(c.primary, radius = w * 0.13f, center = moneda)
    drawCircle(c.onPrimary, radius = w * 0.05f, center = moneda, style = Stroke(w * 0.025f))
}

/** Una alcancía con una moneda que entra: metas de ahorro. */
@Composable
fun IlustracionAlcancia() = Ilustracion { c ->
    val w = size.width
    val tono = c.tono(TonoCategoria.ROSA)
    drawOval(tono.icono, Offset(w * 0.22f, w * 0.38f), Size(w * 0.56f, w * 0.38f))
    drawCircle(tono.icono, radius = w * 0.06f, center = Offset(w * 0.78f, w * 0.55f))
    drawRoundRect(tono.icono, Offset(w * 0.32f, w * 0.7f), Size(w * 0.08f, w * 0.1f), CornerRadius(w * 0.03f))
    drawRoundRect(tono.icono, Offset(w * 0.58f, w * 0.7f), Size(w * 0.08f, w * 0.1f), CornerRadius(w * 0.03f))
    drawLine(c.surface, Offset(w * 0.44f, w * 0.44f), Offset(w * 0.56f, w * 0.44f), w * 0.03f, StrokeCap.Round)
    drawCircle(c.surface, radius = w * 0.025f, center = Offset(w * 0.66f, w * 0.52f))
    drawCircle(c.accent, radius = w * 0.09f, center = Offset(w * 0.5f, w * 0.24f))
}

/** Una hoja de calendario con una flecha que da vuelta: movimientos fijos y calendario. */
@Composable
fun IlustracionCalendario() = Ilustracion { c ->
    val w = size.width
    val esquina = Offset(w * 0.24f, w * 0.26f)
    val hoja = Size(w * 0.52f, w * 0.48f)
    drawRoundRect(c.surface, esquina, hoja, CornerRadius(w * 0.06f))
    drawRoundRect(c.primary, esquina, Size(hoja.width, hoja.height * 0.26f), CornerRadius(w * 0.06f))
    drawRect(c.primary, Offset(esquina.x, esquina.y + hoja.height * 0.14f), Size(hoja.width, hoja.height * 0.12f))
    for (fila in 0..1) for (col in 0..2) {
        val centro = Offset(esquina.x + hoja.width * (0.24f + col * 0.26f), esquina.y + hoja.height * (0.5f + fila * 0.26f))
        drawCircle(if (fila == 1 && col == 2) c.accent else c.border, radius = w * 0.035f, center = centro)
    }
}

/** Una dona con una parte llena: presupuestos. */
@Composable
fun IlustracionDona() = Ilustracion { c ->
    val w = size.width
    val grosor = w * 0.12f
    val caja = Size(w * 0.5f, w * 0.5f)
    val origen = Offset(w * 0.25f, w * 0.25f)
    drawArc(c.surface, 0f, 360f, false, origen, caja, style = Stroke(grosor))
    drawArc(c.primary, -90f, 230f, false, origen, caja, style = Stroke(grosor, cap = StrokeCap.Round))
    drawArc(c.accent, 160f, 50f, false, origen, caja, style = Stroke(grosor, cap = StrokeCap.Round))
}

/** Una lupa sobre renglones: la búsqueda no encontró nada. */
@Composable
fun IlustracionBusqueda() = Ilustracion { c ->
    val w = size.width
    for (i in 0..2) {
        val y = w * (0.36f + i * 0.14f)
        drawLine(c.surface, Offset(w * 0.24f, y), Offset(w * (if (i == 1) 0.6f else 0.72f), y), w * 0.06f, StrokeCap.Round)
    }
    val centro = Offset(w * 0.56f, w * 0.5f)
    drawCircle(c.textMuted, radius = w * 0.15f, center = centro, style = Stroke(w * 0.045f))
    drawLine(c.textMuted, Offset(w * 0.67f, w * 0.61f), Offset(w * 0.78f, w * 0.72f), w * 0.06f, StrokeCap.Round)
}

/**
 * Compi para la bienvenida: la moneda sonriente del icono, más grande, con dos destellos.
 * Mismo dibujo que el icono de la app, para que se reconozca.
 */
@Composable
fun IlustracionCompi(tamano: Dp = 160.dp) = Ilustracion(tamano) { c ->
    val w = size.width
    val centro = Offset(w / 2, w / 2)
    drawCircle(c.primary, radius = w * 0.32f, center = centro)
    drawCircle(c.onPrimary, radius = w * 0.035f, center = Offset(w * 0.4f, w * 0.44f))
    drawCircle(c.onPrimary, radius = w * 0.035f, center = Offset(w * 0.6f, w * 0.44f))
    val sonrisa = Path().apply {
        moveTo(w * 0.38f, w * 0.56f)
        quadraticTo(w * 0.5f, w * 0.7f, w * 0.62f, w * 0.56f)
    }
    drawPath(sonrisa, c.onPrimary, style = Stroke(w * 0.035f, cap = StrokeCap.Round))
    destello(c, Offset(w * 0.82f, w * 0.2f), w * 0.05f)
    destello(c, Offset(w * 0.16f, w * 0.74f), w * 0.035f)
}

private fun DrawScope.destello(c: AppColors, centro: Offset, r: Float) {
    drawLine(c.accent, Offset(centro.x - r, centro.y), Offset(centro.x + r, centro.y), r * 0.5f, StrokeCap.Round)
    drawLine(c.accent, Offset(centro.x, centro.y - r), Offset(centro.x, centro.y + r), r * 0.5f, StrokeCap.Round)
}
