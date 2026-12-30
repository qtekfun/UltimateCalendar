// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.ui.theme.CalendarShapes
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import com.alforjadigital.ultimatecalendar.ui.theme.rememberEventChipColors

private const val TITLE_LINES = 2

/** The place of a card among the events of its day: the group is round outside, tight inside. */
data class CardPlace(val isFirst: Boolean, val isLast: Boolean) {
    internal val shape: Shape
        get() {
            val top = if (isFirst) CalendarShapes.groupCorner else CalendarShapes.groupInnerCorner
            val bottom = if (isLast) CalendarShapes.groupCorner else CalendarShapes.groupInnerCorner
            return RoundedCornerShape(top, top, bottom, bottom)
        }

    companion object {
        fun of(index: Int, count: Int) = CardPlace(index == 0, index == count - 1)
    }
}

/**
 * An event as a row of a day's group: the title, a [detail] line (time and place) and, at the
 * end, a [cue] such as "Now". A screen reader says [spoken] instead of all of it.
 */
@Composable
@Suppress("LongParameterList")
fun EventCard(
    title: String,
    detail: String,
    color: Int,
    spoken: String,
    place: CardPlace,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    display: EventDisplay = EventDisplay.of(null),
    cue: String? = null,
    selected: Boolean = false
) {
    val colors = rememberEventChipColors(color, display)
    val shape = remember(place) { place.shape }
    val strike = if (colors.strikeThrough) TextDecoration.LineThrough else null
    val ring = if (selected) MaterialTheme.colorScheme.primary else colors.border
    val width = if (selected) Dimens.selectedBorder else Dimens.chipBorder
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.eventCard)
            .clip(shape)
            .background(colors.container)
            .then(if (ring != null) Modifier.border(width, ring, shape) else Modifier)
            .clickable(
                onClickLabel = stringResource(R.string.agenda_open_event),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { this.selected = selected }
            .padding(horizontal = Spacing.l, vertical = Spacing.s),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            Modifier.clearAndSetSemantics { contentDescription = spoken },
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.content,
                    maxLines = TITLE_LINES,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = strike
                )
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.content,
                    maxLines = TITLE_LINES,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = strike
                )
            }
            if (cue != null) CueTag(cue)
        }
    }
}

@Composable
private fun CueTag(text: String) {
    Text(
        text,
        Modifier
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = Spacing.s, vertical = Spacing.xs),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onPrimary,
        maxLines = 1
    )
}
