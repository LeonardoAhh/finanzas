package com.leo.finanzas.domain.plan

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Cada cuánto se repite un movimiento fijo. */
enum class Frecuencia { SEMANAL, QUINCENAL, MENSUAL }

/**
 * Un gasto o ingreso que se repite, como la renta o el pago de cada viernes. Se anota solo en el
 * teléfono, sin internet: cada vez que la app abre, se anotan las veces que ya tocaron.
 *
 * @property inicio la primera vez que toca. Las siguientes se cuentan desde aquí, así que una
 *   renta del 31 cae el último día de los meses cortos y vuelve al 31 cuando se puede.
 * @property anotadas cuántas veces ya se anotó. La siguiente es [fecha] de este número.
 */
data class MovimientoFijo(
    val id: UUID,
    val tipo: TipoMovimiento,
    val montoCentavos: Long,
    val categoriaId: String,
    val nota: String?,
    val frecuencia: Frecuencia,
    val inicio: LocalDate,
    val anotadas: Int,
    val creadoEn: Instant,
) {
    init {
        require(montoCentavos > 0) { "El monto debe ser mayor a cero." }
        require(montoCentavos <= Movimiento.MONTO_MAXIMO_CENTAVOS) { "El monto excede el máximo permitido." }
        require(nota == null || nota.isNotBlank()) { "Una nota vacía se guarda como null." }
        require(nota == null || nota.length <= Movimiento.NOTA_MAXIMA_CARACTERES) { "La nota es muy larga." }
        require(anotadas >= 0) { "No puede haber anotadas negativas." }
    }

    /** La fecha de la vez número [n], contando desde cero. */
    fun fecha(n: Int): LocalDate = when (frecuencia) {
        Frecuencia.SEMANAL -> inicio.plusWeeks(n.toLong())
        Frecuencia.QUINCENAL -> inicio.plusWeeks(2L * n)
        Frecuencia.MENSUAL -> inicio.plusMonths(n.toLong())
    }

    /** La próxima vez que toca anotarlo. */
    val proxima: LocalDate get() = fecha(anotadas)

    /** Los números de las veces que ya tocaron hasta [hoy] y aún no se anotan, con un límite. */
    fun pendientes(hoy: LocalDate, maximo: Int = MAXIMO_POR_VEZ): List<Int> =
        generateSequence(anotadas) { it + 1 }
            .takeWhile { !fecha(it).isAfter(hoy) }
            .take(maximo)
            .toList()

    /**
     * El movimiento de la vez [n]. Su id sale del fijo y de la fecha, así que anotar dos veces lo
     * mismo reemplaza en lugar de duplicar.
     */
    fun movimiento(n: Int, ahora: Instant): Movimiento {
        val fecha = fecha(n)
        return Movimiento(
            id = UUID.nameUUIDFromBytes("fijo:$id:${fecha.toEpochDay()}".toByteArray()),
            tipo = tipo,
            montoCentavos = montoCentavos,
            categoriaId = categoriaId,
            fecha = fecha,
            nota = nota,
            creadoEn = ahora,
            actualizadoEn = ahora,
        )
    }

    companion object {
        /** Tope por apertura, por si una fecha de inicio muy vieja pidiera cientos de veces. */
        const val MAXIMO_POR_VEZ = 120
    }
}
