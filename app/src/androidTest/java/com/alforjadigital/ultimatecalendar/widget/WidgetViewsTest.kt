// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Parcel
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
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
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The widgets' RemoteViews with made-up data: they inflate, every call they make is one a
 * RemoteViews may make (a wrong method name only fails when applied), and the texts land where
 * they should. Nothing is read from the calendars of the device, and no widget is placed.
 */
class WidgetViewsTest {
    private companion object {
        const val WIDGET_PX = 1000

        /** Half of what one call to the system may carry. */
        const val MAX_BYTES = 512 * 1024
        val LARGE = MonthWidgetRoom(380, 900)
        val SMALL = MonthWidgetRoom(200, 220)
    }

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val zone = ZoneId.of("Europe/Madrid")
    private val today = LocalDate.parse("2026-10-06")
    private val formats = WidgetFormats(context, zone)
    private val light = WidgetPalette.of(dark = false, amoled = false, tones = null)
    private val amoled = WidgetPalette.of(dark = true, amoled = true, tones = null)

    private fun apply(views: RemoteViews): View = views.apply(context, FrameLayout(context))

    private fun View.texts(): List<String> {
        val found = mutableListOf<String>()
        fun walk(view: View) {
            if (view is TextView && view.visibility == View.VISIBLE) found += view.text.toString()
            if (view is ViewGroup) (0 until view.childCount).forEach { walk(view.getChildAt(it)) }
        }
        walk(this)
        return found
    }

    private fun instance(title: String, status: AttendeeStatus? = null) = EventInstance(
        EventId(1),
        CalendarId(1),
        title,
        EventTime.Timed(
            Instant.parse("2026-10-06T14:00:00Z"),
            Instant.parse("2026-10-06T15:00:00Z"),
            zone
        ),
        location = "Room 4",
        color = 0xFF2E7D32.toInt(),
        selfStatus = status
    )

    private fun style(palette: WidgetPalette) = WidgetStyle(context, palette, formats)

    private fun month(month: YearMonth, instances: List<EventInstance>) = MonthWidgets.build(
        month,
        today,
        DayOfWeek.MONDAY,
        zone,
        instances,
        emptyMap()
    )

    private fun cell(view: View, week: Int, day: Int): View {
        val weeks = view.findViewById<ViewGroup>(R.id.month_weeks)
        return (weeks.getChildAt(week) as ViewGroup).getChildAt(day)
    }

    @Test
    fun theMonthWidgetInflatesWithItsGridAndTheTitlesOfItsEvents() {
        val instances = listOf(
            instance("Standup"),
            instance("Review", AttendeeStatus.NEEDS_ACTION),
            instance("Lunch")
        )
        val model = month(YearMonth.of(2026, 10), instances)

        listOf(light, amoled).forEach { palette ->
            val view = apply(MonthWidgetViews.grid(style(palette), 7, model, LARGE))
            // Tuesday 6, in the second week.
            val today = cell(view, 1, 1)

            assertEquals(listOf("6", "Lunch", "Review", "Standup"), today.texts())

            // The shape behind today's number is as large as the number.
            val exactly = View.MeasureSpec.makeMeasureSpec(WIDGET_PX, View.MeasureSpec.EXACTLY)
            view.measure(exactly, exactly)
            val number = today.findViewById<View>(R.id.cell_day)
            val badge = today.findViewById<View>(R.id.cell_today)
            assertEquals(View.VISIBLE, badge.visibility)
            assertTrue(number.measuredWidth > 1)
            assertEquals(number.measuredWidth, badge.measuredWidth)
            assertEquals(number.measuredHeight, badge.measuredHeight)
        }
    }

    @Test
    fun aSmallMonthWidgetDrawsDotsAndTheCountOfTheRest() {
        val model = month(YearMonth.of(2026, 10), List(5) { instance("E$it") })

        val view = apply(MonthWidgetViews.grid(style(light), 7, model, SMALL))
        val today = cell(view, 1, 1)

        assertEquals(listOf("6", "+4"), today.texts())
        assertEquals(2, today.findViewById<ViewGroup>(R.id.cell_dots).childCount)
        assertEquals(View.GONE, view.findViewById<View>(R.id.widget_add_button).visibility)
    }

    @Test
    fun whatIsDrawnOfAFullDayFitsInItsCell() {
        val model = month(YearMonth.of(2026, 10), List(9) { instance("E$it") })
        val density = context.resources.displayMetrics.density
        val scale = context.resources.configuration.fontScale

        // Dots, two lines, three lines and more.
        listOf(260, 380, 441, 600).forEach { height ->
            val room = MonthWidgetRoom(374, height, scale)
            val view = apply(MonthWidgetViews.grid(style(light), 7, model, room))
            view.measure(
                View.MeasureSpec.makeMeasureSpec(
                    (room.widthDp * density).toInt(),
                    View.MeasureSpec.EXACTLY
                ),
                View.MeasureSpec.makeMeasureSpec(
                    (height * density).toInt(),
                    View.MeasureSpec.EXACTLY
                )
            )
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            val today = cell(view, 1, 1)
            val events = listOf(R.id.cell_bars, R.id.cell_dots)
                .map { today.findViewById<ViewGroup>(it) }
                .single { it.visibility == View.VISIBLE }
            val last = events.getChildAt(events.childCount - 1) as TextView
            assertTrue(last.text.startsWith("+"))
            // "+N" has nothing below its baseline.
            val bottom = events.top + last.top + last.baseline
            assertTrue("$height dp: $bottom of ${today.height}", bottom <= today.height)
            assertTrue("$height dp", last.width >= last.paint.measureText("${last.text}"))
        }
    }

    @Test
    fun drawingAnotherMonthOverTheLastOneLeavesOnlyItsWeeks() {
        fun grid(month: YearMonth) =
            MonthWidgetViews.grid(style(light), 7, month(month, emptyList()), LARGE)

        fun weeks(view: View) = view.findViewById<ViewGroup>(R.id.month_weeks).childCount

        val view = apply(grid(YearMonth.of(2026, 8)))
        assertEquals(6, weeks(view))
        grid(YearMonth.of(2026, 10)).reapply(context, view)
        assertEquals(5, weeks(view))
    }

    @Test
    fun aFullMonthForBothOrientationsFitsInOneCallToTheSystem() {
        val instances = (1..31).flatMap { day ->
            val shift = Duration.ofDays(day - 6L)
            List(6) {
                val base = instance("A long enough title $it")
                val time = base.time as EventTime.Timed
                base.copy(
                    time = time.copy(start = time.start + shift, end = time.end + shift)
                )
            }
        }
        val model = month(YearMonth.of(2026, 10), instances)
        fun grid() = MonthWidgetViews.grid(style(light), 7, model, LARGE)

        val parcel = Parcel.obtain()
        try {
            RemoteViews(grid(), grid()).writeToParcel(parcel, 0)
            assertTrue("${parcel.dataSize()} bytes", parcel.dataSize() < MAX_BYTES)
        } finally {
            parcel.recycle()
        }
    }

    @Test
    fun theAgendaRowsInflateWithTheirTexts() {
        val entry = AgendaEntry(
            instance("Standup", AttendeeStatus.NEEDS_ACTION),
            AgendaSlot.Span(
                Instant.parse("2026-10-06T14:00:00Z"),
                Instant.parse("2026-10-06T15:00:00Z")
            ),
            0xFF2E7D32.toInt(),
            null
        )

        val first = AgendaWidgetDay(today, isToday = true, isTomorrow = false)
        val event =
            apply(AgendaWidgetViews.event(style(light), AgendaWidgetRow.Event(entry, first)))
        val second = apply(AgendaWidgetViews.event(style(light), AgendaWidgetRow.Event(entry)))
        val month = apply(
            AgendaWidgetViews.month(style(light), AgendaWidgetRow.Month(YearMonth.of(2026, 11)))
        )
        val message = apply(AgendaWidgetViews.message(context, "Nothing", amoled))

        assertTrue(event.texts().contains("Standup"))
        assertTrue(event.texts().any { it.contains("Room 4") })
        assertEquals(View.VISIBLE, event.findViewById<View>(R.id.event_outline).visibility)
        assertTrue(
            event.findViewById<View>(
                R.id.event_root
            ).contentDescription.toString().contains("Standup")
        )
        assertTrue(event.texts().contains("6"))
        assertEquals(View.VISIBLE, event.findViewById<View>(R.id.day_root).visibility)
        assertEquals(View.INVISIBLE, second.findViewById<View>(R.id.day_root).visibility)
        assertTrue(month.texts().single().contains("2026"))

        // The shape behind today's number is as large as the number.
        event.measure(
            View.MeasureSpec.makeMeasureSpec(WIDGET_PX, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val number = event.findViewById<View>(R.id.day_number)
        val badge = event.findViewById<View>(R.id.day_today)
        assertEquals(number.measuredWidth, badge.measuredWidth)
        assertEquals(number.measuredHeight, badge.measuredHeight)
        assertEquals(listOf("Nothing"), message.texts())
    }

    @Test
    fun onlyAnUnansweredOrMaybeEventHasABorderAndADeclinedOneIsStruckThrough() {
        fun row(status: AttendeeStatus?): View {
            val slot = AgendaSlot.Span(
                Instant.parse("2026-10-06T14:00:00Z"),
                Instant.parse("2026-10-06T15:00:00Z")
            )
            val entry = AgendaEntry(instance("Standup", status), slot, 0xFF2E7D32.toInt(), null)
            return apply(
                AgendaWidgetViews.event(style(light), AgendaWidgetRow.Event(entry))
            )
        }

        fun struck(view: View) = view.findViewById<TextView>(R.id.event_title).paintFlags and
            Paint.STRIKE_THRU_TEXT_FLAG != 0

        fun visible(view: View, id: Int) = view.findViewById<View>(id).visibility == View.VISIBLE

        assertEquals(
            listOf(false, false, true, true, false),
            listOf(
                null,
                AttendeeStatus.ACCEPTED,
                AttendeeStatus.TENTATIVE,
                AttendeeStatus.NEEDS_ACTION,
                AttendeeStatus.DECLINED
            ).map { visible(row(it), R.id.event_outline) }
        )
        assertTrue(struck(row(AttendeeStatus.DECLINED)))
        assertFalse(visible(row(AttendeeStatus.DECLINED), R.id.event_fill))
        assertFalse(struck(row(null)))
    }

    @Test
    fun anUnansweredInvitationIsOnlyABorderAndNotFilledWithItsColor() {
        val entry = AgendaEntry(
            instance("Standup", AttendeeStatus.NEEDS_ACTION),
            AgendaSlot.Span(
                Instant.parse("2026-10-06T14:00:00Z"),
                Instant.parse("2026-10-06T15:00:00Z")
            ),
            0xFF2E7D32.toInt(),
            null
        )
        val view =
            apply(AgendaWidgetViews.event(style(light), AgendaWidgetRow.Event(entry)))
        view.measure(
            View.MeasureSpec.makeMeasureSpec(WIDGET_PX, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val image =
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(image))

        // Inside the card, to the right of its short texts.
        assertEquals(light.background, image.getPixel(view.width * 3 / 4, view.height / 2))
    }

    @Test
    fun aMessageWidgetInflates() {
        val view = apply(MonthWidgetViews.message(context, "No access", light))

        assertEquals(listOf("No access"), view.texts())
    }

    /** A launcher inflates them as RemoteViews, which only take some kinds of view. */
    @Test
    fun thePickersPreviewsAndTheLoadingViewInflate() {
        listOf(
            R.layout.widget_preview_agenda,
            R.layout.widget_preview_month,
            R.layout.widget_loading
        ).forEach { layout ->
            assertTrue(apply(RemoteViews(context.packageName, layout)).texts().isNotEmpty())
        }
    }
}
