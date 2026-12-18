package com.leo.finanzas.ui.screens.detalle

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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.formato.FormateadorFechas
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.IconoCategoria
import com.leo.finanzas.ui.screens.comun.nombreTipo
import com.leo.finanzas.ui.screens.comun.textoDia
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.LocalDate

/** Eventos del detalle de un movimiento. */
class EventosDetalleMovimiento(
    val onVolver: () -> Unit,
    val onEditar: (Movimiento) -> Unit,
    val onBorrar: (Movimiento) -> Unit,
    val onVolverALista: () -> Unit,
)

/**
 * Detalle de un movimiento: su monto es el foco, sus datos en una tarjeta, y aquí viven editar y
 * borrar. Si el movimiento ya no existe, lo dice en vez de quedar en blanco.
 */
@Composable
fun DetalleMovimientoPantalla(
    movimiento: Movimiento?,
    hoy: LocalDate,
    nombres: Map<String, String>,
    eventos: EventosDetalleMovimiento,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.detalle_titulo),
            onBack = eventos.onVolver,
            showDivider = scroll.value > 0,
        )
        if (movimiento == null) {
            EmptyState(
                icon = painterResource(R.drawable.ic_receipt_long),
                title = stringResource(R.string.detalle_no_existe_titulo),
                body = stringResource(R.string.detalle_no_existe_cuerpo),
                actionText = stringResource(R.string.detalle_volver_a_lista),
                onAction = eventos.onVolverALista,
            )
            return@Column
        }
        val nombreCategoria = nombres[movimiento.categoriaId].orEmpty()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            // Encabezado centrado: el icono en su tono, qué fue y el monto como foco.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppSpacing.Space24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconoCategoria(categoriaId = movimiento.categoriaId, grande = true)
                Spacer(Modifier.height(AppSpacing.Space16))
                Text(
                    text = movimiento.nota ?: nombreCategoria,
                    style = AppTheme.typography.title,
                    color = AppTheme.colors.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(AppSpacing.Space4))
                AmountText(
                    centavos = movimiento.montoCentavos,
                    tipo = if (movimiento.tipo == TipoMovimiento.INGRESO) TipoMonto.INGRESO else TipoMonto.GASTO,
                    size = AmountSize.Main,
                    textAlign = TextAlign.Center,
                )
            }
            val categoria = CategoriasBase.porId(movimiento.categoriaId)
            AppCard(contentPadding = PaddingValues()) {
                FilaDato(
                    etiqueta = stringResource(R.string.detalle_tipo),
                    valor = nombreTipo(movimiento.tipo),
                    icono = painterResource(
                        if (movimiento.tipo == TipoMovimiento.INGRESO) R.drawable.ic_trending_up else R.drawable.ic_trending_down,
                    ),
                )
                AppDivider(startInset = InicioTextoDato)
                FilaDato(
                    etiqueta = stringResource(R.string.detalle_categoria),
                    valor = nombreCategoria,
                    icono = painterResource(categoria?.iconoRes ?: R.drawable.ic_more_horiz),
                )
                AppDivider(startInset = InicioTextoDato)
                FilaDato(
                    etiqueta = stringResource(R.string.detalle_fecha),
                    valor = textoFecha(movimiento.fecha, hoy),
                    icono = painterResource(R.drawable.ic_calendar_today),
                )
                if (movimiento.nota != null) {
                    AppDivider(startInset = InicioTextoDato)
                    FilaDato(
                        etiqueta = stringResource(R.string.detalle_nota),
                        valor = movimiento.nota,
                        icono = painterResource(R.drawable.ic_edit),
                    )
                }
            }
            Spacer(Modifier.height(AppSpacing.SectionGap))
            AppButton(
                text = stringResource(R.string.editar_movimiento),
                onClick = { eventos.onEditar(movimiento) },
                variant = AppButtonVariant.Secondary,
                icon = painterResource(R.drawable.ic_edit),
                fullWidth = true,
            )
            Spacer(Modifier.height(AppSpacing.SectionGap))
            AppButton(
                text = stringResource(R.string.detalle_borrar),
                onClick = { eventos.onBorrar(movimiento) },
                variant = AppButtonVariant.DangerGhost,
                icon = painterResource(R.drawable.ic_delete),
                fullWidth = true,
            )
            Spacer(Modifier.height(EspacioFinal))
        }
    }
}

/** "Hoy, 18 de diciembre" o "3 de noviembre". */
@Composable
fun textoFecha(fecha: LocalDate, hoy: LocalDate): String {
    val larga = FormateadorFechas.fechaLarga(fecha, hoy)
    return when (fecha) {
        hoy -> stringResource(R.string.fecha_hoy_con_fecha, larga)
        hoy.minusDays(1) -> stringResource(R.string.fecha_ayer_con_fecha, larga)
        else -> larga
    }
}

/** Dónde empieza el texto de una fila de dato, para alinear los divisores con él. */
private val InicioTextoDato = AppSpacing.RowHorizontal + AppSizes.IconSm + AppSpacing.Space16

/** Etiqueta y valor con un icono de 20 en text-muted que dice de qué dato se trata. */
@Composable
private fun FilaDato(etiqueta: String, valor: String, icono: Painter) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = AppSpacing.RowHorizontal, vertical = AppSpacing.RowVertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icono,
            contentDescription = null,
            tint = AppTheme.colors.textMuted,
            modifier = Modifier.size(AppSizes.IconSm),
        )
        Spacer(Modifier.width(AppSpacing.Space16))
        Column {
            Text(text = etiqueta, style = AppTheme.typography.caption, color = AppTheme.colors.textMuted)
            Text(text = valor, style = AppTheme.typography.body, color = AppTheme.colors.text)
        }
    }
}
