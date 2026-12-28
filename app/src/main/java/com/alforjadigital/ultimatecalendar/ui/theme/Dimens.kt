// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.domain.layout.AdaptiveLayout

/** The spacing scale (4 dp grid) every screen uses instead of loose numbers. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Sizes shared by the calendar views and components. */
object Dimens {
    /** Smallest touch target (accessibility). */
    val minTouch = 48.dp

    /** The circle behind a day number. */
    val dayBadge = 32.dp

    /** Width of the hour labels column in the day and week views. */
    val hourGutter = 56.dp

    /** Height of one hour in the time grid. */
    val hourHeight = 60.dp

    /** An event chip never gets shorter than this, text permitting. */
    val chipMinHeight = 20.dp

    val chipBorder = 1.5.dp

    /** The buttons that answer an invitation. */
    val answerButton = 56.dp

    /** The ring of the event that is open in the other pane. */
    val selectedBorder = 3.dp

    /** An event in a list is at least this tall. */
    val eventCard = 60.dp

    /** The column of the day number beside the events of the Agenda. */
    val dayColumn = 56.dp

    /** Today's number in the Agenda, larger than the badge of a cell. */
    val largeDayBadge = 48.dp
    val dot = 12.dp
    val dotLarge = 16.dp

    /** The calendar icon of the Today button. */
    val todayIcon = 24.dp

    /** Widest a settings page, the event detail or the editor gets: wider is hard to read. */
    val readingMaxWidth = AdaptiveLayout.READING_MAX_DP.dp

    /** Widest a day or a plain list gets on a tablet before it is centered. */
    val wideMaxWidth = AdaptiveLayout.WIDE_MAX_DP.dp

    /** The list pane of the two-pane Agenda. */
    val listPaneWidth = 400.dp

    /** The dialog that holds search or the invitations tray on wide windows. */
    val dialogMaxWidth = 640.dp

    /** Height of the floating bar with the views, and side of the Create button beside it. */
    val viewBar = 64.dp
    val viewBarMaxWidth = 440.dp

    val illustration = 168.dp
    val drawerMaxWidth = 320.dp
}

/** Corner radii of the calendar's own pieces, on top of [UltimateCalendarShapes]. */
object CalendarShapes {
    /** An event in the agenda or the time grid. */
    val eventCorner = 12.dp

    /** An event in a cell of the month, one line tall. */
    val smallEventCorner = 6.dp
    val eventChip = RoundedCornerShape(eventCorner)

    /** An event in the grid when several days share the width. */
    val narrowEvent = RoundedCornerShape(8.dp)
    val card = RoundedCornerShape(24.dp)

    /** The colored head of an event. */
    val hero = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

    /** The outer and inner corners of the events of a day, stacked as one group. */
    val groupCorner = 24.dp
    val groupInnerCorner = 8.dp

    /** A day of the month. */
    val monthCell = RoundedCornerShape(14.dp)
    val sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    val snackbar = RoundedCornerShape(16.dp)
}

/** The Material shape scale, rounder than the default as in Material 3 Expressive. */
internal val UltimateCalendarShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Elevations: the calendar is mostly flat; only floating things lift. */
object Elevations {
    val none = 0.dp
    val chip = 0.dp
    val fab = 3.dp
    val sheet = 1.dp
    val snackbar = 6.dp
}
