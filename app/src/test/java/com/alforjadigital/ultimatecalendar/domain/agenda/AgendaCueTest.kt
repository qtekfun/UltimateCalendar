// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.agenda

import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.EventId
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.model.EventTime
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class AgendaCueTest {
    private val zone = ZoneId.of("Europe/Madrid")
    private val monday = LocalDate.of(2026, 10, 12)

    private fun at(text: String): Instant = LocalDateTime.parse(text).atZone(zone).toInstant()

    private fun entry(from: String, to: String, status: AttendeeStatus? = null) = AgendaEntry(
        EventInstance(
            eventId = EventId(1),
            calendarId = CalendarId(1),
            title = "Sample",
            time = EventTime.Timed(at(from), at(to), zone),
            selfStatus = status
        ),
        AgendaSlot.Span(at(from), at(to)),
        color = null,
        otherZone = null
    )

    private val meeting = entry("2026-10-12T10:00", "2026-10-12T11:00")

    private fun cue(entry: AgendaEntry, now: String, date: LocalDate = monday) =
        AgendaCue.of(entry, date, at(now), zone)

    @Test
    fun `the last hour before the start counts down`() {
        assertNull(cue(meeting, "2026-10-12T08:59"))
        assertEquals(AgendaCue.Soon(60), cue(meeting, "2026-10-12T09:00"))
        assertEquals(AgendaCue.Soon(25), cue(meeting, "2026-10-12T09:35"))
        assertEquals(AgendaCue.Soon(1), cue(meeting, "2026-10-12T09:59:30"))
    }

    @Test
    fun `it is under way from its start to its end, the end excluded`() {
        assertEquals(AgendaCue.Now, cue(meeting, "2026-10-12T10:00"))
        assertEquals(AgendaCue.Now, cue(meeting, "2026-10-12T10:59"))
        assertNull(cue(meeting, "2026-10-12T11:00"))
    }

    @Test
    fun `an event of several days is only under way in today's row`() {
        val shift = entry("2026-10-12T22:00", "2026-10-13T06:00")
        val tuesday = monday.plusDays(1)

        assertEquals(AgendaCue.Now, cue(shift, "2026-10-12T23:00", monday))
        assertNull(cue(shift, "2026-10-12T23:00", tuesday))
        assertNull(cue(shift, "2026-10-13T05:00", monday))
        assertEquals(AgendaCue.Now, cue(shift, "2026-10-13T05:00", tuesday))
        assertEquals(AgendaCue.Soon(30), cue(shift, "2026-10-12T21:30", monday))
        assertNull(cue(shift, "2026-10-12T21:30", tuesday))
    }

    @Test
    fun `an event just after midnight counts down from the evening before`() {
        val early = entry("2026-10-13T00:20", "2026-10-13T01:00")

        assertEquals(AgendaCue.Soon(30), cue(early, "2026-10-12T23:50", monday.plusDays(1)))
    }

    @Test
    fun `declined and all-day events have no cue`() {
        val declined = entry("2026-10-12T10:00", "2026-10-12T11:00", AttendeeStatus.DECLINED)
        val allDay = AgendaEntry(
            meeting.instance.copy(time = EventTime.AllDay(monday, monday.plusDays(1))),
            AgendaSlot.AllDay,
            color = null,
            otherZone = null
        )

        assertNull(cue(declined, "2026-10-12T10:30"))
        assertNull(cue(allDay, "2026-10-12T10:30"))
    }
}
