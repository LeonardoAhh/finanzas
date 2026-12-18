package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Movimientos guardados en el teléfono. La lista en memoria es un espejo de la base: cada cambio
 * se escribe primero en la base y solo si sale bien se refleja en pantalla.
 *
 * La lectura inicial es una sola consulta al abrir la app, mientras se ve la pantalla de inicio.
 */
class MovimientosLocales(private val base: BaseLocal) : MovimientosRepository {

    private val estado = MutableStateFlow(base.leerTodos().mapNotNull { it.aMovimiento() })
    override val movimientos: StateFlow<List<Movimiento>> = estado.asStateFlow()

    /** Escrituras en fila, para que un guardar y un deshacer seguidos no se crucen. */
    private val candado = Mutex()

    override suspend fun guardar(movimiento: Movimiento) = candado.withLock {
        withContext(Dispatchers.IO) { base.guardar(FilaMovimiento.de(movimiento)) }
        estado.update { lista ->
            if (lista.any { it.id == movimiento.id }) {
                lista.map { if (it.id == movimiento.id) movimiento else it }
            } else {
                lista + movimiento
            }
        }
    }

    override suspend fun borrar(id: UUID): Movimiento? = candado.withLock {
        val existente = estado.value.firstOrNull { it.id == id } ?: return@withLock null
        withContext(Dispatchers.IO) { base.borrar(id.toString()) }
        estado.update { lista -> lista.filterNot { it.id == id } }
        existente
    }

    override suspend fun borrarTodos() = candado.withLock {
        withContext(Dispatchers.IO) { base.borrarTodos() }
        estado.value = emptyList()
    }
}
