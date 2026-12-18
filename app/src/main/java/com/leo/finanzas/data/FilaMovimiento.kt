package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Un movimiento tal como vive en la base local: solo texto y números. Separado de SQLite para
 * poder probar la conversión sin Android.
 *
 * El dinero va en centavos enteros, la fecha como días desde 1970 y los instantes como texto
 * ISO-8601, para no perder precisión.
 */
data class FilaMovimiento(
    val id: String,
    val tipo: String,
    val montoCentavos: Long,
    val categoriaId: String,
    val fechaDia: Long,
    val nota: String?,
    val creadoEn: String,
    val actualizadoEn: String,
) {
    /** Null si la fila no se puede leer, para que una fila dañada no tumbe la app. */
    fun aMovimiento(): Movimiento? = runCatching {
        Movimiento(
            id = UUID.fromString(id),
            tipo = TipoMovimiento.valueOf(tipo),
            montoCentavos = montoCentavos,
            categoriaId = categoriaId,
            fecha = LocalDate.ofEpochDay(fechaDia),
            nota = nota?.takeIf { it.isNotBlank() },
            creadoEn = Instant.parse(creadoEn),
            actualizadoEn = Instant.parse(actualizadoEn),
        )
    }.getOrNull()

    companion object {
        fun de(movimiento: Movimiento) = FilaMovimiento(
            id = movimiento.id.toString(),
            tipo = movimiento.tipo.name,
            montoCentavos = movimiento.montoCentavos,
            categoriaId = movimiento.categoriaId,
            fechaDia = movimiento.fecha.toEpochDay(),
            nota = movimiento.nota,
            creadoEn = movimiento.creadoEn.toString(),
            actualizadoEn = movimiento.actualizadoEn.toString(),
        )
    }
}
