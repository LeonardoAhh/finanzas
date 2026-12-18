package com.leo.finanzas.ui.screens.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.calculo.ComparacionGastos
import com.leo.finanzas.domain.calculo.TotalCategoria
import com.leo.finanzas.domain.formato.FormateadorFechas
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.model.TonoCategoria
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import com.leo.finanzas.presentacion.DetallePeriodoUi
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.PeriodNavigator
import com.leo.finanzas.ui.components.ProportionBar
import com.leo.finanzas.ui.components.SectionHeader
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.IconoCategoria
import com.leo.finanzas.ui.screens.comun.TarjetaSaldo
import com.leo.finanzas.ui.screens.comun.tocable
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/** Eventos del Detalle del periodo. */
class EventosDetallePeriodo(
    val onVolver: () -> Unit,
    val onAnterior: () -> Unit,
    val onSiguiente: () -> Unit,
    val onHoy: () -> Unit,
    val onVerIngresos: () -> Unit,
    val onVerGastos: () -> Unit,
    /** Abre Movimientos con ese tipo y la categoría escrita en la búsqueda. */
    val onVerCategoria: (TipoMovimiento, String) -> Unit,
)

/** En qué se fue el dinero del periodo y cómo se compara con el anterior, sin gráficas de adorno. */
@Composable
fun DetallePeriodoPantalla(
    estado: DetallePeriodoUi,
    nombres: Map<String, String>,
    eventos: EventosDetallePeriodo,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = estado.periodo.nombre,
            onBack = eventos.onVolver,
            showDivider = scroll.value > 0,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            PeriodNavigator(
                periodLabel = estado.periodo.nombre,
                onPrevious = eventos.onAnterior,
                onNext = eventos.onSiguiente,
                nextEnabled = estado.periodo.siguienteHabilitado,
                showToday = !estado.periodo.esActual,
                onToday = eventos.onHoy,
            )
            Spacer(Modifier.height(AppSpacing.Space8))
            TarjetaSaldo(
                totales = estado.totales,
                onIngresos = eventos.onVerIngresos,
                onGastos = eventos.onVerGastos,
                pie = textoComparacion(estado.comparacion, estado.anterior),
                pieIcono = when (estado.comparacion) {
                    is ComparacionGastos.Mas -> painterResource(R.drawable.ic_trending_up)
                    is ComparacionGastos.Menos -> painterResource(R.drawable.ic_trending_down)
                    else -> null
                },
                // Gastar más pinta la flecha en expense; gastar menos, en income.
                pieColorIcono = when (estado.comparacion) {
                    is ComparacionGastos.Mas -> AppTheme.colors.expense
                    is ComparacionGastos.Menos -> AppTheme.colors.income
                    else -> null
                },
            )
            if (estado.vacio) {
                Spacer(Modifier.height(AppSpacing.SectionGap))
                AppCard {
                    EmptyState(
                        icon = painterResource(R.drawable.ic_receipt_long),
                        title = stringResource(R.string.periodo_vacio_titulo),
                        body = stringResource(R.string.periodo_vacio_cuerpo),
                    )
                }
            }
            if (estado.gastos.isNotEmpty()) {
                Spacer(Modifier.height(AppSpacing.SectionGap))
                SectionHeader(title = stringResource(R.string.periodo_gastos_por_categoria))
                Spacer(Modifier.height(AppSpacing.Space4))
                TarjetaCategorias(
                    totales = estado.gastos,
                    tipo = TipoMovimiento.GASTO,
                    nombres = nombres,
                    onVer = eventos.onVerCategoria,
                )
            }
            if (estado.ingresos.isNotEmpty()) {
                Spacer(Modifier.height(AppSpacing.SectionGap))
                SectionHeader(title = stringResource(R.string.periodo_ingresos_por_categoria))
                Spacer(Modifier.height(AppSpacing.Space4))
                TarjetaCategorias(
                    totales = estado.ingresos,
                    tipo = TipoMovimiento.INGRESO,
                    nombres = nombres,
                    onVer = eventos.onVerCategoria,
                )
            }
            Spacer(Modifier.height(EspacioFinal))
        }
    }
}

/** "Gastaste $300.00 más que en noviembre." La diferencia la calcula domain. */
@Composable
private fun textoComparacion(comparacion: ComparacionGastos, anterior: Periodo): String {
    val frase = if (anterior.tipo == TipoPeriodo.SEMANA) {
        stringResource(R.string.comparacion_en_semana, FormateadorFechas.nombrePeriodo(anterior))
    } else {
        stringResource(R.string.comparacion_en_mes, FormateadorFechas.nombrePeriodoEnFrase(anterior))
    }
    return when (comparacion) {
        is ComparacionGastos.Mas -> stringResource(
            R.string.comparacion_mas,
            FormateadorMontos.formatear(comparacion.diferencia, TipoMonto.SALDO).texto,
            frase,
        )
        is ComparacionGastos.Menos -> stringResource(
            R.string.comparacion_menos,
            FormateadorMontos.formatear(comparacion.diferencia, TipoMonto.SALDO).texto,
            frase,
        )
        ComparacionGastos.Igual -> stringResource(R.string.comparacion_igual, frase)
        ComparacionGastos.SinDatosAnteriores -> stringResource(R.string.comparacion_sin_datos)
    }
}

/** Una fila por categoría, de mayor a menor: icono, nombre y monto, su barra y el porcentaje. */
@Composable
private fun TarjetaCategorias(
    totales: List<TotalCategoria>,
    tipo: TipoMovimiento,
    nombres: Map<String, String>,
    onVer: (TipoMovimiento, String) -> Unit,
) {
    val tipoMonto = if (tipo == TipoMovimiento.GASTO) TipoMonto.GASTO else TipoMonto.INGRESO
    val plantilla = if (tipo == TipoMovimiento.GASTO) R.string.periodo_porcentaje_gasto else R.string.periodo_porcentaje_ingreso
    AppCard(contentPadding = PaddingValues()) {
        totales.forEachIndexed { indice, total ->
            if (indice > 0) AppDivider(startInset = AppSizes.RowTextInset)
            val nombre = nombres[total.categoriaId].orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .tocable(onClickLabel = stringResource(R.string.periodo_ver_categoria, nombre)) {
                        onVer(tipo, nombre)
                    }
                    .defaultMinSize(minHeight = AppSizes.RowMinHeight)
                    .padding(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.RowVertical),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconoCategoria(categoriaId = total.categoriaId)
                Spacer(Modifier.width(AppSpacing.Space12))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = nombre,
                            style = AppTheme.typography.label,
                            color = AppTheme.colors.text,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(AppSpacing.Space12))
                        AmountText(centavos = total.total, tipo = tipoMonto, size = AmountSize.Row)
                    }
                    Spacer(Modifier.height(AppSpacing.Space4))
                    // Barra simple por categoría, en el tono de su icono (DESIGN.md > Detalle del periodo).
                    ProportionBar(
                        fraction = total.proporcion,
                        color = AppTheme.colors.tono(
                            CategoriasBase.porId(total.categoriaId)?.tono ?: TonoCategoria.PIZARRA,
                        ).icono,
                    )
                    Spacer(Modifier.height(AppSpacing.Space4))
                    Text(
                        text = stringResource(plantilla, total.porcentaje),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textMuted,
                    )
                }
            }
        }
    }
}
