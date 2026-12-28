// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.invitations

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.invitations.InvitationAnswer
import com.alforjadigital.ultimatecalendar.ui.components.ConnectedButtons
import com.alforjadigital.ultimatecalendar.ui.components.ConnectedOption
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing

internal fun InvitationAnswer.label(): Int = when (this) {
    InvitationAnswer.ACCEPT -> R.string.invitation_accept
    InvitationAnswer.MAYBE -> R.string.invitation_maybe
    InvitationAnswer.DECLINE -> R.string.invitation_decline
}

/**
 * The answers as actions of the card, so a screen reader user can answer from the actions menu
 * without walking through the three buttons of every card.
 */
internal fun answerActions(
    labels: Map<InvitationAnswer, String>,
    onAnswer: (InvitationAnswer) -> Unit
): List<CustomAccessibilityAction> = InvitationAnswer.entries.map { answer ->
    CustomAccessibilityAction(labels.getValue(answer)) {
        onAnswer(answer)
        true
    }
}

/** Accept, Maybe and Decline; each says which event it answers ("Accept: Project kickoff"). */
@Composable
internal fun AnswerButtons(
    title: String,
    labels: Map<InvitationAnswer, String>,
    onAnswer: (InvitationAnswer) -> Unit
) {
    ConnectedButtons(
        InvitationAnswer.entries.map { answer ->
            val label = labels.getValue(answer)
            ConnectedOption(
                label = label,
                onClick = { onAnswer(answer) },
                spoken = stringResource(R.string.invitation_answer_for, label, title)
            )
        },
        Modifier.padding(top = Spacing.m)
    )
}
