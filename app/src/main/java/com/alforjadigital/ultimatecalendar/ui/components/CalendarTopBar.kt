// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.ui.shell.label
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Motion
import com.alforjadigital.ultimatecalendar.ui.theme.calendarType
import java.time.LocalDate

private const val MAX_BADGE = 99
private const val FLIPPED = 180f

/** Brings the badge from the corner of the 48 dp target to the edge of the round button. */
private val BadgeInset = 4.dp

/** How the header adapts to the window: on a phone the views are in the floating bar. */
@Immutable
data class TopBarLayout(
    /** Wide windows: the menu button at the start, beside its side drawer. */
    val menuAtStart: Boolean = false,
    /** Wide windows have no floating bar: the view menu goes here. */
    val showViews: Boolean = false,
    /** Whether "Today" is offered: a phone hides it while today is on screen. */
    val showToday: Boolean = true
)

/**
 * The header of the calendar: a large "October" (opens the date picker; the arrow flips while
 * [pickerOpen]) that a screen reader hears as [fullTitle], an optional [subtitle] such as the week
 * number, the Today button with today's number, the Refresh button (when [onRefresh] is given: a
 * narrow bar has no room for it), search, the invitations tray with its count and the menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Suppress("LongParameterList")
fun CalendarTopBar(
    title: String,
    today: LocalDate,
    view: CalendarView,
    pendingInvitations: Int,
    onOpenDrawer: () -> Unit,
    onTitleClick: () -> Unit,
    onSelectView: (CalendarView) -> Unit,
    onToday: () -> Unit,
    onSearch: () -> Unit,
    onInvitations: () -> Unit,
    modifier: Modifier = Modifier,
    fullTitle: String = title,
    subtitle: String? = null,
    pickerOpen: Boolean = false,
    layout: TopBarLayout = TopBarLayout(),
    menuOpen: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false
) {
    val pickDescription = stringResource(R.string.shell_pick_date, fullTitle)
    val arrow by animateFloatAsState(
        if (pickerOpen) FLIPPED else 0f,
        tween(Motion.SHORT_MS),
        label = "titleArrow"
    )
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(MaterialTheme.colorScheme.surface),
        navigationIcon = { if (layout.menuAtStart) MenuButton(menuOpen, onOpenDrawer) },
        title = { TitleButton(title, subtitle, pickDescription, arrow, onTitleClick) },
        actions = {
            if (layout.showViews) ViewSwitcher(view, onSelectView)
            if (layout.showToday) TodayButton(today, onToday)
            if (onRefresh != null) RefreshButton(refreshing, onRefresh)
            HeaderButton(onSearch) {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = stringResource(R.string.shell_search)
                )
            }
            InvitationsTray(pendingInvitations, onInvitations)
            if (!layout.menuAtStart) MenuButton(menuOpen, onOpenDrawer)
        }
    )
}

/** A round button of the header, on a soft tone of the surface. */
@Composable
internal fun HeaderButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        content = content
    )
}

/** Opens the drawer; on a wide window it also hides the side one ([open]). */
@Composable
private fun MenuButton(open: Boolean, onClick: () -> Unit) {
    val label = if (open) R.string.shell_close_drawer else R.string.shell_open_drawer
    HeaderButton(onClick) {
        Icon(Icons.Filled.Menu, contentDescription = stringResource(label))
    }
}

/** The glyph of the current view; opens a menu with every view, the current one ticked. */
@Composable
fun ViewSwitcher(
    view: CalendarView,
    onSelect: (CalendarView) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    val name = stringResource(view.label())
    Column(modifier) {
        HeaderButton(onClick = { open = true }) {
            Icon(
                CalendarIcons.of(view),
                contentDescription = stringResource(R.string.shell_switch_view, name)
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            CalendarView.entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(stringResource(entry.label())) },
                    leadingIcon = { Icon(CalendarIcons.of(entry), contentDescription = null) },
                    trailingIcon = {
                        if (entry == view) Icon(Icons.Filled.Check, contentDescription = null)
                    },
                    modifier = Modifier.semantics { if (entry == view) contentDescription = name },
                    onClick = {
                        open = false
                        onSelect(entry)
                    }
                )
            }
        }
    }
}

@Composable
private fun InvitationsTray(count: Int, onClick: () -> Unit) {
    val description = if (count > 0) {
        pluralStringResource(R.plurals.shell_invitations_pending, count, count)
    } else {
        stringResource(R.string.shell_invitations)
    }
    // The badge goes around the button: inside, its round shape would clip it.
    BadgedBox(
        badge = {
            if (count > 0) {
                Badge(
                    Modifier.offset(x = -BadgeInset, y = BadgeInset).clearAndSetSemantics {}
                ) { Text(if (count > MAX_BADGE) "$MAX_BADGE+" else count.toString()) }
            }
        }
    ) {
        HeaderButton(onClick) { Icon(Icons.Filled.Email, contentDescription = description) }
    }
}

@ComponentPreviews
@Composable
internal fun CalendarTopBarPreview() {
    PreviewSurface {
        Column {
            CalendarTopBar(
                title = "October",
                fullTitle = "October 2026",
                today = PreviewToday,
                view = CalendarView.WEEK,
                pendingInvitations = 3,
                onOpenDrawer = {},
                onTitleClick = {},
                onSelectView = {},
                onToday = {},
                onSearch = {},
                onInvitations = {},
                subtitle = "Week 41"
            )
        }
    }
}

private const val TITLE_MAX_FONT_SCALE = 1.3f

@Composable
private fun TitleButton(
    title: String,
    subtitle: String?,
    description: String,
    arrowDegrees: Float,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .heightIn(min = Dimens.minTouch)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The bar is one 64 dp row shared with up to six 48 dp buttons, so the title stops growing
        // at 130 %; the screen reader still says all of it and the period is repeated in the view.
        val density = LocalDensity.current
        val capped = remember(density) {
            Density(density.density, minOf(density.fontScale, TITLE_MAX_FONT_SCALE))
        }
        CompositionLocalProvider(LocalDensity provides capped) {
            Column(Modifier.weight(1f, fill = false)) {
                Text(
                    title,
                    style = MaterialTheme.calendarType.monthTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.calendarType.caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, Modifier.rotate(arrowDegrees))
    }
}
