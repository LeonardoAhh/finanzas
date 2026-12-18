package com.leo.finanzas.domain.formato

import com.leo.finanzas.domain.periodo.Periodo
import com.leo.finanzas.domain.periodo.TipoPeriodo
import java.time.LocalDate

/** Cómo se nombra un día en listas: Hoy, Ayer o la fecha completa. */
sealed interface EtiquetaDia {
    data object Hoy : EtiquetaDia
    data object Ayer : EtiquetaDia
    data class Fecha(val texto: String) : EtiquetaDia
}

/**
 * Formateador único de fechas en es-MX. Los nombres de mes viven aquí, y no en el locale del
 * sistema, para que el texto sea igual en todos los teléfonos y en las pruebas.
 */
object FormateadorFechas {

    private val MESES = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )
    private val MESES_CORTOS = listOf(
        "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic",
    )

    fun nombreMes(fecha: LocalDate): String = MESES[fecha.monthValue - 1]

    /** "18 de diciembre", y con año si no es el año de [hoy]: "18 de diciembre de 2025". */
    fun fechaLarga(fecha: LocalDate, hoy: LocalDate): String {
        val base = "${fecha.dayOfMonth} de ${nombreMes(fecha)}"
        return if (fecha.year == hoy.year) base else "$base de ${fecha.year}"
    }

    fun etiquetaDia(fecha: LocalDate, hoy: LocalDate): EtiquetaDia = when (fecha) {
        hoy -> EtiquetaDia.Hoy
        hoy.minusDays(1) -> EtiquetaDia.Ayer
        else -> EtiquetaDia.Fecha(fechaLarga(fecha, hoy))
    }

    /** Semana "18 al 24 dic", "29 dic al 4 ene"; Mes "Diciembre 2026"; Año "2026". */
    fun nombrePeriodo(periodo: Periodo): String = when (periodo.tipo) {
        TipoPeriodo.SEMANA -> {
            val inicio = periodo.inicio
            val fin = periodo.fin
            if (inicio.month == fin.month) {
                "${inicio.dayOfMonth} al ${fin.dayOfMonth} ${MESES_CORTOS[fin.monthValue - 1]}"
            } else {
                "${inicio.dayOfMonth} ${MESES_CORTOS[inicio.monthValue - 1]} al " +
                    "${fin.dayOfMonth} ${MESES_CORTOS[fin.monthValue - 1]}"
            }
        }
        TipoPeriodo.MES -> "${nombreMes(periodo.inicio).replaceFirstChar { it.uppercase() }} ${periodo.inicio.year}"
        TipoPeriodo.ANIO -> periodo.inicio.year.toString()
    }

    /** Nombre corto del periodo para frases: "noviembre", "la semana pasada", "2025". */
    fun nombrePeriodoEnFrase(periodo: Periodo): String = when (periodo.tipo) {
        TipoPeriodo.SEMANA -> nombrePeriodo(periodo)
        TipoPeriodo.MES -> nombreMes(periodo.inicio)
        TipoPeriodo.ANIO -> periodo.inicio.year.toString()
    }
}
