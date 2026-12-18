package com.leo.finanzas.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TemaPreferido { SISTEMA, CLARO, OSCURO }

/** El tema elegido en Ajustes. Es lo único que se guarda en el teléfono en esta etapa. */
class PreferenciasTema(context: Context) {

    private val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    private val estado = MutableStateFlow(leer())
    val tema: StateFlow<TemaPreferido> = estado.asStateFlow()

    fun cambiar(tema: TemaPreferido) {
        preferencias.edit().putString(CLAVE_TEMA, tema.name).apply()
        estado.value = tema
    }

    private fun leer(): TemaPreferido =
        preferencias.getString(CLAVE_TEMA, null)
            ?.let { guardado -> TemaPreferido.entries.firstOrNull { it.name == guardado } }
            ?: TemaPreferido.SISTEMA

    private companion object {
        const val ARCHIVO = "preferencias"
        const val CLAVE_TEMA = "tema"
    }
}
