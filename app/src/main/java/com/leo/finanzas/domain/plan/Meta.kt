package com.leo.finanzas.domain.plan

import com.leo.finanzas.domain.model.Movimiento
import java.time.Instant
import java.util.UUID

/**
 * Una meta de ahorro, como un viaje o un fondo de emergencia. Lo apartado se lleva aparte: no
 * cuenta como gasto ni cambia el saldo de los periodos.
 */
data class Meta(
    val id: UUID,
    val nombre: String,
    val objetivoCentavos: Long,
    val ahorradoCentavos: Long,
    val creadaEn: Instant,
) {
    init {
        require(nombre.isNotBlank()) { "La meta necesita un nombre." }
        require(nombre.length <= NOMBRE_MAXIMO) { "El nombre es muy largo." }
        require(objetivoCentavos in 1..Movimiento.MONTO_MAXIMO_CENTAVOS) { "Objetivo fuera de rango." }
        require(ahorradoCentavos in 0..Movimiento.MONTO_MAXIMO_CENTAVOS) { "Ahorrado fuera de rango." }
    }

    val proporcion: Float get() = (ahorradoCentavos.toFloat() / objetivoCentavos.toFloat()).coerceIn(0f, 1f)

    val porcentaje: Int get() = ((ahorradoCentavos * 100) / objetivoCentavos).coerceAtMost(100L).toInt()

    val lograda: Boolean get() = ahorradoCentavos >= objetivoCentavos

    val faltanCentavos: Long get() = (objetivoCentavos - ahorradoCentavos).coerceAtLeast(0L)

    /** Suma o resta a lo apartado, sin bajar de cero ni pasar del máximo. */
    fun mover(centavos: Long): Meta =
        copy(ahorradoCentavos = (ahorradoCentavos + centavos).coerceIn(0L, Movimiento.MONTO_MAXIMO_CENTAVOS))

    companion object {
        const val NOMBRE_MAXIMO = 40
    }
}
