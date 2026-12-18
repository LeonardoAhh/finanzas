package com.leo.finanzas.data

import com.leo.finanzas.domain.model.TipoMovimiento

/** Filtros de la lista de Movimientos. Se conservan al salir y volver. */
data class FiltroMovimientos(
    val tipo: TipoMovimiento? = null,
    val busqueda: String = "",
    val busquedaAbierta: Boolean = false,
) {
    val activo: Boolean get() = tipo != null || busqueda.isNotBlank()
}
