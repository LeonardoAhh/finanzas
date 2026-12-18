package com.leo.finanzas.ui.screens.registrar

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.leo.finanzas.data.Contenedor
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import com.leo.finanzas.domain.plan.Frecuente
import com.leo.finanzas.domain.plan.TecladoMonto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * Borrador del registro rápido: tipo, lo tecleado y la categoría. Vive a nivel de app para que
 * una rotación no lo borre. Guarda con la fecha de hoy y sin nota; para más, está el formulario.
 */
@Stable
class RegistroRapido(
    private val contenedor: Contenedor,
    private val alcance: CoroutineScope,
) {
    var tipo by mutableStateOf(TipoMovimiento.GASTO)
        private set
    var texto by mutableStateOf("")
        private set
    var guardando by mutableStateOf(false)
        private set
    var errorAlGuardar by mutableStateOf(false)
        private set

    /** Sube cada vez que se intenta guardar sin monto: el monto se sacude y vibra. */
    var intentosSinMonto by mutableIntStateOf(0)
        private set

    private val categoriaPorTipo = mutableStateMapOf<TipoMovimiento, String>()

    val categoriaId: String
        get() = categoriaPorTipo[tipo] ?: contenedor.ultimaCategoria.de(tipo)

    val centavos: Long get() = TecladoMonto.centavos(texto)

    fun abrir(tipoInicial: TipoMovimiento = TipoMovimiento.GASTO) {
        tipo = tipoInicial
        texto = ""
        categoriaPorTipo.clear()
        guardando = false
        errorAlGuardar = false
    }

    fun cambiarTipo(nuevo: TipoMovimiento) {
        tipo = nuevo
    }

    fun tecla(tecla: Char) {
        texto = TecladoMonto.presionar(texto, tecla)
        errorAlGuardar = false
    }

    fun limpiar() {
        texto = ""
    }

    fun elegirCategoria(id: String) {
        categoriaPorTipo[tipo] = id
    }

    /** Guarda lo tecleado. Sin monto no guarda: avisa con la sacudida. */
    fun guardar(hoy: LocalDate, alGuardar: (Movimiento) -> Unit) {
        val monto = centavos
        if (monto <= 0) {
            intentosSinMonto++
            return
        }
        guardarMovimiento(tipo, monto, categoriaId, null, hoy, alGuardar)
    }

    /** Un toque en un frecuente lo guarda tal cual, con la fecha de hoy. */
    fun guardarFrecuente(frecuente: Frecuente, hoy: LocalDate, alGuardar: (Movimiento) -> Unit) {
        guardarMovimiento(frecuente.tipo, frecuente.montoCentavos, frecuente.categoriaId, frecuente.nota, hoy, alGuardar)
    }

    private fun guardarMovimiento(
        tipoMovimiento: TipoMovimiento,
        monto: Long,
        categoria: String,
        nota: String?,
        hoy: LocalDate,
        alGuardar: (Movimiento) -> Unit,
    ) {
        if (guardando) return
        val ahora = contenedor.reloj.ahora()
        val movimiento = Movimiento(
            id = UUID.randomUUID(),
            tipo = tipoMovimiento,
            montoCentavos = monto.coerceAtMost(Movimiento.MONTO_MAXIMO_CENTAVOS),
            categoriaId = categoria,
            fecha = hoy,
            nota = nota,
            creadoEn = ahora,
            actualizadoEn = ahora,
        )
        guardando = true
        errorAlGuardar = false
        alcance.launch {
            try {
                contenedor.movimientos.guardar(movimiento)
                contenedor.ultimaCategoria.recordar(movimiento.tipo, movimiento.categoriaId)
                alGuardar(movimiento)
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (error: Exception) {
                errorAlGuardar = true
            } finally {
                guardando = false
            }
        }
    }
}
