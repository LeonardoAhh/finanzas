package com.leo.finanzas

import android.app.Application
import com.leo.finanzas.data.Contenedor
import com.leo.finanzas.ui.app.EstadoApp

class FinanzasApp : Application() {
    lateinit var contenedor: Contenedor
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = Contenedor(this)
    }

    /** Estado de la interfaz a nivel de app: sobrevive la rotación de la pantalla. */
    val estado: EstadoApp by lazy { EstadoApp(contenedor) }
}
