package com.leo.finanzas.domain.plan

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import java.time.LocalDate
import java.time.YearMonth

/** Un movimiento que se repite seguido: misma categoría y mismo monto. Se registra a un toque. */
data class Frecuente(
    val tipo: TipoMovimiento,
    val categoriaId: String,
    val montoCentavos: Long,
    val nota: String?,
    val veces: Int,
)

/** Teclado numérico propio del registro rápido: decide qué texto queda tras cada tecla. */
object TecladoMonto {
    const val BORRAR = '<'
    private const val PUNTO = '.'
    private const val MAXIMO_ENTEROS = 9
    private const val MAXIMO_DECIMALES = 2

    fun presionar(texto: String, tecla: Char): String = when (tecla) {
        BORRAR -> texto.dropLast(1)
        PUNTO -> when {
            PUNTO in texto -> texto
            texto.isEmpty() -> "0."
            else -> "$texto."
        }
        in '0'..'9' -> {
            val partes = texto.split(PUNTO)
            when {
                partes.size == 2 && partes[1].length >= MAXIMO_DECIMALES -> texto
                partes.size == 1 && texto == "0" -> tecla.toString()
                partes.size == 1 && texto.length >= MAXIMO_ENTEROS -> texto
                else -> texto + tecla
            }
        }
        else -> texto
    }

    /** Lo escrito con separador de miles, para mostrarlo grande: "1234.5" se ve "1,234.5". */
    fun mostrar(texto: String): String {
        if (texto.isEmpty()) return "0"
        val partes = texto.split(PUNTO)
        val entero = partes[0].ifEmpty { "0" }.reversed().chunked(3).joinToString(",").reversed()
        return if (partes.size == 2) "$entero.${partes[1]}" else entero
    }

    /** Centavos de lo escrito, o 0 si aún no es un monto. */
    fun centavos(texto: String): Long {
        if (texto.isEmpty() || texto == "0.") return 0L
        val partes = texto.split(PUNTO)
        val pesos = partes[0].ifEmpty { "0" }.toLongOrNull() ?: return 0L
        val decimales = partes.getOrNull(1).orEmpty().padEnd(MAXIMO_DECIMALES, '0').take(MAXIMO_DECIMALES)
        return pesos * 100 + (decimales.toLongOrNull() ?: 0L)
    }
}

object CalculosRegistro {

    /**
     * Los movimientos que más se repiten en los últimos [dias] días, de [tipo]: misma categoría y
     * mismo monto, al menos dos veces. Primero los que más se repiten y, a igualdad, el más reciente.
     */
    fun frecuentes(
        movimientos: List<Movimiento>,
        tipo: TipoMovimiento,
        hoy: LocalDate,
        maximo: Int = 4,
        dias: Long = 90,
    ): List<Frecuente> {
        val desde = hoy.minusDays(dias)
        return movimientos
            .asSequence()
            .filter { it.tipo == tipo && !it.fecha.isBefore(desde) && !it.fecha.isAfter(hoy) }
            .groupBy { it.categoriaId to it.montoCentavos }
            .filterValues { it.size >= 2 }
            .map { (clave, lista) ->
                val ultimo = lista.maxWith(compareBy<Movimiento>({ it.fecha }, { it.creadoEn }))
                Frecuente(tipo, clave.first, clave.second, ultimo.nota, lista.size) to ultimo
            }
            .sortedWith(
                compareByDescending<Pair<Frecuente, Movimiento>> { it.first.veces }
                    .thenByDescending { it.second.fecha }
                    .thenByDescending { it.second.creadoEn },
            )
            .take(maximo)
            .map { it.first }
    }
}

/** Un día del calendario con lo que se gastó y qué tan fuerte se pinta, de 0 a 4. */
data class DiaCalendario(val fecha: LocalDate, val gastoCentavos: Long, val intensidad: Int)

object CalculosCalendario {
    const val NIVELES = 4

    /** Los días de [mes] con su gasto. La intensidad es relativa al día más caro del mes. */
    fun dias(movimientos: List<Movimiento>, mes: YearMonth): List<DiaCalendario> {
        val gasto = movimientos
            .filter { it.tipo == TipoMovimiento.GASTO && YearMonth.from(it.fecha) == mes }
            .groupBy { it.fecha }
            .mapValues { (_, lista) -> lista.sumOf { it.montoCentavos } }
        val maximo = gasto.values.maxOrNull() ?: 0L
        return (1..mes.lengthOfMonth()).map { dia ->
            val fecha = mes.atDay(dia)
            val total = gasto[fecha] ?: 0L
            DiaCalendario(fecha, total, intensidad(total, maximo))
        }
    }

    /** 0 sin gasto; 1 a 4 por cuartos del día más caro, así que el más caro siempre es 4. */
    fun intensidad(total: Long, maximo: Long): Int = when {
        total <= 0L || maximo <= 0L -> 0
        else -> ((total * NIVELES + maximo - 1) / maximo).toInt().coerceIn(1, NIVELES)
    }

    /** Monto corto para una celda: "$85", "$1.2k", "$12k". */
    fun montoCorto(centavos: Long): String {
        val pesos = centavos / 100
        return when {
            pesos < 1_000 -> "$$pesos"
            pesos < 10_000 -> {
                val decimas = pesos / 100
                val texto = "${decimas / 10}.${decimas % 10}".removeSuffix(".0")
                "$${texto}k"
            }
            pesos < 1_000_000 -> "$${pesos / 1_000}k"
            else -> "$${pesos / 1_000_000}M"
        }
    }
}
