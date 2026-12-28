// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.ui.shell.label
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Elevations
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing

/** The bar's test tag: the views are also in the drawer of wide windows, with the same names. */
const val VIEW_BAR_TAG = "viewBar"

/** Above this font size the four names do not fit beside each other: the bar shows icons. */
private const val ICONS_FROM_FONT_SCALE = 1.2f
private const val SELECTED_WEIGHT = 1.2f

/**
 * The room the floating bar takes at the bottom of the window. Views draw behind the bar and
 * leave this much after their last row, so everything can be scrolled clear of it.
 */
val LocalFloatingBarSpace = staticCompositionLocalOf<Dp> { 0.dp }

/** What each place of the bar shows: "Week" gives its place to "3 days" while that is on. */
internal fun viewBarEntries(current: CalendarView): List<CalendarView> = listOf(
    CalendarView.AGENDA,
    CalendarView.DAY,
    if (current == CalendarView.THREE_DAYS) CalendarView.THREE_DAYS else CalendarView.WEEK,
    CalendarView.MONTH
)

/** What a long press on [view] opens: Week and 3 days lead to each other, the rest to nothing. */
internal fun viewBarAlternative(view: CalendarView): CalendarView? = when (view) {
    CalendarView.WEEK -> CalendarView.THREE_DAYS
    CalendarView.THREE_DAYS -> CalendarView.WEEK
    CalendarView.AGENDA, CalendarView.DAY, CalendarView.MONTH -> null
}

/** The floating bar of a phone: the views in a pill, and the Create button beside it. */
@Composable
fun ViewBar(
    view: CalendarView,
    onSelect: (CalendarView) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.padding(horizontal = Spacing.l, vertical = Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            Modifier.widthIn(max = Dimens.viewBarMaxWidth).weight(1f, fill = false),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowElevation = Elevations.fab
        ) {
            Row(
                Modifier
                    .height(Dimens.viewBar)
                    .padding(Spacing.s)
                    .selectableGroup()
                    .testTag(VIEW_BAR_TAG)
            ) {
                viewBarEntries(view).forEach { ViewTab(it, it == view, onSelect) }
            }
        }
        val create = stringResource(R.string.shell_create)
        FloatingActionButton(
            onClick = onCreate,
            modifier = Modifier.size(Dimens.viewBar).semantics { contentDescription = create },
            shape = MaterialTheme.shapes.large
        ) { Icon(Icons.Filled.Add, contentDescription = null) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowScope.ViewTab(
    view: CalendarView,
    isSelected: Boolean,
    onSelect: (CalendarView) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        if (isSelected) colors.primary else colors.primary.copy(alpha = 0f),
        MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "viewTab"
    )
    val content = if (isSelected) colors.onPrimary else colors.onSurfaceVariant
    val name = stringResource(view.label())
    val alternative = viewBarAlternative(view)
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier
            .weight(if (isSelected) SELECTED_WEIGHT else 1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(background)
            .combinedClickable(
                role = Role.Tab,
                onLongClickLabel = alternative?.let { stringResource(it.label()) },
                onLongClick = alternative?.let {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelect(it)
                    }
                },
                onClick = { onSelect(view) }
            )
            .semantics { selected = isSelected },
        Alignment.Center
    ) {
        if (LocalDensity.current.fontScale > ICONS_FROM_FONT_SCALE) {
            Icon(CalendarIcons.of(view), contentDescription = name, tint = content)
        } else {
            Text(
                name,
                color = content,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@ComponentPreviews
@Composable
internal fun ViewBarPreview() {
    PreviewSurface { ViewBar(CalendarView.WEEK, onSelect = {}, onCreate = {}) }
}
