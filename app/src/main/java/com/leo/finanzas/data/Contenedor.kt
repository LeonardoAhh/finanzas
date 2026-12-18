package com.leo.finanzas.data

import android.content.Context
import com.leo.finanzas.domain.periodo.Reloj

/** Dependencias de la app, creadas una sola vez. Sin librería de inyección: no hace falta aún. */
class Contenedor(context: Context) {
    private val app = context.applicationContext
    val reloj = Reloj()

    // Los movimientos viven en la base local del teléfono. Los de ejemplo ya no se cargan:
    // la app arranca vacía y solo muestra lo que Leo registre.
    val movimientos: MovimientosRepository = MovimientosLocales(BaseLocal(app))
    val tema = PreferenciasTema(app)
    val privacidad = PreferenciasPrivacidad(app)
    val periodoActivo = PeriodoActivo(reloj)
    val filtros = FiltrosMovimientos()
    val ultimaCategoria = UltimaCategoria(app)
}
