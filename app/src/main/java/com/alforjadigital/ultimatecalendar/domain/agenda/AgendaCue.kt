// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.agenda

import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.model.EventTime
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** What sets an event of the list apart right now. */
sealed interface AgendaCue {
    /** It is under way. */
    data object Now : AgendaCue

    /** It starts in [minutes] (1 to 60). */
    data class Soon(val minutes: Int) : AgendaCue

    companion object {
        private const val SOON_MINUTES = 60L

        /**
         * The cue of [entry] in the list of [date], at [now] in [zone]. An event of several days
         * is only under way in today's row. All-day and declined events never have a cue.
         */
        fun of(entry: AgendaEntry, date: LocalDate, now: Instant, zone: ZoneId): AgendaCue? {
            val time = entry.instance.time as? EventTime.Timed
            val today = now.atZone(zone).toLocalDate()
            return when {
                time == null || entry.instance.selfStatus == AttendeeStatus.DECLINED -> null

                now >= time.start -> Now.takeIf { date == today && now < time.end }

                date == time.start.atZone(zone).toLocalDate() ->
                    soon(Duration.between(now, time.start))

                else -> null
            }
        }

        /** Rounded up: with 30 seconds left it still says one minute, never zero. */
        private fun soon(wait: Duration): AgendaCue? {
            val minutes = wait.plusMinutes(1).minusMillis(1).toMinutes()
            return if (minutes <= SOON_MINUTES) Soon(minutes.toInt()) else null
        }
    }
}
