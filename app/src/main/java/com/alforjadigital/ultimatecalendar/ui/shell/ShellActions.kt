// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.shell

import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.CalendarInfo
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import java.time.LocalDate
import java.time.LocalDateTime

/** What the shell can ask for; the screen is stateless and calls these. */
data class ShellActions(
    val onSelectView: (CalendarView) -> Unit = {},
    val onSelectDate: (LocalDate) -> Unit = {},
    val onToday: () -> Unit = {},
    val onPrevious: () -> Unit = {},
    val onNext: () -> Unit = {},
    val onSetCalendarVisible: (CalendarId, Boolean) -> Unit = { _, _ -> },
    /** Saves the name and color the user gave a calendar on this phone (RF-02). */
    val onSaveCalendarLook: (CalendarInfo, String, Int?) -> Unit = { _, _, _ -> },
    /** Refreshes everything now: syncs the accounts, the subscriptions and the invitations. */
    val onRefresh: () -> Unit = {},
    val onSearch: () -> Unit = {},
    val onInvitations: () -> Unit = {},
    val onNewEvent: () -> Unit = {},
    val onSettings: () -> Unit = {},
    /** The calendar permission dialog closed: read the calendars again. */
    val onCalendarPermissionAnswered: () -> Unit = {},
    /** Opens the setup assistant again (RF-01, RF-10). */
    val onSetup: () -> Unit = {},
    /** A tap on an event: T19 opens its detail. */
    val onOpenEvent: (EventInstance) -> Unit = {},
    /** A tap on an empty slot: T20 starts a new event at that wall-clock time. */
    val onCreateAt: (LocalDateTime) -> Unit = {}
)
