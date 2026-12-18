package com.leo.finanzas.ui.screens.registrar

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.formato.ResultadoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.ui.components.AppAmountField
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppChip
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppSegmentedControl
import com.leo.finanzas.ui.components.AppTextField
import com.leo.finanzas.ui.components.ConfirmDialog
import com.leo.finanzas.ui.components.SettingsRow
import com.leo.finanzas.ui.components.SettingsRowVariant
import com.leo.finanzas.ui.screens.comun.tocable
import com.leo.finanzas.ui.screens.detalle.textoFecha
import com.leo.finanzas.ui.theme.AppShapes
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppElevation
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Primera hoja de Registrar movimiento: elegir si es gasto o ingreso. */
@Composable
fun HojaElegirTipo(
    onElegir: (TipoMovimiento) -> Unit,
    onCerrada: () -> Unit,
) {
    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(R.string.registrar_movimiento),
    ) {
        AppCard(contentPadding = PaddingValues(), elevation = AppElevation.Flat) {
            SettingsRow(
                title = stringResource(R.string.registrar_gasto),
                value = stringResource(R.string.registrar_gasto_ayuda),
                icon = painterResource(R.drawable.ic_trending_down),
                iconTint = AppTheme.colors.expense,
                variant = SettingsRowVariant.Navigation,
                onClick = { onElegir(TipoMovimiento.GASTO) },
            )
            AppDivider(startInset = AppSizes.RowTextInset)
            SettingsRow(
                title = stringResource(R.string.registrar_ingreso),
                value = stringResource(R.string.registrar_ingreso_ayuda),
                icon = painterResource(R.drawable.ic_trending_up),
                iconTint = AppTheme.colors.income,
                variant = SettingsRowVariant.Navigation,
                onClick = { onElegir(TipoMovimiento.INGRESO) },
            )
        }
    }
}

/**
 * Formulario de registrar o editar, en hoja de altura completa. El monto es el foco y recibe el
 * teclado al abrir; la barra de guardar queda fija sobre el teclado.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HojaFormulario(
    formulario: FormularioMovimiento,
    hoy: LocalDate,
    onCerrada: () -> Unit,
    onGuardado: (Movimiento, Boolean) -> Unit,
) {
    val titulo = when {
        formulario.esEdicion -> stringResource(R.string.editar_movimiento)
        formulario.tipo == TipoMovimiento.GASTO -> stringResource(R.string.registrar_gasto)
        else -> stringResource(R.string.registrar_ingreso)
    }
    val textoGuardar = when {
        formulario.esEdicion -> stringResource(R.string.guardar_cambios)
        formulario.tipo == TipoMovimiento.GASTO -> stringResource(R.string.guardar_gasto)
        else -> stringResource(R.string.guardar_ingreso)
    }
    val focoMonto = remember { FocusRequester() }
    var eligiendoFecha by rememberSaveable { mutableStateOf(false) }

    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = titulo,
        showClose = true,
        fillHeight = true,
        canDismiss = { !formulario.hayCambios && !formulario.guardando },
        onDismissBlocked = { if (!formulario.guardando) formulario.preguntandoDescartar = true },
    ) { cerrar ->
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap),
        ) {
            val tipos = TipoMovimiento.entries
            AppSegmentedControl(
                options = listOf(
                    stringResource(R.string.tipo_gasto),
                    stringResource(R.string.tipo_ingreso),
                ),
                selectedIndex = tipos.indexOf(formulario.tipo),
                onSelect = { formulario.cambiarTipo(tipos[it]) },
            )
            AppAmountField(
                value = formulario.montoTexto,
                onValueChange = formulario::cambiarMonto,
                label = stringResource(R.string.campo_monto),
                error = mensajeErrorMonto(formulario.errorMonto),
                large = true,
                enabled = !formulario.guardando,
                modifier = Modifier.focusRequester(focoMonto),
            )
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                Text(
                    text = stringResource(R.string.campo_categoria),
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.text,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                ) {
                    CategoriasBase.porTipo(formulario.tipo).forEach { categoria ->
                        AppChip(
                            text = stringResource(categoria.nombreRes),
                            selected = categoria.id == formulario.categoriaId,
                            onClick = { formulario.elegirCategoria(categoria.id) },
                            enabled = !formulario.guardando,
                            leadingIcon = painterResource(categoria.iconoRes),
                            leadingIconTint = AppTheme.colors.tono(categoria.tono).icono,
                        )
                    }
                }
            }
            CampoFecha(
                fecha = formulario.fecha,
                hoy = hoy,
                enabled = !formulario.guardando,
                onClick = { eligiendoFecha = true },
            )
            AppTextField(
                value = formulario.nota,
                onValueChange = formulario::cambiarNota,
                label = stringResource(R.string.campo_nota),
                placeholder = stringResource(
                    if (formulario.tipo == TipoMovimiento.GASTO) {
                        R.string.campo_nota_placeholder_gasto
                    } else {
                        R.string.campo_nota_placeholder_ingreso
                    },
                ),
                helper = stringResource(R.string.campo_nota_ayuda, formulario.nota.length),
                singleLine = false,
                maxLines = 3,
                enabled = !formulario.guardando,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
            if (formulario.errorAlGuardar) {
                Text(
                    text = stringResource(R.string.error_al_guardar),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.danger,
                )
            }
            AppButton(
                text = textoGuardar,
                onClick = {
                    formulario.guardar { movimiento, esNuevo ->
                        onGuardado(movimiento, esNuevo)
                        cerrar()
                    }
                },
                loading = formulario.guardando,
                fullWidth = true,
            )
        }

        if (formulario.preguntandoDescartar) {
            ConfirmDialog(
                title = stringResource(R.string.descartar_titulo),
                body = stringResource(R.string.descartar_cuerpo),
                confirmText = stringResource(R.string.descartar_confirmar),
                dismissText = stringResource(R.string.descartar_seguir),
                onConfirm = {
                    formulario.preguntandoDescartar = false
                    cerrar()
                },
                onDismiss = { formulario.preguntandoDescartar = false },
            )
        }
        if (eligiendoFecha) {
            SelectorFecha(
                fecha = formulario.fecha,
                onElegir = formulario::cambiarFecha,
                onCerrar = { eligiendoFecha = false },
            )
        }
    }

    // El monto recibe el foco al abrir, cuando la hoja ya entró, y otra vez si guardar encuentra un error.
    LaunchedEffect(formulario.pedidosDeFoco) {
        delay(ESPERA_FOCO_MS)
        runCatching { focoMonto.requestFocus() }
    }
}

@Composable
private fun mensajeErrorMonto(error: ResultadoMonto?): String? = when (error) {
    null, is ResultadoMonto.Valido -> null
    ResultadoMonto.Vacio -> stringResource(R.string.monto_error_vacio)
    ResultadoMonto.Invalido -> stringResource(R.string.monto_error_invalido)
    ResultadoMonto.Cero -> stringResource(R.string.monto_error_cero)
    ResultadoMonto.DemasiadosDecimales -> stringResource(R.string.monto_error_decimales)
    ResultadoMonto.ExcedeMaximo -> stringResource(R.string.monto_error_maximo)
}

/** Etiqueta Fecha y un valor tocable con la misma caja que los campos de texto. */
@Composable
internal fun CampoFecha(
    fecha: LocalDate,
    hoy: LocalDate,
    enabled: Boolean,
    onClick: () -> Unit,
    etiqueta: String? = null,
) {
    val colors = AppTheme.colors
    val texto = textoFecha(fecha, hoy)
    Column {
        Text(
            text = etiqueta ?: stringResource(R.string.campo_fecha),
            style = AppTheme.typography.label,
            color = colors.text,
        )
        Spacer(Modifier.height(AppSpacing.Space4))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.Lg)
                .background(colors.fill)
                .then(
                    if (enabled) {
                        Modifier.tocable(stringResource(R.string.campo_fecha_cambiar, texto), AppShapes.Lg, onClick)
                    } else {
                        Modifier
                    },
                )
                .defaultMinSize(minHeight = AppSizes.TouchTarget)
                .padding(horizontal = AppSpacing.Space16, vertical = AppSpacing.Space12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar_today),
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(AppSizes.IconSm),
            )
            Spacer(Modifier.width(AppSpacing.Space12))
            Text(
                text = texto,
                style = AppTheme.typography.body,
                color = if (enabled) colors.text else colors.textMuted,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(AppSizes.IconSm),
            )
        }
    }
}

/** Selector de fecha de Material 3 en diálogo. Trabaja en días UTC para no correr la fecha. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectorFecha(
    fecha: LocalDate,
    onElegir: (LocalDate) -> Unit,
    onCerrar: () -> Unit,
) {
    val estado = rememberDatePickerState(initialSelectedDateMillis = fecha.toEpochDay() * MILIS_POR_DIA)
    DatePickerDialog(
        onDismissRequest = onCerrar,
        confirmButton = {
            AppButton(
                text = stringResource(R.string.aceptar),
                onClick = {
                    estado.selectedDateMillis?.let { onElegir(LocalDate.ofEpochDay(Math.floorDiv(it, MILIS_POR_DIA))) }
                    onCerrar()
                },
                variant = AppButtonVariant.Ghost,
            )
        },
        dismissButton = {
            AppButton(
                text = stringResource(R.string.cancelar),
                onClick = onCerrar,
                variant = AppButtonVariant.Ghost,
            )
        },
    ) {
        DatePicker(state = estado)
    }
}

private const val MILIS_POR_DIA = 86_400_000L

/** Lo que tarda la hoja en entrar antes de pedir el teclado. */
private const val ESPERA_FOCO_MS = 250L
