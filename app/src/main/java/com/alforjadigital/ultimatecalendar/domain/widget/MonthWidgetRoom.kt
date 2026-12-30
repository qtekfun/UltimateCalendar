// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.widget

import kotlin.math.ceil

/** The events of a day that are drawn, and how many are left for "+N". */
data class FittedEvents(val shown: List<MonthWidgetEvent>, val overflow: Int)

/** How the Month widget draws the events of a day at one size. */
sealed interface MonthWidgetLayout {
    fun fit(events: List<MonthWidgetEvent>): FittedEvents

    /** Bars with the title, one per line; "+N" takes the last of the [lines]. */
    data class Bars(val lines: Int) : MonthWidgetLayout {
        override fun fit(events: List<MonthWidgetEvent>): FittedEvents {
            val shown = if (events.size <= lines) events.size else lines - 1
            return FittedEvents(events.take(shown), events.size - shown)
        }
    }

    /** A row of [count] dots where titles do not fit; "+N" takes the place of [moreTakes]. */
    data class Dots(val count: Int, val moreTakes: Int = 2) : MonthWidgetLayout {
        override fun fit(events: List<MonthWidgetEvent>): FittedEvents {
            val shown = if (events.size <= count) events.size else maxOf(0, count - moreTakes)
            return FittedEvents(events.take(shown), events.size - shown)
        }
    }
}

/**
 * The size a launcher gives the Month widget, in dp, and what fits in it. [fontScale] is the
 * user's text size: larger text means fewer lines, never cut ones.
 */
data class MonthWidgetRoom(val widthDp: Int, val heightDp: Int, val fontScale: Float = 1f) {
    /** Whether the header has room for "+" beside the month and its arrows. */
    val showsAdd: Boolean get() = widthDp >= ADD_WIDTH_DP

    /** What a day draws in a month of [weeks] rows. */
    fun layoutFor(weeks: Int): MonthWidgetLayout {
        val scale = maxOf(1f, fontScale)
        val cellWidth = (widthDp - SIDES_DP) / DAYS
        val cellHeight = (heightDp - HEADER_DP - WEEKDAYS_DP * scale) / weeks
        val number = maxOf(BADGE_DP, NUMBER_TEXT_DP * scale) + CELL_PADDING_DP
        val lines = ((cellHeight - number) / (BAR_TEXT_DP * scale + BAR_GAP_DP)).toInt()
        return if (cellWidth >= BAR_WIDTH_DP && lines >= MIN_LINES) {
            MonthWidgetLayout.Bars(minOf(lines, MAX_LINES))
        } else {
            MonthWidgetLayout.Dots(
                ((cellWidth - CELL_PADDING_DP) / DOT_DP).coerceIn(1, MAX_DOTS),
                ceil(MORE_DP * scale / DOT_DP).toInt()
            )
        }
    }

    // The sizes of widget_month.xml and the layouts of its cells.
    private companion object {
        const val DAYS = 7
        const val ADD_WIDTH_DP = 260
        const val SIDES_DP = 16
        const val HEADER_DP = 60
        const val WEEKDAYS_DP = 16
        const val BADGE_DP = 24f
        const val NUMBER_TEXT_DP = 16
        const val CELL_PADDING_DP = 2
        const val BAR_TEXT_DP = 13
        const val BAR_GAP_DP = 3
        const val BAR_WIDTH_DP = 34
        const val MIN_LINES = 2
        const val MAX_LINES = 5
        const val DOT_DP = 8
        const val MORE_DP = 16
        const val MAX_DOTS = 4
    }
}
