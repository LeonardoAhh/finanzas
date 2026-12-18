package com.leo.finanzas.presentacion

import com.leo.finanzas.data.FiltroMovimientos
import com.leo.finanzas.domain.calculo.CalculosMovimientos
import com.leo.finanzas.domain.calculo.ComparacionGastos
import com.leo.finanzas.domain.calculo.GrupoDia
import com.leo.finanzas.domain.calculo.TotalCategoria
import com.leo.finanzas.domain.calculo.Totales
import com.leo.finanzas.domain.formato.FormateadorFechas
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import java.time.LocalDate

/*
 * Estados listos para pintar. Las pantallas no calculan nada: reciben esto y lo dibujan.
 * Son funciones puras, sin Android, para probarlas en la JVM.
 */

/** Lo que muestran los controles de periodo. */
data class PeriodoUi(
    val periodo: Periodo,
    val nombre: String,
    val siguienteHabilitado: Boolean,
    val esActual: Boolean,
) {
    companion object {
        fun de(periodo: Periodo, movimientos: List<Movimiento>, hoy: LocalDate): PeriodoUi {
            val actual = Periodo.que(periodo.tipo, hoy)
            val ultimo = CalculosMovimientos.ultimoPeriodoNavegable(movimientos, actual)
            return PeriodoUi(
                periodo = periodo,
                nombre = FormateadorFechas.nombrePeriodo(periodo),
                siguienteHabilitado = periodo.inicio.isBefore(ultimo.inicio),
                esActual = periodo.contiene(hoy),
            )
        }
    }
}

/** Inicio: saldo, ingresos y gastos del periodo, y hasta 5 movimientos recientes. */
data class InicioUi(
    val periodo: PeriodoUi,
    val totales: Totales,
    val recientes: List<Movimiento>,
    /** Gasto por día (o por mes en Año) para la gráfica tenue de la tarjeta de gasto. */
    val serieGastos: List<Long> = emptyList(),
) {
    val vacio: Boolean get() = recientes.isEmpty()

    companion object {
        fun de(movimientos: List<Movimiento>, periodo: Periodo, hoy: LocalDate): InicioUi {
            val delPeriodo = CalculosMovimientos.delPeriodo(movimientos, periodo)
            return InicioUi(
                periodo = PeriodoUi.de(periodo, movimientos, hoy),
                totales = CalculosMovimientos.totales(delPeriodo),
                recientes = CalculosMovimientos.recientes(delPeriodo),
                serieGastos = CalculosMovimientos.serieGastos(delPeriodo, periodo),
            )
        }
    }
}

/** Por qué la lista de Movimientos está vacía. Cada caso tiene su propio mensaje. */
enum class VacioLista { SIN_DATOS, SIN_DATOS_EN_PERIODO, SIN_COINCIDENCIAS }

/**
 * Movimientos: grupos por día ya filtrados, cantidad y total de lo visible.
 *
 * @property total con todos los tipos es el saldo con signo; con un tipo, el total de ese tipo.
 */
data class MovimientosUi(
    val periodo: PeriodoUi,
    val filtro: FiltroMovimientos,
    val grupos: List<GrupoDia>,
    val cantidad: Int,
    val total: Long,
    val vacio: VacioLista?,
) {
    companion object {
        fun de(
            movimientos: List<Movimiento>,
            periodo: Periodo,
            filtro: FiltroMovimientos,
            hoy: LocalDate,
            nombreCategoria: (String) -> String,
        ): MovimientosUi {
            val delPeriodo = CalculosMovimientos.delPeriodo(movimientos, periodo)
            val visibles = delPeriodo.filter { mov ->
                (filtro.tipo == null || mov.tipo == filtro.tipo) &&
                    CalculosMovimientos.coincide(mov, nombreCategoria(mov.categoriaId), filtro.busqueda)
            }
            val totales = CalculosMovimientos.totales(visibles)
            val total = when (filtro.tipo) {
                null -> totales.saldo
                TipoMovimiento.GASTO -> totales.gastos
                TipoMovimiento.INGRESO -> totales.ingresos
            }
            val vacio = when {
                visibles.isNotEmpty() -> null
                movimientos.isEmpty() -> VacioLista.SIN_DATOS
                filtro.activo -> VacioLista.SIN_COINCIDENCIAS
                else -> VacioLista.SIN_DATOS_EN_PERIODO
            }
            return MovimientosUi(
                periodo = PeriodoUi.de(periodo, movimientos, hoy),
                filtro = filtro,
                grupos = CalculosMovimientos.agruparPorDia(visibles),
                cantidad = visibles.size,
                total = total,
                vacio = vacio,
            )
        }
    }
}

/** Detalle del periodo: resumen, comparación con el periodo anterior y totales por categoría. */
data class DetallePeriodoUi(
    val periodo: PeriodoUi,
    val anterior: Periodo,
    val totales: Totales,
    val comparacion: ComparacionGastos,
    val gastos: List<TotalCategoria>,
    val ingresos: List<TotalCategoria>,
) {
    val vacio: Boolean get() = gastos.isEmpty() && ingresos.isEmpty()

    companion object {
        fun de(movimientos: List<Movimiento>, periodo: Periodo, hoy: LocalDate): DetallePeriodoUi {
            val delPeriodo = CalculosMovimientos.delPeriodo(movimientos, periodo)
            val anterior = periodo.anterior()
            return DetallePeriodoUi(
                periodo = PeriodoUi.de(periodo, movimientos, hoy),
                anterior = anterior,
                totales = CalculosMovimientos.totales(delPeriodo),
                comparacion = CalculosMovimientos.compararGastos(
                    actual = delPeriodo,
                    anterior = CalculosMovimientos.delPeriodo(movimientos, anterior),
                ),
                gastos = CalculosMovimientos.porCategoria(delPeriodo, TipoMovimiento.GASTO),
                ingresos = CalculosMovimientos.porCategoria(delPeriodo, TipoMovimiento.INGRESO),
            )
        }
    }
}
