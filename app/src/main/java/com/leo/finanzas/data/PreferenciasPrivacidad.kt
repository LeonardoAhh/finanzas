package com.leo.finanzas.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Lo que eligió Leo en Ajustes > Privacidad. Las dos opciones arrancan apagadas. */
data class Privacidad(
    /** Pedir huella, rostro o el bloqueo del teléfono al abrir la app y al volver a ella. */
    val bloqueo: Boolean = false,
    /** Ocultar el contenido en apps recientes y no permitir capturas de pantalla. */
    val ocultar: Boolean = false,
)

class PreferenciasPrivacidad(context: Context) {
    private val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    private val estado = MutableStateFlow(
        Privacidad(
            bloqueo = preferencias.getBoolean(CLAVE_BLOQUEO, false),
            ocultar = preferencias.getBoolean(CLAVE_OCULTAR, false),
        ),
    )
    val privacidad: StateFlow<Privacidad> = estado.asStateFlow()

    fun cambiarBloqueo(activo: Boolean) {
        preferencias.edit().putBoolean(CLAVE_BLOQUEO, activo).apply()
        estado.value = estado.value.copy(bloqueo = activo)
    }

    fun cambiarOcultar(activo: Boolean) {
        preferencias.edit().putBoolean(CLAVE_OCULTAR, activo).apply()
        estado.value = estado.value.copy(ocultar = activo)
    }

    private companion object {
        const val ARCHIVO = "preferencias"
        const val CLAVE_BLOQUEO = "bloqueo"
        const val CLAVE_OCULTAR = "ocultar_recientes"
    }
}
