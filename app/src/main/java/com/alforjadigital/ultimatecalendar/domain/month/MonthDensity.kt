// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.month

/** The place of the chosen day's events in the Month view; sizes in dp. */
sealed interface DayPanel {
    data class Below(val height: Float) : DayPanel

    data class Beside(val width: Float) : DayPanel
}

/** How much a month cell can hold, from its size; the cell falls back to dots when too small. */
object MonthDensity {
    /** Fewer lanes than this and a cell shows dots: one chip plus a "+N more" says little. */
    const val MIN_CHIP_LANES = 2

    /** How many lanes fit in a cell of [cellHeight] under a [headerHeight] (any one unit). */
    fun lanes(cellHeight: Float, headerHeight: Float, laneHeight: Float): Int {
        require(laneHeight > 0f) { "A lane has some height" }
        return ((cellHeight - headerHeight) / laneHeight).toInt().coerceAtLeast(0)
    }

    /** A wide view at least this wide (dp) has room for those events beside the month. */
    private const val MIN_WIDTH_WITH_SIDE_PANEL_DP = 840f
    private const val SIDE_PANEL_WIDTH_DP = 360f

    /** A window at least this tall (dp) has room for the chosen day's events under the month. */
    private const val MIN_HEIGHT_WITH_PANEL_DP = 560f
    private const val PANEL_SHARE = 0.34f

    /**
     * The height (dp) of the panel with the events of the chosen day in a view [height] tall, or
     * null when the month needs all the room: a short window or a large [fontScale].
     */
    fun panelHeight(height: Float, fontScale: Float): Float? =
        (height * PANEL_SHARE).takeIf { height >= MIN_HEIGHT_WITH_PANEL_DP * fontScale }

    /**
     * Where the events of the chosen day go in a view of [width] by [height] (dp): beside the
     * month when it is wide, under it when it is tall, or null when there is no room.
     */
    fun panel(width: Float, height: Float, fontScale: Float): DayPanel? {
        val beside = width > height && width >= MIN_WIDTH_WITH_SIDE_PANEL_DP * fontScale
        return if (beside) {
            DayPanel.Beside(SIDE_PANEL_WIDTH_DP * fontScale)
        } else {
            panelHeight(height, fontScale)?.let { DayPanel.Below(it) }
        }
    }

    fun isCompact(lanes: Int): Boolean = lanes < MIN_CHIP_LANES
}
