package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class FilaMovimientoTest {

    private val movimiento = Movimiento(
        id = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7"),
        tipo = TipoMovimiento.GASTO,
        montoCentavos = 18_950,
        categoriaId = "gasto_comida",
        fecha = LocalDate.of(2026, 12, 18),
        nota = "Tacos",
        creadoEn = Instant.parse("2026-12-18T19:30:12.123456789Z"),
        actualizadoEn = Instant.parse("2026-12-18T19:31:00Z"),
    )

    @Test
    fun `ida y vuelta conserva todo, centavos e instantes incluidos`() {
        assertEquals(movimiento, FilaMovimiento.de(movimiento).aMovimiento())
    }

    @Test
    fun `sin nota sigue sin nota`() {
        val sinNota = movimiento.copy(nota = null)
        assertEquals(sinNota, FilaMovimiento.de(sinNota).aMovimiento())
    }

    @Test
    fun `una fila danada se ignora en lugar de tumbar la app`() {
        val fila = FilaMovimiento.de(movimiento)
        assertNull(fila.copy(tipo = "OTRO").aMovimiento())
        assertNull(fila.copy(montoCentavos = 0).aMovimiento())
        assertNull(fila.copy(id = "no-es-uuid").aMovimiento())
    }
}
