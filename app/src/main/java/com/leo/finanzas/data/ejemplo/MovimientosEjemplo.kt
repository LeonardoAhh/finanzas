package com.leo.finanzas.data.ejemplo

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Reloj
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

/**
 * EJEMPLO: movimientos inventados para ver la app con contenido mientras no existe la base local.
 * No son datos de Leo. Se cargan en memoria al abrir la app y se borran desde Ajustes con
 * Borrar todos los movimientos. También alimentan las previews.
 */
object MovimientosEjemplo {

    private data class Semilla(
        val diasAtras: Long,
        val tipo: TipoMovimiento,
        val pesos: Long,
        val centavos: Long,
        val categoriaId: String,
        val nota: String?,
    )

    private val semillas = listOf(
        Semilla(0, TipoMovimiento.GASTO, 450, 0, "gasto_comida", "Súper"),
        Semilla(0, TipoMovimiento.GASTO, 38, 0, "gasto_transporte", "Camión"),
        Semilla(1, TipoMovimiento.INGRESO, 8_500, 0, "ingreso_nomina", "Nómina semanal"),
        Semilla(1, TipoMovimiento.GASTO, 189, 50, "gasto_comida", "Tacos"),
        Semilla(3, TipoMovimiento.GASTO, 649, 0, "gasto_servicios", "Internet"),
        Semilla(4, TipoMovimiento.GASTO, 1_250, 0, "gasto_compras", "Tenis"),
        Semilla(6, TipoMovimiento.GASTO, 320, 0, "gasto_ocio", "Cine"),
        Semilla(8, TipoMovimiento.INGRESO, 8_500, 0, "ingreso_nomina", "Nómina semanal"),
        Semilla(9, TipoMovimiento.GASTO, 4_500, 0, "gasto_vivienda", "Renta"),
        Semilla(10, TipoMovimiento.GASTO, 560, 0, "gasto_salud", "Farmacia"),
        Semilla(12, TipoMovimiento.GASTO, 712, 30, "gasto_comida", "Súper"),
        Semilla(15, TipoMovimiento.INGRESO, 8_500, 0, "ingreso_nomina", "Nómina semanal"),
        Semilla(16, TipoMovimiento.INGRESO, 1_200, 0, "ingreso_negocio", "Venta de ropa"),
        Semilla(18, TipoMovimiento.GASTO, 410, 0, "gasto_servicios", "Luz"),
        Semilla(22, TipoMovimiento.INGRESO, 8_500, 0, "ingreso_nomina", "Nómina semanal"),
        Semilla(24, TipoMovimiento.GASTO, 980, 0, "gasto_comida", "Súper"),
        Semilla(29, TipoMovimiento.GASTO, 300, 0, "gasto_otros", null),
        Semilla(36, TipoMovimiento.GASTO, 4_500, 0, "gasto_vivienda", "Renta"),
        Semilla(38, TipoMovimiento.GASTO, 1_150, 0, "gasto_comida", "Súper"),
        Semilla(43, TipoMovimiento.INGRESO, 8_500, 0, "ingreso_nomina", "Nómina semanal"),
    )

    fun crear(hoy: LocalDate): List<Movimiento> = semillas.mapIndexed { indice, s ->
        val fecha = hoy.minusDays(s.diasAtras)
        val creado = fecha.atTime(LocalTime.NOON).plusMinutes(indice.toLong())
            .atZone(Reloj.ZONA_APP).toInstant()
        Movimiento(
            id = UUID.nameUUIDFromBytes("ejemplo-$indice".toByteArray()),
            tipo = s.tipo,
            montoCentavos = s.pesos * 100 + s.centavos,
            categoriaId = s.categoriaId,
            fecha = fecha,
            nota = s.nota,
            creadoEn = creado,
            actualizadoEn = creado,
        )
    }
}
