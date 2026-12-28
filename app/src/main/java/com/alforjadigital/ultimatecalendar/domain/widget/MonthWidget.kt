// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.widget

import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaDays
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.month.MonthGrid
import com.alforjadigital.ultimatecalendar.domain.navigation.DateRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** An event of a day cell: a bar with its title, or a dot where there is no room for text. */
data class MonthWidgetEvent(val title: String, val color: Int?, val status: AttendeeStatus?)

/** One day of the Month widget. Tapping it opens the Day view on [date]. */
data class MonthWidgetCell(
    val date: LocalDate,
    val inMonth: Boolean,
    val isToday: Boolean,
    /** All of the day's events; [MonthWidgetLayout.fit] says which are drawn. */
    val events: List<MonthWidgetEvent>
) {
    val eventCount: Int get() = events.size
    val hasPending: Boolean get() = events.any { it.status == AttendeeStatus.NEEDS_ACTION }
    val tap: WidgetTap get() = WidgetTap.OpenDay(date)
}

/** The month the widget draws: [weeks] of 7 cells from the first day of the week. */
data class MonthWidgetModel(
    val month: YearMonth,
    /** The title only names the year when it is not the current one. */
    val showsYear: Boolean,
    val weekdays: List<DayOfWeek>,
    val weeks: List<List<MonthWidgetCell>>
)

/**
 * The Month widget (T38): its grid with the events of each day, and which month it shows. The
 * grid is the app's [MonthGrid] and the days are bucketed like the agenda's, so a multi-day
 * event marks each day it touches and all-day events come first.
 */
object MonthWidgets {
    const val MAX_OFFSET = 120

    /** The days to read for [month]: its whole grid. */
    fun range(month: YearMonth, firstDayOfWeek: DayOfWeek): DateRange =
        MonthGrid.of(month, firstDayOfWeek).range

    /** The month shown [offset] months from today's (clamped to ten years either way). */
    fun shown(today: LocalDate, offset: Int): YearMonth =
        YearMonth.from(today).plusMonths(clampOffset(offset).toLong())

    fun clampOffset(offset: Int): Int = offset.coerceIn(-MAX_OFFSET, MAX_OFFSET)

    @Suppress("LongParameterList")
    fun build(
        month: YearMonth,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek,
        zone: ZoneId,
        instances: List<EventInstance>,
        calendarColors: Map<CalendarId, Int>
    ): MonthWidgetModel {
        val grid = MonthGrid.of(month, firstDayOfWeek)
        val byDay = AgendaDays.build(grid.range, zone, instances, calendarColors)
            .associate { it.date to it.entries }
        val weeks = grid.weeks.map { week ->
            week.map { date ->
                MonthWidgetCell(
                    date = date,
                    inMonth = grid.isInMonth(date),
                    isToday = date == today,
                    events = byDay[date].orEmpty().map {
                        MonthWidgetEvent(it.instance.title, it.color, it.instance.selfStatus)
                    }
                )
            }
        }
        val weekdays = List(MonthGrid.DAYS_IN_WEEK) { firstDayOfWeek.plus(it.toLong()) }
        return MonthWidgetModel(month, month.year != today.year, weekdays, weeks)
    }
}
