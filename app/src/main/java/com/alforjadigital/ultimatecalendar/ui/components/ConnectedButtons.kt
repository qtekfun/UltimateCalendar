// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing

/** Above this font size the buttons go one under another: side by side the words would be cut. */
private const val STACK_FONT_SCALE = 1.15f
private const val CHOSEN_WEIGHT = 1.35f
private val OuterCorner = 28.dp
private val InnerCorner = 12.dp
private val MarkSize = 18.dp

/** One of a few answers: the chosen one is filled and round, [busy] shows it is being sent. */
data class ConnectedOption(
    val label: String,
    val onClick: () -> Unit,
    val chosen: Boolean = false,
    val busy: Boolean = false,
    val enabled: Boolean = true,
    /** What a screen reader says instead of [label]. */
    val spoken: String? = null,
    /** "Selected", "Sending": the state in words. */
    val state: String? = null
)

/** Large buttons joined in one row, each an answer to the same question. */
@Composable
fun ConnectedButtons(options: List<ConnectedOption>, modifier: Modifier = Modifier) {
    if (LocalDensity.current.fontScale > STACK_FONT_SCALE) {
        Column(modifier.fillMaxWidth(), Arrangement.spacedBy(Spacing.xs)) {
            options.forEach {
                ConnectedButton(it, RoundedCornerShape(InnerCorner), Modifier.fillMaxWidth())
            }
        }
    } else {
        Row(modifier.fillMaxWidth(), Arrangement.spacedBy(Spacing.xs)) {
            options.forEachIndexed { index, option ->
                val start = if (index == 0) OuterCorner else InnerCorner
                val end = if (index == options.lastIndex) OuterCorner else InnerCorner
                ConnectedButton(
                    option,
                    RoundedCornerShape(start, end, end, start),
                    Modifier.weight(if (option.chosen) CHOSEN_WEIGHT else 1f)
                )
            }
        }
    }
}

@Composable
private fun ConnectedButton(option: ConnectedOption, shape: Shape, modifier: Modifier) {
    val marked = option.chosen || option.busy
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = option.onClick,
        modifier = modifier.heightIn(min = Dimens.answerButton).semantics {
            option.spoken?.let { contentDescription = it }
            option.state?.let { stateDescription = it }
        },
        enabled = option.enabled,
        shape = if (marked) CircleShape else shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (marked) scheme.primary else scheme.secondaryContainer,
            contentColor = if (marked) scheme.onPrimary else scheme.onSecondaryContainer
        ),
        contentPadding = PaddingValues(horizontal = Spacing.s)
    ) {
        when {
            option.busy -> CircularProgressIndicator(
                Modifier.size(MarkSize),
                color = scheme.onPrimary,
                strokeWidth = Spacing.xxs
            )

            option.chosen ->
                Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(MarkSize))
        }
        if (marked) Spacer(Modifier.width(Spacing.xs))
        Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
