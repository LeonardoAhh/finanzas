package com.leo.finanzas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class MovimientoTest {

    private val ahora = Instant.parse("2026-12-18T18:00:00Z")

    private fun movimiento(
        montoCentavos: Long = 45_000,
        nota: String? = null,
        actualizadoEn: Instant = ahora,
    ) = Movimiento(
        id = UUID.randomUUID(),
        tipo = TipoMovimiento.GASTO,
        montoCentavos = montoCentavos,
        categoriaId = "gasto_comida",
        fecha = LocalDate.of(2026, 12, 18),
        nota = nota,
        creadoEn = ahora,
        actualizadoEn = actualizadoEn,
    )

    @Test
    fun movimientoValidoSeCrea() {
        assertEquals(45_000L, movimiento(nota = "Súper").montoCentavos)
    }

    @Test(expected = IllegalArgumentException::class)
    fun montoCeroNoSeAcepta() {
        movimiento(montoCentavos = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun montoNegativoNoSeAcepta() {
        movimiento(montoCentavos = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun montoArribaDelMaximoNoSeAcepta() {
        movimiento(montoCentavos = Movimiento.MONTO_MAXIMO_CENTAVOS + 1)
    }

    @Test
    fun notaDe80CaracteresSeAcepta() {
        movimiento(nota = "a".repeat(Movimiento.NOTA_MAXIMA_CARACTERES))
    }

    @Test(expected = IllegalArgumentException::class)
    fun notaDe81CaracteresNoSeAcepta() {
        movimiento(nota = "a".repeat(Movimiento.NOTA_MAXIMA_CARACTERES + 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun notaEnBlancoNoSeAcepta() {
        movimiento(nota = "  ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun actualizadoNoPuedeSerAnteriorACreado() {
        movimiento(actualizadoEn = ahora.minusSeconds(1))
    }
}
