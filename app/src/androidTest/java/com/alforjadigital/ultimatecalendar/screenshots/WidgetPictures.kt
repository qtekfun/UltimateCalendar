// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.screenshots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.core.graphics.createBitmap
import androidx.core.view.children
import androidx.test.platform.app.InstrumentationRegistry
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaEntry
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaSlot
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.EventId
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.model.EventTime
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetDay
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetRow
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetRoom
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgets
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetPalette
import com.alforjadigital.ultimatecalendar.widget.AgendaWidgetViews
import com.alforjadigital.ultimatecalendar.widget.MonthWidgetViews
import com.alforjadigital.ultimatecalendar.widget.WidgetFormats
import com.alforjadigital.ultimatecalendar.widget.WidgetStyle
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * The widgets drawn as a launcher would, with made-up events, to look at them without placing
 * one. The Agenda's list needs a launcher, so its rows are stacked below its header.
 */
class WidgetPictures(private val context: Context, private val zone: ZoneId) {
    private val formats = WidgetFormats(context, zone)
    private val density = context.resources.displayMetrics.density

    private val statuses = listOf(
        AttendeeStatus.ACCEPTED,
        AttendeeStatus.NEEDS_ACTION,
        AttendeeStatus.TENTATIVE,
        AttendeeStatus.DECLINED
    )

    private fun entry(day: LocalDate, index: Int): AgendaEntry {
        val start = day.atTime(FIRST_HOUR + index * 2, 0).atZone(zone).toInstant()
        val end = start.plusSeconds(HOUR_SECONDS)
        val color = COLORS[index % COLORS.size]
        val instance = EventInstance(
            EventId(index.toLong()),
            CalendarId(1),
            "Sample ${index + 1}",
            EventTime.Timed(start, end, zone),
            location = "Room ${index + 1}",
            color = color,
            selfStatus = statuses[index]
        )
        return AgendaEntry(instance, AgendaSlot.Span(start, end), color, null)
    }

    fun month(today: LocalDate, dark: Boolean): Bitmap {
        val events = statuses.indices.map { entry(today.plusDays(it.toLong()), it).instance }
        val model = MonthWidgets.build(
            YearMonth.from(today),
            today,
            DayOfWeek.MONDAY,
            zone,
            events,
            emptyMap()
        )
        val room = MonthWidgetRoom(SIDE_DP, SIDE_DP)
        return draw { inflate(MonthWidgetViews.grid(style(dark), 1, model, room)) }
    }

    fun agenda(today: LocalDate, dark: Boolean): Bitmap {
        val style = style(dark)
        val day = AgendaWidgetDay(today, isToday = true, isTomorrow = false)
        val rows = statuses.indices.map {
            val row = AgendaWidgetRow.Event(entry(today, it), day.takeIf { _ -> it == 0 })
            AgendaWidgetViews.event(style, row)
        }
        return draw {
            val frame = inflate(AgendaWidgetViews.frame(style, 1, today))
            val list = frame.findViewById<View>(R.id.widget_list)
            val column = list.parent as LinearLayout
            column.removeView(list)
            rows.forEach { column.addView(inflate(it)) }
            frame
        }
    }

    private fun style(dark: Boolean) =
        WidgetStyle(context, WidgetPalette.of(dark, amoled = false, tones = null), formats)

    private fun inflate(views: RemoteViews) = views.apply(context, FrameLayout(context))

    private fun draw(build: () -> View): Bitmap {
        val side = (SIDE_DP * density).toInt()
        val image = createBitmap(side, side)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val exactly = View.MeasureSpec.makeMeasureSpec(side, View.MeasureSpec.EXACTLY)
            build().apply {
                measure(exactly, exactly)
                layout(0, 0, side, side)
                settleTexts(this)
                draw(Canvas(image))
            }
        }
        return image
    }

    /** A centered line of text finds its place just before the first frame, which never comes here. */
    private fun settleTexts(view: View) {
        if (view is TextView) view.onPreDraw()
        if (view is ViewGroup) view.children.forEach(::settleTexts)
    }

    private companion object {
        const val SIDE_DP = 380
        const val FIRST_HOUR = 10
        const val HOUR_SECONDS = 3600L
        val COLORS = listOf(0xFF1A73E8, 0xFFF4511E, 0xFF188038, 0xFF8E24AA).map { it.toInt() }
    }
}
