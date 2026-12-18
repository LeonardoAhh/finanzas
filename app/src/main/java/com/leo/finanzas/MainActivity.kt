package com.leo.finanzas

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.leo.finanzas.data.Privacidad
import com.leo.finanzas.data.TemaPreferido
import com.leo.finanzas.seguridad.Autenticador
import com.leo.finanzas.seguridad.Disponibilidad
import com.leo.finanzas.ui.app.AppRaiz
import com.leo.finanzas.ui.app.EstadoApp
import com.leo.finanzas.ui.components.AppSnackbarMessage
import com.leo.finanzas.ui.screens.bloqueo.PantallaBloqueo
import com.leo.finanzas.ui.theme.AppMotion
import com.leo.finanzas.ui.theme.CompiTheme
import com.leo.finanzas.ui.theme.rememberAnimationsEnabled

class MainActivity : ComponentActivity() {

    private val estado: EstadoApp get() = (application as CompiApp).estado
    private lateinit var autenticador: Autenticador

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        autenticador = Autenticador(this)
        // Antes del primer cuadro, para que ni la miniatura de recientes alcance a ver datos.
        aplicarPrivacidad(estado.contenedor.privacidad.privacidad.value)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val tema by estado.contenedor.tema.tema.collectAsState()
            val privacidad by estado.contenedor.privacidad.privacidad.collectAsState()
            val oscuro = when (tema) {
                TemaPreferido.SISTEMA -> isSystemInDarkTheme()
                TemaPreferido.CLARO -> false
                TemaPreferido.OSCURO -> true
            }
            // Los iconos de la barra de estado siguen al tema elegido, no solo al del sistema.
            LaunchedEffect(oscuro) {
                val estilo = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
            }
            LaunchedEffect(privacidad) { aplicarPrivacidad(privacidad) }
            CompiTheme(darkTheme = oscuro) {
                val animaciones = rememberAnimationsEnabled()
                AnimatedContent(
                    targetState = estado.bloqueada,
                    transitionSpec = {
                        // Bloquear es instantáneo, para que nunca se alcance a ver nada al volver.
                        // Desbloquear abre la app con un fundido y un leve acercamiento.
                        if (targetState || !animaciones) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn(AppMotion.standard()) + scaleIn(AppMotion.standard(), initialScale = 0.98f)) togetherWith
                                fadeOut(AppMotion.quick())
                        }
                    },
                    label = "bloqueo",
                ) { bloqueada ->
                    if (bloqueada) {
                        PantallaBloqueo(onDesbloquear = ::pedirDesbloqueo)
                    } else {
                        AppRaiz(estado = estado, autenticador = autenticador)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (estado.tomarPedidoAlVolver()) pedirDesbloqueo()
        // Los movimientos fijos se anotan aquí, en el teléfono, cada vez que la app vuelve al frente.
        estado.anotarFijos { cantidad -> resources.getQuantityString(R.plurals.fijos_anotados, cantidad, cantidad) }
    }

    override fun onStop() {
        super.onStop()
        // Girar la pantalla no cuenta como salir; el diálogo del PIN a pantalla completa tampoco.
        if (!isChangingConfigurations && !autenticador.autenticando) estado.bloquear()
    }

    private fun pedirDesbloqueo() {
        if (autenticador.disponibilidad() != Disponibilidad.DISPONIBLE) {
            // Sin PIN en el teléfono no hay con qué desbloquear: se apaga para no dejar a Leo fuera.
            estado.contenedor.privacidad.cambiarBloqueo(false)
            estado.desbloquear()
            estado.avisos.show(AppSnackbarMessage(message = getString(R.string.bloqueo_apagado_sin_pin)))
            return
        }
        autenticador.pedir(
            titulo = getString(R.string.bloqueo_dialogo_titulo, getString(R.string.app_name)),
            subtitulo = getString(R.string.bloqueo_cuerpo),
        ) { confirmado -> if (confirmado) estado.desbloquear() }
    }

    /** Ocultar tapa recientes y bloquea capturas; con bloqueo, al menos la miniatura se oculta. */
    private fun aplicarPrivacidad(privacidad: Privacidad) {
        if (privacidad.ocultar) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(!(privacidad.ocultar || privacidad.bloqueo))
        }
    }
}
