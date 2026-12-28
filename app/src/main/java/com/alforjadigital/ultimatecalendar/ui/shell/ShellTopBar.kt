// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.shell

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.layout.NavigationStyle
import com.alforjadigital.ultimatecalendar.domain.layout.WidthClass
import com.alforjadigital.ultimatecalendar.domain.navigation.ViewPeriods
import com.alforjadigital.ultimatecalendar.domain.navigation.WeekNumbers
import com.alforjadigital.ultimatecalendar.ui.adaptive.currentAdaptiveLayout
import com.alforjadigital.ultimatecalendar.ui.components.CalendarTopBar
import com.alforjadigital.ultimatecalendar.ui.components.TopBarLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Month and year of the selected date, as in Google Calendar's header. */
internal fun monthTitle(date: LocalDate, locale: Locale): String =
    date.format(DateTimeFormatter.ofPattern("LLLL y", locale))
        .replaceFirstChar { it.titlecase(locale) }

/** The large title of a phone: the year only shows when it is not [today]'s. */
internal fun shortMonthTitle(date: LocalDate, today: LocalDate, locale: Locale): String =
    if (date.year == today.year) {
        date.format(DateTimeFormatter.ofPattern("LLLL", locale))
            .replaceFirstChar { it.titlecase(locale) }
    } else {
        monthTitle(date, locale)
    }

/** The shell's header: [CalendarTopBar] fed from [state], plus the date picker it opens. */
@Composable
fun ShellTopBar(
    state: ShellUiState,
    actions: ShellActions,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
    menuOpen: Boolean = false
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val locale = LocalLocale.current.platformLocale
    val title = monthTitle(state.date, locale)
    val adaptive = currentAdaptiveLayout()
    val floatingBar = adaptive.navigation == NavigationStyle.FLOATING_BAR
    val week = if (state.showWeekNumbers) {
        stringResource(
            R.string.shell_week_number,
            WeekNumbers.of(state.date, state.firstDayOfWeek)
        )
    } else {
        null
    }
    CalendarTopBar(
        title = if (floatingBar) {
            shortMonthTitle(state.date, state.today, locale)
        } else {
            title
        },
        fullTitle = title,
        subtitle = week,
        today = state.today,
        view = state.view,
        pendingInvitations = state.pendingInvitations,
        pickerOpen = picking,
        onOpenDrawer = onOpenDrawer,
        menuOpen = menuOpen,
        layout = TopBarLayout(
            menuAtStart = !floatingBar,
            showViews = !floatingBar,
            showToday = !floatingBar ||
                !ViewPeriods.shows(state.view, state.date, state.today, state.firstDayOfWeek)
        ),
        onTitleClick = { picking = true },
        onSelectView = actions.onSelectView,
        onToday = actions.onToday,
        onSearch = actions.onSearch,
        onInvitations = actions.onInvitations,
        modifier = modifier,
        // On a narrow screen the bar is full: the drawer has the action there.
        onRefresh = actions.onRefresh.takeUnless {
            adaptive.widthClass == WidthClass.COMPACT
        },
        refreshing = state.refreshing
    )
    if (picking) {
        DateDialog(
            date = state.date,
            onPicked = {
                picking = false
                actions.onSelectDate(it)
            },
            onDismiss = { picking = false }
        )
    }
}

@Composable
private fun DateDialog(date: LocalDate, onPicked: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    // The picker works in UTC days.
    val picker = rememberDatePickerState(
        initialSelectedDateMillis = remember(date) {
            date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = picker.selectedDateMillis
                    if (millis == null) {
                        onDismiss()
                    } else {
                        onPicked(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                }
            ) { Text(stringResource(R.string.shell_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.shell_cancel)) }
        }
    ) {
        DatePicker(state = picker)
    }
}
