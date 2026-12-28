// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.widget

import android.content.Context
import android.graphics.Paint
import android.text.format.DateUtils
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetCell
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetEvent
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetLayout
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetModel
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetRoom
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetPalette
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetTap
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.eventChipColors

/** Draws the Month widget (T38): rows, cells and events are added one by one, as many as fit. */
internal object MonthWidgetViews {
    private const val NEXT = 1
    private const val PREVIOUS = -1

    private val weekdayIds = listOf(
        R.id.month_weekday_0,
        R.id.month_weekday_1,
        R.id.month_weekday_2,
        R.id.month_weekday_3,
        R.id.month_weekday_4,
        R.id.month_weekday_5,
        R.id.month_weekday_6
    )

    fun grid(
        style: WidgetStyle,
        appWidgetId: Int,
        model: MonthWidgetModel,
        room: MonthWidgetRoom
    ): RemoteViews {
        val views = RemoteViews(style.context.packageName, R.layout.widget_month)
        views.paintBackground(style.palette)
        header(views, style, appWidgetId, model)
        views.setViewVisibility(
            R.id.widget_add_button,
            if (room.showsAdd) View.VISIBLE else View.GONE
        )
        views.paintAddButton(style)
        weekdayIds.zip(model.weekdays).forEach { (id, day) ->
            views.setTextViewText(id, style.formats.weekday(day))
            views.setTextColor(id, style.palette.secondaryText)
        }
        val layout = room.layoutFor(model.weeks.size)
        // The launcher may draw over the widget's last version, which has its own weeks.
        views.removeAllViews(R.id.month_weeks)
        model.weeks.forEach { week ->
            val row = RemoteViews(style.context.packageName, R.layout.widget_month_week)
            row.removeAllViews(R.id.month_week)
            week.forEach { row.addView(R.id.month_week, cell(style, it, layout)) }
            views.addView(R.id.month_weeks, row)
        }
        return views
    }

    /** A whole widget that says why there is nothing to draw; tapping it opens the app. */
    fun message(context: Context, text: String, palette: WidgetPalette): RemoteViews =
        RemoteViews(context.packageName, R.layout.widget_message).apply {
            paintBackground(palette)
            setTextViewText(R.id.message_text, text)
            setTextColor(R.id.message_text, palette.text)
            setOnClickPendingIntent(
                R.id.widget_root,
                WidgetIntents.open(context, WidgetTap.OpenApp)
            )
        }

    private fun header(
        views: RemoteViews,
        style: WidgetStyle,
        appWidgetId: Int,
        model: MonthWidgetModel
    ) {
        val context = style.context
        val title = style.formats.month(model.month)
        // Short enough for a narrow widget; the whole of it is what a screen reader says.
        val shown = if (model.showsYear) {
            DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_ABBREV_MONTH
        } else {
            DateUtils.FORMAT_NO_YEAR
        }
        views.setTextViewText(R.id.month_title, style.formats.month(model.month, shown))
        views.setTextColor(R.id.month_title, style.palette.text)
        views.setContentDescription(
            R.id.month_title,
            context.getString(R.string.widget_this_month, title)
        )
        views.tint(R.id.month_prev, style.palette.secondaryText)
        views.tint(R.id.month_next, style.palette.secondaryText)
        mapOf(
            R.id.month_title to 0,
            R.id.month_prev to PREVIOUS,
            R.id.month_next to NEXT
        ).forEach { (id, delta) ->
            views.setOnClickPendingIntent(id, WidgetIntents.shiftMonth(context, appWidgetId, delta))
        }
    }

    private fun cell(
        style: WidgetStyle,
        cell: MonthWidgetCell,
        layout: MonthWidgetLayout
    ): RemoteViews {
        val palette = style.palette
        val views = RemoteViews(style.context.packageName, R.layout.widget_month_cell)
        views.setTextViewText(R.id.cell_day, cell.date.dayOfMonth.toString())
        views.setTextColor(
            R.id.cell_day,
            when {
                cell.isToday -> palette.onAccent
                cell.inMonth -> palette.text
                else -> palette.secondaryText
            }
        )
        views.setViewVisibility(R.id.cell_today, if (cell.isToday) View.VISIBLE else View.GONE)
        views.tint(R.id.cell_today, palette.accent)
        val holder = when (layout) {
            is MonthWidgetLayout.Bars -> R.id.cell_bars
            is MonthWidgetLayout.Dots -> R.id.cell_dots
        }
        // The row of dots keeps its height when empty, which the bars need for themselves.
        listOf(R.id.cell_bars, R.id.cell_dots).forEach { id ->
            views.setViewVisibility(id, if (id == holder) View.VISIBLE else View.GONE)
        }
        val fitted = layout.fit(cell.events)
        fitted.shown.forEach { event ->
            views.addView(
                holder,
                when (layout) {
                    is MonthWidgetLayout.Bars -> bar(style, event)
                    is MonthWidgetLayout.Dots -> dot(style, event)
                }
            )
        }
        if (fitted.overflow > 0) views.addView(holder, more(style, fitted.overflow))
        views.setContentDescription(R.id.cell_root, style.formats.cellDescription(cell))
        views.setOnClickPendingIntent(
            R.id.cell_root,
            WidgetIntents.open(style.context, cell.tap)
        )
        return views
    }

    /** An event as a small card, in the same colors as in the app. */
    private fun bar(style: WidgetStyle, event: MonthWidgetEvent): RemoteViews {
        val palette = style.palette
        val colors = eventChipColors(
            event.color ?: palette.accent,
            EventDisplay.of(event.status),
            palette.dark,
            palette.background,
            palette.text,
            palette.secondaryText
        )
        return RemoteViews(style.context.packageName, R.layout.widget_month_bar).apply {
            paintCard(R.id.bar_fill, R.id.bar_outline, colors)
            setTextViewText(
                R.id.bar_title,
                event.title.ifBlank { style.context.getString(R.string.month_untitled) }
            )
            setTextColor(R.id.bar_title, colors.content.toArgb())
            val strike = if (colors.strikeThrough) Paint.STRIKE_THRU_TEXT_FLAG else 0
            setInt(R.id.bar_title, "setPaintFlags", Paint.ANTI_ALIAS_FLAG or strike)
        }
    }

    /** An event as a dot: a ring while its invitation is unanswered. */
    private fun dot(style: WidgetStyle, event: MonthWidgetEvent): RemoteViews {
        val pending = event.status == AttendeeStatus.NEEDS_ACTION
        return RemoteViews(style.context.packageName, R.layout.widget_month_dot).apply {
            setImageViewResource(
                R.id.dot,
                if (pending) R.drawable.widget_dot_outline else R.drawable.widget_dot
            )
            tint(R.id.dot, event.color ?: style.palette.accent)
        }
    }

    private fun more(style: WidgetStyle, count: Int): RemoteViews =
        RemoteViews(style.context.packageName, R.layout.widget_month_more).apply {
            setTextViewText(R.id.more, style.context.getString(R.string.month_more, count))
            setTextColor(R.id.more, style.palette.secondaryText)
        }
}
