package com.leo.finanzas.data

import android.content.Context
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.Reloj
import com.leo.finanzas.domain.periodo.TipoPeriodo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/** Periodo activo, compartido entre Inicio, Movimientos y Detalle del periodo. Mes por defecto. */
class PeriodoActivo(reloj: Reloj) {
    private val estado = MutableStateFlow(Periodo.que(TipoPeriodo.MES, reloj.hoy()))
    val periodo: StateFlow<Periodo> = estado.asStateFlow()

    fun cambiar(periodo: Periodo) {
        estado.value = periodo
    }

    /** Cambia Semana, Mes o Año. Si se veía el periodo de hoy, sigue en hoy; si no, en el mismo inicio. */
    fun cambiarTipo(tipo: TipoPeriodo, hoy: LocalDate) {
        val actual = estado.value
        if (actual.tipo == tipo) return
        val referencia = if (actual.contiene(hoy)) hoy else actual.inicio
        estado.value = Periodo.que(tipo, referencia)
    }

    fun anterior() {
        estado.update { it.anterior() }
    }

    fun siguiente() {
        estado.update { it.siguiente() }
    }

    fun irAHoy(hoy: LocalDate) {
        estado.update { Periodo.que(it.tipo, hoy) }
    }
}

class FiltrosMovimientos {
    private val estado = MutableStateFlow(FiltroMovimientos())
    val filtro: StateFlow<FiltroMovimientos> = estado.asStateFlow()

    fun cambiar(transformar: (FiltroMovimientos) -> FiltroMovimientos) {
        estado.update(transformar)
    }
}

/** Última categoría usada por tipo, para abrir el formulario con ella. Se guarda en el teléfono. */
class UltimaCategoria(context: Context) {
    private val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun de(tipo: TipoMovimiento): String =
        preferencias.getString(clave(tipo), null) ?: porDefecto.getValue(tipo)

    fun recordar(tipo: TipoMovimiento, categoriaId: String) {
        preferencias.edit().putString(clave(tipo), categoriaId).apply()
    }

    private fun clave(tipo: TipoMovimiento) = "ultima_categoria_${tipo.name.lowercase()}"

    private companion object {
        const val ARCHIVO = "preferencias"
        val porDefecto = mapOf(
            TipoMovimiento.GASTO to "gasto_otros",
            TipoMovimiento.INGRESO to "ingreso_nomina",
        )
    }
}
