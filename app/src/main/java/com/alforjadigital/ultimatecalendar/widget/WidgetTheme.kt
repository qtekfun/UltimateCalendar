// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.data.settings.AppSettings
import com.alforjadigital.ultimatecalendar.data.settings.ThemeMode
import com.alforjadigital.ultimatecalendar.domain.widget.DynamicTones
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetPalette
import com.alforjadigital.ultimatecalendar.domain.widget.WidgetTap
import com.alforjadigital.ultimatecalendar.ui.theme.EventChipColors

/** The colors of the widgets from the user's theme (RF-10): light, dark, AMOLED, Material You. */
internal object WidgetTheme {
    fun palette(context: Context, settings: AppSettings): WidgetPalette {
        val systemDark = context.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val dark = when (settings.theme) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> systemDark
        }
        val tones = if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            tonesOf(context)
        } else {
            null
        }
        return WidgetPalette.of(dark, settings.amoled, tones)
    }

    /** The system's tonal colors; they exist from Android 12, where the caller checked. */
    @RequiresApi(Build.VERSION_CODES.S)
    private fun tonesOf(context: Context): DynamicTones = DynamicTones(
        neutralVariant50 = context.getColor(android.R.color.system_neutral2_50),
        neutral100 = context.getColor(android.R.color.system_neutral1_100),
        neutralVariant800 = context.getColor(android.R.color.system_neutral2_800),
        neutral900 = context.getColor(android.R.color.system_neutral1_900),
        neutralVariant200 = context.getColor(android.R.color.system_neutral2_200),
        neutralVariant700 = context.getColor(android.R.color.system_neutral2_700),
        accent0 = context.getColor(android.R.color.system_accent1_0),
        accent100 = context.getColor(android.R.color.system_accent1_100),
        accent200 = context.getColor(android.R.color.system_accent1_200),
        accent600 = context.getColor(android.R.color.system_accent1_600),
        accent700 = context.getColor(android.R.color.system_accent1_700),
        accent800 = context.getColor(android.R.color.system_accent1_800),
        accent900 = context.getColor(android.R.color.system_accent1_900)
    )
}

/** Tints an image of a widget (they are drawn white): a RemoteViews cannot set a tint list before Android 12. */
internal fun RemoteViews.tint(viewId: Int, color: Int) = setInt(viewId, "setColorFilter", color)

/** Paints an event's card, large or small: its [fill] and its [outline], each only if it has one. */
internal fun RemoteViews.paintCard(fill: Int, outline: Int, colors: EventChipColors) {
    // A tint cannot make the white card transparent, so without a fill it goes.
    val filled = colors.container.alpha > 0f
    setViewVisibility(fill, if (filled) View.VISIBLE else View.GONE)
    tint(fill, colors.container.toArgb())
    val border = colors.border
    setViewVisibility(outline, if (border == null) View.GONE else View.VISIBLE)
    if (border != null) tint(outline, border.toArgb())
}

/** What drawing a widget needs besides its content. */
internal class WidgetStyle(
    val context: Context,
    val palette: WidgetPalette,
    val formats: WidgetFormats
)

/** Gives the widget its card color. */
internal fun RemoteViews.paintBackground(palette: WidgetPalette) =
    tint(R.id.widget_background, palette.background)

/** The filled "+" button of a widget's header (`widget_add_button.xml`): a new event. */
internal fun RemoteViews.paintAddButton(style: WidgetStyle) {
    tint(R.id.widget_add_fill, style.palette.accentContainer)
    tint(R.id.widget_add, style.palette.onAccentContainer)
    setOnClickPendingIntent(
        R.id.widget_add,
        WidgetIntents.open(style.context, WidgetTap.NewEvent)
    )
}
