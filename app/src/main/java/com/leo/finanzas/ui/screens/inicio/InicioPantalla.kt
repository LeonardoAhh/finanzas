package com.leo.finanzas.ui.screens.inicio

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.leo.finanzas.R
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.periodo.TipoPeriodo
import com.leo.finanzas.presentacion.InicioUi
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.SectionHeader
import com.leo.finanzas.ui.components.fadingBottomEdge
import com.leo.finanzas.ui.screens.comun.ControlesPeriodo
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.TarjetaMovimientos
import com.leo.finanzas.ui.screens.comun.TarjetaSaldo
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing
import java.time.LocalDate
import java.util.UUID

/** Eventos de Inicio. La pantalla solo avisa; quien la usa decide qué pasa. */
class EventosInicio(
    val onTipoPeriodo: (TipoPeriodo) -> Unit,
    val onAnterior: () -> Unit,
    val onSiguiente: () -> Unit,
    val onHoy: () -> Unit,
    val onAbrirPeriodo: () -> Unit,
    val onVerIngresos: () -> Unit,
    val onVerGastos: () -> Unit,
    val onVerTodos: () -> Unit,
    val onAbrirMovimiento: (Movimiento) -> Unit,
)

/**
 * Inicio: saldo del periodo, ingresos, gastos y hasta 5 movimientos recientes. La acción de
 * registrar y la navegación inferior las pone la raíz de la app, fijas abajo.
 */
@Composable
fun InicioPantalla(
    estado: InicioUi,
    hoy: LocalDate,
    nombres: Map<String, String>,
    eventos: EventosInicio,
    modifier: Modifier = Modifier,
    resaltadoId: UUID? = null,
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(R.string.nav_inicio), showDivider = scroll.value > 0)
        Column(
            modifier = Modifier
                .weight(1f)
                .fadingBottomEdge(scroll.canScrollForward)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            Spacer(Modifier.height(AppSpacing.Space8))
            ControlesPeriodo(
                periodo = estado.periodo,
                onTipo = eventos.onTipoPeriodo,
                onAnterior = eventos.onAnterior,
                onSiguiente = eventos.onSiguiente,
                onHoy = eventos.onHoy,
            )
            Spacer(Modifier.height(AppSpacing.Space16))
            TarjetaSaldo(
                totales = estado.totales,
                onAbrir = eventos.onAbrirPeriodo,
                onIngresos = eventos.onVerIngresos,
                onGastos = eventos.onVerGastos,
                mostrarProporcion = true,
            )
            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(
                title = stringResource(R.string.inicio_recientes),
                actionText = if (estado.vacio) null else stringResource(R.string.inicio_ver_todos),
                onAction = eventos.onVerTodos,
            )
            Spacer(Modifier.height(AppSpacing.Space4))
            Crossfade(
                targetState = estado.recientes,
                animationSpec = AppMotion.quick(),
                label = "recientes",
            ) { recientes ->
                if (recientes.isEmpty()) {
                    AppCard {
                        EmptyState(
                            icon = painterResource(R.drawable.ic_receipt_long),
                            title = stringResource(R.string.inicio_vacio_titulo),
                            body = stringResource(R.string.inicio_vacio_cuerpo),
                        )
                    }
                } else {
                    TarjetaMovimientos(
                        movimientos = recientes,
                        hoy = hoy,
                        nombres = nombres,
                        mostrarFecha = true,
                        onAbrir = eventos.onAbrirMovimiento,
                        resaltadoId = resaltadoId,
                    )
                }
            }
            Spacer(Modifier.height(EspacioFinal))
        }
    }
}
