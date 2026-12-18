package com.leo.finanzas.ui.screens.inicio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.TipoPeriodo
import com.leo.finanzas.domain.plan.EstadoPresupuesto
import com.leo.finanzas.domain.plan.NivelPresupuesto
import com.leo.finanzas.presentacion.InicioUi
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppAlert
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppIconButton
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.IlustracionRecibo
import com.leo.finanzas.ui.components.QuickAction
import com.leo.finanzas.ui.components.Sparkline
import com.leo.finanzas.ui.components.fadingBottomEdge
import com.leo.finanzas.ui.screens.comun.ChipPeriodo
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.FilaMovimiento
import com.leo.finanzas.ui.screens.comun.LocalEspacioNavegacion
import com.leo.finanzas.ui.screens.comun.tocable
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.LocalDate
import java.util.UUID

/** Eventos de Inicio. La pantalla solo avisa; quien la usa decide qué pasa. */
class EventosInicio(
    val onPeriodo: () -> Unit,
    val onCalendario: () -> Unit,
    val onBuscar: () -> Unit,
    val onRegistrar: (TipoMovimiento) -> Unit,
    val onPlan: () -> Unit,
    val onAbrirPeriodo: () -> Unit,
    val onVerIngresos: () -> Unit,
    val onVerGastos: () -> Unit,
    val onVerTodos: () -> Unit,
    val onAbrirMovimiento: (Movimiento) -> Unit,
)

/**
 * Inicio (v1.7): el saldo del periodo es la cifra protagonista, grande y centrada. Debajo, las
 * acciones redondas, los avisos de presupuesto, la tarjeta de gasto con su gráfica tenue y los
 * movimientos recientes con Ver todo al pie. El periodo se cambia con el chip de rango de arriba.
 */
@Composable
fun InicioPantalla(
    estado: InicioUi,
    hoy: LocalDate,
    nombres: Map<String, String>,
    eventos: EventosInicio,
    modifier: Modifier = Modifier,
    avisos: List<EstadoPresupuesto> = emptyList(),
    resaltadoId: UUID? = null,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val scroll = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AppSpacing.ScreenHorizontal, end = AppSpacing.Space12, top = AppSpacing.Space8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
        ) {
            ChipPeriodo(periodo = estado.periodo, onClick = eventos.onPeriodo)
            Spacer(Modifier.weight(1f))
            AppIconButton(
                icon = painterResource(R.drawable.ic_calendar_month),
                contentDescription = stringResource(R.string.calendario_titulo),
                onClick = eventos.onCalendario,
                filled = true,
            )
            AppIconButton(
                icon = painterResource(R.drawable.ic_search),
                contentDescription = stringResource(R.string.movimientos_buscar),
                onClick = eventos.onBuscar,
                filled = true,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fadingBottomEdge(scroll.canScrollForward)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            Spacer(Modifier.height(AppSpacing.Space32))
            Saldo(estado, eventos)
            Spacer(Modifier.height(AppSpacing.Space32))
            Row(modifier = Modifier.fillMaxWidth()) {
                QuickAction(
                    icon = painterResource(R.drawable.ic_trending_down),
                    label = stringResource(R.string.inicio_accion_gasto),
                    onClick = { eventos.onRegistrar(TipoMovimiento.GASTO) },
                    iconTint = colors.expense,
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    icon = painterResource(R.drawable.ic_trending_up),
                    label = stringResource(R.string.inicio_accion_ingreso),
                    onClick = { eventos.onRegistrar(TipoMovimiento.INGRESO) },
                    iconTint = colors.income,
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    icon = painterResource(R.drawable.ic_calendar_month),
                    label = stringResource(R.string.inicio_accion_calendario),
                    onClick = eventos.onCalendario,
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    icon = painterResource(R.drawable.ic_savings),
                    label = stringResource(R.string.nav_plan),
                    onClick = eventos.onPlan,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(AppSpacing.SectionGap))
            AnimatedVisibility(visible = avisos.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                    avisos.forEach { aviso -> AvisoPresupuesto(aviso, nombres[aviso.categoriaId].orEmpty()) }
                    Spacer(Modifier.height(AppSpacing.Space4))
                }
            }
            TarjetaGasto(estado, onClick = eventos.onAbrirPeriodo)
            Spacer(Modifier.height(AppSpacing.Space12))
            Crossfade(targetState = estado.recientes, animationSpec = AppMotion.quick(), label = "recientes") { recientes ->
                AppCard(contentPadding = PaddingValues()) {
                    if (recientes.isEmpty()) {
                        EmptyState(
                            icon = painterResource(R.drawable.ic_receipt_long),
                            title = stringResource(R.string.inicio_vacio_titulo),
                            body = stringResource(R.string.inicio_vacio_cuerpo),
                            illustration = { IlustracionRecibo() },
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.inicio_recientes),
                            style = typography.label,
                            color = colors.textMuted,
                            modifier = Modifier
                                .padding(start = AppSpacing.CardPadding, top = AppSpacing.CardPadding, bottom = AppSpacing.Space4)
                                .semantics { heading() },
                        )
                        recientes.forEach { movimiento ->
                            FilaMovimiento(
                                movimiento = movimiento,
                                hoy = hoy,
                                nombres = nombres,
                                mostrarFecha = true,
                                onClick = { eventos.onAbrirMovimiento(movimiento) },
                                resaltada = movimiento.id == resaltadoId,
                            )
                        }
                        AppDivider(modifier = Modifier.padding(horizontal = AppSpacing.CardPadding))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tocable(stringResource(R.string.inicio_ver_todos), onClick = eventos.onVerTodos)
                                .padding(vertical = AppSpacing.Space16),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = stringResource(R.string.inicio_ver_todo), style = typography.bodyStrong, color = colors.text)
                        }
                    }
                }
            }
            Spacer(Modifier.height(EspacioFinal + LocalEspacioNavegacion.current))
        }
    }
}

/** Etiqueta chica, saldo enorme al centro y, debajo, lo que entró y lo que salió. */
@Composable
private fun Saldo(estado: InicioUi, eventos: EventosInicio) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val etiqueta = stringResource(
        when {
            !estado.periodo.esActual -> R.string.inicio_saldo_del_periodo
            estado.periodo.periodo.tipo == TipoPeriodo.SEMANA -> R.string.inicio_saldo_semana
            estado.periodo.periodo.tipo == TipoPeriodo.MES -> R.string.inicio_saldo_mes
            else -> R.string.inicio_saldo_anio
        },
    )
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = etiqueta, style = typography.label, color = colors.textMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(AppSpacing.Space4))
        AmountText(
            centavos = estado.totales.saldo,
            tipo = TipoMonto.SALDO,
            size = AmountSize.Hero,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(AppSpacing.Space8))
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
            Total(
                icono = R.drawable.ic_trending_up,
                centavos = estado.totales.ingresos,
                tipo = TipoMonto.INGRESO,
                etiqueta = stringResource(R.string.inicio_ver_ingresos),
                onClick = eventos.onVerIngresos,
            )
            Total(
                icono = R.drawable.ic_trending_down,
                centavos = estado.totales.gastos,
                tipo = TipoMonto.GASTO,
                etiqueta = stringResource(R.string.inicio_ver_gastos),
                onClick = eventos.onVerGastos,
            )
        }
    }
}

@Composable
private fun Total(icono: Int, centavos: Long, tipo: TipoMonto, etiqueta: String, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .tocable(etiqueta, AppShapes.Full, onClick)
            .padding(horizontal = AppSpacing.Space12, vertical = AppSpacing.Space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space4),
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            tint = if (tipo == TipoMonto.INGRESO) colors.income else colors.expense,
            modifier = Modifier.size(AppSizes.IconXs),
        )
        AmountText(centavos = centavos, tipo = tipo)
    }
}

/** Cifra del gasto a la izquierda y la gráfica tenue de cada día a la derecha. */
@Composable
private fun TarjetaGasto(estado: InicioUi, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val etiqueta = stringResource(
        when {
            !estado.periodo.esActual -> R.string.inicio_gastado_periodo
            estado.periodo.periodo.tipo == TipoPeriodo.SEMANA -> R.string.inicio_gastado_semana
            estado.periodo.periodo.tipo == TipoPeriodo.MES -> R.string.inicio_gastado_mes
            else -> R.string.inicio_gastado_anio
        },
    )
    val gastos = estado.totales.gastos
    val porcentaje = estado.totales.porcentajeGastado
    val pie = when {
        gastos == 0L -> stringResource(R.string.inicio_sin_gastos)
        porcentaje != null -> stringResource(R.string.inicio_porcentaje_gastado, porcentaje)
        else -> stringResource(R.string.inicio_sin_ingresos)
    }
    AppCard(
        onClick = onClick,
        onClickLabel = stringResource(R.string.inicio_abrir_detalle_periodo),
        contentPadding = PaddingValues(),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(AlturaTarjetaGasto)) {
            Sparkline(
                valores = estado.serieGastos,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.55f)
                    .height(AlturaTarjetaGasto),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .padding(AppSpacing.CardPadding + AppSpacing.Space4),
            ) {
                Text(text = etiqueta, style = typography.label, color = colors.textMuted, maxLines = 1)
                Spacer(Modifier.height(AppSpacing.Space4))
                AmountText(centavos = gastos, tipo = TipoMonto.SALDO, size = AmountSize.Main)
                Spacer(Modifier.weight(1f))
                Text(text = pie, style = typography.caption, color = colors.textMuted)
            }
        }
    }
}

/** Aviso suave de presupuesto: cerca del tope o pasado. Solo informa, no bloquea nada. */
@Composable
private fun AvisoPresupuesto(estado: EstadoPresupuesto, nombre: String) {
    val colors = AppTheme.colors
    val pasado = estado.nivel == NivelPresupuesto.PASADO
    val tope = FormateadorMontos.formatear(estado.topeCentavos, TipoMonto.SALDO).texto
    val cuerpo = if (pasado) {
        val exceso = FormateadorMontos.formatear(-estado.restanteCentavos, TipoMonto.SALDO).texto
        stringResource(R.string.presupuesto_aviso_pasado_cuerpo, exceso, tope)
    } else {
        val resta = FormateadorMontos.formatear(estado.restanteCentavos, TipoMonto.SALDO).texto
        stringResource(R.string.presupuesto_aviso_cerca_cuerpo, resta, tope)
    }
    AppAlert(
        title = stringResource(
            if (pasado) R.string.presupuesto_aviso_pasado else R.string.presupuesto_aviso_cerca,
            nombre,
            estado.porcentaje,
        ),
        body = cuerpo,
        icon = painterResource(R.drawable.ic_donut_small),
        iconTint = if (pasado) colors.expense else colors.accent,
    )
}

private val AlturaTarjetaGasto = AppSizes.FloatingNavHeight * 2 + AppSpacing.Space16
