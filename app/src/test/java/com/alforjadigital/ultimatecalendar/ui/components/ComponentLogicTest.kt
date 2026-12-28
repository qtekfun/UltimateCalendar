// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.ui.theme.Motion
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ComponentLogicTest {
    private val week = PeriodKey(CalendarView.WEEK, LocalDate.of(2026, 10, 6))

    @Test
    fun `later periods slide forward and earlier ones backward`() {
        assertEquals(
            PeriodMotion.FORWARD,
            periodMotion(week, week.copy(date = week.date.plusDays(7)))
        )
        assertEquals(
            PeriodMotion.BACKWARD,
            periodMotion(week, week.copy(date = week.date.minusDays(1)))
        )
    }

    @Test
    fun `another view fades through even when the date changes too`() {
        val month = week.copy(view = CalendarView.MONTH, date = week.date.plusDays(30))
        assertEquals(PeriodMotion.SWITCH, periodMotion(week, month))
    }

    @Test
    fun `the same period does not move`() {
        assertEquals(PeriodMotion.NONE, periodMotion(week, week.copy()))
    }

    @Test
    fun `the floating bar has four places and Week lends its own to 3 days`() {
        val usual = listOf(
            CalendarView.AGENDA,
            CalendarView.DAY,
            CalendarView.WEEK,
            CalendarView.MONTH
        )
        usual.forEach { assertEquals(usual, viewBarEntries(it)) }
        assertEquals(
            listOf(
                CalendarView.AGENDA,
                CalendarView.DAY,
                CalendarView.THREE_DAYS,
                CalendarView.MONTH
            ),
            viewBarEntries(CalendarView.THREE_DAYS)
        )
    }

    @Test
    fun `every view can be reached from the floating bar`() {
        CalendarView.entries.forEach { current ->
            val direct = viewBarEntries(current)
            val held = direct.mapNotNull { viewBarAlternative(it) }
            assertEquals(CalendarView.entries.toSet(), (direct + held).toSet())
        }
    }

    @Test
    fun `animations count as removed when the animator scale is zero`() {
        assertTrue(Motion.isReduced(0f))
        assertFalse(Motion.isReduced(1f))
        assertFalse(Motion.isReduced(0.5f))
    }
}
