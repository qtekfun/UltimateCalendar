// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.timegrid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.timegrid.TimeGridLayout
import com.alforjadigital.ultimatecalendar.domain.timegrid.TimeGridPage
import com.alforjadigital.ultimatecalendar.domain.timegrid.TimeScale
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val NOW_LINE_HEIGHT = 2.dp
private val NOW_DOT = 10.dp

/** The minute of the day it is now, or null when today is not on the page. */
internal fun nowMinute(page: TimeGridPage, now: GridNow): Int? =
    if (TimeGridLayout.dateOf(now.instant, now.zone) in page.days) {
        TimeGridLayout.minuteOfDay(now.instant, now.zone)
    } else {
        null
    }

/** The current time in a pill among the hour labels, if today is on the page. */
@Composable
internal fun NowLabel(page: TimeGridPage, now: GridNow, metrics: GridMetrics) {
    val minute = nowMinute(page, now) ?: return
    val format = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        .withLocale(LocalLocale.current.platformLocale)
    Box(
        Modifier
            .offset(y = metrics.scale.offsetOf(minute).dp - LABEL_LIFT - Spacing.xxs)
            .width(metrics.gutter)
            // The line across the day already says the time.
            .clearAndSetSemantics {},
        Alignment.CenterEnd
    ) {
        Text(
            now.instant.atZone(now.zone).format(format),
            Modifier
                .background(MaterialTheme.colorScheme.error, CircleShape)
                .padding(horizontal = Spacing.xs, vertical = Spacing.xxs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onError,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** The line of the current minute across today's column, if today is on the page. */
@Composable
internal fun NowLine(page: TimeGridPage, now: GridNow, scale: TimeScale, dayWidth: Dp) {
    val index = page.days.indexOf(TimeGridLayout.dateOf(now.instant, now.zone))
    if (index < 0) return
    val minute = TimeGridLayout.minuteOfDay(now.instant, now.zone)
    val time = now.instant.atZone(now.zone).format(
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(LocalLocale.current.platformLocale)
    )
    val description = stringResource(R.string.timegrid_now, time)
    val color = MaterialTheme.colorScheme.error
    Row(
        Modifier
            .offset(dayWidth * index, scale.offsetOf(minute).dp - NOW_DOT / 2)
            .width(dayWidth)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.size(NOW_DOT).background(color, CircleShape))
        Spacer(Modifier.weight(1f).height(NOW_LINE_HEIGHT).background(color))
    }
}
