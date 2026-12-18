package com.leo.finanzas.data

import com.leo.finanzas.R
import com.leo.finanzas.domain.model.Categoria
import com.leo.finanzas.domain.model.TipoMovimiento

/**
 * Categorías base de la versión 1 (DESIGN.md, sección de datos). Son fijas: no se crean, editan
 * ni borran desde la app. Los ids son estables porque los movimientos guardados apuntan a ellos.
 */
object CategoriasBase {

    val gastos: List<Categoria> = listOf(
        gasto("gasto_comida", R.string.categoria_comida, R.drawable.ic_restaurant),
        gasto("gasto_transporte", R.string.categoria_transporte, R.drawable.ic_directions_bus),
        gasto("gasto_vivienda", R.string.categoria_vivienda, R.drawable.ic_house),
        gasto("gasto_servicios", R.string.categoria_servicios, R.drawable.ic_bolt),
        gasto("gasto_salud", R.string.categoria_salud, R.drawable.ic_medical_services),
        gasto("gasto_compras", R.string.categoria_compras, R.drawable.ic_shopping_bag),
        gasto("gasto_ocio", R.string.categoria_ocio, R.drawable.ic_sports_esports),
        gasto("gasto_otros", R.string.categoria_otros, R.drawable.ic_more_horiz),
    )

    val ingresos: List<Categoria> = listOf(
        ingreso("ingreso_nomina", R.string.categoria_nomina, R.drawable.ic_payments),
        ingreso("ingreso_negocio", R.string.categoria_negocio, R.drawable.ic_storefront),
        ingreso("ingreso_regalo", R.string.categoria_regalo, R.drawable.ic_redeem),
        ingreso("ingreso_otros", R.string.categoria_otros, R.drawable.ic_more_horiz),
    )

    val todas: List<Categoria> = gastos + ingresos

    fun porTipo(tipo: TipoMovimiento): List<Categoria> =
        if (tipo == TipoMovimiento.GASTO) gastos else ingresos

    fun porId(id: String): Categoria? = todas.firstOrNull { it.id == id }

    private fun gasto(id: String, nombre: Int, icono: Int) =
        Categoria(id, TipoMovimiento.GASTO, nombre, icono)

    private fun ingreso(id: String, nombre: Int, icono: Int) =
        Categoria(id, TipoMovimiento.INGRESO, nombre, icono)
}
