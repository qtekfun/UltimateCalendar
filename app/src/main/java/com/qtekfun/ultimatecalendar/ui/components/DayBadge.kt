// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import com.qtekfun.ultimatecalendar.R
import com.qtekfun.ultimatecalendar.ui.theme.Dimens
import com.qtekfun.ultimatecalendar.ui.theme.Motion
import com.qtekfun.ultimatecalendar.ui.theme.Spacing
import com.qtekfun.ultimatecalendar.ui.theme.calendarType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
                // Painted, not clipped: a clip to this outline leaves jagged edges.
                .background(
                    fill,
                    if (state == DayBadgeState.TODAY) TodayShape else CircleShape
                ),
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

/** Today stands out by its outline too, not only by its color: a circle with soft waves. */
internal val TodayShape: Shape = GenericShape { size, _ ->
    val radius = size.minDimension / 2
    for (step in 0 until WAVE_STEPS) {
        val angle = 2 * PI * step / WAVE_STEPS
        val reach = radius * (1 - WAVE_DEPTH * (1 - cos(angle * WAVES)))
        val x = (size.width / 2 + reach * sin(angle)).toFloat()
        val y = (size.height / 2 - reach * cos(angle)).toFloat()
        if (step == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private const val WAVES = 9
private const val WAVE_DEPTH = 0.045
private const val WAVE_STEPS = 360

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
