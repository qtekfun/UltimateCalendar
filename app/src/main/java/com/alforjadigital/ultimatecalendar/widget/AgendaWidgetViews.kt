// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetDay
import com.alforjadigital.ultimatecalendar.domain.widget.AgendaWidgetRow
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetPalette
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetTap
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.eventChipColors
import java.time.LocalDate

/** Draws the Agenda widget (T38): its header and the hook of its list; the rows come from the service. */
internal object AgendaWidgetViews {
    // The service-backed list is the only collection API on Android 8 to 11 (minSdk 26).
    @Suppress("DEPRECATION")
    fun frame(style: WidgetStyle, appWidgetId: Int, today: LocalDate): RemoteViews {
        val context = style.context
        val views = RemoteViews(context.packageName, R.layout.widget_agenda)
        views.paintBackground(style.palette)
        views.setTextViewText(R.id.widget_date, style.formats.shortDate(today))
        views.setTextColor(R.id.widget_date, style.palette.text)
        views.setContentDescription(R.id.widget_date, style.formats.longDate(today))
        views.setOnClickPendingIntent(
            R.id.widget_date,
            WidgetIntents.open(context, WidgetTap.OpenApp)
        )
        views.paintAddButton(style)
        val adapter = Intent(context, AgendaWidgetService::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            .setData(Uri.fromParts("ucwidget", "agenda/$appWidgetId", null))
        views.setRemoteAdapter(R.id.widget_list, adapter)
        views.setPendingIntentTemplate(
            R.id.widget_list,
            WidgetIntents.template(context, appWidgetId)
        )
        return views
    }

    fun message(context: Context, text: String, palette: WidgetPalette): RemoteViews =
        RemoteViews(context.packageName, R.layout.widget_agenda_message).apply {
            setTextViewText(R.id.message_root, text)
            setTextColor(R.id.message_root, palette.secondaryText)
            setOnClickFillInIntent(R.id.message_root, WidgetIntents.fillIn(WidgetTap.OpenApp))
        }

    /** The name of a month, before the first of its days. */
    fun month(style: WidgetStyle, row: AgendaWidgetRow.Month): RemoteViews =
        RemoteViews(style.context.packageName, R.layout.widget_agenda_month).apply {
            setTextViewText(R.id.month_root, style.formats.month(row.month))
            setTextColor(R.id.month_root, style.palette.secondaryText)
            setOnClickFillInIntent(
                R.id.month_root,
                WidgetIntents.fillIn(WidgetTap.OpenDay(row.month.atDay(1)))
            )
        }

    fun event(style: WidgetStyle, row: AgendaWidgetRow.Event): RemoteViews =
        RemoteViews(style.context.packageName, R.layout.widget_agenda_event).apply {
            val context = style.context
            val palette = style.palette
            val entry = row.entry
            paintDay(this, row.day, style)
            val title = entry.instance.title.ifBlank { context.getString(R.string.month_untitled) }
            val time = style.formats.time(entry.slot)
            val location = entry.instance.location?.takeIf { it.isNotBlank() }
            // The same soft tones, borders and strike-through as the event's card in the app.
            val colors = eventChipColors(
                entry.color ?: palette.accent,
                EventDisplay.of(entry.instance.selfStatus),
                palette.dark,
                palette.background,
                palette.text,
                palette.secondaryText
            )
            paintCard(R.id.event_fill, R.id.event_outline, colors)
            val strike = if (colors.strikeThrough) Paint.STRIKE_THRU_TEXT_FLAG else 0
            listOf(R.id.event_title, R.id.event_detail).forEach { id ->
                setTextColor(id, colors.content.toArgb())
                setInt(id, "setPaintFlags", Paint.ANTI_ALIAS_FLAG or strike)
            }
            setTextViewText(R.id.event_title, title)
            setTextViewText(
                R.id.event_detail,
                listOfNotNull(time, location).joinToString(SEPARATOR)
            )
            val spoken = listOfNotNull(
                title,
                time,
                location,
                context.getString(R.string.cal_status_pending).takeIf { entry.isPending }
            ).joinToString(", ")
            setContentDescription(R.id.event_root, spoken)
            setOnClickFillInIntent(R.id.event_root, WidgetIntents.fillIn(row.tap))
        }

    /** The date beside a day's first event; the others leave its place empty. */
    private fun paintDay(views: RemoteViews, day: AgendaWidgetDay?, style: WidgetStyle) {
        views.setViewVisibility(R.id.day_root, if (day == null) View.INVISIBLE else View.VISIBLE)
        if (day == null) return
        val palette = style.palette
        views.setTextViewText(R.id.day_weekday, style.formats.shortWeekday(day.date))
        views.setTextColor(
            R.id.day_weekday,
            if (day.isToday) palette.accent else palette.secondaryText
        )
        views.setTextViewText(R.id.day_number, day.date.dayOfMonth.toString())
        views.setTextColor(R.id.day_number, if (day.isToday) palette.onAccent else palette.text)
        views.setViewVisibility(R.id.day_today, if (day.isToday) View.VISIBLE else View.GONE)
        views.tint(R.id.day_today, palette.accent)
        views.setContentDescription(R.id.day_root, style.formats.dayDescription(day))
        views.setOnClickFillInIntent(R.id.day_root, WidgetIntents.fillIn(day.tap))
    }

    private const val SEPARATOR = " · "
}
