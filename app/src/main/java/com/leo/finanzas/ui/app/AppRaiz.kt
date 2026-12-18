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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.leo.finanzas.ui.screens.registrar.HojaFormulario
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.plan.CalculosPresupuesto
import com.leo.finanzas.domain.plan.CalculosRegistro
import com.leo.finanzas.domain.plan.NivelPresupuesto
import com.leo.finanzas.presentacion.PeriodoUi
import com.leo.finanzas.ui.screens.bienvenida.BienvenidaPantalla
import com.leo.finanzas.ui.screens.calendario.CalendarioPantalla
import com.leo.finanzas.ui.screens.comun.HojaPeriodo
import com.leo.finanzas.ui.screens.comun.LocalEspacioNavegacion
import com.leo.finanzas.ui.screens.plan.EventosPlan
import com.leo.finanzas.ui.screens.plan.HojaAbonar
import com.leo.finanzas.ui.screens.plan.HojaFijo
import com.leo.finanzas.ui.screens.plan.HojaMeta
import com.leo.finanzas.ui.screens.plan.HojaPresupuesto
import com.leo.finanzas.ui.screens.plan.PlanPantalla
import com.leo.finanzas.ui.screens.registrar.HojaRegistroRapido
import com.leo.finanzas.ui.theme.AppSizes
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lo que está arriba de la navegación: una pestaña sola o un detalle a cierta profundidad. */
private data class Cima(val detalle: Detalle?, val profundidad: Int)

/**
 * Raíz de la app: pestañas con la barra flotante encima, detalles que entran desde la derecha,
 * hojas, diálogos y un solo lugar para los avisos.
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
    val presupuestos by contenedor.plan.presupuestos.collectAsState()
    val fijos by contenedor.plan.fijos.collectAsState()
    val metas by contenedor.plan.metas.collectAsState()
    val bienvenidaVista by contenedor.bienvenida.vista.collectAsState()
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
    val textoPlanGuardado = stringResource(R.string.plan_guardado)
    val textoPlanBorrado = stringResource(R.string.plan_borrado)
    val textoAvisoCerca = stringResource(R.string.presupuesto_cruce_cerca)
    val textoAvisoPasado = stringResource(R.string.presupuesto_cruce_pasado)
    val textoMetaLograda = stringResource(R.string.plan_meta_lograda_aviso)
    val recursos = LocalContext.current.resources

    var porBorrar by remember { mutableStateOf<Movimiento?>(null) }
    var confirmandoBorrarTodo by rememberSaveable { mutableStateOf(false) }
    var alturaNavegacion by remember { mutableStateOf(AppSizes.FloatingNavHeight) }
    // El último movimiento que se abrió queda marcado en las listas hasta que se abra otro.
    var ultimoAbierto by remember { mutableStateOf<UUID?>(null) }

    if (!bienvenidaVista && movimientos.isEmpty()) {
        BienvenidaPantalla(onEmpezar = contenedor.bienvenida::marcarVista)
        return
    }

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
    val registrar: (TipoMovimiento) -> Unit = { tipo ->
        estado.registroRapido.abrir(tipo)
        estado.abrirHoja(Hoja.RegistroRapido)
    }
    val anotarFijos = {
        estado.anotarFijos { cantidad -> recursos.getQuantityString(R.plurals.fijos_anotados, cantidad, cantidad) }
    }

    /** Tras guardar un movimiento nuevo: aviso con deshacer, o el aviso de tope si cruzó uno. */
    val alGuardarNuevo: (Movimiento) -> Unit = { movimiento ->
        haptica.performHapticFeedback(HapticFeedbackType.Confirm)
        ultimoAbierto = movimiento.id
        val despues = contenedor.movimientos.movimientos.value.let { lista ->
            if (lista.any { it.id == movimiento.id }) lista else lista + movimiento
        }
        val antes = despues.filterNot { it.id == movimiento.id }
        val cruce = CalculosPresupuesto.cruce(antes, despues, presupuestos, movimiento, hoy)
        val deshacer = { estado.alcance.launch { contenedor.movimientos.borrar(movimiento.id) }; Unit }
        if (cruce != null) {
            haptica.performHapticFeedback(HapticFeedbackType.Reject)
            val nombre = nombres[cruce.categoriaId].orEmpty()
            val texto = if (cruce.nivel == NivelPresupuesto.PASADO) textoAvisoPasado else textoAvisoCerca
            estado.avisos.show(
                AppSnackbarMessage(
                    message = texto.format(nombre, cruce.porcentaje),
                    icon = R.drawable.ic_donut_small,
                    actionText = textoDeshacer,
                    onAction = deshacer,
                ),
            )
        } else {
            estado.avisos.show(
                AppSnackbarMessage(
                    message = textoGuardado,
                    icon = R.drawable.ic_check,
                    tono = TonoAviso.HECHO,
                    actionText = textoDeshacer,
                    onAction = deshacer,
                ),
            )
        }
    }
    val avisoPlan: (String) -> Unit = { texto ->
        estado.avisos.show(AppSnackbarMessage(message = texto, icon = R.drawable.ic_check, tono = TonoAviso.HECHO))
    }

    val estadosPresupuesto = remember(presupuestos, movimientos, hoy) {
        CalculosPresupuesto.estados(presupuestos, movimientos, hoy, CategoriasBase.todas.map { it.id })
    }
    val periodoUi = remember(periodo, movimientos, hoy) { PeriodoUi.de(periodo, movimientos, hoy) }
    val margenNavegacion = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val espacioNavegacion = alturaNavegacion + AppSizes.FloatingNavGap + margenNavegacion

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
                null -> Box(modifier = fondo) {
                    CompositionLocalProvider(LocalEspacioNavegacion provides espacioNavegacion) {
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
                            modifier = Modifier.fillMaxSize(),
                            label = "pestana",
                        ) { pestana ->
                            when (pestana) {
                                Pestana.INICIO -> InicioPantalla(
                                    estado = remember(movimientos, periodo, hoy) { InicioUi.de(movimientos, periodo, hoy) },
                                    hoy = hoy,
                                    nombres = nombres,
                                    eventos = EventosInicio(
                                        onPeriodo = { estado.abrirHoja(Hoja.Periodo) },
                                        onCalendario = { navegacion.abrir(Detalle.Calendario) },
                                        onBuscar = {
                                            contenedor.filtros.cambiar { it.copy(busquedaAbierta = true) }
                                            navegacion.irA(Pestana.MOVIMIENTOS)
                                        },
                                        onRegistrar = registrar,
                                        onPlan = { navegacion.irA(Pestana.PLAN) },
                                        onAbrirPeriodo = { navegacion.abrir(Detalle.Periodo) },
                                        onVerIngresos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.INGRESO)) },
                                        onVerGastos = { verMovimientos(FiltroMovimientos(tipo = TipoMovimiento.GASTO)) },
                                        onVerTodos = { verMovimientos(FiltroMovimientos()) },
                                        onAbrirMovimiento = abrirMovimiento,
                                    ),
                                    avisos = estadosPresupuesto.filter { it.nivel != NivelPresupuesto.BIEN },
                                    resaltadoId = ultimoAbierto,
                                )
                                Pestana.MOVIMIENTOS -> MovimientosPantalla(
                                    estado = remember(movimientos, periodo, filtro, hoy, nombres) {
                                        MovimientosUi.de(movimientos, periodo, filtro, hoy) { nombres[it].orEmpty() }
                                    },
                                    hoy = hoy,
                                    nombres = nombres,
                                    eventos = EventosMovimientos(
                                        onPeriodo = { estado.abrirHoja(Hoja.Periodo) },
                                        onCalendario = { navegacion.abrir(Detalle.Calendario) },
                                        onRegistrar = { registrar(TipoMovimiento.GASTO) },
                                        onFiltroTipo = { tipo -> contenedor.filtros.cambiar { it.copy(tipo = tipo) } },
                                        onBusqueda = { texto -> contenedor.filtros.cambiar { it.copy(busqueda = texto) } },
                                        onAbrirBusqueda = { contenedor.filtros.cambiar { it.copy(busquedaAbierta = true) } },
                                        onCerrarBusqueda = {
                                            contenedor.filtros.cambiar { it.copy(busqueda = "", busquedaAbierta = false) }
                                        },
                                        onLimpiarFiltros = { contenedor.filtros.cambiar { FiltroMovimientos() } },
                                        onAbrirMovimiento = abrirMovimiento,
                                    ),
                                    resaltadoId = ultimoAbierto,
                                )
                                Pestana.PLAN -> PlanPantalla(
                                    presupuestos = estadosPresupuesto,
                                    fijos = fijos,
                                    metas = metas,
                                    hoy = hoy,
                                    nombres = nombres,
                                    eventos = EventosPlan(
                                        onPresupuesto = { estado.abrirHoja(Hoja.Presupuesto(it)) },
                                        onFijo = { estado.abrirHoja(Hoja.Fijo(it)) },
                                        onMeta = { estado.abrirHoja(Hoja.Meta(it)) },
                                        onAbonar = { estado.abrirHoja(Hoja.Abonar(it)) },
                                    ),
                                )
                                Pestana.AJUSTES -> AjustesPantalla(
                                    tema = tema,
                                    cantidadMovimientos = movimientos.size,
                                    privacidad = privacidad,
                                    disponibilidad = disponibilidad,
                                    onAbrirTema = { estado.abrirHoja(Hoja.Tema) },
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
                                    hayPlan = presupuestos.isNotEmpty() || fijos.isNotEmpty() || metas.isNotEmpty(),
                                )
                            }
                        }
                    }
                    AppBottomNav(
                        items = itemsNavegacion(),
                        selectedIndex = navegacion.pestana.ordinal,
                        onSelect = { navegacion.irA(Pestana.entries[it]) },
                        actionIcon = painterResource(R.drawable.ic_add),
                        actionLabel = stringResource(R.string.registrar_movimiento),
                        onAction = { registrar(TipoMovimiento.GASTO) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = AppSizes.FloatingNavGap)
                            .onSizeChanged { alturaNavegacion = with(densidad) { it.height.toDp() } },
                    )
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
                Detalle.Calendario -> CalendarioPantalla(
                    movimientos = movimientos,
                    hoy = hoy,
                    nombres = nombres,
                    onVolver = { navegacion.volver() },
                    onAbrirMovimiento = abrirMovimiento,
                    resaltadoId = ultimoAbierto,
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
                            estado.abrirHoja(Hoja.Formulario)
                        },
                        onBorrar = { porBorrar = it },
                        onVolverALista = { navegacion.irA(Pestana.MOVIMIENTOS) },
                    ),
                    modifier = fondo.navigationBarsPadding(),
                )
            }
        }

        // Los avisos quedan 12 arriba de la barra flotante; en un detalle, arriba del inset.
        val margenAbajo = if (navegacion.detalle == null) espacioNavegacion else margenNavegacion
        AppSnackbarHost(
            state = estado.avisos,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.ScreenHorizontal,
                    end = AppSpacing.ScreenHorizontal,
                    bottom = margenAbajo + AppSpacing.Space12,
                ),
        )

        when (val hoja = estado.hoja) {
            Hoja.RegistroRapido -> HojaRegistroRapido(
                registro = estado.registroRapido,
                frecuentes = remember(movimientos, estado.registroRapido.tipo, hoy) {
                    CalculosRegistro.frecuentes(movimientos, estado.registroRapido.tipo, hoy)
                },
                nombres = nombres,
                hoy = hoy,
                onCerrada = estado::cerrarHoja,
                onGuardado = alGuardarNuevo,
                onMasDetalles = {
                    val rapido = estado.registroRapido
                    estado.formulario.abrirDesdeRapido(rapido.tipo, rapido.centavos, rapido.categoriaId, hoy)
                    estado.abrirHoja(Hoja.Formulario)
                },
            )
            Hoja.Formulario -> HojaFormulario(
                formulario = estado.formulario,
                hoy = hoy,
                onCerrada = estado::cerrarHoja,
                onGuardado = { movimiento, esNuevo ->
                    if (esNuevo) {
                        alGuardarNuevo(movimiento)
                    } else {
                        haptica.performHapticFeedback(HapticFeedbackType.Confirm)
                        ultimoAbierto = movimiento.id
                        estado.avisos.show(AppSnackbarMessage(message = textoCambios, icon = R.drawable.ic_check, tono = TonoAviso.HECHO))
                    }
                },
            )
            Hoja.Tema -> HojaTema(
                actual = tema,
                onElegir = contenedor.tema::cambiar,
                onCerrada = estado::cerrarHoja,
            )
            Hoja.Periodo -> HojaPeriodo(
                periodo = periodoUi,
                onTipo = { periodoActivo.cambiarTipo(it, hoy) },
                onAnterior = periodoActivo::anterior,
                onSiguiente = periodoActivo::siguiente,
                onHoy = { periodoActivo.irAHoy(hoy) },
                onCerrada = estado::cerrarHoja,
            )
            is Hoja.Presupuesto -> HojaPresupuesto(
                existente = presupuestos.firstOrNull { it.categoriaId == hoja.categoriaId },
                ocupadas = presupuestos.map { it.categoriaId }.toSet(),
                onGuardar = { nuevo ->
                    estado.alcance.launch { contenedor.plan.guardarPresupuesto(nuevo) }
                    avisoPlan(textoPlanGuardado)
                },
                onQuitar = { id ->
                    estado.alcance.launch { contenedor.plan.quitarPresupuesto(id) }
                    avisoPlan(textoPlanBorrado)
                },
                onCerrada = estado::cerrarHoja,
            )
            is Hoja.Fijo -> HojaFijo(
                existente = fijos.firstOrNull { it.id == hoja.id },
                hoy = hoy,
                ahora = contenedor.reloj.ahora(),
                onGuardar = { nuevo ->
                    estado.alcance.launch {
                        contenedor.plan.guardarFijo(nuevo)
                        avisoPlan(textoPlanGuardado)
                        anotarFijos()
                    }
                },
                onBorrar = { id ->
                    estado.alcance.launch { contenedor.plan.borrarFijo(id) }
                    avisoPlan(textoPlanBorrado)
                },
                onCerrada = estado::cerrarHoja,
            )
            is Hoja.Meta -> HojaMeta(
                existente = metas.firstOrNull { it.id == hoja.id },
                ahora = contenedor.reloj.ahora(),
                onGuardar = { nueva ->
                    estado.alcance.launch { contenedor.plan.guardarMeta(nueva) }
                    avisoPlan(textoPlanGuardado)
                },
                onBorrar = { id ->
                    estado.alcance.launch { contenedor.plan.borrarMeta(id) }
                    avisoPlan(textoPlanBorrado)
                },
                onCerrada = estado::cerrarHoja,
            )
            is Hoja.Abonar -> {
                val meta = metas.firstOrNull { it.id == hoja.id }
                if (meta == null) {
                    LaunchedEffect(hoja) { estado.cerrarHoja() }
                } else {
                    HojaAbonar(
                        meta = meta,
                        onGuardar = { nueva ->
                            estado.alcance.launch { contenedor.plan.guardarMeta(nueva) }
                            if (nueva.lograda && !meta.lograda) {
                                haptica.performHapticFeedback(HapticFeedbackType.Confirm)
                                estado.avisos.show(
                                    AppSnackbarMessage(
                                        message = textoMetaLograda.format(nueva.nombre),
                                        icon = R.drawable.ic_celebration,
                                        tono = TonoAviso.HECHO,
                                    ),
                                )
                            } else {
                                avisoPlan(textoPlanGuardado)
                            }
                        },
                        onCerrada = estado::cerrarHoja,
                    )
                }
            }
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
                        contenedor.plan.borrarTodo()
                        contenedor.filtros.cambiar { FiltroMovimientos() }
                        estado.avisos.show(AppSnackbarMessage(message = textoTodoBorrado, icon = R.drawable.ic_delete))
                    }
                },
                onDismiss = { confirmandoBorrarTodo = false },
            )
        }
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
    AppBottomNavItem(stringResource(R.string.nav_plan), R.drawable.ic_savings, R.drawable.ic_savings_filled),
    AppBottomNavItem(stringResource(R.string.nav_ajustes), R.drawable.ic_settings, R.drawable.ic_settings_filled),
)
