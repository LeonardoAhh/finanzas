package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/**
 * Única puerta a los movimientos. Hoy la implementa una fuente en memoria; cuando entre la base
 * local, otra clase la implementa y ninguna pantalla cambia.
 */
interface MovimientosRepository {
    val movimientos: StateFlow<List<Movimiento>>

    /** Agrega el movimiento o reemplaza el que tenga el mismo id. */
    suspend fun guardar(movimiento: Movimiento)

    /** Quita el movimiento y lo devuelve, para poder deshacer. */
    suspend fun borrar(id: UUID): Movimiento?

    suspend fun borrarTodos()
}
