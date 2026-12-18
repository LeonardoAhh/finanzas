package com.leo.finanzas.domain.calculo

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import java.text.Normalizer
import java.time.LocalDate

/** Totales de un conjunto de movimientos, en centavos. */
data class Totales(val ingresos: Long, val gastos: Long) {
    /** Ingresos menos gastos. No es dinero acumulado ni saldo de una cuenta. */
    val saldo: Long get() = ingresos - gastos

    /**
     * Qué parte de lo que entró se fue en gastos, de 0 a 1 (topado en 1 si se gastó de más).
     * Null si no entró dinero en el periodo: no hay contra qué medir.
     */
    val proporcionGastada: Float?
        get() = if (ingresos <= 0L) null else (gastos.toDouble() / ingresos).coerceIn(0.0, 1.0).toFloat()

    /** Lo gastado como porcentaje entero de lo que entró, sin tope. Null si no entró dinero. */
    val porcentajeGastado: Int?
        get() = if (ingresos <= 0L) null else Math.round(gastos.toDouble() * 100 / ingresos).toInt()

    companion object {
        val CERO = Totales(0, 0)
    }
}

/** Movimientos de un día, del más reciente al más antiguo, con su subtotal (ingresos menos gastos). */
data class GrupoDia(val fecha: LocalDate, val movimientos: List<Movimiento>, val subtotal: Long)

/** Lo que suma una categoría dentro de un tipo, con su parte entera del total de ese tipo. */
/** [proporcion] es la parte exacta del total del tipo, de 0 a 1, para el largo de su barra. */
data class TotalCategoria(val categoriaId: String, val total: Long, val porcentaje: Int, val proporcion: Float)

/** Cómo se comparan los gastos de un periodo contra el anterior. */
sealed interface ComparacionGastos {
    data object SinDatosAnteriores : ComparacionGastos
    data object Igual : ComparacionGastos
    data class Mas(val diferencia: Long) : ComparacionGastos
    data class Menos(val diferencia: Long) : ComparacionGastos
}

/** Cálculos sobre movimientos. Las pantallas no suman ni ordenan: reciben esto ya hecho. */
object CalculosMovimientos {

    /** Orden de la app: fecha más reciente primero y, el mismo día, creadoEn más reciente primero. */
    val ORDEN: Comparator<Movimiento> =
        compareByDescending<Movimiento> { it.fecha }.thenByDescending { it.creadoEn }

    fun delPeriodo(movimientos: List<Movimiento>, periodo: Periodo): List<Movimiento> =
        movimientos.filter { periodo.contiene(it.fecha) }.sortedWith(ORDEN)

    fun totales(movimientos: List<Movimiento>): Totales {
        var ingresos = 0L
        var gastos = 0L
        for (m in movimientos) {
            if (m.tipo == TipoMovimiento.INGRESO) ingresos += m.montoCentavos else gastos += m.montoCentavos
        }
        return Totales(ingresos, gastos)
    }

    /**
     * Gasto de cada tramo del periodo, en orden: cada día en Semana y Mes, cada mes en Año.
     * Alimenta la gráfica tenue de la tarjeta de gasto en Inicio.
     */
    fun serieGastos(movimientos: List<Movimiento>, periodo: Periodo): List<Long> {
        val gastos = movimientos.filter { it.tipo == TipoMovimiento.GASTO && periodo.contiene(it.fecha) }
        return if (periodo.tipo == TipoPeriodo.ANIO) {
            val porMes = gastos.groupBy { it.fecha.monthValue }
            (1..12).map { mes -> porMes[mes]?.sumOf { it.montoCentavos } ?: 0L }
        } else {
            val porDia = gastos.groupBy { it.fecha }
            generateSequence(periodo.inicio) { it.plusDays(1) }
                .takeWhile { !it.isAfter(periodo.fin) }
                .map { dia -> porDia[dia]?.sumOf { it.montoCentavos } ?: 0L }
                .toList()
        }
    }

    fun recientes(movimientos: List<Movimiento>, maximo: Int = MAXIMO_RECIENTES): List<Movimiento> =
        movimientos.sortedWith(ORDEN).take(maximo)

    fun agruparPorDia(movimientos: List<Movimiento>): List<GrupoDia> =
        movimientos.sortedWith(ORDEN)
            .groupBy { it.fecha }
            .map { (fecha, delDia) -> GrupoDia(fecha, delDia, totales(delDia).saldo) }

    /** Categorías de [tipo] con movimientos, de mayor a menor. Los porcentajes enteros suman 100. */
    fun porCategoria(movimientos: List<Movimiento>, tipo: TipoMovimiento): List<TotalCategoria> {
        val delTipo = movimientos.filter { it.tipo == tipo }
        val total = delTipo.sumOf { it.montoCentavos }
        if (total == 0L) return emptyList()
        val sumas = delTipo.groupBy { it.categoriaId }
            .map { (id, lista) -> id to lista.sumOf { it.montoCentavos } }
            .sortedWith(compareByDescending<Pair<String, Long>> { it.second }.thenBy { it.first })
        // Reparto por mayor residuo: los enteros suman exactamente 100.
        val base = sumas.map { (_, suma) -> (suma * 100 / total).toInt() }
        val residuos = sumas.mapIndexed { i, (_, suma) -> i to (suma * 100 % total) }
            .sortedByDescending { it.second }
        val porcentajes = base.toMutableList()
        repeat(100 - base.sum()) { k -> porcentajes[residuos[k].first] += 1 }
        return sumas.mapIndexed { i, (id, suma) -> TotalCategoria(id, suma, porcentajes[i], (suma.toDouble() / total).toFloat()) }
    }

    fun compararGastos(actual: List<Movimiento>, anterior: List<Movimiento>): ComparacionGastos {
        if (anterior.isEmpty()) return ComparacionGastos.SinDatosAnteriores
        val diferencia = totales(actual).gastos - totales(anterior).gastos
        return when {
            diferencia > 0 -> ComparacionGastos.Mas(diferencia)
            diferencia < 0 -> ComparacionGastos.Menos(-diferencia)
            else -> ComparacionGastos.Igual
        }
    }

    /** Busca [texto] en la nota y en el nombre de la categoría, sin distinguir mayúsculas ni acentos. */
    fun coincide(movimiento: Movimiento, nombreCategoria: String, texto: String): Boolean {
        val buscado = normalizar(texto)
        if (buscado.isEmpty()) return true
        return normalizar(movimiento.nota.orEmpty()).contains(buscado) ||
            normalizar(nombreCategoria).contains(buscado)
    }

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
            .replace(MARCAS_DIACRITICAS, "")

    /** Último periodo al que deja avanzar la navegación: el actual o el del movimiento más futuro. */
    fun ultimoPeriodoNavegable(movimientos: List<Movimiento>, actual: Periodo): Periodo {
        val masFutura = movimientos.maxOfOrNull { it.fecha } ?: return actual
        return if (masFutura.isAfter(actual.fin)) Periodo.que(actual.tipo, masFutura) else actual
    }

    const val MAXIMO_RECIENTES = 5
    private val MARCAS_DIACRITICAS = Regex("\\p{Mn}+")
}
