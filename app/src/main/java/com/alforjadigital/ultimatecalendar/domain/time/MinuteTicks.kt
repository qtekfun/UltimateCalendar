// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.time

import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val MILLIS_PER_MINUTE = 60_000L

/** The current instant, now and again at every minute change. */
fun Clock.minuteTicks(): Flow<Instant> = flow {
    while (true) {
        val instant = instant()
        emit(instant)
        delay(MILLIS_PER_MINUTE - instant.toEpochMilli().mod(MILLIS_PER_MINUTE))
    }
}
