// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.agenda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.accessibility.SpokenTime
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaCue
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaEntry
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaItem
import com.alforjadigital.ultimatecalendar.domain.agenda.AgendaSlot
import com.alforjadigital.ultimatecalendar.domain.model.EventInstance
import com.alforjadigital.ultimatecalendar.ui.components.CardPlace
import com.alforjadigital.ultimatecalendar.ui.components.EventCard
import com.alforjadigital.ultimatecalendar.ui.components.eventSpeech
import com.alforjadigital.ultimatecalendar.ui.components.spokenClock
import com.alforjadigital.ultimatecalendar.ui.components.todayBadge
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** "October 2026" above the first day with events of a month. */
@Composable
internal fun AgendaMonthDivider(month: YearMonth, modifier: Modifier = Modifier) {
    val locale = LocalLocale.current.platformLocale
    Text(
        month.format(DateTimeFormatter.ofPattern("LLLL y", locale))
            .replaceFirstChar { it.titlecase(locale) },
        modifier
            .fillMaxWidth()
            .padding(start = Spacing.l, end = Spacing.l, top = Spacing.l, bottom = Spacing.xs)
            .semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

/** The weekday and the large number of a day, beside its first event; today's is scalloped. */
@Composable
private fun DayColumn(date: LocalDate, isToday: Boolean, modifier: Modifier = Modifier) {
    val locale = LocalLocale.current.platformLocale
    val full = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
    val spoken = if (isToday) stringResource(R.string.cal_day_today, full) else full
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.clearAndSetSemantics {
            heading()
            contentDescription = spoken
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            style = MaterialTheme.typography.labelMedium,
            color = if (isToday) scheme.primary else scheme.onSurfaceVariant,
            maxLines = 1
        )
        val number = MaterialTheme.typography.titleLarge
        // Grows with the font: a fixed size would clip the number at 200 %.
        val side = maxOf(
            Dimens.largeDayBadge,
            with(LocalDensity.current) { number.lineHeight.toDp() } + Spacing.m
        )
        Box(
            if (isToday) {
                Modifier.requiredSize(side).todayBadge(scheme.primary)
            } else {
                Modifier
            },
            Alignment.Center
        ) {
            Text(
                date.dayOfMonth.toString(),
                style = number,
                color = if (isToday) scheme.onPrimary else scheme.onSurface,
                maxLines = 1
            )
        }
    }
}

/** The moment the agenda is drawn at: today and the time, for "Now" and "In 25 min". */
internal data class AgendaMoment(val today: LocalDate, val now: Instant)

/**
 * One event of a day: a card of the day's group, with the day itself beside the first one. All
 * the rows of a day leave the same column free, so the cards line up.
 */
@Composable
internal fun AgendaEventRow(
    row: AgendaItem.EventRow,
    zone: ZoneId,
    moment: AgendaMoment,
    onOpen: (EventInstance) -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val entry = row.entry
    val event = entry.instance
    val zoneTag = entry.otherZone?.let { ownZoneTag(entry, it) }
    val cue = AgendaCue.of(entry, row.date, moment.now, zone)?.label()
    val detail = listOfNotNull(
        timeLine(entry.slot, zone),
        zoneTag,
        event.location?.takeIf { it.isNotBlank() }
    ).joinToString(SEPARATOR)
    val speech = eventSpeech(event, spokenSlot(entry.slot, zone), zoneTag)
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = Spacing.s, end = Spacing.l)
            .padding(top = if (row.isFirst) 0.dp else Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Box(Modifier.width(Dimens.dayColumn), Alignment.TopCenter) {
            if (row.isFirst) DayColumn(row.date, isToday = row.date == moment.today)
        }
        EventCard(
            title = event.title.ifBlank { stringResource(R.string.timegrid_untitled) },
            detail = detail,
            color = entry.color ?: MaterialTheme.colorScheme.primary.toArgb(),
            spoken = listOfNotNull(speech, cue).joinToString(", "),
            place = CardPlace(row.isFirst, row.isLast),
            onClick = { onOpen(event) },
            modifier = Modifier.weight(1f),
            display = EventDisplay.of(event.selfStatus),
            cue = cue,
            selected = selected
        )
    }
}

private const val SEPARATOR = " · "

@Composable
private fun AgendaCue.label(): String = when (this) {
    AgendaCue.Now -> stringResource(R.string.agenda_cue_now)
    is AgendaCue.Soon -> stringResource(R.string.agenda_cue_soon, minutes)
}

private fun timeFormat() = DateTimeFormatter.ofLocalizedTime(
    FormatStyle.SHORT
).withLocale(Locale.getDefault())

private fun Instant.timeIn(zone: ZoneId): String = atZone(zone).format(timeFormat())

/** The visible time of an entry, in the device's [zone]. */
@Composable
private fun timeLine(slot: AgendaSlot, zone: ZoneId): String {
    fun at(instant: Instant) = instant.timeIn(zone)
    return when (slot) {
        AgendaSlot.AllDay -> stringResource(R.string.cal_all_day)
        is AgendaSlot.Span -> stringResource(R.string.agenda_span, at(slot.start), at(slot.end))
        is AgendaSlot.From -> at(slot.start)
        is AgendaSlot.Until -> stringResource(R.string.agenda_until, at(slot.end))
    }
}

private fun spokenSlot(slot: AgendaSlot, zone: ZoneId): SpokenTime = when (slot) {
    AgendaSlot.AllDay -> SpokenTime.AllDay

    is AgendaSlot.Span -> SpokenTime.Range(
        spokenClock(slot.start, zone),
        spokenClock(slot.end, zone)
    )

    is AgendaSlot.From -> SpokenTime.Start(spokenClock(slot.start, zone))

    is AgendaSlot.Until -> SpokenTime.Until(spokenClock(slot.end, zone))
}

/** "18:00 JST": the start of the event as its own zone shows it. */
private fun ownZoneTag(entry: AgendaEntry, ownZone: ZoneId): String {
    val locale = Locale.getDefault()
    val start = when (val slot = entry.slot) {
        is AgendaSlot.Span -> slot.start
        is AgendaSlot.From -> slot.start
        is AgendaSlot.Until -> slot.end
        AgendaSlot.AllDay -> return ownZone.getDisplayName(TextStyle.SHORT, locale)
    }
    val clock = start.atZone(ownZone)
    return clock.format(timeFormat()) + " " + clock.format(DateTimeFormatter.ofPattern("z", locale))
}
