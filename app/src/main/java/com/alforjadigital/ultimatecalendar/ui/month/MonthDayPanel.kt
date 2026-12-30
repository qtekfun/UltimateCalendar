// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.month

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.domain.month.MonthBar
import com.alforjadigital.ultimatecalendar.ui.components.CardPlace
import com.alforjadigital.ultimatecalendar.ui.components.EventCard
import com.alforjadigital.ultimatecalendar.ui.components.LocalFloatingBarSpace
import com.alforjadigital.ultimatecalendar.ui.components.eventSpeech
import com.alforjadigital.ultimatecalendar.ui.components.spokenTimeOf
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** On a wide window the "+" button floats over the end of the list. */
private val CreateButtonRoom = 96.dp

/** The events of the chosen day under or beside the month: a tap opens one, "Open day" goes to its Day. */
@Composable
internal fun MonthDayPanel(
    day: DaySheet,
    zone: ZoneId,
    callbacks: MonthCallbacks,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column {
            PanelHeader(day.date, onOpen = { callbacks.onOpenDay(day.date) })
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Spacing.l,
                    end = Spacing.l,
                    bottom = maxOf(LocalFloatingBarSpace.current, CreateButtonRoom)
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                if (day.bars.isEmpty()) item { NothingPlanned() }
                itemsIndexed(day.bars) { index, bar ->
                    val place = CardPlace.of(index, day.bars.size)
                    PanelEvent(bar, place, zone, callbacks.onOpenEvent)
                }
            }
        }
    }
}

@Composable
private fun PanelHeader(date: LocalDate, onOpen: () -> Unit) {
    val locale = LocalLocale.current.platformLocale
    Row(
        Modifier.fillMaxWidth().padding(start = Spacing.xl, end = Spacing.s, top = Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            date.format(DateTimeFormatter.ofPattern("EEEE d", locale))
                .replaceFirstChar { it.titlecase(locale) },
            Modifier.weight(1f).semantics {
                heading()
                // Says which day the list is about after choosing one above.
                liveRegion = LiveRegionMode.Polite
            },
            style = MaterialTheme.typography.titleMedium
        )
        TextButton(onOpen, Modifier.heightIn(min = Dimens.minTouch)) {
            Text(stringResource(R.string.month_day_sheet_open))
        }
    }
}

@Composable
private fun NothingPlanned() {
    Text(
        stringResource(R.string.month_nothing),
        Modifier.padding(horizontal = Spacing.s),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PanelEvent(
    bar: MonthBar,
    place: CardPlace,
    zone: ZoneId,
    onOpen: (EventInstance) -> Unit
) {
    val event = bar.instance
    val location = event.location?.takeIf { it.isNotBlank() }
    EventCard(
        title = event.displayTitle(),
        detail = listOfNotNull(timeDetail(event, zone), location).joinToString(" · "),
        color = bar.argb(),
        spoken = eventSpeech(event, spokenTimeOf(event.time, zone)),
        place = place,
        onClick = { onOpen(event) },
        display = EventDisplay.of(event.selfStatus)
    )
}
