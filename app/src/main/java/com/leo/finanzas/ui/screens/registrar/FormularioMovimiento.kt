package com.leo.finanzas.ui.screens.registrar

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.leo.finanzas.data.Contenedor
import com.leo.finanzas.domain.formato.FormateadorMontos
import com.leo.finanzas.domain.formato.ResultadoMonto
import com.leo.finanzas.domain.model.Movimiento
import com.leo.finanzas.domain.model.TipoMovimiento
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * Borrador del formulario de registrar o editar. Vive a nivel de app para que una rotación no
 * borre lo escrito. Valida con domain y guarda por el repositorio.
 */
@Stable
class FormularioMovimiento(
    private val contenedor: Contenedor,
    private val alcance: CoroutineScope,
) {
    /** El movimiento que se edita, o null si es uno nuevo. */
    var editando by mutableStateOf<Movimiento?>(null)
        private set
    var tipo by mutableStateOf(TipoMovimiento.GASTO)
        private set
    var montoTexto by mutableStateOf("")
        private set
    var fecha by mutableStateOf(LocalDate.MIN)
        private set
    var nota by mutableStateOf("")
        private set

    /** Error del monto al intentar guardar; se limpia al volver a escribir. */
    var errorMonto by mutableStateOf<ResultadoMonto?>(null)
        private set
    var errorAlGuardar by mutableStateOf(false)
        private set
    var guardando by mutableStateOf(false)
        private set

    /** Sube cada vez que el campo de monto debe recibir el foco por un error. */
    var pedidosDeFoco by mutableIntStateOf(0)
        private set

    var preguntandoDescartar by mutableStateOf(false)

    /** Cada tipo recuerda su categoría, para que ir y volver entre Gasto e Ingreso no la pierda. */
    private val categoriaPorTipo = mutableStateMapOf<TipoMovimiento, String>()
    private var montoOriginal = ""
    private var notaOriginal = ""
    private var categoriaOriginal = ""
    private var fechaOriginal = LocalDate.MIN
    private var tipoOriginal = TipoMovimiento.GASTO

    val categoriaId: String
        get() = categoriaPorTipo[tipo] ?: contenedor.ultimaCategoria.de(tipo)

    val esEdicion: Boolean get() = editando != null

    /** Nuevo: hay cambios si ya se escribió algo. Edición: si algo difiere del original. */
    val hayCambios: Boolean
        get() = if (editando == null) {
            montoTexto.isNotBlank() || nota.isNotBlank()
        } else {
            montoTexto.trim() != montoOriginal || nota.trim() != notaOriginal ||
                categoriaId != categoriaOriginal || fecha != fechaOriginal || tipo != tipoOriginal
        }

    fun abrirNuevo(tipoInicial: TipoMovimiento, hoy: LocalDate) {
        limpiar()
        editando = null
        tipo = tipoInicial
        fecha = hoy
        guardarOriginal()
    }

    /** Pasa del registro rápido al formulario completo sin perder tipo, monto ni categoría. */
    fun abrirDesdeRapido(tipoInicial: TipoMovimiento, centavos: Long, categoria: String, hoy: LocalDate) {
        abrirNuevo(tipoInicial, hoy)
        categoriaPorTipo[tipoInicial] = categoria
        if (centavos > 0) montoTexto = FormateadorMontos.formatearParaCampo(centavos)
    }

    fun abrirEdicion(movimiento: Movimiento) {
        limpiar()
        editando = movimiento
        tipo = movimiento.tipo
        categoriaPorTipo[movimiento.tipo] = movimiento.categoriaId
        montoTexto = FormateadorMontos.formatearParaCampo(movimiento.montoCentavos)
        fecha = movimiento.fecha
        nota = movimiento.nota.orEmpty()
        guardarOriginal()
    }

    fun cambiarTipo(nuevo: TipoMovimiento) {
        tipo = nuevo
    }

    fun cambiarMonto(texto: String) {
        montoTexto = texto
        errorMonto = null
        errorAlGuardar = false
    }

    fun elegirCategoria(id: String) {
        categoriaPorTipo[tipo] = id
    }

    fun cambiarFecha(nueva: LocalDate) {
        fecha = nueva
    }

    fun cambiarNota(texto: String) {
        nota = texto.take(Movimiento.NOTA_MAXIMA_CARACTERES)
    }

    /**
     * Valida todo junto y guarda. Un segundo toque mientras guarda no hace nada, así que no duplica.
     * [alGuardar] recibe el movimiento y si era nuevo.
     */
    fun guardar(alGuardar: (Movimiento, Boolean) -> Unit) {
        if (guardando) return
        val resultado = FormateadorMontos.parsear(montoTexto)
        if (resultado !is ResultadoMonto.Valido) {
            errorMonto = resultado
            pedidosDeFoco++
            return
        }
        val ahora = contenedor.reloj.ahora()
        val anterior = editando
        val creado = anterior?.creadoEn ?: ahora
        val movimiento = Movimiento(
            id = anterior?.id ?: UUID.randomUUID(),
            tipo = tipo,
            montoCentavos = resultado.centavos,
            categoriaId = categoriaId,
            fecha = fecha,
            nota = nota.trim().ifBlank { null },
            creadoEn = creado,
            actualizadoEn = if (ahora.isBefore(creado)) creado else ahora,
        )
        guardando = true
        errorAlGuardar = false
        alcance.launch {
            try {
                contenedor.movimientos.guardar(movimiento)
                contenedor.ultimaCategoria.recordar(movimiento.tipo, movimiento.categoriaId)
                alGuardar(movimiento, anterior == null)
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (error: Exception) {
                errorAlGuardar = true
            } finally {
                guardando = false
            }
        }
    }

    private fun limpiar() {
        categoriaPorTipo.clear()
        montoTexto = ""
        nota = ""
        errorMonto = null
        errorAlGuardar = false
        guardando = false
        preguntandoDescartar = false
    }

    private fun guardarOriginal() {
        montoOriginal = montoTexto.trim()
        notaOriginal = nota.trim()
        categoriaOriginal = categoriaId
        fechaOriginal = fecha
        tipoOriginal = tipo
    }
}
