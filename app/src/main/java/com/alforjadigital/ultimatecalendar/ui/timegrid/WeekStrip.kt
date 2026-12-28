// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.timegrid

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.domain.navigation.ViewPeriods
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

private const val DAYS_IN_WEEK = 7

/** Above the Day view: the week of [date], to jump to another of its days with one tap. */
@Composable
internal fun WeekStrip(
    date: LocalDate,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val start = ViewPeriods.range(CalendarView.WEEK, date, firstDayOfWeek).start
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = Spacing.s, end = Spacing.s, bottom = Spacing.s)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)
    ) {
        repeat(DAYS_IN_WEEK) { index ->
            val day = start.plusDays(index.toLong())
            StripDay(
                day,
                isSelected = day == date,
                isToday = day == today,
                onClick = { onSelect(day) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StripDay(
    day: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val scheme = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        if (isSelected) scheme.primary else scheme.primary.copy(alpha = 0f),
        MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "stripDay"
    )
    val full = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
    val spoken = if (isToday) stringResource(R.string.timegrid_day_today, full) else full
    Column(
        modifier
            .heightIn(min = Dimens.minTouch)
            .clip(MaterialTheme.shapes.large)
            .background(fill)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = spoken }
            .padding(vertical = Spacing.s),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            day.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
            Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            day.dayOfMonth.toString(),
            Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.titleMedium,
            // Today keeps the accent while another day is open.
            color = when {
                isSelected -> scheme.onPrimary
                isToday -> scheme.primary
                else -> scheme.onSurface
            },
            maxLines = 1
        )
    }
}
