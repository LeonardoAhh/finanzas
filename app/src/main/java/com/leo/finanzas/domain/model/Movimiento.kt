package com.leo.finanzas.domain.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Un gasto o ingreso registrado.
 *
 * El dinero vive siempre en centavos enteros: nunca Float ni Double.
 *
 * @property montoCentavos siempre mayor a cero. El signo lo da [tipo].
 * @property fecha día del movimiento, sin hora.
 * @property nota opcional, máximo [NOTA_MAXIMA_CARACTERES] caracteres. Vacía se guarda como null.
 * @property creadoEn ordena los movimientos de un mismo día.
 */
data class Movimiento(
    val id: UUID,
    val tipo: TipoMovimiento,
    val montoCentavos: Long,
    val categoriaId: String,
    val fecha: LocalDate,
    val nota: String?,
    val creadoEn: Instant,
    val actualizadoEn: Instant,
) {
    init {
        require(montoCentavos > 0) { "El monto debe ser mayor a cero." }
        require(montoCentavos <= MONTO_MAXIMO_CENTAVOS) { "El monto excede el máximo permitido." }
        require(nota == null || nota.isNotBlank()) { "Una nota vacía se guarda como null." }
        require(nota == null || nota.length <= NOTA_MAXIMA_CARACTERES) { "La nota excede el máximo de caracteres." }
        require(!actualizadoEn.isBefore(creadoEn)) { "actualizadoEn no puede ser anterior a creadoEn." }
    }

    companion object {
        const val NOTA_MAXIMA_CARACTERES = 80

        /** $999,999,999.99 en centavos. */
        const val MONTO_MAXIMO_CENTAVOS = 99_999_999_999L
    }
}
