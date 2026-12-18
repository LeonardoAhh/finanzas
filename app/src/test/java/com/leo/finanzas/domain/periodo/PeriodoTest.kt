package com.leo.finanzas.domain.periodo

import com.leo.finanzas.domain.formato.FormateadorFechas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PeriodoTest {

    @Test
    fun `la semana va de viernes a jueves`() {
        val semana = Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 18)) // viernes
        assertEquals(LocalDate.of(2026, 12, 18), semana.inicio)
        assertEquals(LocalDate.of(2026, 12, 24), semana.fin)
        val desdeJueves = Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 24))
        assertEquals(semana, desdeJueves)
    }

    @Test
    fun `un jueves pertenece a la semana que empezó el viernes anterior`() {
        val semana = Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 17))
        assertEquals(LocalDate.of(2026, 12, 11), semana.inicio)
        assertEquals(LocalDate.of(2026, 12, 17), semana.fin)
    }

    @Test
    fun `mes y año cubren el calendario completo`() {
        val mes = Periodo.que(TipoPeriodo.MES, LocalDate.of(2028, 2, 10))
        assertEquals(LocalDate.of(2028, 2, 29), mes.fin)
        val anio = Periodo.que(TipoPeriodo.ANIO, LocalDate.of(2026, 6, 1))
        assertEquals(LocalDate.of(2026, 1, 1), anio.inicio)
        assertEquals(LocalDate.of(2026, 12, 31), anio.fin)
    }

    @Test
    fun `anterior y siguiente se mueven un periodo completo`() {
        val mes = Periodo.que(TipoPeriodo.MES, LocalDate.of(2026, 1, 15))
        assertEquals(Periodo.que(TipoPeriodo.MES, LocalDate.of(2025, 12, 1)), mes.anterior())
        assertEquals(Periodo.que(TipoPeriodo.MES, LocalDate.of(2026, 2, 1)), mes.siguiente())
        val semana = Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 18))
        assertEquals(LocalDate.of(2026, 12, 25), semana.siguiente().inicio)
    }

    @Test
    fun `contiene incluye los dos extremos`() {
        val semana = Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 18))
        assertTrue(semana.contiene(LocalDate.of(2026, 12, 18)))
        assertTrue(semana.contiene(LocalDate.of(2026, 12, 24)))
        assertFalse(semana.contiene(LocalDate.of(2026, 12, 25)))
    }

    @Test
    fun `nombres de periodo`() {
        val dic = LocalDate.of(2026, 12, 18)
        assertEquals("18 al 24 dic", FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.SEMANA, dic)))
        assertEquals(
            "1 al 7 ene",
            FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2027, 1, 3))),
        )
        assertEquals(
            "25 al 31 dic",
            FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2026, 12, 26))),
        )
        assertEquals(
            "29 ene al 4 feb",
            FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.SEMANA, LocalDate.of(2027, 2, 1))),
        )
        assertEquals("Diciembre 2026", FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.MES, dic)))
        assertEquals("2026", FormateadorFechas.nombrePeriodo(Periodo.que(TipoPeriodo.ANIO, dic)))
    }

    @Test
    fun `etiquetas de día`() {
        val hoy = LocalDate.of(2026, 12, 18)
        assertEquals(com.leo.finanzas.domain.formato.EtiquetaDia.Hoy, FormateadorFechas.etiquetaDia(hoy, hoy))
        assertEquals(com.leo.finanzas.domain.formato.EtiquetaDia.Ayer, FormateadorFechas.etiquetaDia(hoy.minusDays(1), hoy))
        assertEquals("16 de diciembre", FormateadorFechas.fechaLarga(hoy.minusDays(2), hoy))
        assertEquals("30 de diciembre de 2025", FormateadorFechas.fechaLarga(LocalDate.of(2025, 12, 30), hoy))
    }
}
