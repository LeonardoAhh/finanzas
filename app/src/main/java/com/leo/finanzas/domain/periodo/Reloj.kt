package com.leo.finanzas.domain.periodo

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Fuente de "hoy" de la app. Hoy, Ayer y los periodos se calculan en la zona de la app. */
class Reloj(private val clock: Clock = Clock.system(ZONA_APP)) {
    fun hoy(): LocalDate = LocalDate.now(clock.withZone(ZONA_APP))

    fun ahora(): Instant = clock.instant()

    companion object {
        val ZONA_APP: ZoneId = ZoneId.of("America/Mexico_City")
    }
}
