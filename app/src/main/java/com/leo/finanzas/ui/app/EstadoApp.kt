package com.leo.finanzas.ui.app

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.leo.finanzas.data.Contenedor
import com.leo.finanzas.ui.components.AppSnackbarState
import com.leo.finanzas.ui.screens.registrar.FormularioMovimiento
import kotlinx.coroutines.MainScope
import java.util.UUID

/** Destinos de la navegación inferior, en su orden. */
enum class Pestana { INICIO, MOVIMIENTOS, AJUSTES }

/** Pantallas de detalle: entran desde la derecha, sobre la pestaña, sin navegación inferior. */
sealed interface Detalle {
    data object Periodo : Detalle
    data class Movimiento(val id: UUID) : Detalle
}

/** Hojas inferiores que puede abrir la app. Una a la vez. */
enum class Hoja { ELEGIR_TIPO, FORMULARIO, TEMA }

/**
 * Navegación propia y tipada: una pestaña activa y una pila de detalles encima.
 * Vive a nivel de app, así que sobrevive la rotación sin librerías extra.
 */
@Stable
class Navegacion {
    var pestana by mutableStateOf(Pestana.INICIO)
        private set

    private val pila = mutableStateListOf<Detalle>()

    val detalle: Detalle? get() = pila.lastOrNull()

    /** Cuántos detalles hay encima de la pestaña. Decide hacia dónde se desliza la transición. */
    val profundidad: Int get() = pila.size

    fun irA(destino: Pestana) {
        pila.clear()
        pestana = destino
    }

    fun abrir(destino: Detalle) {
        pila.add(destino)
    }

    /** Volver cierra el detalle de arriba; en otra pestaña regresa a Inicio. False si ya no hay a dónde. */
    fun volver(): Boolean = when {
        pila.isNotEmpty() -> {
            pila.removeAt(pila.lastIndex)
            true
        }
        pestana != Pestana.INICIO -> {
            pestana = Pestana.INICIO
            true
        }
        else -> false
    }
}

/** Estado de la interfaz que comparten todas las pantallas: navegación, hojas, formulario y avisos. */
@Stable
class EstadoApp(val contenedor: Contenedor) {
    /** Para guardar y borrar sin depender de una pantalla que pueda desaparecer al rotar. */
    val alcance = MainScope()
    val navegacion = Navegacion()
    val formulario = FormularioMovimiento(contenedor, alcance)
    val avisos = AppSnackbarState()

    var hoja by mutableStateOf<Hoja?>(null)
        private set

    /**
     * true mientras la app pide huella, rostro o PIN. Arranca bloqueada si Leo activó el bloqueo,
     * y vuelve a bloquearse cada vez que la app pasa a segundo plano.
     */
    var bloqueada by mutableStateOf(contenedor.privacidad.privacidad.value.bloqueo)
        private set

    /** Al volver a la app se pide el desbloqueo una sola vez; si se cancela, queda el botón. */
    private var pedirAlVolver = bloqueada

    fun bloquear() {
        if (!contenedor.privacidad.privacidad.value.bloqueo) return
        bloqueada = true
        pedirAlVolver = true
    }

    fun desbloquear() {
        bloqueada = false
        pedirAlVolver = false
    }

    /** true una sola vez después de bloquear: el diálogo se abre solo al volver, no en bucle. */
    fun tomarPedidoAlVolver(): Boolean {
        val pedir = pedirAlVolver && bloqueada
        pedirAlVolver = false
        return pedir
    }

    fun abrirHoja(nueva: Hoja) {
        hoja = nueva
    }

    fun cerrarHoja() {
        hoja = null
    }
}
