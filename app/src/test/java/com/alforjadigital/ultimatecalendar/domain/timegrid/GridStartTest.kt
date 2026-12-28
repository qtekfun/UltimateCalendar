// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.timegrid

import com.alforjadigital.ultimatecalendar.domain.navigation.DateRange
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GridStartTest {
    private val monday = LocalDate.of(2026, 12, 21)
    private val week = DateRange(monday, monday.plusDays(7))

    @Test
    fun `in the evening the rest of today is in view`() {
        assertEquals(16, GridStart.firstHour(week, monday.plusDays(2).atTime(18, 22)))
    }

    @Test
    fun `just after midnight the grid starts at midnight`() {
        assertEquals(0, GridStart.firstHour(week, monday.atTime(1, 30)))
    }

    @Test
    fun `days without today start in the morning`() {
        assertEquals(7, GridStart.firstHour(week, monday.minusDays(1).atTime(23, 0)))
        assertEquals(7, GridStart.firstHour(week, monday.plusDays(7).atTime(0, 0)))
    }
}
