package com.leo.finanzas.domain.model

/**
 * Categoría de un movimiento.
 *
 * @property id identificador estable, por ejemplo "gasto_comida".
 * @property tipo tipo de movimiento al que pertenece.
 * @property nombreRes id del recurso de string con el nombre visible.
 * @property iconoRes id del recurso drawable con su icono de Material Symbols Rounded.
 * @property tono tono suave de su icono y de su barra en el Detalle del periodo.
 */
data class Categoria(
    val id: String,
    val tipo: TipoMovimiento,
    val nombreRes: Int,
    val iconoRes: Int,
    val tono: TonoCategoria = TonoCategoria.PIZARRA,
)
