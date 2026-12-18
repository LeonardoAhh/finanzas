package com.leo.finanzas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Gráfica tenue de fondo (v1.7): una cuadrícula muy suave y una línea curva en text-muted al
 * 50 %. Es decoración que acompaña a una cifra grande, no un dato que haya que leer: no tiene
 * ejes ni etiquetas y no se anuncia. Sin valores, o todos en cero, dibuja solo la cuadrícula.
 */
@Composable
fun Sparkline(valores: List<Long>, modifier: Modifier = Modifier, color: Color? = null) {
    val colors = AppTheme.colors
    val linea = (color ?: colors.textMuted).copy(alpha = 0.5f)
    val cuadricula = colors.border.copy(alpha = 0.6f)
    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val columnas = 5
        val filas = 4
        val trazo = 1.dp.toPx()
        for (i in 0..columnas) {
            val x = size.width * i / columnas
            drawLine(cuadricula, Offset(x, 0f), Offset(x, size.height), trazo)
        }
        for (j in 0..filas) {
            val y = size.height * j / filas
            drawLine(cuadricula, Offset(0f, y), Offset(size.width, y), trazo)
        }
        val maximo = valores.maxOrNull() ?: 0L
        if (valores.size < 2 || maximo <= 0L) return@Canvas
        val margen = size.height * 0.15f
        val alto = size.height - margen * 2
        val puntos = valores.mapIndexed { i, v ->
            Offset(
                x = size.width * i / (valores.size - 1),
                y = margen + alto * (1f - v.toFloat() / maximo),
            )
        }
        val camino = Path().apply {
            moveTo(puntos.first().x, puntos.first().y)
            for (i in 1 until puntos.size) {
                val a = puntos[i - 1]
                val b = puntos[i]
                val medio = (a.x + b.x) / 2
                cubicTo(medio, a.y, medio, b.y, b.x, b.y)
            }
        }
        drawPath(camino, linea, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
