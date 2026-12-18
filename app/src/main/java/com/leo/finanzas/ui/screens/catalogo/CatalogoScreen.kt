package com.leo.finanzas.ui.screens.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.leo.finanzas.R
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.ResultadoMonto
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.ui.components.AmountSize
import com.leo.finanzas.ui.components.AmountText
import com.leo.finanzas.ui.components.AppAmountField
import com.leo.finanzas.ui.components.AppBottomNav
import com.leo.finanzas.ui.components.AppBottomNavItem
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppChip
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppIconButton
import com.leo.finanzas.ui.components.AppSegmentedControl
import com.leo.finanzas.ui.components.AppSnackbarHost
import com.leo.finanzas.ui.components.AppSnackbarMessage
import com.leo.finanzas.ui.components.AppTextField
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.ConfirmDialog
import com.leo.finanzas.ui.components.EmptyState
import com.leo.finanzas.ui.components.MovementRow
import com.leo.finanzas.ui.components.MovementRowSkeleton
import com.leo.finanzas.ui.components.PeriodNavigator
import com.leo.finanzas.ui.components.SectionHeader
import com.leo.finanzas.ui.components.SettingsRow
import com.leo.finanzas.ui.components.SettingsRowVariant
import com.leo.finanzas.ui.components.SkeletonGroup
import com.leo.finanzas.ui.components.movementRowDescription
import com.leo.finanzas.ui.components.rememberAppSnackbarState
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.FinanzasTheme

/**
 * TEMPORAL: catálogo de componentes base. Es la pantalla de arranque solo mientras no existan
 * Inicio, Movimientos y Ajustes. Guarda su estado en la propia pantalla, sin ViewModel, porque no
 * tiene datos reales; las pantallas de verdad sí tendrán ViewModel. Se borra con la parte 2.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogoScreen(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val snackbarState = rememberAppSnackbarState()

    var navIndex by rememberSaveable { mutableIntStateOf(0) }
    var tipoIndex by rememberSaveable { mutableIntStateOf(0) }
    var rangoIndex by rememberSaveable { mutableIntStateOf(1) }
    var periodoIndex by rememberSaveable { mutableIntStateOf(2) }
    var temaIndex by rememberSaveable { mutableIntStateOf(0) }
    var monto by rememberSaveable { mutableStateOf("") }
    var montoTocado by rememberSaveable { mutableStateOf(false) }
    var nota by rememberSaveable { mutableStateOf("") }
    var cargando by rememberSaveable { mutableStateOf(false) }
    var hojaAbierta by rememberSaveable { mutableStateOf(false) }
    var dialogoAbierto by rememberSaveable { mutableStateOf(false) }

    val periodos = stringArrayResource(R.array.ejemplo_periodos)
    val mensajeGuardado = stringResource(R.string.ejemplo_movimiento_guardado)
    val textoDeshacer = stringResource(R.string.ejemplo_deshacer)

    val errorMonto = if (montoTocado) mensajeErrorMonto(FormateadorMontos.parsear(monto)) else null
    val errorNota = if (nota.length > Movimiento.NOTA_MAXIMA_CARACTERES) {
        stringResource(R.string.ejemplo_nota_ayuda)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .imePadding(),
    ) {
        AppTopBar(
            title = stringResource(R.string.catalogo_titulo),
            showDivider = true,
            actions = {
                AppIconButton(
                    icon = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.accion_buscar),
                    onClick = {},
                )
            },
        )
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.ScreenHorizontal, vertical = AppSpacing.Space16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.SectionGap),
            ) {
                Text(
                    text = stringResource(R.string.catalogo_aviso),
                    style = AppTheme.typography.caption,
                    color = colors.textMuted,
                )

                Seccion(stringResource(R.string.catalogo_seccion_botones)) {
                    AppButton(
                        text = stringResource(R.string.ejemplo_registrar_movimiento),
                        onClick = {},
                        icon = painterResource(R.drawable.ic_add),
                        fullWidth = true,
                    )
                    AppButton(
                        text = stringResource(R.string.ejemplo_guardar_gasto),
                        onClick = {},
                        loading = cargando,
                        fullWidth = true,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                    ) {
                        AppButton(
                            text = stringResource(R.string.ejemplo_editar_movimiento),
                            onClick = {},
                            variant = AppButtonVariant.Secondary,
                        )
                        AppButton(
                            text = stringResource(R.string.ejemplo_ver_todos),
                            onClick = {},
                            variant = AppButtonVariant.Ghost,
                        )
                        AppButton(
                            text = stringResource(R.string.ejemplo_borrar_movimiento),
                            onClick = { dialogoAbierto = true },
                            variant = AppButtonVariant.DangerGhost,
                        )
                        AppButton(
                            text = stringResource(R.string.ejemplo_reintentar),
                            onClick = {},
                            enabled = false,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconButton(
                            icon = painterResource(R.drawable.ic_edit),
                            contentDescription = stringResource(R.string.ejemplo_editar_movimiento),
                            onClick = {},
                        )
                        AppIconButton(
                            icon = painterResource(R.drawable.ic_delete),
                            contentDescription = stringResource(R.string.ejemplo_borrar_movimiento),
                            onClick = { dialogoAbierto = true },
                        )
                        AppIconButton(
                            icon = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.accion_cerrar),
                            onClick = {},
                            enabled = false,
                        )
                    }
                }

                Seccion(stringResource(R.string.catalogo_seccion_campos)) {
                    AppAmountField(
                        value = monto,
                        onValueChange = { monto = it },
                        label = stringResource(R.string.ejemplo_monto),
                        error = errorMonto,
                        large = true,
                        onFocusChange = { enfocado -> if (!enfocado && monto.isNotEmpty()) montoTocado = true },
                    )
                    AppTextField(
                        value = nota,
                        onValueChange = { nota = it },
                        label = stringResource(R.string.ejemplo_nota),
                        placeholder = stringResource(R.string.ejemplo_nota_placeholder),
                        helper = stringResource(R.string.ejemplo_nota_ayuda),
                        error = errorNota,
                    )
                }

                Seccion(stringResource(R.string.catalogo_seccion_seleccion)) {
                    AppSegmentedControl(
                        options = listOf(
                            stringResource(R.string.tipo_gasto),
                            stringResource(R.string.tipo_ingreso),
                        ),
                        selectedIndex = tipoIndex,
                        onSelect = { tipoIndex = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                        listOf(
                            R.string.ejemplo_todos,
                            R.string.ejemplo_ingresos,
                            R.string.ejemplo_gastos,
                        ).forEachIndexed { index, res ->
                            AppChip(
                                text = stringResource(res),
                                selected = rangoIndex == index,
                                onClick = { rangoIndex = index },
                            )
                        }
                    }
                    PeriodNavigator(
                        periodLabel = periodos[periodoIndex],
                        onPrevious = { if (periodoIndex > 0) periodoIndex-- },
                        onNext = { if (periodoIndex < periodos.lastIndex) periodoIndex++ },
                        nextEnabled = periodoIndex < periodos.lastIndex,
                        showToday = periodoIndex != periodos.lastIndex,
                        onToday = { periodoIndex = periodos.lastIndex },
                    )
                }

                Seccion(stringResource(R.string.catalogo_seccion_tarjetas)) {
                    AppCard(
                        onClick = {},
                        onClickLabel = stringResource(R.string.ejemplo_abrir_detalle_periodo),
                    ) {
                        Text(
                            text = stringResource(R.string.ejemplo_saldo_del_periodo),
                            style = AppTheme.typography.label,
                            color = colors.textMuted,
                        )
                        Spacer(Modifier.height(AppSpacing.Space4))
                        AmountText(centavos = saldoEjemplo, tipo = TipoMonto.SALDO, size = AmountSize.Main)
                        Spacer(Modifier.height(AppSpacing.Space12))
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space24)) {
                            ResumenMonto(R.string.ejemplo_ingresos, 850_000, TipoMonto.INGRESO)
                            ResumenMonto(R.string.ejemplo_gastos, 45_000, TipoMonto.GASTO)
                        }
                    }
                    SectionHeader(
                        title = stringResource(R.string.ejemplo_movimientos_recientes),
                        actionText = stringResource(R.string.ejemplo_ver_todos),
                    )
                    AppCard(contentPadding = PaddingValues()) {
                        if (cargando) {
                            SkeletonGroup {
                                Column {
                                    MovementRowSkeleton()
                                    AppDivider(startInset = AppSizes.RowTextInset)
                                    MovementRowSkeleton()
                                }
                            }
                        } else {
                            movimientosEjemplo.forEachIndexed { index, movimiento ->
                                if (index > 0) AppDivider(startInset = AppSizes.RowTextInset)
                                val categoria = stringResource(movimiento.categoria.nombreRes)
                                MovementRow(
                                    title = stringResource(movimiento.nota),
                                    subtitle = stringResource(
                                        R.string.ejemplo_subtitulo,
                                        categoria,
                                        stringResource(movimiento.diaCorto),
                                    ),
                                    icon = painterResource(movimiento.categoria.iconoRes),
                                    amountCentavos = movimiento.montoCentavos,
                                    tipo = movimiento.tipo,
                                    accessibilityLabel = movementRowDescription(
                                        tipo = movimiento.tipo,
                                        amountCentavos = movimiento.montoCentavos,
                                        categoryName = categoria,
                                        dateText = stringResource(movimiento.fechaLarga),
                                    ),
                                    onClick = {},
                                )
                            }
                        }
                    }
                }

                Seccion(stringResource(R.string.catalogo_seccion_ajustes)) {
                    AppCard(contentPadding = PaddingValues()) {
                        SettingsRow(
                            title = stringResource(R.string.ejemplo_moneda),
                            value = stringResource(R.string.ejemplo_mxn),
                        )
                        AppDivider()
                        listOf(
                            R.string.ejemplo_tema_sistema,
                            R.string.ejemplo_tema_claro,
                            R.string.ejemplo_tema_oscuro,
                        ).forEachIndexed { index, res ->
                            if (index > 0) AppDivider()
                            SettingsRow(
                                title = stringResource(res),
                                variant = SettingsRowVariant.Option,
                                selected = temaIndex == index,
                                onClick = { temaIndex = index },
                            )
                        }
                        AppDivider()
                        SettingsRow(
                            title = stringResource(R.string.ejemplo_tema),
                            icon = painterResource(R.drawable.ic_settings),
                            variant = SettingsRowVariant.Navigation,
                            onClick = {},
                        )
                    }
                }

                Seccion(stringResource(R.string.catalogo_seccion_estados)) {
                    AppButton(
                        text = stringResource(
                            if (cargando) R.string.ejemplo_ocultar_carga else R.string.ejemplo_mostrar_carga,
                        ),
                        onClick = { cargando = !cargando },
                        variant = AppButtonVariant.Secondary,
                    )
                    AppCard {
                        EmptyState(
                            icon = painterResource(R.drawable.ic_receipt_long),
                            title = stringResource(R.string.ejemplo_vacio_titulo),
                            body = stringResource(R.string.ejemplo_vacio_cuerpo),
                            actionText = stringResource(R.string.ejemplo_ir_a_inicio),
                            onAction = { navIndex = 0 },
                        )
                    }
                }

                Seccion(stringResource(R.string.catalogo_seccion_capas)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                    ) {
                        AppButton(
                            text = stringResource(R.string.ejemplo_abrir_hoja),
                            onClick = { hojaAbierta = true },
                            variant = AppButtonVariant.Secondary,
                        )
                        AppButton(
                            text = stringResource(R.string.ejemplo_abrir_dialogo),
                            onClick = { dialogoAbierto = true },
                            variant = AppButtonVariant.Secondary,
                        )
                        AppButton(
                            text = stringResource(R.string.ejemplo_mostrar_aviso),
                            onClick = {
                                snackbarState.show(
                                    AppSnackbarMessage(message = mensajeGuardado, actionText = textoDeshacer),
                                )
                            },
                            variant = AppButtonVariant.Secondary,
                        )
                    }
                }
            }
            AppSnackbarHost(
                state = snackbarState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(AppSpacing.Space16),
            )
        }
        AppBottomNav(
            items = listOf(
                AppBottomNavItem(stringResource(R.string.nav_inicio), R.drawable.ic_home, R.drawable.ic_home_filled),
                AppBottomNavItem(
                    stringResource(R.string.nav_movimientos),
                    R.drawable.ic_receipt_long,
                    R.drawable.ic_receipt_long_filled,
                    badgeCount = 2,
                ),
                AppBottomNavItem(stringResource(R.string.nav_ajustes), R.drawable.ic_settings, R.drawable.ic_settings_filled),
            ),
            selectedIndex = navIndex,
            onSelect = { navIndex = it },
        )
    }

    if (hojaAbierta) {
        AppBottomSheet(
            onDismissRequest = { hojaAbierta = false },
            title = stringResource(R.string.ejemplo_registrar_movimiento),
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Space16),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
            ) {
                AppButton(
                    text = stringResource(R.string.ejemplo_registrar_gasto),
                    onClick = { hojaAbierta = false },
                    fullWidth = true,
                )
                AppButton(
                    text = stringResource(R.string.ejemplo_registrar_ingreso),
                    onClick = { hojaAbierta = false },
                    variant = AppButtonVariant.Secondary,
                    fullWidth = true,
                )
            }
        }
    }

    if (dialogoAbierto) {
        ConfirmDialog(
            title = stringResource(R.string.ejemplo_dialogo_titulo),
            body = stringResource(R.string.ejemplo_dialogo_cuerpo),
            confirmText = stringResource(R.string.ejemplo_borrar),
            dismissText = stringResource(R.string.ejemplo_cancelar),
            onConfirm = { dialogoAbierto = false },
            onDismiss = { dialogoAbierto = false },
        )
    }
}

@Composable
private fun Seccion(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space12)) {
        SectionHeader(title = title)
        content()
    }
}

@Composable
private fun ResumenMonto(titleRes: Int, centavos: Long, tipo: TipoMonto) {
    Column {
        Text(
            text = stringResource(titleRes),
            style = AppTheme.typography.caption,
            color = AppTheme.colors.textMuted,
        )
        AmountText(centavos = centavos, tipo = tipo, size = AmountSize.Summary)
    }
}

@Composable
private fun mensajeErrorMonto(resultado: ResultadoMonto): String? = when (resultado) {
    is ResultadoMonto.Valido -> null
    ResultadoMonto.Vacio -> stringResource(R.string.monto_error_vacio)
    ResultadoMonto.Invalido -> stringResource(R.string.monto_error_invalido)
    ResultadoMonto.Cero -> stringResource(R.string.monto_error_cero)
    ResultadoMonto.DemasiadosDecimales -> stringResource(R.string.monto_error_decimales)
    ResultadoMonto.ExcedeMaximo -> stringResource(R.string.monto_error_maximo)
}

@Preview(name = "Catálogo claro", showSystemUi = true)
@Composable
private fun CatalogoScreenPreview() {
    FinanzasTheme(darkTheme = false) { CatalogoScreen() }
}

@Preview(name = "Catálogo oscuro", showSystemUi = true)
@Composable
private fun CatalogoScreenDarkPreview() {
    FinanzasTheme(darkTheme = true) { CatalogoScreen() }
}
