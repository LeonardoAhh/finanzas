package com.leo.finanzas.ui.screens.calendario

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorFechas
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.plan.CalculosCalendario
import com.leo.finanzas.domain.plan.DiaCalendario
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.PeriodNavigator
import com.leo.finanzas.ui.screens.comun.TarjetaMovimientos
import com.leo.finanzas.ui.screens.comun.textoDia
import com.leo.finanzas.ui.screens.comun.tocable
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

/** Las semanas de la app empiezan en viernes, como la paga. */
private val PRIMER_DIA = DayOfWeek.FRIDAY

/** Transparencia del color de gasto por nivel: 0 sin gasto, 4 el día más caro del mes. */
private val ALFAS = listOf(0f, 0.12f, 0.24f, 0.40f, 0.60f)

/**
 * Calendario del mes: cada día muestra lo que se gastó y se pinta más fuerte mientras más caro fue.
 * Tocar un día lista sus movimientos abajo.
 */
@Composable
fun CalendarioPantalla(
    movimientos: List<Movimiento>,
    hoy: LocalDate,
    nombres: Map<String, String>,
    onVolver: () -> Unit,
    onAbrirMovimiento: (Movimiento) -> Unit,
    modifier: Modifier = Modifier,
    resaltadoId: UUID? = null,
) {
    val mesActual = YearMonth.from(hoy)
    var mes by rememberSaveable { mutableStateOf(mesActual) }
    var elegido by rememberSaveable { mutableStateOf<LocalDate?>(hoy) }
    val dias = remember(movimientos, mes) { CalculosCalendario.dias(movimientos, mes) }
    val totalMes = dias.sumOf { it.gastoCentavos }
    val nombreMes = FormateadorFechas.nombreMes(mes.atDay(1)).replaceFirstChar { it.uppercase() } + " ${mes.year}"
    val scroll = rememberScrollState()

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.calendario_titulo),
            onBack = onVolver,
            showDivider = scroll.value > 0,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            PeriodNavigator(
                periodLabel = nombreMes,
                onPrevious = {
                    mes = mes.minusMonths(1)
                    elegido = null
                },
                onNext = {
                    mes = mes.plusMonths(1)
                    elegido = null
                },
                nextEnabled = mes < mesActual,
                showToday = mes != mesActual,
                onToday = {
                    mes = mesActual
                    elegido = hoy
                },
            )
            Spacer(Modifier.height(AppSpacing.Space8))
            AppCard {
                Text(
                    text = stringResource(R.string.calendario_gastado_mes),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textMuted,
                )
                Text(
                    text = FormateadorMontos.formatear(totalMes, TipoMonto.SALDO).texto,
                    style = AppTheme.typography.amount,
                    color = AppTheme.colors.text,
                )
                Spacer(Modifier.height(AppSpacing.Space16))
                Cuadricula(
                    mes = mes,
                    dias = dias,
                    hoy = hoy,
                    elegido = elegido,
                    onElegir = { elegido = if (elegido == it) null else it },
                )
                Spacer(Modifier.height(AppSpacing.Space12))
                Leyenda()
            }

            val dia = elegido
            if (dia != null && YearMonth.from(dia) == mes) {
                val delDia = remember(movimientos, dia) {
                    movimientos
                        .filter { it.fecha == dia }
                        .sortedWith(compareByDescending<Movimiento> { it.creadoEn })
                }
                Spacer(Modifier.height(AppSpacing.SectionGap))
                Text(
                    text = textoDia(dia, hoy).replaceFirstChar { it.uppercase() },
                    style = AppTheme.typography.title,
                    color = AppTheme.colors.text,
                    modifier = Modifier.padding(horizontal = AppSpacing.Space4),
                )
                Spacer(Modifier.height(AppSpacing.Space8))
                if (delDia.isEmpty()) {
                    AppCard {
                        EmptyState(
                            icon = painterResource(R.drawable.ic_calendar_month),
                            title = stringResource(R.string.calendario_dia_vacio_titulo),
                            body = stringResource(R.string.calendario_dia_vacio_cuerpo),
                        )
                    }
                } else {
                    TarjetaMovimientos(
                        movimientos = delDia,
                        hoy = hoy,
                        nombres = nombres,
                        mostrarFecha = false,
                        onAbrir = onAbrirMovimiento,
                        resaltadoId = resaltadoId,
                    )
                }
            }
            Spacer(Modifier.height(AppSpacing.SectionGap))
        }
    }
}

@Composable
private fun Cuadricula(
    mes: YearMonth,
    dias: List<DiaCalendario>,
    hoy: LocalDate,
    elegido: LocalDate?,
    onElegir: (LocalDate) -> Unit,
) {
    val iniciales = listOf("V", "S", "D", "L", "M", "M", "J")
    val hueco = (mes.atDay(1).dayOfWeek.value - PRIMER_DIA.value + 7) % 7
    val celdas: List<DiaCalendario?> = List(hueco) { null } + dias
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space4)) {
        Row(modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            iniciales.forEach { letra ->
                Text(
                    text = letra,
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        celdas.chunked(7).forEach { semana ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
            ) {
                (0 until 7).forEach { indice ->
                    val dia = semana.getOrNull(indice)
                    Box(modifier = Modifier.weight(1f)) {
                        if (dia != null) {
                            Celda(
                                dia = dia,
                                esHoy = dia.fecha == hoy,
                                elegida = dia.fecha == elegido,
                                futura = dia.fecha.isAfter(hoy),
                                onClick = { onElegir(dia.fecha) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Celda(
    dia: DiaCalendario,
    esHoy: Boolean,
    elegida: Boolean,
    futura: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val fondo by animateColorAsState(
        targetValue = if (elegida) colors.inverse else colors.expense.copy(alpha = ALFAS[dia.intensidad]),
        label = "celda",
    )
    val texto = when {
        elegida -> colors.onInverse
        futura -> colors.textMuted
        else -> colors.text
    }
    val monto = if (dia.gastoCentavos > 0) CalculosCalendario.montoCorto(dia.gastoCentavos) else null
    val descripcion = if (monto != null) {
        stringResource(
            R.string.calendario_dia_a11y,
            dia.fecha.dayOfMonth,
            FormateadorMontos.formatear(dia.gastoCentavos, TipoMonto.SALDO).texto,
        )
    } else {
        stringResource(R.string.calendario_dia_sin_gasto_a11y, dia.fecha.dayOfMonth)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppSizes.CalendarCell + AppSpacing.Space12)
            .clip(AppShapes.Md)
            .background(fondo)
            .then(if (esHoy && !elegida) Modifier.border(1.5.dp, colors.text, AppShapes.Md) else Modifier)
            .tocable(descripcion, AppShapes.Md, onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = dia.fecha.dayOfMonth.toString(),
            style = if (esHoy) AppTheme.typography.bodyStrong else AppTheme.typography.body,
            color = texto,
        )
        if (monto != null) {
            Text(
                text = monto,
                style = AppTheme.typography.caption,
                color = if (elegida) colors.onInverse else colors.textMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Leyenda() {
    val colors = AppTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
    ) {
        Text(
            text = stringResource(R.string.calendario_menos),
            style = AppTheme.typography.caption,
            color = colors.textMuted,
        )
        ALFAS.drop(1).forEach { alfa ->
            Box(
                modifier = Modifier
                    .clip(AppShapes.Sm)
                    .background(colors.expense.copy(alpha = alfa))
                    .padding(AppSpacing.Space8),
            )
        }
        Text(
            text = stringResource(R.string.calendario_mas),
            style = AppTheme.typography.caption,
            color = colors.textMuted,
        )
    }
}

