package com.leo.finanzas.ui.screens.movimientos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.leo.finanzas.R
import com.leo.finanzas.domain.calculo.GrupoDia
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.presentacion.MovimientosUi
import com.leo.finanzas.presentacion.VacioLista
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppChip
import com.leo.finanzas.ui.components.AppIconButton
import com.leo.finanzas.ui.components.AppTextField
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.amountAccessibilityPhrase
import com.leo.finanzas.ui.components.fadingBottomEdge
import com.leo.finanzas.ui.screens.comun.ChipPeriodo
import com.leo.finanzas.ui.screens.comun.LocalEspacioNavegacion
import com.leo.finanzas.ui.components.IlustracionBusqueda
import com.leo.finanzas.ui.components.IlustracionCalendario
import com.leo.finanzas.ui.components.IlustracionRecibo
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.TarjetaMovimientos
import com.leo.finanzas.ui.screens.comun.textoDia
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.LocalDate
import java.util.UUID

/** Eventos de la lista de Movimientos. */
class EventosMovimientos(
    val onPeriodo: () -> Unit,
    val onCalendario: () -> Unit,
    val onRegistrar: () -> Unit,
    val onFiltroTipo: (TipoMovimiento?) -> Unit,
    val onBusqueda: (String) -> Unit,
    val onAbrirBusqueda: () -> Unit,
    val onCerrarBusqueda: () -> Unit,
    val onLimpiarFiltros: () -> Unit,
    val onAbrirMovimiento: (Movimiento) -> Unit,
)

/**
 * Movimientos: consulta. Chip de periodo y chips de tipo en una fila, búsqueda, resumen del
 * filtro y la lista agrupada por día. Registrar vive en el botón redondo de la barra flotante.
 */
@Composable
fun MovimientosPantalla(
    estado: MovimientosUi,
    hoy: LocalDate,
    nombres: Map<String, String>,
    eventos: EventosMovimientos,
    modifier: Modifier = Modifier,
    resaltadoId: UUID? = null,
) {
    val lista = rememberLazyListState()
    val filtro = estado.filtro
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.nav_movimientos),
            showDivider = lista.canScrollBackward,
            actions = {
                if (filtro.busquedaAbierta) {
                    AppIconButton(
                        icon = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.movimientos_cerrar_busqueda),
                        onClick = eventos.onCerrarBusqueda,
                    )
                } else {
                    AppIconButton(
                        icon = painterResource(R.drawable.ic_calendar_month),
                        contentDescription = stringResource(R.string.calendario_titulo),
                        onClick = eventos.onCalendario,
                        filled = true,
                    )
                    AppIconButton(
                        icon = painterResource(R.drawable.ic_search),
                        contentDescription = stringResource(R.string.movimientos_buscar),
                        onClick = eventos.onAbrirBusqueda,
                        filled = true,
                    )
                }
            },
        )
        AnimatedVisibility(
            visible = filtro.busquedaAbierta,
            enter = expandVertically(AppMotion.standard()) + fadeIn(AppMotion.standard()),
            exit = shrinkVertically(AppMotion.standard()) + fadeOut(AppMotion.standard()),
        ) {
            CampoBusqueda(valor = filtro.busqueda, onCambio = eventos.onBusqueda)
        }
        LazyColumn(
            state = lista,
            modifier = Modifier
                .weight(1f)
                .fadingBottomEdge(lista.canScrollForward),
            contentPadding = PaddingValues(
                start = AppSpacing.ScreenHorizontal,
                end = AppSpacing.ScreenHorizontal,
                bottom = EspacioFinal + LocalEspacioNavegacion.current,
            ),
        ) {
            item(key = "controles") {
                Column {
                    Spacer(Modifier.height(AppSpacing.Space8))
                    // El periodo va en un chip de rango junto a los filtros, no en pestañas fijas.
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ChipPeriodo(periodo = estado.periodo, onClick = eventos.onPeriodo)
                        ChipsTipo(seleccionado = filtro.tipo, onElegir = eventos.onFiltroTipo)
                    }
                }
            }
            if (estado.vacio != null) {
                item(key = "vacio") {
                    AppCard(modifier = Modifier.padding(top = AppSpacing.Space16)) {
                        Vacio(estado = estado, eventos = eventos)
                    }
                }
            } else {
                item(key = "resumen") {
                    Resumen(estado = estado, modifier = Modifier.padding(top = AppSpacing.Space16))
                }
                items(estado.grupos, key = { it.fecha.toEpochDay() }) { grupo ->
                    TarjetaMovimientos(
                        movimientos = grupo.movimientos,
                        hoy = hoy,
                        nombres = nombres,
                        mostrarFecha = false,
                        onAbrir = eventos.onAbrirMovimiento,
                        modifier = Modifier
                            .animateItem()
                            .padding(top = AppSpacing.Space12),
                        encabezado = { EncabezadoDia(grupo = grupo, hoy = hoy) },
                        resaltadoId = resaltadoId,
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoBusqueda(valor: String, onCambio: (String) -> Unit) {
    val foco = remember { FocusRequester() }
    val teclado = LocalSoftwareKeyboardController.current
    AppTextField(
        value = valor,
        onValueChange = onCambio,
        label = stringResource(R.string.movimientos_buscar_campo),
        placeholder = stringResource(R.string.movimientos_buscar_placeholder),
        imeAction = ImeAction.Search,
        keyboardActions = KeyboardActions(onSearch = { teclado?.hide() }),
        modifier = Modifier
            .padding(horizontal = AppSpacing.ScreenHorizontal)
            .focusRequester(foco),
    )
    LaunchedEffect(Unit) {
        runCatching { foco.requestFocus() }
    }
}

@Composable
private fun ChipsTipo(seleccionado: TipoMovimiento?, onElegir: (TipoMovimiento?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
        AppChip(
            text = stringResource(R.string.filtro_todos),
            selected = seleccionado == null,
            onClick = { onElegir(null) },
        )
        AppChip(
            text = stringResource(R.string.filtro_gastos),
            selected = seleccionado == TipoMovimiento.GASTO,
            onClick = { onElegir(TipoMovimiento.GASTO) },
        )
        AppChip(
            text = stringResource(R.string.filtro_ingresos),
            selected = seleccionado == TipoMovimiento.INGRESO,
            onClick = { onElegir(TipoMovimiento.INGRESO) },
        )
    }
}

/** Cantidad con plurales y total de lo que se ve. Siempre refleja la lista visible. */
@Composable
private fun Resumen(estado: MovimientosUi, modifier: Modifier = Modifier) {
    val tipoMonto = when (estado.filtro.tipo) {
        null -> TipoMonto.SALDO
        TipoMovimiento.GASTO -> TipoMonto.GASTO
        TipoMovimiento.INGRESO -> TipoMonto.INGRESO
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = pluralStringResource(R.plurals.movimientos_cantidad, estado.cantidad, estado.cantidad),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textMuted,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(AppSpacing.Space8))
        AmountText(centavos = estado.total, tipo = tipoMonto, size = AmountSize.Row)
    }
}

@Composable
private fun EncabezadoDia(grupo: GrupoDia, hoy: LocalDate) {
    val monto = FormateadorMontos.formatear(grupo.subtotal, TipoMonto.SALDO)
    val dia = textoDia(grupo.fecha, hoy)
    val subtotalHablado = stringResource(R.string.movimientos_subtotal_dia, amountAccessibilityPhrase(monto))
    Row(
        modifier = Modifier.padding(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.Space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dia,
            style = AppTheme.typography.label,
            color = AppTheme.colors.text,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            text = monto.texto,
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textMuted,
            modifier = Modifier.clearAndSetSemantics { contentDescription = subtotalHablado },
        )
    }
}

@Composable
private fun Vacio(estado: MovimientosUi, eventos: EventosMovimientos) {
    when (estado.vacio) {
        VacioLista.SIN_DATOS -> EmptyState(
            icon = painterResource(R.drawable.ic_receipt_long),
            title = stringResource(R.string.movimientos_vacio_total_titulo),
            body = stringResource(R.string.movimientos_vacio_total_cuerpo),
            actionText = stringResource(R.string.registrar_movimiento),
            onAction = eventos.onRegistrar,
            illustration = { IlustracionRecibo() },
        )
        VacioLista.SIN_DATOS_EN_PERIODO -> EmptyState(
            icon = painterResource(R.drawable.ic_receipt_long),
            title = stringResource(R.string.inicio_vacio_titulo),
            body = stringResource(R.string.movimientos_vacio_periodo_cuerpo),
            actionText = stringResource(R.string.periodo_cambiar),
            onAction = eventos.onPeriodo,
            illustration = { IlustracionCalendario() },
        )
        VacioLista.SIN_COINCIDENCIAS, null -> {
            val filtro = estado.filtro
            val cuerpo = when {
                filtro.busqueda.isNotBlank() ->
                    stringResource(R.string.movimientos_vacio_filtro_busqueda, filtro.busqueda.trim())
                filtro.tipo == TipoMovimiento.INGRESO -> stringResource(R.string.movimientos_vacio_filtro_ingresos)
                else -> stringResource(R.string.movimientos_vacio_filtro_gastos)
            }
            EmptyState(
                icon = painterResource(R.drawable.ic_search_off),
                title = stringResource(R.string.movimientos_vacio_filtro_titulo),
                body = cuerpo,
                actionText = stringResource(R.string.movimientos_limpiar_filtros),
                onAction = eventos.onLimpiarFiltros,
                illustration = { IlustracionBusqueda() },
            )
        }
    }
}
