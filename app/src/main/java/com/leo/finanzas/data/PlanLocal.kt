package com.leo.finanzas.data

import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.plan.Meta
import com.leo.finanzas.domain.plan.MovimientoFijo
import com.leo.finanzas.domain.plan.Presupuesto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Presupuestos, movimientos fijos y metas, guardados en la misma base del teléfono. Igual que con
 * los movimientos: primero se escribe en la base y solo si sale bien se refleja en pantalla.
 */
class PlanLocal(private val base: BaseLocal) {

    private val estadoPresupuestos = MutableStateFlow(
        base.leerPresupuestos().mapNotNull { (id, tope) -> runCatching { Presupuesto(id, tope) }.getOrNull() },
    )
    val presupuestos: StateFlow<List<Presupuesto>> = estadoPresupuestos.asStateFlow()

    private val estadoFijos = MutableStateFlow(base.leerFijos().mapNotNull { it.aFijo() })
    val fijos: StateFlow<List<MovimientoFijo>> = estadoFijos.asStateFlow()

    private val estadoMetas = MutableStateFlow(base.leerMetas().mapNotNull { it.aMeta() })
    val metas: StateFlow<List<Meta>> = estadoMetas.asStateFlow()

    private val candado = Mutex()

    suspend fun guardarPresupuesto(presupuesto: Presupuesto) = candado.withLock {
        withContext(Dispatchers.IO) { base.guardarPresupuesto(presupuesto.categoriaId, presupuesto.topeCentavos) }
        estadoPresupuestos.update { lista -> lista.filterNot { it.categoriaId == presupuesto.categoriaId } + presupuesto }
    }

    suspend fun quitarPresupuesto(categoriaId: String) = candado.withLock {
        withContext(Dispatchers.IO) { base.borrarPresupuesto(categoriaId) }
        estadoPresupuestos.update { lista -> lista.filterNot { it.categoriaId == categoriaId } }
    }

    suspend fun guardarFijo(fijo: MovimientoFijo) = candado.withLock {
        withContext(Dispatchers.IO) { base.guardarFijo(FilaFijo.de(fijo)) }
        estadoFijos.update { lista -> reemplazar(lista, fijo) { it.id } }
    }

    suspend fun borrarFijo(id: UUID): MovimientoFijo? = candado.withLock {
        val existente = estadoFijos.value.firstOrNull { it.id == id } ?: return@withLock null
        withContext(Dispatchers.IO) { base.borrarFijo(id.toString()) }
        estadoFijos.update { lista -> lista.filterNot { it.id == id } }
        existente
    }

    suspend fun guardarMeta(meta: Meta) = candado.withLock {
        withContext(Dispatchers.IO) { base.guardarMeta(FilaMeta.de(meta)) }
        estadoMetas.update { lista -> reemplazar(lista, meta) { it.id } }
    }

    suspend fun borrarMeta(id: UUID): Meta? = candado.withLock {
        val existente = estadoMetas.value.firstOrNull { it.id == id } ?: return@withLock null
        withContext(Dispatchers.IO) { base.borrarMeta(id.toString()) }
        estadoMetas.update { lista -> lista.filterNot { it.id == id } }
        existente
    }

    suspend fun borrarTodo() = candado.withLock {
        withContext(Dispatchers.IO) { base.borrarTodoElPlan() }
        estadoPresupuestos.value = emptyList()
        estadoFijos.value = emptyList()
        estadoMetas.value = emptyList()
    }

    /**
     * Anota los movimientos fijos que ya tocaron hasta [hoy]. Se llama al abrir la app y al volver a
     * ella, así que funciona sin internet ni tareas en segundo plano. Devuelve lo que se anotó.
     */
    suspend fun anotarPendientes(
        hoy: LocalDate,
        ahora: Instant,
        movimientos: MovimientosRepository,
    ): List<Movimiento> {
        val anotados = mutableListOf<Movimiento>()
        for (fijo in fijos.value) {
            val pendientes = fijo.pendientes(hoy)
            if (pendientes.isEmpty()) continue
            for (n in pendientes) {
                val movimiento = fijo.movimiento(n, ahora)
                movimientos.guardar(movimiento)
                anotados += movimiento
            }
            guardarFijo(fijo.copy(anotadas = pendientes.last() + 1))
        }
        return anotados
    }

    private fun <T, K> reemplazar(lista: List<T>, nuevo: T, clave: (T) -> K): List<T> =
        if (lista.any { clave(it) == clave(nuevo) }) {
            lista.map { if (clave(it) == clave(nuevo)) nuevo else it }
        } else {
            lista + nuevo
        }
}
