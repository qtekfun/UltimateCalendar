// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.timegrid

import com.alforjadigital.ultimatecalendar.domain.navigation.DateRange
import java.time.LocalDateTime

/** Which hour is at the top when the day grid opens. */
object GridStart {
    private const val MORNING = 7
    private const val HOURS_BEFORE_NOW = 2

    /**
     * Shortly before [now] when the [shown] days include today, so that what is left of the day
     * is in view; the morning on any other day. Never before midnight.
     */
    fun firstHour(shown: DateRange, now: LocalDateTime): Int = if (now.toLocalDate() in shown) {
        (now.hour - HOURS_BEFORE_NOW).coerceAtLeast(0)
    } else {
        MORNING
    }
}
