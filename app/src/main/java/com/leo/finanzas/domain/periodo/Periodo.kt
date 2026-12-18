package com.leo.finanzas.domain.periodo

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Tipos de periodo de calendario. La semana va de viernes a jueves, alineada con el día de pago. */
enum class TipoPeriodo { SEMANA, MES, ANIO }

/**
 * Un periodo de calendario con sus dos extremos incluidos.
 * Se construye siempre con [Periodo.que] para que los límites sean correctos.
 */
data class Periodo(
    val tipo: TipoPeriodo,
    val inicio: LocalDate,
    val fin: LocalDate,
) {
    fun contiene(fecha: LocalDate): Boolean = !fecha.isBefore(inicio) && !fecha.isAfter(fin)

    fun anterior(): Periodo = que(tipo, inicio.minusDays(1))

    fun siguiente(): Periodo = que(tipo, fin.plusDays(1))

    companion object {
        /** Primer día de la semana de la app. */
        val INICIO_DE_SEMANA: DayOfWeek = DayOfWeek.FRIDAY

        /** El periodo de [tipo] que contiene [fecha]. */
        fun que(tipo: TipoPeriodo, fecha: LocalDate): Periodo = when (tipo) {
            TipoPeriodo.SEMANA -> {
                val inicio = fecha.with(TemporalAdjusters.previousOrSame(INICIO_DE_SEMANA))
                Periodo(tipo, inicio, inicio.plusDays(6))
            }
            TipoPeriodo.MES -> Periodo(
                tipo,
                fecha.withDayOfMonth(1),
                fecha.with(TemporalAdjusters.lastDayOfMonth()),
            )
            TipoPeriodo.ANIO -> Periodo(
                tipo,
                fecha.withDayOfYear(1),
                fecha.with(TemporalAdjusters.lastDayOfYear()),
            )
        }
    }
}
