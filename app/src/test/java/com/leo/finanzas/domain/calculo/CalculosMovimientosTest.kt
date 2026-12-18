package com.leo.finanzas.domain.calculo

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class CalculosMovimientosTest {

    private var reloj = 0L

    private fun mov(
        tipo: TipoMovimiento,
        centavos: Long,
        fecha: LocalDate,
        categoria: String = if (tipo == TipoMovimiento.GASTO) "gasto_comida" else "ingreso_nomina",
        nota: String? = null,
    ): Movimiento {
        val creado = Instant.ofEpochSecond(reloj++)
        return Movimiento(UUID.randomUUID(), tipo, centavos, categoria, fecha, nota, creado, creado)
    }

    private val hoy = LocalDate.of(2026, 12, 18)

    @Test
    fun `totales y saldo en centavos`() {
        val lista = listOf(
            mov(TipoMovimiento.INGRESO, 850_000, hoy),
            mov(TipoMovimiento.GASTO, 45_050, hoy),
            mov(TipoMovimiento.GASTO, 10_000, hoy),
        )
        val totales = CalculosMovimientos.totales(lista)
        assertEquals(850_000, totales.ingresos)
        assertEquals(55_050, totales.gastos)
        assertEquals(794_950, totales.saldo)
    }

    @Test
    fun `proporción gastada contra lo que entró`() {
        val normal = Totales(ingresos = 1_000_00, gastos = 620_00)
        assertEquals(62, normal.porcentajeGastado)
        assertEquals(0.62f, normal.proporcionGastada!!, 0.0001f)

        val deMas = Totales(ingresos = 1_000_00, gastos = 1_200_00)
        assertEquals(120, deMas.porcentajeGastado)
        assertEquals(1f, deMas.proporcionGastada!!, 0.0001f)

        val sinIngresos = Totales(ingresos = 0, gastos = 50_00)
        assertEquals(null, sinIngresos.porcentajeGastado)
        assertEquals(null, sinIngresos.proporcionGastada)
    }

    @Test
    fun `del periodo filtra y ordena por fecha y creadoEn`() {
        val viejo = mov(TipoMovimiento.GASTO, 100, LocalDate.of(2026, 11, 30))
        val primero = mov(TipoMovimiento.GASTO, 100, hoy)
        val segundo = mov(TipoMovimiento.GASTO, 200, hoy)
        val ayer = mov(TipoMovimiento.GASTO, 300, hoy.minusDays(1))
        val mes = Periodo.que(TipoPeriodo.MES, hoy)
        assertEquals(
            listOf(segundo, primero, ayer),
            CalculosMovimientos.delPeriodo(listOf(viejo, primero, ayer, segundo), mes),
        )
    }

    @Test
    fun `recientes son máximo cinco`() {
        val lista = (1..8).map { mov(TipoMovimiento.GASTO, it * 100L, hoy) }
        assertEquals(5, CalculosMovimientos.recientes(lista).size)
    }

    @Test
    fun `agrupa por día con subtotal`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 1_000, hoy),
            mov(TipoMovimiento.INGRESO, 5_000, hoy),
            mov(TipoMovimiento.GASTO, 2_000, hoy.minusDays(1)),
        )
        val grupos = CalculosMovimientos.agruparPorDia(lista)
        assertEquals(listOf(hoy, hoy.minusDays(1)), grupos.map { it.fecha })
        assertEquals(4_000, grupos[0].subtotal)
        assertEquals(-2_000, grupos[1].subtotal)
    }

    @Test
    fun `porcentajes por categoría suman cien`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 1, hoy, "gasto_comida"),
            mov(TipoMovimiento.GASTO, 1, hoy, "gasto_transporte"),
            mov(TipoMovimiento.GASTO, 1, hoy, "gasto_ocio"),
            mov(TipoMovimiento.INGRESO, 500, hoy),
        )
        val resultado = CalculosMovimientos.porCategoria(lista, TipoMovimiento.GASTO)
        assertEquals(3, resultado.size)
        assertEquals(100, resultado.sumOf { it.porcentaje })
        assertTrue(CalculosMovimientos.porCategoria(emptyList(), TipoMovimiento.GASTO).isEmpty())
    }

    @Test
    fun `proporción por categoría es la parte exacta del total`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 300_00, hoy, "gasto_comida"),
            mov(TipoMovimiento.GASTO, 100_00, hoy, "gasto_transporte"),
        )
        val resultado = CalculosMovimientos.porCategoria(lista, TipoMovimiento.GASTO)
        assertEquals(0.75f, resultado[0].proporcion, 0.0001f)
        assertEquals(0.25f, resultado[1].proporcion, 0.0001f)
    }

    @Test
    fun `porCategoria ordena de mayor a menor`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 100, hoy, "gasto_comida"),
            mov(TipoMovimiento.GASTO, 300, hoy, "gasto_vivienda"),
        )
        val resultado = CalculosMovimientos.porCategoria(lista, TipoMovimiento.GASTO)
        assertEquals(listOf("gasto_vivienda", "gasto_comida"), resultado.map { it.categoriaId })
        assertEquals(listOf(75, 25), resultado.map { it.porcentaje })
    }

    @Test
    fun `compara gastos contra el periodo anterior`() {
        val actual = listOf(mov(TipoMovimiento.GASTO, 50_000, hoy))
        val anterior = listOf(mov(TipoMovimiento.GASTO, 20_000, hoy.minusMonths(1)))
        assertEquals(ComparacionGastos.Mas(30_000), CalculosMovimientos.compararGastos(actual, anterior))
        assertEquals(ComparacionGastos.Menos(30_000), CalculosMovimientos.compararGastos(anterior, actual))
        assertEquals(ComparacionGastos.SinDatosAnteriores, CalculosMovimientos.compararGastos(actual, emptyList()))
    }

    @Test
    fun `busca sin acentos ni mayúsculas`() {
        val m = mov(TipoMovimiento.INGRESO, 100, hoy, nota = "Nómina semanal")
        assertTrue(CalculosMovimientos.coincide(m, "Nómina", "nomina"))
        assertTrue(CalculosMovimientos.coincide(m, "Comida", "SEMANAL"))
        assertTrue(CalculosMovimientos.coincide(m, "Comida", "  "))
        assertFalse(CalculosMovimientos.coincide(m, "Comida", "renta"))
    }

    @Test
    fun `siguiente llega hasta el movimiento más futuro`() {
        val actual = Periodo.que(TipoPeriodo.MES, hoy)
        val futuro = mov(TipoMovimiento.GASTO, 100, LocalDate.of(2027, 2, 3))
        assertEquals(
            Periodo.que(TipoPeriodo.MES, LocalDate.of(2027, 2, 1)),
            CalculosMovimientos.ultimoPeriodoNavegable(listOf(futuro), actual),
        )
        assertEquals(actual, CalculosMovimientos.ultimoPeriodoNavegable(emptyList(), actual))
    }
}
