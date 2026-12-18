package com.leo.finanzas.domain.plan

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class PlanTest {
    private val ahora = Instant.parse("2026-12-18T12:00:00Z")

    // Viernes 18 de diciembre de 2026: la semana va del 18 al 24.
    private val hoy = LocalDate.of(2026, 12, 18)

    private fun gasto(monto: Long, categoria: String = "gasto_comida", fecha: LocalDate = hoy, nota: String? = null) =
        Movimiento(UUID.randomUUID(), TipoMovimiento.GASTO, monto, categoria, fecha, nota, ahora, ahora)

    @Test
    fun presupuestoSoloCuentaGastosDeLaSemana() {
        val movimientos = listOf(
            gasto(10_000),
            gasto(5_000, fecha = hoy.minusDays(1)),
            gasto(2_000, categoria = "gasto_transporte"),
        )
        val estado = CalculosPresupuesto.estados(listOf(Presupuesto("gasto_comida", 50_000)), movimientos, hoy).single()
        assertEquals(10_000L, estado.gastadoCentavos)
        assertEquals(20, estado.porcentaje)
        assertEquals(NivelPresupuesto.BIEN, estado.nivel)
    }

    @Test
    fun nivelesDelPresupuesto() {
        assertEquals(NivelPresupuesto.CERCA, EstadoPresupuesto("c", 100, 80).nivel)
        assertEquals(NivelPresupuesto.CERCA, EstadoPresupuesto("c", 100, 100).nivel)
        assertEquals(NivelPresupuesto.PASADO, EstadoPresupuesto("c", 100, 101).nivel)
        assertEquals(NivelPresupuesto.BIEN, EstadoPresupuesto("c", 100, 79).nivel)
    }

    @Test
    fun cruceAvisaUnaSolaVez() {
        val topes = listOf(Presupuesto("gasto_comida", 10_000))
        val antes = listOf(gasto(7_000))
        val nuevo = gasto(1_500)
        val cruce = CalculosPresupuesto.cruce(antes, antes + nuevo, topes, nuevo, hoy)
        assertEquals(NivelPresupuesto.CERCA, cruce?.nivel)
        val otro = gasto(500)
        assertNull(CalculosPresupuesto.cruce(antes + nuevo, antes + nuevo + otro, topes, otro, hoy))
    }

    @Test
    fun fijoMensualRespetaElDiaOriginal() {
        val fijo = MovimientoFijo(
            UUID.randomUUID(), TipoMovimiento.GASTO, 500_000, "gasto_vivienda", "Renta",
            Frecuencia.MENSUAL, LocalDate.of(2026, 1, 31), 0, ahora,
        )
        assertEquals(LocalDate.of(2026, 2, 28), fijo.fecha(1))
        assertEquals(LocalDate.of(2026, 3, 31), fijo.fecha(2))
        assertEquals(11, fijo.pendientes(hoy).size)
    }

    @Test
    fun fijoSemanalAnotaHastaHoyYSinDuplicar() {
        val fijo = MovimientoFijo(
            UUID.randomUUID(), TipoMovimiento.INGRESO, 300_000, "ingreso_nomina", null,
            Frecuencia.SEMANAL, hoy.minusWeeks(2), 0, ahora,
        )
        assertEquals(listOf(0, 1, 2), fijo.pendientes(hoy))
        assertEquals(fijo.movimiento(1, ahora).id, fijo.movimiento(1, ahora.plusSeconds(60)).id)
        val avanzado = fijo.copy(anotadas = 3)
        assertTrue(avanzado.pendientes(hoy).isEmpty())
        assertEquals(hoy.plusWeeks(1), avanzado.proxima)
        assertEquals(hoy.plusWeeks(2), fijo.copy(frecuencia = Frecuencia.QUINCENAL).fecha(2))
    }

    @Test
    fun metaNoBajaDeCero() {
        val meta = Meta(UUID.randomUUID(), "Viaje", 100_000, 30_000, ahora)
        assertEquals(0L, meta.mover(-50_000).ahorradoCentavos)
        assertEquals(30, meta.porcentaje)
        assertTrue(meta.mover(70_000).lograda)
        assertEquals(100, meta.mover(90_000).porcentaje)
    }

    @Test
    fun tecladoDeMonto() {
        fun escribir(teclas: String) = teclas.fold("") { texto, tecla -> TecladoMonto.presionar(texto, tecla) }
        assertEquals("125.5", escribir("125.5"))
        assertEquals("0.75", escribir(".75"))
        assertEquals("12.34", escribir("12.345"))
        assertEquals("7", escribir("07"))
        assertEquals("1.", escribir("1.."))
        assertEquals("12", escribir("123<"))
        assertEquals("999999999", escribir("9999999999"))
        assertEquals(12_550L, TecladoMonto.centavos("125.5"))
        assertEquals(0L, TecladoMonto.centavos("0."))
        assertEquals(7_00L, TecladoMonto.centavos("7"))
        assertEquals("1,234.5", TecladoMonto.mostrar("1234.5"))
        assertEquals("999,999,999", TecladoMonto.mostrar("999999999"))
        assertEquals("0", TecladoMonto.mostrar(""))
    }

    @Test
    fun frecuentesNecesitanDosVeces() {
        val movimientos = listOf(
            gasto(8_500, nota = "Tacos"),
            gasto(8_500, fecha = hoy.minusDays(3)),
            gasto(8_500, fecha = hoy.minusDays(10)),
            gasto(3_000, categoria = "gasto_transporte"),
            gasto(3_000, categoria = "gasto_transporte", fecha = hoy.minusDays(1)),
            gasto(99_900),
            gasto(4_000, categoria = "gasto_ocio", fecha = hoy.minusDays(200)),
            gasto(4_000, categoria = "gasto_ocio", fecha = hoy.minusDays(201)),
        )
        val frecuentes = CalculosRegistro.frecuentes(movimientos, TipoMovimiento.GASTO, hoy)
        assertEquals(listOf("gasto_comida", "gasto_transporte"), frecuentes.map { it.categoriaId })
        assertEquals(3, frecuentes.first().veces)
        assertEquals("Tacos", frecuentes.first().nota)
    }

    @Test
    fun calendarioPintaPorCuartos() {
        val movimientos = listOf(gasto(10_000), gasto(2_000, fecha = hoy.minusDays(1)), gasto(5_100, fecha = hoy.minusDays(2)))
        val dias = CalculosCalendario.dias(movimientos, YearMonth.of(2026, 12))
        assertEquals(31, dias.size)
        assertEquals(4, dias.first { it.fecha == hoy }.intensidad)
        assertEquals(1, dias.first { it.fecha == hoy.minusDays(1) }.intensidad)
        assertEquals(3, dias.first { it.fecha == hoy.minusDays(2) }.intensidad)
        assertEquals(0, dias.first().intensidad)
        assertEquals("$85", CalculosCalendario.montoCorto(8_550))
        assertEquals("$1.2k", CalculosCalendario.montoCorto(125_000))
        assertEquals("$2k", CalculosCalendario.montoCorto(200_000))
        assertEquals("$15k", CalculosCalendario.montoCorto(1_500_000))
    }
}
