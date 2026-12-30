// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.layout.WidthClass
import com.alforjadigital.ultimatecalendar.domain.model.CalendarInfo
import com.alforjadigital.ultimatecalendar.domain.navigation.AccountCalendars
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.ui.adaptive.currentAdaptiveLayout
import com.alforjadigital.ultimatecalendar.ui.components.CalendarCheckRow
import com.alforjadigital.ultimatecalendar.ui.components.CalendarIcons
import com.alforjadigital.ultimatecalendar.ui.components.SectionHeader
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Motion
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing

private val ItemPadding = Spacing.m
private const val COLLAPSED_ARROW = -90f

/**
 * The drawer (RF-02), laid out like Google Calendar's: the views, then the calendars of each
 * account (a collapsible section, a colored checkbox per calendar), then Settings and Help.
 * [onClose] runs after a choice that leaves the drawer. A [side] drawer sits beside the view
 * instead of over it.
 */
@Composable
fun ShellDrawer(
    state: ShellUiState,
    actions: ShellActions,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    side: Boolean = false
) {
    val sheet = modifier.widthIn(max = Dimens.drawerMaxWidth)
    if (side) {
        DismissibleDrawerSheet(sheet) { DrawerItems(state, actions, onClose, side) }
    } else {
        ModalDrawerSheet(sheet) { DrawerItems(state, actions, onClose, side) }
    }
}

@Composable
private fun DrawerItems(
    state: ShellUiState,
    actions: ShellActions,
    onClose: () -> Unit,
    side: Boolean
) {
    val compact = currentAdaptiveLayout().widthClass == WidthClass.COMPACT
    LazyColumn {
        item {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = Spacing.xl, vertical = Spacing.l)
                    .semantics { heading() }
            )
        }
        // A phone has the views in the floating bar; only "3 days", which hides behind a long press
        // there, is also here.
        items(if (side) CalendarView.entries else listOf(CalendarView.THREE_DAYS)) { view ->
            NavigationDrawerItem(
                icon = { Icon(CalendarIcons.of(view), contentDescription = null) },
                label = { Text(stringResource(view.label())) },
                selected = view == state.view,
                onClick = {
                    actions.onSelectView(view)
                    onClose()
                },
                modifier = Modifier.padding(horizontal = ItemPadding)
            )
        }
        // A narrow screen has no room for the button in the header.
        if (compact) {
            item { RefreshItem(state.refreshing, actions, onClose) }
        }
        item { Divider() }
        item { SectionHeader(stringResource(R.string.shell_calendars)) }
        when {
            state.calendarsFailed ->
                item { Message(stringResource(R.string.shell_calendars_failed)) }

            state.accounts.isEmpty() ->
                item { Message(stringResource(R.string.shell_calendars_none)) }

            else -> items(
                state.accounts,
                key = { "account:${it.account.type}:${it.account.name}" }
            ) { group -> AccountSection(group, actions) }
        }
        item { Divider() }
        item { Footer(actions, onClose) }
    }
}

@Composable
private fun RefreshItem(refreshing: Boolean, actions: ShellActions, onClose: () -> Unit) {
    val busy = stringResource(R.string.refresh_in_progress)
    NavigationDrawerItem(
        icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
        label = { Text(stringResource(R.string.refresh_action)) },
        selected = false,
        onClick = {
            if (!refreshing) actions.onRefresh()
            onClose()
        },
        modifier = Modifier
            .padding(horizontal = ItemPadding)
            .semantics { if (refreshing) stateDescription = busy }
    )
}

@Composable
private fun Divider() {
    HorizontalDivider(Modifier.padding(vertical = Spacing.s, horizontal = Spacing.l))
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.s)
    )
}

/** One account: its name (tap to fold) and its calendars with colored checkboxes. */
@Composable
private fun AccountSection(group: AccountCalendars, actions: ShellActions) {
    // The subscriptions' group has no account name of its own to show.
    val name = if (group.account.isSubscription) {
        stringResource(R.string.cal_subscriptions_group)
    } else {
        group.account.name
    }
    var expanded by rememberSaveable(name, group.account.type) { mutableStateOf(true) }
    val arrow by animateFloatAsState(
        if (expanded) 0f else COLLAPSED_ARROW,
        tween(Motion.SHORT_MS),
        label = "accountArrow"
    )
    val action = stringResource(
        if (expanded) R.string.cal_account_collapse else R.string.cal_account_expand,
        name
    )
    val state = stringResource(
        if (expanded) R.string.cal_state_expanded else R.string.cal_state_collapsed
    )
    Column(Modifier.animateContentSize(tween(Motion.MEDIUM_MS))) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.minTouch)
                .clickable(onClickLabel = action, role = Role.Button) { expanded = !expanded }
                .padding(horizontal = Spacing.xl)
                .semantics(mergeDescendants = true) { stateDescription = state },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, Modifier.rotate(arrow))
        }
        AnimatedVisibility(expanded) {
            Column {
                group.calendars.forEach { calendar -> CalendarRow(calendar, actions) }
            }
        }
    }
}

/** A calendar's visibility box, and the pencil that opens its name and color on this phone. */
@Composable
private fun CalendarRow(calendar: CalendarInfo, actions: ShellActions) {
    var editing by rememberSaveable(calendar.id.value) { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        CalendarCheckRow(
            name = calendar.displayName,
            color = calendar.color,
            checked = calendar.visible,
            onCheckedChange = { actions.onSetCalendarVisible(calendar.id, it) },
            modifier = Modifier.weight(1f).padding(start = Spacing.s)
        )
        IconButton(onClick = { editing = true }) {
            Icon(
                Icons.Filled.Edit,
                contentDescription = stringResource(R.string.cal_look_edit, calendar.displayName)
            )
        }
    }
    if (editing) {
        CalendarLookDialog(
            calendar,
            onDismiss = { editing = false },
            onSave = { name, color ->
                editing = false
                actions.onSaveCalendarLook(calendar, name, color)
            }
        )
    }
}

@Composable
private fun Footer(actions: ShellActions, onClose: () -> Unit) {
    Column(Modifier.padding(horizontal = ItemPadding)) {
        NavigationDrawerItem(
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.shell_settings)) },
            selected = false,
            onClick = {
                onClose()
                actions.onSettings()
            }
        )
        NavigationDrawerItem(
            icon = { Icon(CalendarIcons.Help, contentDescription = null) },
            label = { Text(stringResource(R.string.shell_setup)) },
            selected = false,
            onClick = {
                onClose()
                actions.onSetup()
            }
        )
    }
}
