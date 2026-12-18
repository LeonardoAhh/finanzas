package com.leo.finanzas.presentacion

import com.leo.finanzas.data.FiltroMovimientos
import com.leo.finanzas.domain.calculo.ComparacionGastos
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class EstadosPantallaTest {

    private var reloj = 0L
    private val hoy = LocalDate.of(2026, 12, 18)
    private val diciembre = Periodo.que(TipoPeriodo.MES, hoy)
    private val nombres = mapOf("gasto_comida" to "Comida", "gasto_transporte" to "Transporte", "ingreso_nomina" to "Nómina")

    private fun mov(
        tipo: TipoMovimiento,
        centavos: Long,
        fecha: LocalDate = hoy,
        categoria: String = if (tipo == TipoMovimiento.GASTO) "gasto_comida" else "ingreso_nomina",
        nota: String? = null,
    ): Movimiento {
        val creado = Instant.ofEpochSecond(reloj++)
        return Movimiento(UUID.randomUUID(), tipo, centavos, categoria, fecha, nota, creado, creado)
    }

    @Test
    fun `inicio trae totales del periodo y maximo 5 recientes`() {
        val lista = List(7) { mov(TipoMovimiento.GASTO, 1_000) } +
            mov(TipoMovimiento.INGRESO, 50_000) +
            mov(TipoMovimiento.GASTO, 99_999, fecha = hoy.minusMonths(1))
        val ui = InicioUi.de(lista, diciembre, hoy)
        assertEquals(50_000, ui.totales.ingresos)
        assertEquals(7_000, ui.totales.gastos)
        assertEquals(5, ui.recientes.size)
        assertFalse(ui.vacio)
        assertEquals("Diciembre 2026", ui.periodo.nombre)
        assertTrue(ui.periodo.esActual)
        assertFalse(ui.periodo.siguienteHabilitado)
    }

    @Test
    fun `siguiente se habilita si hay un movimiento con fecha futura`() {
        val lista = listOf(mov(TipoMovimiento.GASTO, 1_000, fecha = LocalDate.of(2027, 2, 3)))
        val ui = PeriodoUi.de(diciembre, lista, hoy)
        assertTrue(ui.siguienteHabilitado)
        assertFalse(PeriodoUi.de(Periodo.que(TipoPeriodo.MES, LocalDate.of(2027, 2, 1)), lista, hoy).siguienteHabilitado)
    }

    @Test
    fun `filtro por tipo y busqueda sin acentos`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 45_000, nota = "Súper"),
            mov(TipoMovimiento.GASTO, 1_200, categoria = "gasto_transporte"),
            mov(TipoMovimiento.INGRESO, 850_000),
        )
        val gastos = MovimientosUi.de(lista, diciembre, FiltroMovimientos(tipo = TipoMovimiento.GASTO), hoy, nombres::getValue)
        assertEquals(2, gastos.cantidad)
        assertEquals(46_200, gastos.total)
        assertNull(gastos.vacio)

        val busqueda = MovimientosUi.de(lista, diciembre, FiltroMovimientos(busqueda = "super"), hoy, nombres::getValue)
        assertEquals(1, busqueda.cantidad)
        assertEquals(-45_000, busqueda.total)

        val porCategoria = MovimientosUi.de(lista, diciembre, FiltroMovimientos(busqueda = "transporte"), hoy, nombres::getValue)
        assertEquals(1, porCategoria.cantidad)

        val todos = MovimientosUi.de(lista, diciembre, FiltroMovimientos(), hoy, nombres::getValue)
        assertEquals(850_000 - 46_200, todos.total)
    }

    @Test
    fun `cada vacio dice por que`() {
        assertEquals(
            VacioLista.SIN_DATOS,
            MovimientosUi.de(emptyList(), diciembre, FiltroMovimientos(), hoy, nombres::getValue).vacio,
        )
        val soloNoviembre = listOf(mov(TipoMovimiento.GASTO, 1_000, fecha = hoy.minusMonths(1)))
        assertEquals(
            VacioLista.SIN_DATOS_EN_PERIODO,
            MovimientosUi.de(soloNoviembre, diciembre, FiltroMovimientos(), hoy, nombres::getValue).vacio,
        )
        val soloGasto = listOf(mov(TipoMovimiento.GASTO, 1_000))
        assertEquals(
            VacioLista.SIN_COINCIDENCIAS,
            MovimientosUi.de(soloGasto, diciembre, FiltroMovimientos(tipo = TipoMovimiento.INGRESO), hoy, nombres::getValue).vacio,
        )
    }

    @Test
    fun `detalle del periodo compara contra el anterior`() {
        val lista = listOf(
            mov(TipoMovimiento.GASTO, 40_000),
            mov(TipoMovimiento.GASTO, 10_000, categoria = "gasto_transporte"),
            mov(TipoMovimiento.GASTO, 20_000, fecha = hoy.minusMonths(1)),
            mov(TipoMovimiento.INGRESO, 100_000),
        )
        val ui = DetallePeriodoUi.de(lista, diciembre, hoy)
        assertEquals(ComparacionGastos.Mas(30_000), ui.comparacion)
        assertEquals(listOf("gasto_comida", "gasto_transporte"), ui.gastos.map { it.categoriaId })
        assertEquals(listOf(80, 20), ui.gastos.map { it.porcentaje })
        assertEquals(1, ui.ingresos.size)
        assertEquals(LocalDate.of(2026, 11, 1), ui.anterior.inicio)
        assertFalse(ui.vacio)
    }
}
