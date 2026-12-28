// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.reminders

import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.EventId
import java.time.Instant
import java.util.Objects

/**
 * A notification to show at [at] (RF-07). [id] tells the alarms apart: an occurrence has one per
 * reminder of its event. [start] is when the occurrence starts (midnight of the phone's zone for
 * an [allDay] one). [joinUrl] is the event's video call, if any.
 */
data class PlannedReminder(
    val id: Long,
    val eventId: EventId,
    val calendarId: CalendarId,
    val title: String,
    val location: String?,
    val start: Instant,
    val allDay: Boolean,
    val at: Instant,
    val joinUrl: String? = null
) {
    /** One notification per occurrence, whichever of its reminders showed it. */
    val notificationKey: Int get() = Objects.hash(eventId.value, start.toEpochMilli())
}
