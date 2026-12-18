package com.leo.finanzas

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.leo.finanzas.data.TemaPreferido
import com.leo.finanzas.ui.app.AppRaiz
import com.leo.finanzas.ui.theme.FinanzasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val estado = (application as FinanzasApp).estado
        setContent {
            val tema by estado.contenedor.tema.tema.collectAsState()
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
            FinanzasTheme(darkTheme = oscuro) {
                AppRaiz(estado)
            }
        }
    }
}
