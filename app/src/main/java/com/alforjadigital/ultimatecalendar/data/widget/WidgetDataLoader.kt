// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.data.widget

import com.alforjadigital.ultimatecalendar.data.calendar.CalendarRepository
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaDays
import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.navigation.DateRange
import com.alforjadigital.ultimatecalendar.domain.navigation.FirstDayOfWeekSource
import com.alforjadigital.ultimatecalendar.domain.navigation.ViewPeriods
import com.alforjadigital.ultimatecalendar.domain.result.CalendarError
import com.alforjadigital.ultimatecalendar.domain.result.CalendarResult
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetRow
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetRows
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetModel
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgets
import com.alforjadigital.ultimatecalendar.notify.SystemZone
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** What a widget can show: its content, or why there is none. */
sealed interface WidgetLoad<out T> {
    data class Loaded<T>(val value: T) : WidgetLoad<T>

    /** The calendar permission is not granted: the widget says so and opens the app. */
    data object NoPermission : WidgetLoad<Nothing>

    data object Failed : WidgetLoad<Nothing>
}

/** The Agenda widget's rows and the day it was read for. */
data class AgendaWidgetContent(val today: LocalDate, val rows: List<AgendaWidgetRow>)

/**
 * Reads what the home-screen widgets draw (T38) through the [CalendarRepository], so hidden
 * calendars and the user's visibility overrides apply, and the day is the device's, now.
 */
@Singleton
class WidgetDataLoader @Inject constructor(
    private val repository: CalendarRepository,
    private val clock: Clock,
    private val zone: SystemZone,
    private val firstDay: FirstDayOfWeekSource
) {
    suspend fun agenda(): WidgetLoad<AgendaWidgetContent> {
        val zoneNow = zone.current()
        val today = ViewPeriods.today(clock, zoneNow)
        val range = AgendaWidgetRows.range(today)
        return read(range, zoneNow) { instances, colors ->
            val days = AgendaDays.build(range, zoneNow, instances, colors)
            AgendaWidgetContent(today, AgendaWidgetRows.build(days, today, clock.instant()))
        }
    }

    /** The month [offset] months from the current one. */
    suspend fun month(offset: Int): WidgetLoad<MonthWidgetModel> {
        val zoneNow = zone.current()
        val today = ViewPeriods.today(clock, zoneNow)
        val month = MonthWidgets.shown(today, offset)
        val first = firstDay.current()
        return read(MonthWidgets.range(month, first), zoneNow) { instances, colors ->
            MonthWidgets.build(month, today, first, zoneNow, instances, colors)
        }
    }

    private suspend fun <T> read(
        range: DateRange,
        zoneNow: ZoneId,
        build: (List<EventInstance>, Map<CalendarId, Int>) -> T
    ): WidgetLoad<T> {
        val calendars = repository.visibleCalendars().first()
        val instances = repository.instances(range.toTimeRange(zoneNow)).first()
        return when {
            calendars is CalendarResult.Failure -> failure(calendars.error)

            instances is CalendarResult.Failure -> failure(instances.error)

            else -> WidgetLoad.Loaded(
                build(
                    instances.getOrNull().orEmpty(),
                    calendars.getOrNull().orEmpty().associate { it.id to it.color }
                )
            )
        }
    }

    private fun failure(error: CalendarError): WidgetLoad<Nothing> =
        if (error == CalendarError.PermissionDenied) WidgetLoad.NoPermission else WidgetLoad.Failed
}
