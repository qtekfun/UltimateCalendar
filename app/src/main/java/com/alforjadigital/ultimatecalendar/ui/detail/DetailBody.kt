// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.data.sync.ReplyUpload
import com.alforjadigital.ultimatecalendar.domain.detail.EventDetail
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.ui.components.CalendarColorDot
import com.alforjadigital.ultimatecalendar.ui.components.SectionHeader
import com.alforjadigital.ultimatecalendar.ui.theme.CalendarShapes
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing

/**
 * Everything the event detail shows (RF-04), top to bottom: the head (title, when and repetition)
 * in the event's color, video call, answer buttons (and whether the answer has left the phone),
 * place, reminders, calendar, description and attendees. A part with nothing to say is left out.
 */
@Composable
internal fun DetailBody(
    detail: EventDetail,
    words: DetailWords,
    responding: AttendeeStatus?,
    upload: ReplyUpload?,
    actions: DetailActions,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Hero(detail, words)
        Column(
            Modifier
                .widthIn(max = Dimens.readingMaxWidth)
                .fillMaxWidth()
                .padding(top = Spacing.s)
        ) {
            if (detail.joinUrl != null) JoinButton { actions.onOpenUri(detail.joinUrl) }
            if (detail.canRespond) {
                ResponseButtons(detail.self?.status, responding, actions.onRespond)
                upload?.let { ReplyUploadLine(it, actions.onSendNow) }
            }
            FactGroup(facts(detail, words, actions))
            Description(detail, actions)
            detail.attendees?.let { AttendeeSection(it, Modifier.padding(top = Spacing.s)) }
        }
    }
}

private fun facts(
    detail: EventDetail,
    words: DetailWords,
    actions: DetailActions
): List<@Composable () -> Unit> = buildList {
    if (detail.location != null) add { Place(detail, actions) }
    if (detail.reminders.isNotEmpty()) {
        add {
            DetailRow(leading = { RowIcon(Icons.Filled.Notifications) }) {
                detail.reminders.forEach {
                    Text(words.reminder(it), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
    if (detail.calendar != null) add { CalendarLine(detail) }
}

/** The title, when it is and how it repeats, on the event's color. */
@Composable
private fun Hero(detail: EventDetail, words: DetailWords) {
    val colors = heroColors(detail)
    Box(
        Modifier.fillMaxWidth().background(colors.container, CalendarShapes.hero),
        Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = Dimens.readingMaxWidth)
                .fillMaxWidth()
                .padding(
                    start = Spacing.xl,
                    end = Spacing.xl,
                    top = Spacing.s,
                    bottom = Spacing.xl
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                detail.title.ifBlank { stringResource(R.string.detail_no_title) },
                style = MaterialTheme.typography.headlineLarge,
                color = colors.content,
                modifier = Modifier.padding(bottom = Spacing.s).semantics { heading() }
            )
            words.whenLines(detail.time).forEach { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.content
                )
            }
            if (detail.repeat.isNotEmpty()) {
                Text(
                    words.repeat(detail.repeat),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.content
                )
                Text(
                    stringResource(R.string.detail_series_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.content
                )
            }
        }
    }
}

@Composable
private fun JoinButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.l, vertical = Spacing.s)
            .heightIn(min = Dimens.answerButton)
    ) {
        Icon(Icons.Filled.Call, contentDescription = null)
        Text(stringResource(R.string.detail_join), Modifier.padding(start = Spacing.s))
    }
}

@Composable
private fun Place(detail: EventDetail, actions: DetailActions) {
    val location = detail.location ?: return
    val target = detail.mapUri ?: detail.locationUrl
    DetailRow(
        leading = { RowIcon(Icons.Filled.LocationOn) },
        onClick = target?.let { uri -> { actions.onOpenUri(uri) } },
        onClickLabel = stringResource(
            if (detail.mapUri != null) R.string.detail_open_map else R.string.detail_open_link
        )
    ) {
        Text(location, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun CalendarLine(detail: EventDetail) {
    val calendar = detail.calendar ?: return
    DetailRow(leading = { CalendarColorDot(detail.color ?: calendar.color) }) {
        Text(
            stringResource(
                R.string.detail_calendar_line,
                calendar.displayName,
                calendar.account.name
            ),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/** The description, selectable, with its links tappable. */
@Composable
private fun Description(detail: EventDetail, actions: DetailActions) {
    val text = detail.description ?: return
    val style = TextLinkStyles(
        SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        )
    )
    val annotated = buildAnnotatedString {
        append(text)
        detail.descriptionLinks.forEach { link ->
            addLink(
                LinkAnnotation.Url(link.url, style) { actions.onOpenUri(link.url) },
                link.start,
                link.end
            )
        }
    }
    SectionHeader(stringResource(R.string.detail_description))
    SelectionContainer(Modifier.padding(horizontal = Spacing.xl)) {
        Text(
            annotated,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}
