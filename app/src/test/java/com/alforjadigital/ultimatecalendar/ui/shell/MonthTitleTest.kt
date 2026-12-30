// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.shell

import java.time.LocalDate
import java.util.Locale
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MonthTitleTest {
    private val today = LocalDate.of(2026, 12, 23)
    private val spanish = Locale.forLanguageTag("es-ES")

    @Test
    fun `the full title has the month and the year`() {
        assertEquals("October 2026", monthTitle(LocalDate.of(2026, 10, 3), Locale.UK))
        assertEquals("Octubre 2026", monthTitle(LocalDate.of(2026, 10, 3), spanish))
    }

    @Test
    fun `the short title leaves out the year only while it is this one`() {
        assertEquals("October", shortMonthTitle(LocalDate.of(2026, 10, 3), today, Locale.UK))
        assertEquals("Octubre", shortMonthTitle(LocalDate.of(2026, 10, 3), today, spanish))
        assertEquals("January 2027", shortMonthTitle(LocalDate.of(2027, 1, 1), today, Locale.UK))
    }
}
