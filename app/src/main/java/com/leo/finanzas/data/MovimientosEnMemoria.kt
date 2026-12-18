package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/** Movimientos solo en memoria: se pierden si Android cierra la app. */
class MovimientosEnMemoria(iniciales: List<Movimiento> = emptyList()) : MovimientosRepository {

    private val estado = MutableStateFlow(iniciales)
    override val movimientos: StateFlow<List<Movimiento>> = estado.asStateFlow()

    override suspend fun guardar(movimiento: Movimiento) {
        estado.update { lista ->
            if (lista.any { it.id == movimiento.id }) {
                lista.map { if (it.id == movimiento.id) movimiento else it }
            } else {
                lista + movimiento
            }
        }
    }

    override suspend fun borrar(id: UUID): Movimiento? {
        var borrado: Movimiento? = null
        estado.update { lista ->
            borrado = lista.firstOrNull { it.id == id }
            lista.filterNot { it.id == id }
        }
        return borrado
    }

    override suspend fun borrarTodos() {
        estado.value = emptyList()
    }
}
