package com.leo.finanzas.domain.plan

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import java.time.LocalDate

/**
 * Tope semanal de gasto para una categoría. La semana es la de la app: de viernes a jueves.
 *
 * @property topeCentavos siempre mayor a cero.
 */
data class Presupuesto(val categoriaId: String, val topeCentavos: Long) {
    init {
        require(topeCentavos > 0) { "El tope debe ser mayor a cero." }
    }
}

/** Qué tan cerca está una categoría de su tope. */
enum class NivelPresupuesto { BIEN, CERCA, PASADO }

/** Cómo va un tope en la semana. [proporcion] puede pasar de 1 cuando ya se rebasó. */
data class EstadoPresupuesto(
    val categoriaId: String,
    val topeCentavos: Long,
    val gastadoCentavos: Long,
) {
    val proporcion: Float get() = gastadoCentavos.toFloat() / topeCentavos.toFloat()

    /** Porcentaje entero, redondeado hacia abajo para no anunciar un 100 % antes de tiempo. */
    val porcentaje: Int get() = ((gastadoCentavos * 100) / topeCentavos).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    val restanteCentavos: Long get() = topeCentavos - gastadoCentavos

    val nivel: NivelPresupuesto
        get() = when {
            gastadoCentavos > topeCentavos -> NivelPresupuesto.PASADO
            gastadoCentavos * 100 >= topeCentavos * UMBRAL_CERCA -> NivelPresupuesto.CERCA
            else -> NivelPresupuesto.BIEN
        }

    companion object {
        /** A partir de este porcentaje el tope se marca como cerca. */
        const val UMBRAL_CERCA = 80L
    }
}

object CalculosPresupuesto {

    fun semana(hoy: LocalDate): Periodo = Periodo.que(TipoPeriodo.SEMANA, hoy)

    /** El estado de cada tope en la semana de [hoy], en el orden de [orden] (ids de categoría). */
    fun estados(
        presupuestos: List<Presupuesto>,
        movimientos: List<Movimiento>,
        hoy: LocalDate,
        orden: List<String> = emptyList(),
    ): List<EstadoPresupuesto> {
        val semana = semana(hoy)
        val gastado = movimientos
            .filter { it.tipo == TipoMovimiento.GASTO && semana.contiene(it.fecha) }
            .groupBy { it.categoriaId }
            .mapValues { (_, lista) -> lista.sumOf { it.montoCentavos } }
        val posicion = orden.withIndex().associate { it.value to it.index }
        return presupuestos
            .sortedBy { posicion[it.categoriaId] ?: Int.MAX_VALUE }
            .map { EstadoPresupuesto(it.categoriaId, it.topeCentavos, gastado[it.categoriaId] ?: 0L) }
    }

    /**
     * Si guardar [movimiento] hizo que su categoría cruzara a CERCA o a PASADO, devuelve el nuevo
     * estado para avisar una sola vez. Si no cruzó nada, null.
     */
    fun cruce(
        antes: List<Movimiento>,
        despues: List<Movimiento>,
        presupuestos: List<Presupuesto>,
        movimiento: Movimiento,
        hoy: LocalDate,
    ): EstadoPresupuesto? {
        if (movimiento.tipo != TipoMovimiento.GASTO) return null
        if (!semana(hoy).contiene(movimiento.fecha)) return null
        val tope = presupuestos.firstOrNull { it.categoriaId == movimiento.categoriaId } ?: return null
        val previo = estados(listOf(tope), antes, hoy).single()
        val nuevo = estados(listOf(tope), despues, hoy).single()
        return if (nuevo.nivel.ordinal > previo.nivel.ordinal) nuevo else null
    }
}
