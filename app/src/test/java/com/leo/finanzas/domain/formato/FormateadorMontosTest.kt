package com.leo.finanzas.domain.formato

import org.junit.Assert.assertEquals
import org.junit.Test

class FormateadorMontosTest {

    // Formato visible

    @Test
    fun ingresoLlevaSignoMasAntesDelSimbolo() {
        val monto = FormateadorMontos.formatear(25_000, TipoMonto.INGRESO)
        assertEquals("+$250.00", monto.texto)
        assertEquals(SignoMonto.POSITIVO, monto.signo)
    }

    @Test
    fun gastoLlevaSignoMenosAntesDelSimbolo() {
        val monto = FormateadorMontos.formatear(25_000, TipoMonto.GASTO)
        assertEquals("-$250.00", monto.texto)
        assertEquals(SignoMonto.NEGATIVO, monto.signo)
    }

    @Test
    fun saldoPositivoNoLlevaSigno() {
        val monto = FormateadorMontos.formatear(123_450, TipoMonto.SALDO)
        assertEquals("$1,234.50", monto.texto)
        assertEquals(SignoMonto.NINGUNO, monto.signo)
    }

    @Test
    fun saldoNegativoLlevaSignoMenos() {
        val monto = FormateadorMontos.formatear(-120_050, TipoMonto.SALDO)
        assertEquals("-$1,200.50", monto.texto)
        assertEquals(SignoMonto.NEGATIVO, monto.signo)
    }

    @Test
    fun ceroSeMuestraSinSignoEnCualquierTipo() {
        TipoMonto.entries.forEach { tipo ->
            val monto = FormateadorMontos.formatear(0, tipo)
            assertEquals("$0.00", monto.texto)
            assertEquals(SignoMonto.NINGUNO, monto.signo)
        }
    }

    @Test
    fun siempreDosDecimales() {
        assertEquals("$0.05", FormateadorMontos.formatear(5, TipoMonto.SALDO).texto)
        assertEquals("$1.50", FormateadorMontos.formatear(150, TipoMonto.SALDO).texto)
        assertEquals("$10.00", FormateadorMontos.formatear(1_000, TipoMonto.SALDO).texto)
    }

    @Test
    fun agrupaMilesConComa() {
        assertEquals("$999.99", FormateadorMontos.formatear(99_999, TipoMonto.SALDO).texto)
        assertEquals("$1,000.00", FormateadorMontos.formatear(100_000, TipoMonto.SALDO).texto)
        assertEquals("$1,234,567.89", FormateadorMontos.formatear(123_456_789, TipoMonto.SALDO).texto)
        assertEquals("$999,999,999.99", FormateadorMontos.formatear(99_999_999_999, TipoMonto.SALDO).texto)
    }

    @Test(expected = IllegalArgumentException::class)
    fun gastoNegativoNoSeAcepta() {
        FormateadorMontos.formatear(-100, TipoMonto.GASTO)
    }

    // Partes para la frase de lectores de pantalla

    @Test
    fun partesDeLaFraseSaldoNegativo() {
        val monto = FormateadorMontos.formatear(-120_050, TipoMonto.SALDO)
        assertEquals(1_200L, monto.pesos)
        assertEquals("1,200", monto.pesosAgrupados)
        assertEquals(50, monto.centavos)
    }

    @Test
    fun partesDeLaFraseSoloCentavos() {
        val monto = FormateadorMontos.formatear(50, TipoMonto.GASTO)
        assertEquals(0L, monto.pesos)
        assertEquals(50, monto.centavos)
    }

    // Texto del campo al perder el foco

    @Test
    fun formatoParaCampoSinSimboloNiSigno() {
        assertEquals("1,234.50", FormateadorMontos.formatearParaCampo(123_450))
        assertEquals("0.05", FormateadorMontos.formatearParaCampo(5))
    }

    @Test
    fun loQueEscribeElCampoSeVuelveALeerIgual() {
        listOf(1L, 99L, 100L, 123_450L, 100_000_000L, 99_999_999_999L).forEach { centavos ->
            val texto = FormateadorMontos.formatearParaCampo(centavos)
            assertEquals(ResultadoMonto.Valido(centavos), FormateadorMontos.parsear(texto))
        }
    }

    // Captura

    @Test
    fun aceptaPuntoOComaComoDecimal() {
        assertEquals(ResultadoMonto.Valido(1_250), FormateadorMontos.parsear("12.5"))
        assertEquals(ResultadoMonto.Valido(1_250), FormateadorMontos.parsear("12,5"))
        assertEquals(ResultadoMonto.Valido(1_255), FormateadorMontos.parsear("12,55"))
        assertEquals(ResultadoMonto.Valido(1_200), FormateadorMontos.parsear("12."))
        assertEquals(ResultadoMonto.Valido(50), FormateadorMontos.parsear(".5"))
    }

    @Test
    fun entendeComasDeMiles() {
        assertEquals(ResultadoMonto.Valido(123_400), FormateadorMontos.parsear("1,234"))
        assertEquals(ResultadoMonto.Valido(123_450), FormateadorMontos.parsear("1,234.50"))
        assertEquals(ResultadoMonto.Valido(123_450), FormateadorMontos.parsear("1,234,5"))
        assertEquals(ResultadoMonto.Valido(123_456_700), FormateadorMontos.parsear("1,234,567"))
    }

    @Test
    fun ignoraEspaciosYSimboloAlInicio() {
        assertEquals(ResultadoMonto.Valido(45_000), FormateadorMontos.parsear("  $450 "))
    }

    @Test
    fun vacioSeDistingueDeInvalido() {
        assertEquals(ResultadoMonto.Vacio, FormateadorMontos.parsear(""))
        assertEquals(ResultadoMonto.Vacio, FormateadorMontos.parsear("   "))
        assertEquals(ResultadoMonto.Invalido, FormateadorMontos.parsear("."))
        assertEquals(ResultadoMonto.Invalido, FormateadorMontos.parsear(","))
    }

    @Test
    fun rechazaLetrasSignosYSeparadoresSinSentido() {
        listOf("12a", "-50", "+50", "1 000", "1.2.3", "1.234,5", "12,34.5", "١٢").forEach {
            assertEquals("Entrada: $it", ResultadoMonto.Invalido, FormateadorMontos.parsear(it))
        }
    }

    @Test
    fun maximoDosDecimales() {
        assertEquals(ResultadoMonto.DemasiadosDecimales, FormateadorMontos.parsear("1.234"))
        assertEquals(ResultadoMonto.DemasiadosDecimales, FormateadorMontos.parsear("1,2345"))
        assertEquals(ResultadoMonto.DemasiadosDecimales, FormateadorMontos.parsear("1234,567"))
    }

    @Test
    fun ceroNoSeAcepta() {
        assertEquals(ResultadoMonto.Cero, FormateadorMontos.parsear("0"))
        assertEquals(ResultadoMonto.Cero, FormateadorMontos.parsear("0.00"))
        assertEquals(ResultadoMonto.Cero, FormateadorMontos.parsear("000,0"))
    }

    @Test
    fun respetaElMontoMaximo() {
        assertEquals(ResultadoMonto.Valido(99_999_999_999), FormateadorMontos.parsear("999,999,999.99"))
        assertEquals(ResultadoMonto.ExcedeMaximo, FormateadorMontos.parsear("1000000000"))
        assertEquals(ResultadoMonto.ExcedeMaximo, FormateadorMontos.parsear("99999999999999999999999"))
        assertEquals(ResultadoMonto.Valido(500), FormateadorMontos.parsear("0005"))
    }
}
