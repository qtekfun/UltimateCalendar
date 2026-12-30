// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.widget

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MonthWidgetRoomTest {
    private fun events(count: Int) = List(count) { MonthWidgetEvent("E$it", null, null) }

    @Test
    fun `a widget with room draws bars, more of them the taller it is, up to five`() {
        assertEquals(MonthWidgetLayout.Bars(2), MonthWidgetRoom(360, 370).layoutFor(5))
        assertEquals(MonthWidgetLayout.Bars(3), MonthWidgetRoom(360, 450).layoutFor(5))
        assertEquals(MonthWidgetLayout.Bars(5), MonthWidgetRoom(360, 2_000).layoutFor(5))
    }

    @Test
    fun `a month of six weeks has less room for each day`() {
        val room = MonthWidgetRoom(360, 370)

        assertEquals(MonthWidgetLayout.Bars(2), room.layoutFor(5))
        assertEquals(MonthWidgetLayout.Dots(4), room.layoutFor(6))
    }

    @Test
    fun `a low or a narrow widget draws dots, as many as its cells are wide`() {
        assertEquals(MonthWidgetLayout.Dots(4), MonthWidgetRoom(360, 250).layoutFor(5))
        assertEquals(MonthWidgetLayout.Dots(3), MonthWidgetRoom(200, 600).layoutFor(5))
        assertEquals(MonthWidgetLayout.Dots(1), MonthWidgetRoom(60, 60).layoutFor(5))
    }

    @Test
    fun `larger text takes more room and smaller text never less than normal`() {
        val normal = MonthWidgetRoom(360, 450)

        assertEquals(MonthWidgetLayout.Bars(2), normal.copy(fontScale = 1.3f).layoutFor(5))
        assertEquals(
            MonthWidgetLayout.Dots(4, moreTakes = 3),
            MonthWidgetRoom(360, 250, 1.3f).layoutFor(5)
        )
        assertEquals(normal.layoutFor(5), normal.copy(fontScale = 0.85f).layoutFor(5))
    }

    @Test
    fun `bars give their last line to the count of what is left`() {
        val layout = MonthWidgetLayout.Bars(3)

        assertEquals(FittedEvents(events(3), 0), layout.fit(events(3)))
        assertEquals(FittedEvents(events(2), 2), layout.fit(events(4)))
        assertEquals(FittedEvents(emptyList(), 0), layout.fit(emptyList()))
    }

    @Test
    fun `dots leave room for the count after them`() {
        val layout = MonthWidgetLayout.Dots(4)

        assertEquals(FittedEvents(events(4), 0), layout.fit(events(4)))
        assertEquals(FittedEvents(events(2), 3), layout.fit(events(5)))
        assertEquals(FittedEvents(emptyList(), 3), MonthWidgetLayout.Dots(1).fit(events(3)))
    }

    @Test
    fun `a narrow header leaves the new event button out`() {
        assertTrue(MonthWidgetRoom(260, 300).showsAdd)
        assertFalse(MonthWidgetRoom(259, 300).showsAdd)
    }
}
