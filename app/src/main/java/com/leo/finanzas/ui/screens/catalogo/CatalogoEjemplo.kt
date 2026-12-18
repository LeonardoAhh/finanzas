package com.leo.finanzas.ui.screens.catalogo

import androidx.annotation.StringRes
import com.leo.finanzas.R
import com.leo.finanzas.data.CategoriasBase
import com.leo.finanzas.domain.model.Categoria
import com.leo.finanzas.domain.model.TipoMovimiento

/**
 * TEMPORAL: datos de ejemplo solo para el catálogo de componentes. No son movimientos reales y
 * no se guardan. Se borra junto con el catálogo.
 */
internal data class MovimientoEjemplo(
    @param:StringRes val nota: Int,
    val categoria: Categoria,
    val montoCentavos: Long,
    @param:StringRes val diaCorto: Int,
    @param:StringRes val fechaLarga: Int,
) {
    val tipo: TipoMovimiento get() = categoria.tipo
}

internal val movimientosEjemplo: List<MovimientoEjemplo> = listOf(
    MovimientoEjemplo(
        nota = R.string.ejemplo_nota_super,
        categoria = requireNotNull(CategoriasBase.porId("gasto_comida")),
        montoCentavos = 45_000,
        diaCorto = R.string.ejemplo_hoy,
        fechaLarga = R.string.ejemplo_fecha_hoy,
    ),
    MovimientoEjemplo(
        nota = R.string.ejemplo_nota_nomina,
        categoria = requireNotNull(CategoriasBase.porId("ingreso_nomina")),
        montoCentavos = 850_000,
        diaCorto = R.string.ejemplo_ayer,
        fechaLarga = R.string.ejemplo_fecha_ayer,
    ),
)

/** Saldo de ejemplo: ingresos menos gastos de la lista de arriba. */
internal val saldoEjemplo: Long = movimientosEjemplo.sumOf {
    if (it.tipo == TipoMovimiento.INGRESO) it.montoCentavos else -it.montoCentavos
}
