package com.leo.finanzas

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.leo.finanzas.ui.screens.catalogo.CatalogoScreen
import com.leo.finanzas.ui.theme.FinanzasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            FinanzasTheme {
                // TEMPORAL: el catálogo es la pantalla de arranque solo mientras no exista Inicio.
                CatalogoScreen()
            }
        }
    }
}
