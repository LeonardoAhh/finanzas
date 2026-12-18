package com.leo.finanzas.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Si Leo ya vio la bienvenida. Se muestra una sola vez, la primera vez que abre la app. */
class PreferenciasBienvenida(context: Context) {
    private val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    private val estado = MutableStateFlow(preferencias.getBoolean(CLAVE, false))
    val vista: StateFlow<Boolean> = estado.asStateFlow()

    fun marcarVista() {
        preferencias.edit().putBoolean(CLAVE, true).apply()
        estado.value = true
    }

    private companion object {
        const val ARCHIVO = "preferencias"
        const val CLAVE = "bienvenida_vista"
    }
}
