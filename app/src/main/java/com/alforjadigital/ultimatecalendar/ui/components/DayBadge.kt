// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Motion
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import com.alforjadigital.ultimatecalendar.ui.theme.calendarType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * The day-of-month number in a circle, or a scalloped shape for today. With [onClick] the whole
 * 48 dp around it is the touch target; the circle is at least [Dimens.dayBadge] and grows with the
 * font so the number never clips. Talkback reads the full date, unless [announce] is false: the
 * parent describes the day (the Month cell), and saying it twice would be noise.
 */
@Composable
fun DayBadge(
    date: LocalDate,
    modifier: Modifier = Modifier,
    state: DayBadgeState = DayBadgeState.NORMAL,
    announce: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        when (state) {
            DayBadgeState.TODAY -> scheme.primary
            DayBadgeState.SELECTED -> scheme.primaryContainer
            else -> Color.Transparent
        },
        tween(Motion.SHORT_MS),
        label = "dayBadgeFill"
    )
    val content = when (state) {
        DayBadgeState.TODAY -> scheme.onPrimary
        DayBadgeState.SELECTED -> scheme.onPrimaryContainer
        DayBadgeState.DIMMED -> scheme.onSurfaceVariant.copy(alpha = DIMMED_ALPHA)
        DayBadgeState.NORMAL -> scheme.onSurface
    }
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        .withLocale(LocalLocale.current.platformLocale)
    val full = date.format(formatter)
    val description = if (state == DayBadgeState.TODAY) {
        stringResource(R.string.cal_day_today, full)
    } else {
        full
    }
    val clickable = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    val shape = when (state) {
        DayBadgeState.TODAY -> Modifier.todayBadge(fill)
        else -> Modifier.background(fill, CircleShape)
    }
    Box(
        modifier
            .then(clickable)
            .clearAndSetSemantics {
                if (announce) {
                    contentDescription = description
                    selected = state == DayBadgeState.SELECTED || state == DayBadgeState.TODAY
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(rememberDayBadgeSize())
                .then(shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                date.dayOfMonth.toString(),
                style = MaterialTheme.calendarType.dayNumber,
                color = content
            )
        }
    }
}

/**
 * Today stands out by its outline too, not only by its color: a circle with soft waves. A drawing
 * and not a Shape, because some phones draw the outline of a Shape with jagged edges.
 */
@Composable
internal fun Modifier.todayBadge(color: Color): Modifier = paint(
    painterResource(R.drawable.today_badge),
    contentScale = ContentScale.FillBounds,
    colorFilter = ColorFilter.tint(color)
)

private const val DIMMED_ALPHA = 0.8f

/**
 * The side of the circle: [Dimens.dayBadge], or the height of the number plus a little air when
 * the font is large enough to need more (200 % would clip a fixed 32 dp).
 */
@Composable
fun rememberDayBadgeSize(): Dp {
    val density = LocalDensity.current
    val style = MaterialTheme.calendarType.dayNumber
    return remember(density, style) {
        maxOf(Dimens.dayBadge, with(density) { style.lineHeight.toDp() } + Spacing.s)
    }
}

@ComponentPreviews
@Composable
internal fun DayBadgePreview() {
    PreviewSurface {
        Row(Modifier.padding(Spacing.s), verticalAlignment = Alignment.CenterVertically) {
            val date = PreviewToday
            DayBadgeState.entries.forEach { DayBadge(date, state = it, onClick = {}) }
        }
    }
}
