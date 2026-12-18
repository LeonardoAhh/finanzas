package com.leo.finanzas.data

import android.content.Context
import com.leo.finanzas.data.ejemplo.MovimientosEjemplo
import com.leo.finanzas.domain.periodo.Reloj

/** Dependencias de la app, creadas una sola vez. Sin librería de inyección: no hace falta aún. */
class Contenedor(context: Context) {
    val reloj = Reloj()
    // EJEMPLO: la memoria arranca con movimientos de ejemplo hasta que exista la base local.
    val movimientos: MovimientosRepository = MovimientosEnMemoria(MovimientosEjemplo.crear(reloj.hoy()))
    val tema = PreferenciasTema(context.applicationContext)
    val periodoActivo = PeriodoActivo(reloj)
    val filtros = FiltrosMovimientos()
    val ultimaCategoria = UltimaCategoria()
}
