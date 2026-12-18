package com.leo.finanzas.ui.screens.registrar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.TipoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.plan.Frecuente
import com.leo.finanzas.domain.plan.TecladoMonto
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppChip
import com.leo.finanzas.ui.components.AppKeypad
import com.leo.finanzas.ui.components.AppSegmentedControl
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled
import java.time.LocalDate

/**
 * Registro rápido: tipo, monto grande con teclado propio, frecuentes a un toque y categorías.
 * Pensado para anotar en 3 segundos; fecha, nota y lo demás quedan en Más detalles.
 */
@Composable
fun HojaRegistroRapido(
    registro: RegistroRapido,
    frecuentes: List<Frecuente>,
    nombres: Map<String, String>,
    hoy: LocalDate,
    onCerrada: () -> Unit,
    onGuardado: (Movimiento) -> Unit,
    onMasDetalles: () -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val animaciones = rememberAnimationsEnabled()
    val haptica = LocalHapticFeedback.current
    val densidad = LocalDensity.current
    val sacudida = remember { Animatable(0f) }

    LaunchedEffect(registro.intentosSinMonto) {
        if (registro.intentosSinMonto == 0) return@LaunchedEffect
        haptica.performHapticFeedback(HapticFeedbackType.Reject)
        if (animaciones) {
            for (paso in SACUDIDA) sacudida.animateTo(paso, tween(durationMillis = PASO_SACUDIDA_MS))
        }
    }

    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(R.string.registrar_movimiento),
        showClose = true,
        fillHeight = true,
        canDismiss = { !registro.guardando },
    ) { cerrar ->
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Space16),
        ) {
            val tipos = TipoMovimiento.entries
            AppSegmentedControl(
                options = listOf(stringResource(R.string.tipo_gasto), stringResource(R.string.tipo_ingreso)),
                selectedIndex = tipos.indexOf(registro.tipo),
                onSelect = { registro.cambiarTipo(tipos[it]) },
            )

            // Monto grande. Cada tecla sube el número nuevo desde abajo; borrar lo baja.
            val mostrado = TecladoMonto.mostrar(registro.texto)
            val vacio = registro.texto.isEmpty()
            val descripcionMonto = stringResource(R.string.rapido_monto_a11y, "$$mostrado")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = with(densidad) { sacudida.value.dp.toPx() } }
                    .semantics {
                        contentDescription = descripcionMonto
                        liveRegion = LiveRegionMode.Polite
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(
                    targetState = mostrado,
                    transitionSpec = {
                        if (!animaciones) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val crece = targetState.length >= initialState.length
                            val lado = if (crece) 1 else -1
                            (slideInVertically(AppMotion.quick()) { lado * it / 3 } + fadeIn(AppMotion.quick())) togetherWith
                                (slideOutVertically(AppMotion.quick()) { -lado * it / 3 } + fadeOut(AppMotion.quick()))
                        }
                    },
                    label = "montoRapido",
                ) { texto ->
                    Text(
                        text = "$$texto",
                        style = typography.amount,
                        color = if (vacio) colors.textMuted else colors.text,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.rapido_resumen,
                        nombres[registro.categoriaId].orEmpty(),
                    ),
                    style = typography.caption,
                    color = colors.textMuted,
                )
            }

            if (frecuentes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                    Text(
                        text = stringResource(R.string.rapido_frecuentes),
                        style = typography.label,
                        color = colors.text,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                        items(frecuentes, key = { "${it.categoriaId}-${it.montoCentavos}" }) { frecuente ->
                            val categoria = CategoriasBase.porId(frecuente.categoriaId)
                            val monto = FormateadorMontos.formatear(frecuente.montoCentavos, TipoMonto.SALDO).texto
                            val nombre = frecuente.nota ?: nombres[frecuente.categoriaId].orEmpty()
                            AppChip(
                                text = stringResource(R.string.rapido_frecuente, nombre, monto),
                                selected = false,
                                onClick = {
                                    registro.guardarFrecuente(frecuente, hoy) {
                                        onGuardado(it)
                                        cerrar()
                                    }
                                },
                                enabled = !registro.guardando,
                                leadingIcon = categoria?.let { painterResource(it.iconoRes) },
                                leadingIconTint = categoria?.let { colors.tono(it.tono).icono },
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space8)) {
                Text(
                    text = stringResource(R.string.campo_categoria),
                    style = typography.label,
                    color = colors.text,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Space8),
                    contentPadding = PaddingValues(end = AppSpacing.Space8),
                ) {
                    items(CategoriasBase.porTipo(registro.tipo), key = { it.id }) { categoria ->
                        AppChip(
                            text = stringResource(categoria.nombreRes),
                            selected = categoria.id == registro.categoriaId,
                            onClick = { registro.elegirCategoria(categoria.id) },
                            enabled = !registro.guardando,
                            leadingIcon = painterResource(categoria.iconoRes),
                            leadingIconTint = colors.tono(categoria.tono).icono,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Space12)) {
            AppKeypad(
                onKey = registro::tecla,
                onClear = registro::limpiar,
                enabled = !registro.guardando,
            )
            if (registro.errorAlGuardar) {
                Text(
                    text = stringResource(R.string.error_al_guardar),
                    style = typography.caption,
                    color = colors.danger,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.ButtonGap)) {
                AppButton(
                    text = stringResource(R.string.rapido_mas_detalles),
                    onClick = onMasDetalles,
                    variant = AppButtonVariant.Secondary,
                    enabled = !registro.guardando,
                )
                AppButton(
                    text = stringResource(
                        if (registro.tipo == TipoMovimiento.GASTO) R.string.guardar_gasto else R.string.guardar_ingreso,
                    ),
                    onClick = {
                        registro.guardar(hoy) {
                            onGuardado(it)
                            cerrar()
                        }
                    },
                    loading = registro.guardando,
                    fullWidth = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}


/** Desplazamientos en dp de la sacudida cuando se intenta guardar sin monto. */
private val SACUDIDA = listOf(-8f, 8f, -6f, 6f, -3f, 0f)
private const val PASO_SACUDIDA_MS = 40
