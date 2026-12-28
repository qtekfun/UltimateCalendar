// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.widget

import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.widget.RemoteViews
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetModel
import com.alforjadigital.ultimatecalendar.domain.widget.MonthWidgetRoom

/** The Month widget for the sizes the launcher says it has. */
internal object MonthWidgetSizes {
    private const val DEFAULT_SIDE_DP = 250

    /** Drawn for the widget upright and, when its size changes, on its side: the system picks. */
    fun draw(style: WidgetStyle, id: Int, model: MonthWidgetModel, options: Bundle): RemoteViews {
        val portrait = room(
            style,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH),
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
        )
        val landscape = room(
            style,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH),
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        )
        val upright = MonthWidgetViews.grid(style, id, model, portrait)
        if (portrait == landscape) return upright
        return RemoteViews(MonthWidgetViews.grid(style, id, model, landscape), upright)
    }

    /** A launcher that has not said the size yet gives 0. */
    private fun room(style: WidgetStyle, width: Int, height: Int) = MonthWidgetRoom(
        if (width > 0) width else DEFAULT_SIDE_DP,
        if (height > 0) height else DEFAULT_SIDE_DP,
        style.context.resources.configuration.fontScale
    )
}
