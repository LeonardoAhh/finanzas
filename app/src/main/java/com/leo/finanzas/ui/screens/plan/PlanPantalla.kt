package com.leo.finanzas.ui.screens.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.plan.EstadoPresupuesto
import com.leo.finanzas.domain.plan.Frecuencia
import com.leo.finanzas.domain.plan.Meta
import com.leo.finanzas.domain.plan.MovimientoFijo
import com.leo.finanzas.domain.plan.NivelPresupuesto
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppIconButton
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.IlustracionAlcancia
import com.leo.finanzas.ui.components.IlustracionCalendario
import com.leo.finanzas.ui.components.IlustracionDona
import com.leo.finanzas.ui.components.ProportionBar
import com.leo.finanzas.ui.components.SectionHeader
import com.leo.finanzas.ui.components.fadingBottomEdge
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.IconoCategoria
import com.leo.finanzas.ui.screens.comun.LocalEspacioNavegacion
import com.leo.finanzas.ui.screens.comun.textoDia
import com.leo.finanzas.ui.screens.comun.tocable
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.LocalDate
import java.util.UUID

/** Lo que puede pedir la pestaña Plan. Cada cosa abre su hoja. */
data class EventosPlan(
    val onPresupuesto: (String?) -> Unit,
    val onFijo: (UUID?) -> Unit,
    val onMeta: (UUID?) -> Unit,
    val onAbonar: (UUID) -> Unit,
)

/**
 * Plan: lo que Leo decide de antemano. Topes por categoría para la semana de viernes a jueves,
 * movimientos fijos que se anotan solos y metas de ahorro. Todo vive en el teléfono.
 */
@Composable
fun PlanPantalla(
    presupuestos: List<EstadoPresupuesto>,
    fijos: List<MovimientoFijo>,
    metas: List<Meta>,
    hoy: LocalDate,
    nombres: Map<String, String>,
    eventos: EventosPlan,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(R.string.nav_plan), showDivider = scroll.value > 0)
        Column(
            modifier = Modifier
                .weight(1f)
                .fadingBottomEdge(scroll.canScrollForward)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            Spacer(Modifier.height(AppSpacing.Space8))

            SectionHeader(
                title = stringResource(R.string.plan_presupuestos),
                actionText = stringResource(R.string.plan_agregar),
                onAction = { eventos.onPresupuesto(null) },
            )
            if (presupuestos.isEmpty()) {
                AppCard {
                    EmptyState(
                        icon = painterResource(R.drawable.ic_donut_small),
                        title = stringResource(R.string.plan_presupuestos_vacio_titulo),
                        body = stringResource(R.string.plan_presupuestos_vacio_cuerpo),
                        actionText = stringResource(R.string.plan_presupuesto_nuevo),
                        onAction = { eventos.onPresupuesto(null) },
                        illustration = { IlustracionDona() },
                    )
                }
            } else {
                AppCard(contentPadding = PaddingValues()) {
                    presupuestos.forEachIndexed { indice, estado ->
                        if (indice > 0) AppDivider(startInset = AppSizes.RowTextInset)
                        FilaPresupuesto(
                            estado = estado,
                            nombre = nombres[estado.categoriaId].orEmpty(),
                            onClick = { eventos.onPresupuesto(estado.categoriaId) },
                        )
                    }
                }
                Spacer(Modifier.height(AppSpacing.Space8))
                Text(
                    text = stringResource(R.string.plan_presupuestos_nota),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textMuted,
                    modifier = Modifier.padding(horizontal = AppSpacing.Space4),
                )
            }

            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(
                title = stringResource(R.string.plan_fijos),
                actionText = stringResource(R.string.plan_agregar),
                onAction = { eventos.onFijo(null) },
            )
            if (fijos.isEmpty()) {
                AppCard {
                    EmptyState(
                        icon = painterResource(R.drawable.ic_event_repeat),
                        title = stringResource(R.string.plan_fijos_vacio_titulo),
                        body = stringResource(R.string.plan_fijos_vacio_cuerpo),
                        actionText = stringResource(R.string.plan_fijo_nuevo),
                        onAction = { eventos.onFijo(null) },
                        illustration = { IlustracionCalendario() },
                    )
                }
            } else {
                AppCard(contentPadding = PaddingValues()) {
                    fijos.sortedBy { it.proxima }.forEachIndexed { indice, fijo ->
                        if (indice > 0) AppDivider(startInset = AppSizes.RowTextInset)
                        FilaFijo(
                            fijo = fijo,
                            nombre = nombres[fijo.categoriaId].orEmpty(),
                            hoy = hoy,
                            onClick = { eventos.onFijo(fijo.id) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(
                title = stringResource(R.string.plan_metas),
                actionText = stringResource(R.string.plan_agregar),
                onAction = { eventos.onMeta(null) },
            )
            if (metas.isEmpty()) {
                AppCard {
                    EmptyState(
                        icon = painterResource(R.drawable.ic_savings),
                        title = stringResource(R.string.plan_metas_vacio_titulo),
                        body = stringResource(R.string.plan_metas_vacio_cuerpo),
                        actionText = stringResource(R.string.plan_meta_nueva),
                        onAction = { eventos.onMeta(null) },
                        illustration = { IlustracionAlcancia() },
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space12)) {
                    metas.forEach { meta ->
                        TarjetaMeta(
                            meta = meta,
                            onEditar = { eventos.onMeta(meta.id) },
                            onAbonar = { eventos.onAbonar(meta.id) },
                        )
                    }
                }
                Spacer(Modifier.height(AppSpacing.Space8))
                Text(
                    text = stringResource(R.string.plan_metas_nota),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textMuted,
                    modifier = Modifier.padding(horizontal = AppSpacing.Space4),
                )
            }
            Spacer(Modifier.height(EspacioFinal + LocalEspacioNavegacion.current))
        }
    }
}

private fun texto(centavos: Long): String = FormateadorMontos.formatear(centavos, TipoMonto.SALDO).texto

@Composable
private fun colorNivel(nivel: NivelPresupuesto): Color = when (nivel) {
    NivelPresupuesto.BIEN -> AppTheme.colors.income
    NivelPresupuesto.CERCA -> AppTheme.colors.accent
    NivelPresupuesto.PASADO -> AppTheme.colors.danger
}

@Composable
private fun FilaPresupuesto(estado: EstadoPresupuesto, nombre: String, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val restante = estado.restanteCentavos
    val detalle = if (restante >= 0) {
        stringResource(R.string.plan_presupuesto_quedan, texto(restante))
    } else {
        stringResource(R.string.plan_presupuesto_pasado_por, texto(-restante))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tocable(stringResource(R.string.plan_presupuesto_editar, nombre), AppShapes.Md, onClick)
            .padding(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.RowVertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconoCategoria(estado.categoriaId)
        Spacer(Modifier.width(AppSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = nombre,
                    style = AppTheme.typography.bodyStrong,
                    color = colors.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(
                        R.string.plan_presupuesto_de,
                        texto(estado.gastadoCentavos),
                        texto(estado.topeCentavos),
                    ),
                    style = AppTheme.typography.caption,
                    color = colors.textMuted,
                )
            }
            Spacer(Modifier.height(AppSpacing.Space8))
            ProportionBar(fraction = estado.proporcion, color = colorNivel(estado.nivel))
            Spacer(Modifier.height(AppSpacing.Space4))
            Text(
                text = detalle,
                style = AppTheme.typography.caption,
                color = if (estado.nivel == NivelPresupuesto.PASADO) colors.danger else colors.textMuted,
            )
        }
    }
}

@Composable
private fun FilaFijo(fijo: MovimientoFijo, nombre: String, hoy: LocalDate, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val frecuencia = stringResource(
        when (fijo.frecuencia) {
            Frecuencia.SEMANAL -> R.string.fijo_semanal
            Frecuencia.QUINCENAL -> R.string.fijo_quincenal
            Frecuencia.MENSUAL -> R.string.fijo_mensual
        },
    )
    val titulo = fijo.nota ?: nombre
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tocable(stringResource(R.string.plan_fijo_editar, titulo), AppShapes.Md, onClick)
            .padding(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.RowVertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconoCategoria(fijo.categoriaId)
        Spacer(Modifier.width(AppSpacing.IconTextGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = AppTheme.typography.bodyStrong,
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.plan_fijo_proxima, frecuencia, textoDia(fijo.proxima, hoy)),
                style = AppTheme.typography.caption,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(AppSpacing.Space8))
        Text(
            text = (if (fijo.tipo == TipoMovimiento.GASTO) "−" else "+") + texto(fijo.montoCentavos),
            style = AppTheme.typography.bodyStrong,
            color = if (fijo.tipo == TipoMovimiento.GASTO) colors.text else colors.income,
        )
    }
}

@Composable
private fun TarjetaMeta(meta: Meta, onEditar: () -> Unit, onAbonar: () -> Unit) {
    val colors = AppTheme.colors
    AppCard(onClick = onEditar, onClickLabel = stringResource(R.string.plan_meta_editar, meta.nombre)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(if (meta.lograda) R.drawable.ic_celebration else R.drawable.ic_flag),
                contentDescription = null,
                tint = if (meta.lograda) colors.income else colors.textMuted,
                modifier = Modifier.size(AppSizes.IconSm),
            )
            Spacer(Modifier.width(AppSpacing.Space8))
            Text(
                text = meta.nombre,
                style = AppTheme.typography.bodyStrong,
                color = colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            AppIconButton(
                icon = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.plan_meta_abonar, meta.nombre),
                onClick = onAbonar,
                filled = true,
            )
        }
        Spacer(Modifier.height(AppSpacing.Space8))
        Text(
            text = texto(meta.ahorradoCentavos),
            style = AppTheme.typography.amount,
            color = colors.text,
        )
        Text(
            text = stringResource(R.string.plan_meta_de, texto(meta.objetivoCentavos), meta.porcentaje),
            style = AppTheme.typography.caption,
            color = colors.textMuted,
        )
        Spacer(Modifier.height(AppSpacing.Space12))
        ProportionBar(fraction = meta.proporcion, color = if (meta.lograda) colors.income else colors.primary)
        Spacer(Modifier.height(AppSpacing.Space8))
        Text(
            text = if (meta.lograda) {
                stringResource(R.string.plan_meta_lograda)
            } else {
                stringResource(R.string.plan_meta_faltan, texto(meta.faltanCentavos))
            },
            style = AppTheme.typography.caption,
            color = if (meta.lograda) colors.income else colors.textMuted,
        )
    }
}
