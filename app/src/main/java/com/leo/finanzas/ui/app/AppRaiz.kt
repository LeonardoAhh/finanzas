package com.leo.finanzas.ui.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.leo.finanzas.R
import com.leo.finanzas.data.FiltroMovimientos
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.presentacion.DetallePeriodoUi
import com.leo.finanzas.presentacion.InicioUi
import com.leo.finanzas.presentacion.MovimientosUi
import com.leo.finanzas.seguridad.Autenticador
import com.leo.finanzas.seguridad.Disponibilidad
import com.leo.finanzas.ui.components.AppBottomNav
import com.leo.finanzas.ui.components.AppBottomNavItem
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppSnackbarHost
import com.leo.finanzas.ui.components.AppSnackbarMessage
import com.leo.finanzas.ui.components.ConfirmDialog
import com.leo.finanzas.ui.components.TonoAviso
import com.leo.finanzas.ui.screens.ajustes.AjustesPantalla
import com.leo.finanzas.ui.screens.ajustes.HojaTema
import com.leo.finanzas.ui.screens.comun.rememberNombresCategorias
import com.leo.finanzas.ui.screens.detalle.DetalleMovimientoPantalla
import com.leo.finanzas.ui.screens.detalle.DetallePeriodoPantalla
import com.leo.finanzas.ui.screens.detalle.EventosDetalleMovimiento
import com.leo.finanzas.ui.screens.detalle.EventosDetallePeriodo
import com.leo.finanzas.ui.screens.inicio.EventosInicio
import com.leo.finanzas.ui.screens.inicio.InicioPantalla
import com.leo.finanzas.ui.screens.movimientos.EventosMovimientos
import com.leo.finanzas.ui.screens.movimientos.MovimientosPantalla
import com.leo.finanzas.ui.screens.registrar.HojaElegirTipo
import com.leo.finanzas.ui.screens.registrar.HojaFormulario
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lo que está arriba de la navegación: una pestaña sola o un detalle a cierta profundidad. */
private data class Cima(val detalle: Detalle?, val profundidad: Int)

/**
 * Raíz de la app: pestañas con navegación inferior, detalles que entran desde la derecha, hojas,
 * diálogos y un solo lugar para los avisos.
 */
@Composable
fun AppRaiz(estado: EstadoApp, autenticador: Autenticador) {
    val contenedor = estado.contenedor
    val navegacion = estado.navegacion
    val movimientos by contenedor.movimientos.movimientos.collectAsState()
    val periodo by contenedor.periodoActivo.periodo.collectAsState()
    val filtro by contenedor.filtros.filtro.collectAsState()
    val tema by contenedor.tema.tema.collectAsState()
    val privacidad by contenedor.privacidad.privacidad.collectAsState()
    val disponibilidad = remember { autenticador.disponibilidad() }
    val hoy = contenedor.reloj.hoy()
    val nombres = rememberNombresCategorias()
    val animaciones = rememberAnimationsEnabled()
    val densidad = LocalDensity.current
    val haptica = LocalHapticFeedback.current
    // Al cambiar de pestaña, la nueva entra 12 desde el lado de donde viene, como si saliera de la
    // anterior. Idea tomada del movimiento de entrada de páginas del diseño de Capacitación.
    val desplazamientoPestana = with(densidad) { AppSpacing.Space12.roundToPx() }

    val textoGuardado = stringResource(R.string.movimiento_guardado)
    val textoCambios = stringResource(R.string.cambios_guardados)
    val textoBorrado = stringResource(R.string.movimiento_borrado)
    val textoTodoBorrado = stringResource(R.string.ajustes_borrados)
    val textoDeshacer = stringResource(R.string.deshacer)
    val textoBloqueoActivado = stringResource(R.string.bloqueo_activado)
    val textoNoCompatible = stringResource(R.string.ajustes_bloqueo_no_compatible)
    val textoSinPin = stringResource(R.string.ajustes_bloqueo_sin_pin)
    val textoConfirmarTitulo = stringResource(R.string.bloqueo_confirmar_titulo)
    val textoConfirmarSubtitulo = stringResource(R.string.bloqueo_confirmar_subtitulo)

    var porBorrar by remember { mutableStateOf<Movimiento?>(null) }
    var confirmandoBorrarTodo by rememberSaveable { mutableStateOf(false) }
    var alturaBarras by remember { mutableStateOf(0.dp) }
    // El último movimiento que se abrió queda marcado en las listas hasta que se abra otro.
    var ultimoAbierto by remember { mutableStateOf<UUID?>(null) }

    BackHandler(enabled = navegacion.detalle != null || navegacion.pestana != Pestana.INICIO) {
        navegacion.volver()
    }

    val periodoActivo = contenedor.periodoActivo
    val verMovimientos: (FiltroMovimientos) -> Unit = { nuevo ->
        contenedor.filtros.cambiar { nuevo }
        navegacion.irA(Pestana.MOVIMIENTOS)
    }
    val abrirMovimiento: (Movimiento) -> Unit = {
        ultimoAbierto = it.id
        navegacion.abrir(Detalle.Movimiento(it.id))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.bg),
    ) {
        AnimatedContent(
            targetState = Cima(navegacion.detalle, navegacion.profundidad),
            transitionSpec = {
                val haciaAdelante = targetState.profundidad > initialState.profundidad
                when {
                    !animaciones -> EnterTransition.None togetherWith ExitTransition.None
                    haciaAdelante ->
                        (slideInHorizontally(AppMotion.standard()) { it } togetherWith
                            slideOutHorizontally(AppMotion.standard()) { -it / 4 } + fadeOut(AppMotion.standard()))
                            .also { it.targetContentZIndex = 1f }
                    else ->
                        (slideInHorizontally(AppMotion.standard()) { -it / 4 } + fadeIn(AppMotion.standard()) togetherWith
                            slideOutHorizontally(AppMotion.standard()) { it })
                            .also { it.targetContentZIndex = -1f }
                }
            },
            label = "navegacion",
        ) { cima ->
            val fondo = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.bg)
            when (val detalle = cima.detalle) {
                null -> Column(modifier = fondo) {
                    AnimatedContent(
                        targetState = navegacion.pestana,
                        transitionSpec = {
                            if (!animaciones) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val lado = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                (
                                    fadeIn(AppMotion.standard()) +
                                        slideInHorizontally(AppMotion.standard()) { lado * desplazamientoPestana }
                                    ) togetherWith fadeOut(AppMotion.quick())
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = "pestana",
                    ) { pestana ->
                        when (pestana) {
                            Pestana.INICIO -> InicioPantalla(
                                estado = remember(movimientos, periodo, hoy) { InicioUi.de(movimientos, periodo, hoy) },
                                hoy = hoy,
                                nombres = nombres,
                                eventos = EventosInicio(
                                    onTipoPeriodo = { periodoActivo.cambiarTipo(it, hoy) },
                                    onAnterior = periodoActivo::anterior,
                                    onSiguiente = periodoActivo::siguiente,
                                    onHoy = { periodoActivo.irAHoy(hoy) },
                                    onAbrirPeriodo = { navegacion.abrir(Detalle.Periodo) },
                                    onVerIngresos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.INGRESO)) },
                                    onVerGastos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.GASTO)) },
                                    onVerTodos = { verMovimientos(FiltroMovimientos()) },
                                    onAbrirMovimiento = abrirMovimiento,
                                ),
                                resaltadoId = ultimoAbierto,
                            )
                            Pestana.MOVIMIENTOS -> MovimientosPantalla(
                                estado = remember(movimientos, periodo, filtro, hoy, nombres) {
                                    MovimientosUi.de(movimientos, periodo, filtro, hoy) { nombres[it].orEmpty() }
                                },
                                hoy = hoy,
                                nombres = nombres,
                                eventos = EventosMovimientos(
                                    onTipoPeriodo = { periodoActivo.cambiarTipo(it, hoy) },
                                    onAnterior = periodoActivo::anterior,
                                    onSiguiente = periodoActivo::siguiente,
                                    onHoy = { periodoActivo.irAHoy(hoy) },
                                    onFiltroTipo = { tipo -> contenedor.filtros.cambiar { it.copy(tipo = tipo) } },
                                    onBusqueda = { texto -> contenedor.filtros.cambiar { it.copy(busqueda = texto) } },
                                    onAbrirBusqueda = { contenedor.filtros.cambiar { it.copy(busquedaAbierta = true) } },
                                    onCerrarBusqueda = {
                                        contenedor.filtros.cambiar { it.copy(busqueda = "", busquedaAbierta = false) }
                                    },
                                    onLimpiarFiltros = { contenedor.filtros.cambiar { FiltroMovimientos() } },
                                    onIrAInicio = { navegacion.irA(Pestana.INICIO) },
                                    onAbrirMovimiento = abrirMovimiento,
                                ),
                                resaltadoId = ultimoAbierto,
                            )
                            Pestana.AJUSTES -> AjustesPantalla(
                                tema = tema,
                                cantidadMovimientos = movimientos.size,
                                privacidad = privacidad,
                                disponibilidad = disponibilidad,
                                onAbrirTema = { estado.abrirHoja(Hoja.TEMA) },
                                onBloqueo = { activar ->
                                    if (!activar) {
                                        contenedor.privacidad.cambiarBloqueo(false)
                                    } else {
                                        when (autenticador.disponibilidad()) {
                                            Disponibilidad.NO_COMPATIBLE ->
                                                estado.avisos.show(AppSnackbarMessage(message = textoNoCompatible, icon = R.drawable.ic_lock))
                                            Disponibilidad.SIN_BLOQUEO_DE_PANTALLA ->
                                                estado.avisos.show(AppSnackbarMessage(message = textoSinPin, icon = R.drawable.ic_lock))
                                            Disponibilidad.DISPONIBLE -> autenticador.pedir(
                                                titulo = textoConfirmarTitulo,
                                                subtitulo = textoConfirmarSubtitulo,
                                            ) { confirmado ->
                                                if (confirmado) {
                                                    contenedor.privacidad.cambiarBloqueo(true)
                                                    estado.avisos.show(
                                                        AppSnackbarMessage(
                                                            message = textoBloqueoActivado,
                                                            icon = R.drawable.ic_lock,
                                                            tono = TonoAviso.HECHO,
                                                        ),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                },
                                onOcultar = contenedor.privacidad::cambiarOcultar,
                                onBorrarTodo = { confirmandoBorrarTodo = true },
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.onSizeChanged { alturaBarras = with(densidad) { it.height.toDp() } },
                    ) {
                        if (navegacion.pestana == Pestana.INICIO) {
                            BarraRegistrar(onClick = { estado.abrirHoja(Hoja.ELEGIR_TIPO) })
                        }
                        AppBottomNav(
                            items = itemsNavegacion(),
                            selectedIndex = navegacion.pestana.ordinal,
                            onSelect = { navegacion.irA(Pestana.entries[it]) },
                        )
                    }
                }
                Detalle.Periodo -> DetallePeriodoPantalla(
                    estado = remember(movimientos, periodo, hoy) { DetallePeriodoUi.de(movimientos, periodo, hoy) },
                    nombres = nombres,
                    eventos = EventosDetallePeriodo(
                        onVolver = { navegacion.volver() },
                        onAnterior = periodoActivo::anterior,
                        onSiguiente = periodoActivo::siguiente,
                        onHoy = { periodoActivo.irAHoy(hoy) },
                        onVerIngresos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.INGRESO)) },
                        onVerGastos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.GASTO)) },
                        onVerCategoria = { tipo, nombre ->
                            verMovimientos(FiltroMovimientos(tipo = tipo, busqueda = nombre, busquedaAbierta = true))
                        },
                    ),
                    modifier = fondo.navigationBarsPadding(),
                )
                is Detalle.Movimiento -> DetalleMovimientoPantalla(
                    movimiento = movimientos.firstOrNull { it.id == detalle.id },
                    hoy = hoy,
                    nombres = nombres,
                    eventos = EventosDetalleMovimiento(
                        onVolver = { navegacion.volver() },
                        onEditar = { movimiento ->
                            estado.formulario.abrirEdicion(movimiento)
                            estado.abrirHoja(Hoja.FORMULARIO)
                        },
                        onBorrar = { porBorrar = it },
                        onVolverALista = { navegacion.irA(Pestana.MOVIMIENTOS) },
                    ),
                    modifier = fondo.navigationBarsPadding(),
                )
            }
        }

        // Los avisos quedan 16 arriba de la barra fija más alta de lo que se ve.
        val margenAbajo = if (navegacion.detalle == null) {
            alturaBarras
        } else {
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        }
        AppSnackbarHost(
            state = estado.avisos,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.ScreenHorizontal,
                    end = AppSpacing.ScreenHorizontal,
                    bottom = margenAbajo + AppSpacing.Space16,
                ),
        )

        when (estado.hoja) {
            Hoja.ELEGIR_TIPO -> HojaElegirTipo(
                onElegir = { tipo ->
                    estado.formulario.abrirNuevo(tipo, hoy)
                    estado.abrirHoja(Hoja.FORMULARIO)
                },
                onCerrada = estado::cerrarHoja,
            )
            Hoja.FORMULARIO -> HojaFormulario(
                formulario = estado.formulario,
                hoy = hoy,
                onCerrada = estado::cerrarHoja,
                onGuardado = { movimiento, esNuevo ->
                    haptica.performHapticFeedback(HapticFeedbackType.Confirm)
                    // Lo recién guardado queda marcado en las listas, igual que lo último que se abrió.
                    ultimoAbierto = movimiento.id
                    if (esNuevo) {
                        estado.avisos.show(
                            AppSnackbarMessage(
                                message = textoGuardado,
                                icon = R.drawable.ic_check,
                                tono = TonoAviso.HECHO,
                                actionText = textoDeshacer,
                                onAction = { estado.alcance.launch { contenedor.movimientos.borrar(movimiento.id) } },
                            ),
                        )
                    } else {
                        estado.avisos.show(AppSnackbarMessage(message = textoCambios, icon = R.drawable.ic_check, tono = TonoAviso.HECHO))
                    }
                },
            )
            Hoja.TEMA -> HojaTema(
                actual = tema,
                onElegir = contenedor.tema::cambiar,
                onCerrada = estado::cerrarHoja,
            )
            null -> Unit
        }

        porBorrar?.let { movimiento ->
            val monto = FormateadorMontos.formatear(movimiento.montoCentavos, TipoMonto.SALDO).texto
            val titulo = stringResource(
                if (movimiento.tipo == TipoMovimiento.GASTO) {
                    R.string.detalle_borrar_gasto_titulo
                } else {
                    R.string.detalle_borrar_ingreso_titulo
                },
                monto,
                nombres[movimiento.categoriaId].orEmpty(),
            )
            ConfirmDialog(
                title = titulo,
                body = stringResource(R.string.detalle_borrar_cuerpo),
                confirmText = stringResource(R.string.borrar),
                dismissText = stringResource(R.string.cancelar),
                onConfirm = {
                    porBorrar = null
                    navegacion.volver()
                    estado.alcance.launch {
                        // Se borra cuando el detalle ya salió, para que no alcance a verse vacío.
                        delay(AppMotion.Standard.toLong())
                        val quitado = contenedor.movimientos.borrar(movimiento.id) ?: return@launch
                        estado.avisos.show(
                            AppSnackbarMessage(
                                message = textoBorrado,
                                icon = R.drawable.ic_delete,
                                actionText = textoDeshacer,
                                onAction = { estado.alcance.launch { contenedor.movimientos.guardar(quitado) } },
                            ),
                        )
                    }
                },
                onDismiss = { porBorrar = null },
            )
        }

        if (confirmandoBorrarTodo) {
            val cantidad = movimientos.size
            ConfirmDialog(
                title = pluralStringResource(R.plurals.ajustes_borrar_titulo, cantidad, cantidad),
                body = stringResource(R.string.ajustes_borrar_cuerpo),
                confirmText = stringResource(R.string.ajustes_borrar_confirmar),
                dismissText = stringResource(R.string.cancelar),
                onConfirm = {
                    confirmandoBorrarTodo = false
                    estado.alcance.launch {
                        contenedor.movimientos.borrarTodos()
                        contenedor.filtros.cambiar { FiltroMovimientos() }
                        estado.avisos.show(AppSnackbarMessage(message = textoTodoBorrado, icon = R.drawable.ic_delete))
                    }
                },
                onDismiss = { confirmandoBorrarTodo = false },
            )
        }
    }
}

/** Barra fija de Inicio: la única acción primaria, sobre la navegación. */
@Composable
private fun BarraRegistrar(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.bg),
    ) {
        AppDivider()
        AppButton(
            text = stringResource(R.string.registrar_movimiento),
            onClick = onClick,
            icon = painterResource(R.drawable.ic_add),
            fullWidth = true,
            modifier = Modifier.padding(horizontal = AppSpacing.ScreenHorizontal, vertical = AppSpacing.Space12),
        )
    }
}

@Composable
private fun itemsNavegacion(): List<AppBottomNavItem> = listOf(
    AppBottomNavItem(stringResource(R.string.nav_inicio), R.drawable.ic_home, R.drawable.ic_home_filled),
    AppBottomNavItem(
        stringResource(R.string.nav_movimientos),
        R.drawable.ic_receipt_long,
        R.drawable.ic_receipt_long_filled,
    ),
    AppBottomNavItem(stringResource(R.string.nav_ajustes), R.drawable.ic_settings, R.drawable.ic_settings_filled),
)
