package com.leo.finanzas.ui.screens.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.ResultadoMonto
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.plan.Frecuencia
import com.leo.finanzas.domain.plan.Meta
import com.leo.finanzas.domain.plan.MovimientoFijo
import com.leo.finanzas.domain.plan.Presupuesto
import com.leo.finanzas.ui.components.AppAmountField
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppChip
import com.leo.finanzas.ui.components.AppSegmentedControl
import com.leo.finanzas.ui.components.AppTextField
import com.leo.finanzas.ui.components.ConfirmDialog
import com.leo.finanzas.ui.screens.registrar.CampoFecha
import com.leo.finanzas.ui.screens.registrar.SelectorFecha
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** El texto de un campo de monto ya formateado, o vacío si no hay monto. */
private fun textoCampo(centavos: Long?): String =
    if (centavos == null || centavos <= 0L) "" else FormateadorMontos.formatearParaCampo(centavos)

@Composable
private fun mensajeError(resultado: ResultadoMonto): String? = when (resultado) {
    is ResultadoMonto.Valido -> null
    ResultadoMonto.Vacio -> stringResource(R.string.monto_error_vacio)
    ResultadoMonto.Invalido -> stringResource(R.string.monto_error_invalido)
    ResultadoMonto.Cero -> stringResource(R.string.monto_error_cero)
    ResultadoMonto.DemasiadosDecimales -> stringResource(R.string.monto_error_decimales)
    ResultadoMonto.ExcedeMaximo -> stringResource(R.string.monto_error_maximo)
}

/** Chips de categoría de un tipo, con su color. [disponibles] limita cuáles se pueden tocar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorCategoria(
    tipo: TipoMovimiento,
    elegida: String?,
    onElegir: (String) -> Unit,
    disponibles: (String) -> Boolean = { true },
) {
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
            CategoriasBase.porTipo(tipo).forEach { categoria ->
                AppChip(
                    text = stringResource(categoria.nombreRes),
                    selected = categoria.id == elegida,
                    onClick = { onElegir(categoria.id) },
                    enabled = categoria.id == elegida || disponibles(categoria.id),
                    leadingIcon = painterResource(categoria.iconoRes),
                    leadingIconTint = AppTheme.colors.tono(categoria.tono).icono,
                )
            }
        }
    }
}

/** Botón principal y, al editar, el de quitar. Siempre al pie de la hoja. */
@Composable
private fun PieHoja(
    textoGuardar: String,
    onGuardar: () -> Unit,
    textoQuitar: String?,
    onQuitar: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
        AppButton(text = textoGuardar, onClick = onGuardar, fullWidth = true)
        if (textoQuitar != null) {
            AppButton(
                text = textoQuitar,
                onClick = onQuitar,
                variant = AppButtonVariant.DangerGhost,
                fullWidth = true,
            )
        }
    }
}

/** Tope semanal de una categoría de gasto. La semana va de viernes a jueves. */
@Composable
fun HojaPresupuesto(
    existente: Presupuesto?,
    ocupadas: Set<String>,
    onGuardar: (Presupuesto) -> Unit,
    onQuitar: (String) -> Unit,
    onCerrada: () -> Unit,
) {
    var categoria by rememberSaveable {
        mutableStateOf(
            existente?.categoriaId
                ?: CategoriasBase.porTipo(TipoMovimiento.GASTO).firstOrNull { it.id !in ocupadas }?.id,
        )
    }
    var monto by rememberSaveable { mutableStateOf(textoCampo(existente?.topeCentavos)) }
    var intentado by rememberSaveable { mutableStateOf(false) }
    val resultado = FormateadorMontos.parsear(monto)

    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(
            if (existente == null) R.string.plan_presupuesto_nuevo else R.string.plan_presupuesto_titulo,
        ),
        showClose = true,
    ) { cerrar ->
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap),
        ) {
            if (existente == null) {
                SelectorCategoria(
                    tipo = TipoMovimiento.GASTO,
                    elegida = categoria,
                    onElegir = { categoria = it },
                    disponibles = { it !in ocupadas },
                )
            }
            AppAmountField(
                value = monto,
                onValueChange = { monto = it },
                label = stringResource(R.string.plan_presupuesto_tope),
                helper = stringResource(R.string.plan_presupuesto_ayuda),
                error = if (intentado) mensajeError(resultado) else null,
                large = true,
            )
        }
        Spacer(Modifier.height(AppSpacing.Space16))
        PieHoja(
            textoGuardar = stringResource(R.string.guardar),
            onGuardar = {
                intentado = true
                val elegida = categoria
                if (resultado is ResultadoMonto.Valido && elegida != null) {
                    onGuardar(Presupuesto(elegida, resultado.centavos))
                    cerrar()
                }
            },
            textoQuitar = if (existente != null) stringResource(R.string.plan_presupuesto_quitar) else null,
            onQuitar = {
                existente?.let { onQuitar(it.categoriaId) }
                cerrar()
            },
        )
    }
}

/**
 * Movimiento fijo: renta, suscripciones, la paga del viernes. Se anota solo cuando toca, cada vez
 * que se abre la app. Cambiar la frecuencia o la fecha vuelve a contar desde esa fecha.
 */
@Composable
fun HojaFijo(
    existente: MovimientoFijo?,
    hoy: LocalDate,
    ahora: Instant,
    onGuardar: (MovimientoFijo) -> Unit,
    onBorrar: (UUID) -> Unit,
    onCerrada: () -> Unit,
) {
    var tipo by rememberSaveable { mutableStateOf(existente?.tipo ?: TipoMovimiento.GASTO) }
    var categoria by rememberSaveable { mutableStateOf(existente?.categoriaId) }
    var monto by rememberSaveable { mutableStateOf(textoCampo(existente?.montoCentavos)) }
    var nota by rememberSaveable { mutableStateOf(existente?.nota.orEmpty()) }
    var frecuencia by rememberSaveable { mutableStateOf(existente?.frecuencia ?: Frecuencia.MENSUAL) }
    var fecha by rememberSaveable { mutableStateOf(existente?.proxima ?: hoy) }
    var intentado by rememberSaveable { mutableStateOf(false) }
    var eligiendoFecha by rememberSaveable { mutableStateOf(false) }
    var preguntandoBorrar by rememberSaveable { mutableStateOf(false) }
    val resultado = FormateadorMontos.parsear(monto)
    val categoriaValida = categoria?.takeIf { id -> CategoriasBase.porTipo(tipo).any { it.id == id } }
    val frecuencias = Frecuencia.entries
    val tipos = TipoMovimiento.entries

    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(if (existente == null) R.string.plan_fijo_nuevo else R.string.plan_fijo_titulo),
        showClose = true,
        fillHeight = true,
    ) { cerrar ->
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap),
        ) {
            AppSegmentedControl(
                options = listOf(stringResource(R.string.tipo_gasto), stringResource(R.string.tipo_ingreso)),
                selectedIndex = tipos.indexOf(tipo),
                onSelect = { tipo = tipos[it] },
            )
            AppAmountField(
                value = monto,
                onValueChange = { monto = it },
                label = stringResource(R.string.campo_monto),
                error = if (intentado) mensajeError(resultado) else null,
                large = true,
            )
            SelectorCategoria(tipo = tipo, elegida = categoriaValida, onElegir = { categoria = it })
            if (intentado && categoriaValida == null) {
                Text(
                    text = stringResource(R.string.plan_fijo_error_categoria),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.danger,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                Text(
                    text = stringResource(R.string.plan_fijo_cada),
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.text,
                )
                AppSegmentedControl(
                    options = listOf(
                        stringResource(R.string.fijo_semanal),
                        stringResource(R.string.fijo_quincenal),
                        stringResource(R.string.fijo_mensual),
                    ),
                    selectedIndex = frecuencias.indexOf(frecuencia),
                    onSelect = { frecuencia = frecuencias[it] },
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space4)) {
                CampoFecha(
                    fecha = fecha,
                    hoy = hoy,
                    enabled = true,
                    onClick = { eligiendoFecha = true },
                    etiqueta = stringResource(R.string.plan_fijo_proxima_vez),
                )
                Text(
                    text = stringResource(R.string.plan_fijo_fecha_ayuda),
                    style = AppTheme.typography.caption,
                    color = AppTheme.colors.textMuted,
                )
            }
            AppTextField(
                value = nota,
                onValueChange = { if (it.length <= Movimiento.NOTA_MAXIMA_CARACTERES) nota = it },
                label = stringResource(R.string.plan_fijo_nombre),
                placeholder = stringResource(R.string.plan_fijo_nombre_placeholder),
            )
        }
        Spacer(Modifier.height(AppSpacing.Space16))
        PieHoja(
            textoGuardar = stringResource(R.string.guardar),
            onGuardar = {
                intentado = true
                val elegida = categoriaValida
                if (resultado is ResultadoMonto.Valido && elegida != null) {
                    val notaLimpia = nota.trim().ifEmpty { null }
                    // Si cambió cuándo toca, se vuelve a contar desde la fecha elegida.
                    val reinicia = existente == null ||
                        existente.frecuencia != frecuencia ||
                        existente.proxima != fecha
                    val nuevo = MovimientoFijo(
                        id = existente?.id ?: UUID.randomUUID(),
                        tipo = tipo,
                        montoCentavos = resultado.centavos,
                        categoriaId = elegida,
                        nota = notaLimpia,
                        frecuencia = frecuencia,
                        inicio = existente?.takeUnless { reinicia }?.inicio ?: fecha,
                        anotadas = existente?.takeUnless { reinicia }?.anotadas ?: 0,
                        creadoEn = existente?.creadoEn ?: ahora,
                    )
                    onGuardar(nuevo)
                    cerrar()
                }
            },
            textoQuitar = if (existente != null) stringResource(R.string.plan_fijo_borrar) else null,
            onQuitar = { preguntandoBorrar = true },
        )

        if (eligiendoFecha) {
            SelectorFecha(fecha = fecha, onElegir = { fecha = it }, onCerrar = { eligiendoFecha = false })
        }
        if (preguntandoBorrar && existente != null) {
            ConfirmDialog(
                title = stringResource(R.string.plan_fijo_borrar_titulo),
                body = stringResource(R.string.plan_fijo_borrar_cuerpo),
                confirmText = stringResource(R.string.borrar),
                dismissText = stringResource(R.string.cancelar),
                onConfirm = {
                    preguntandoBorrar = false
                    onBorrar(existente.id)
                    cerrar()
                },
                onDismiss = { preguntandoBorrar = false },
            )
        }
    }
}

/** Meta de ahorro: un nombre y cuánto juntar. Lo apartado no cambia el saldo. */
@Composable
fun HojaMeta(
    existente: Meta?,
    ahora: Instant,
    onGuardar: (Meta) -> Unit,
    onBorrar: (UUID) -> Unit,
    onCerrada: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(existente?.nombre.orEmpty()) }
    var monto by rememberSaveable { mutableStateOf(textoCampo(existente?.objetivoCentavos)) }
    var intentado by rememberSaveable { mutableStateOf(false) }
    var preguntandoBorrar by rememberSaveable { mutableStateOf(false) }
    val resultado = FormateadorMontos.parsear(monto)
    val nombreLimpio = nombre.trim()

    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(if (existente == null) R.string.plan_meta_nueva else R.string.plan_meta_titulo),
        showClose = true,
    ) { cerrar ->
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap),
        ) {
            AppTextField(
                value = nombre,
                onValueChange = { if (it.length <= Meta.NOMBRE_MAXIMO) nombre = it },
                label = stringResource(R.string.plan_meta_nombre),
                placeholder = stringResource(R.string.plan_meta_nombre_placeholder),
                error = if (intentado && nombreLimpio.isEmpty()) stringResource(R.string.plan_meta_error_nombre) else null,
            )
            AppAmountField(
                value = monto,
                onValueChange = { monto = it },
                label = stringResource(R.string.plan_meta_objetivo),
                error = if (intentado) mensajeError(resultado) else null,
                large = true,
            )
        }
        Spacer(Modifier.height(AppSpacing.Space16))
        PieHoja(
            textoGuardar = stringResource(R.string.guardar),
            onGuardar = {
                intentado = true
                if (resultado is ResultadoMonto.Valido && nombreLimpio.isNotEmpty()) {
                    onGuardar(
                        Meta(
                            id = existente?.id ?: UUID.randomUUID(),
                            nombre = nombreLimpio,
                            objetivoCentavos = resultado.centavos,
                            ahorradoCentavos = existente?.ahorradoCentavos ?: 0L,
                            creadaEn = existente?.creadaEn ?: ahora,
                        ),
                    )
                    cerrar()
                }
            },
            textoQuitar = if (existente != null) stringResource(R.string.plan_meta_borrar) else null,
            onQuitar = { preguntandoBorrar = true },
        )

        if (preguntandoBorrar && existente != null) {
            ConfirmDialog(
                title = stringResource(R.string.plan_meta_borrar_titulo, existente.nombre),
                body = stringResource(R.string.plan_meta_borrar_cuerpo),
                confirmText = stringResource(R.string.borrar),
                dismissText = stringResource(R.string.cancelar),
                onConfirm = {
                    preguntandoBorrar = false
                    onBorrar(existente.id)
                    cerrar()
                },
                onDismiss = { preguntandoBorrar = false },
            )
        }
    }
}

/** Apartar o retirar dinero de una meta. Retirar no puede dejarla abajo de cero. */
@Composable
fun HojaAbonar(
    meta: Meta,
    onGuardar: (Meta) -> Unit,
    onCerrada: () -> Unit,
) {
    var retirar by rememberSaveable { mutableStateOf(false) }
    var monto by rememberSaveable { mutableStateOf("") }
    var intentado by rememberSaveable { mutableStateOf(false) }
    val resultado = FormateadorMontos.parsear(monto)
    val excede = retirar && resultado is ResultadoMonto.Valido && resultado.centavos > meta.ahorradoCentavos
    val apartado = FormateadorMontos.formatear(meta.ahorradoCentavos, TipoMonto.SALDO).texto

    AppBottomSheet(onDismissRequest = onCerrada, title = meta.nombre, showClose = true) { cerrar ->
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap)) {
            AppSegmentedControl(
                options = listOf(stringResource(R.string.plan_meta_apartar), stringResource(R.string.plan_meta_retirar)),
                selectedIndex = if (retirar) 1 else 0,
                onSelect = { retirar = it == 1 },
            )
            AppAmountField(
                value = monto,
                onValueChange = { monto = it },
                label = stringResource(R.string.campo_monto),
                helper = stringResource(R.string.plan_meta_apartado, apartado),
                error = when {
                    !intentado -> null
                    excede -> stringResource(R.string.plan_meta_error_retirar, apartado)
                    else -> mensajeError(resultado)
                },
                large = true,
            )
        }
        Spacer(Modifier.height(AppSpacing.Space16))
        AppButton(
            text = stringResource(if (retirar) R.string.plan_meta_retirar else R.string.plan_meta_apartar),
            onClick = {
                intentado = true
                if (resultado is ResultadoMonto.Valido && !excede) {
                    onGuardar(meta.mover(if (retirar) -resultado.centavos else resultado.centavos))
                    cerrar()
                }
            },
            fullWidth = true,
        )
    }
}
