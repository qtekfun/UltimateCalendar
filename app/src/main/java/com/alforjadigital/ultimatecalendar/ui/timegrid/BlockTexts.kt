// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.timegrid

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.ui.theme.calendarType

@Composable
internal fun TitleAndTime(
    instance: EventInstance,
    time: String,
    zoneTag: String?,
    paint: EventPaint
) {
    Text(
        instance.title.ifBlank { stringResource(R.string.timegrid_untitled) },
        style = MaterialTheme.calendarType.eventTitle,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textDecoration = strike(paint)
    )
    listOfNotNull(time, zoneTag).forEach {
        Text(
            it,
            style = MaterialTheme.calendarType.eventDetail,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textDecoration = strike(paint)
        )
    }
}

/** A short event: "Team standup, 9:30" in the only line there is. */
@Composable
internal fun OneLine(instance: EventInstance, from: String, paint: EventPaint) {
    val title = instance.title.ifBlank { stringResource(R.string.timegrid_untitled) }
    Text(
        "$title, $from",
        style = MaterialTheme.calendarType.eventTitle,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textDecoration = strike(paint)
    )
}

/** The title alone, as many lines as the block has: beside other days a time would never fit. */
@Composable
internal fun NarrowTitle(instance: EventInstance, paint: EventPaint, height: Dp) {
    val line = with(LocalDensity.current) {
        MaterialTheme.calendarType.eventDetail.lineHeight.toDp()
    }
    // Whole lines only: half a line at the bottom is noise.
    val lines = ((height - BLOCK_PADDING * 2) / line).toInt().coerceAtLeast(1)
    Text(
        instance.title.ifBlank { stringResource(R.string.timegrid_untitled) },
        style = MaterialTheme.calendarType.eventDetail.copy(
            fontWeight = FontWeight.SemiBold,
            // With no second line, a hyphen would only take the place of a letter.
            hyphens = if (lines > 1) Hyphens.Auto else Hyphens.None,
            // Fills each line before the next: there are few letters to a line.
            lineBreak = LineBreak.Simple
        ),
        maxLines = lines,
        softWrap = lines > 1,
        overflow = TextOverflow.Clip,
        textDecoration = strike(paint)
    )
}
