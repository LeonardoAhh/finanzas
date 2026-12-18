package com.leo.finanzas.ui.screens.ajustes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.leo.finanzas.BuildConfig
import com.leo.finanzas.R
import com.leo.finanzas.data.Privacidad
import com.leo.finanzas.data.TemaPreferido
import com.leo.finanzas.seguridad.Disponibilidad
import com.leo.finanzas.ui.components.AppAlert
import com.leo.finanzas.ui.components.AppBottomSheet
import com.leo.finanzas.ui.components.AppButton
import com.leo.finanzas.ui.components.AppButtonVariant
import com.leo.finanzas.ui.components.AppCard
import com.leo.finanzas.ui.components.AppDivider
import com.leo.finanzas.ui.components.AppTopBar
import com.leo.finanzas.ui.components.SectionHeader
import com.leo.finanzas.ui.components.SettingsRow
import com.leo.finanzas.ui.components.SettingsRowVariant
import com.leo.finanzas.ui.components.fadingBottomEdge
import com.leo.finanzas.ui.screens.comun.EspacioFinal
import com.leo.finanzas.ui.screens.comun.LocalEspacioNavegacion
import com.leo.finanzas.ui.theme.AppSizes
import com.leo.finanzas.ui.theme.AppSpacing
import com.leo.finanzas.ui.theme.AppTheme

/**
 * Ajustes: solo lo que funciona de verdad. Tema, privacidad, dónde viven los datos, borrar todo
 * y la versión.
 */
@Composable
fun AjustesPantalla(
    tema: TemaPreferido,
    cantidadMovimientos: Int,
    privacidad: Privacidad,
    disponibilidad: Disponibilidad,
    onAbrirTema: () -> Unit,
    onBloqueo: (Boolean) -> Unit,
    onOcultar: (Boolean) -> Unit,
    onBorrarTodo: () -> Unit,
    modifier: Modifier = Modifier,
    hayPlan: Boolean = false,
) {
    val scroll = rememberScrollState()
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(R.string.nav_ajustes), showDivider = scroll.value > 0)
        Column(
            modifier = Modifier
                .weight(1f)
                .fadingBottomEdge(scroll.canScrollForward)
                .verticalScroll(scroll)
                .padding(horizontal = AppSpacing.ScreenHorizontal),
        ) {
            Spacer(Modifier.height(AppSpacing.Space8))
            SectionHeader(title = stringResource(R.string.ajustes_apariencia))
            AppCard(contentPadding = PaddingValues()) {
                SettingsRow(
                    title = stringResource(R.string.ajustes_tema),
                    value = nombreTema(tema),
                    icon = painterResource(R.drawable.ic_palette),
                    variant = SettingsRowVariant.Navigation,
                    onClick = onAbrirTema,
                )
            }

            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(title = stringResource(R.string.ajustes_privacidad))
            AppCard(contentPadding = PaddingValues()) {
                SettingsRow(
                    title = stringResource(R.string.ajustes_bloqueo),
                    value = stringResource(
                        when (disponibilidad) {
                            Disponibilidad.DISPONIBLE -> R.string.ajustes_bloqueo_valor
                            Disponibilidad.SIN_BLOQUEO_DE_PANTALLA -> R.string.ajustes_bloqueo_sin_pin
                            Disponibilidad.NO_COMPATIBLE -> R.string.ajustes_bloqueo_no_compatible
                        },
                    ),
                    icon = painterResource(R.drawable.ic_fingerprint),
                    iconTint = if (privacidad.bloqueo) AppTheme.colors.primary else null,
                    variant = SettingsRowVariant.Toggle,
                    selected = privacidad.bloqueo,
                    enabled = disponibilidad != Disponibilidad.NO_COMPATIBLE,
                    onClick = { onBloqueo(!privacidad.bloqueo) },
                )
                AppDivider(startInset = AppSizes.RowTextInset)
                SettingsRow(
                    title = stringResource(R.string.ajustes_ocultar),
                    value = stringResource(R.string.ajustes_ocultar_valor),
                    icon = painterResource(R.drawable.ic_visibility_off),
                    iconTint = if (privacidad.ocultar) AppTheme.colors.primary else null,
                    variant = SettingsRowVariant.Toggle,
                    selected = privacidad.ocultar,
                    onClick = { onOcultar(!privacidad.ocultar) },
                )
            }

            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(title = stringResource(R.string.ajustes_datos))
            AppCard(contentPadding = PaddingValues()) {
                SettingsRow(
                    title = stringResource(R.string.ajustes_moneda),
                    value = stringResource(R.string.ajustes_moneda_valor),
                    icon = painterResource(R.drawable.ic_payments),
                )
            }
            Spacer(Modifier.height(AppSpacing.Space12))
            AppAlert(
                title = stringResource(R.string.ajustes_tus_datos),
                body = stringResource(R.string.ajustes_tus_datos_valor),
                icon = painterResource(R.drawable.ic_lock),
            )

            // Sin movimientos, la sección no existe: no hay nada que borrar.
            if (cantidadMovimientos > 0 || hayPlan) {
                Spacer(Modifier.height(AppSpacing.SectionGap))
                SectionHeader(title = stringResource(R.string.ajustes_borrar_datos))
                AppCard {
                    Text(
                        text = pluralStringResource(
                            R.plurals.ajustes_borrar_explicacion,
                            cantidadMovimientos,
                            cantidadMovimientos,
                        ),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textMuted,
                    )
                    Spacer(Modifier.height(AppSpacing.Space12))
                    AppButton(
                        text = stringResource(R.string.ajustes_borrar_todos),
                        onClick = onBorrarTodo,
                        variant = AppButtonVariant.DangerGhost,
                        icon = painterResource(R.drawable.ic_delete),
                        fullWidth = true,
                    )
                }
            }

            Spacer(Modifier.height(AppSpacing.SectionGap))
            SectionHeader(title = stringResource(R.string.ajustes_acerca_de))
            AppCard(contentPadding = PaddingValues()) {
                SettingsRow(
                    title = stringResource(R.string.ajustes_version),
                    value = stringResource(
                        R.string.ajustes_version_valor,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE,
                    ),
                    icon = painterResource(R.drawable.ic_info),
                )
            }
            Spacer(Modifier.height(EspacioFinal + LocalEspacioNavegacion.current))
        }
    }
}

@Composable
fun nombreTema(tema: TemaPreferido): String = stringResource(
    when (tema) {
        TemaPreferido.SISTEMA -> R.string.ajustes_tema_sistema
        TemaPreferido.CLARO -> R.string.ajustes_tema_claro
        TemaPreferido.OSCURO -> R.string.ajustes_tema_oscuro
    },
)

/** Hoja de Tema: Sistema, Claro y Oscuro. El cambio se aplica al instante. */
@Composable
fun HojaTema(
    actual: TemaPreferido,
    onElegir: (TemaPreferido) -> Unit,
    onCerrada: () -> Unit,
) {
    AppBottomSheet(
        onDismissRequest = onCerrada,
        title = stringResource(R.string.ajustes_tema),
    ) { cerrar ->
        Column(modifier = Modifier.selectableGroup()) {
            TemaPreferido.entries.forEach { opcion ->
                SettingsRow(
                    title = nombreTema(opcion),
                    variant = SettingsRowVariant.Option,
                    selected = opcion == actual,
                    onClick = {
                        onElegir(opcion)
                        cerrar()
                    },
                )
            }
        }
    }
}
