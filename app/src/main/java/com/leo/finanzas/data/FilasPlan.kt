package com.leo.finanzas.data

import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.plan.Frecuencia
import com.leo.finanzas.domain.plan.Meta
import com.leo.finanzas.domain.plan.MovimientoFijo
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** Fila de la tabla fijos, con tipos simples. Una fila dañada se salta en lugar de tumbar la app. */
data class FilaFijo(
    val id: String,
    val tipo: String,
    val montoCentavos: Long,
    val categoriaId: String,
    val nota: String?,
    val frecuencia: String,
    val inicioDia: Long,
    val anotadas: Int,
    val creadoEn: String,
) {
    fun aFijo(): MovimientoFijo? = runCatching {
        MovimientoFijo(
            id = UUID.fromString(id),
            tipo = TipoMovimiento.valueOf(tipo),
            montoCentavos = montoCentavos,
            categoriaId = categoriaId,
            nota = nota,
            frecuencia = Frecuencia.valueOf(frecuencia),
            inicio = LocalDate.ofEpochDay(inicioDia),
            anotadas = anotadas,
            creadoEn = Instant.parse(creadoEn),
        )
    }.getOrNull()

    companion object {
        fun de(fijo: MovimientoFijo) = FilaFijo(
            id = fijo.id.toString(),
            tipo = fijo.tipo.name,
            montoCentavos = fijo.montoCentavos,
            categoriaId = fijo.categoriaId,
            nota = fijo.nota,
            frecuencia = fijo.frecuencia.name,
            inicioDia = fijo.inicio.toEpochDay(),
            anotadas = fijo.anotadas,
            creadoEn = fijo.creadoEn.toString(),
        )
    }
}

/** Fila de la tabla metas. */
data class FilaMeta(
    val id: String,
    val nombre: String,
    val objetivoCentavos: Long,
    val ahorradoCentavos: Long,
    val creadaEn: String,
) {
    fun aMeta(): Meta? = runCatching {
        Meta(UUID.fromString(id), nombre, objetivoCentavos, ahorradoCentavos, Instant.parse(creadaEn))
    }.getOrNull()

    companion object {
        fun de(meta: Meta) = FilaMeta(
            meta.id.toString(),
            meta.nombre,
            meta.objetivoCentavos,
            meta.ahorradoCentavos,
            meta.creadaEn.toString(),
        )
    }
}
