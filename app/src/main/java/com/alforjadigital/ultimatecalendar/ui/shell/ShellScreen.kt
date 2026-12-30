// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.shell

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.domain.layout.NavigationStyle
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.domain.navigation.ViewPeriods
import com.alforjadigital.ultimatecalendar.ui.adaptive.currentAdaptiveLayout
import com.alforjadigital.ultimatecalendar.ui.agenda.AgendaMasterDetail
import com.alforjadigital.ultimatecalendar.ui.agenda.AgendaScreen
import com.alforjadigital.ultimatecalendar.ui.components.AnimatedPeriod
import com.alforjadigital.ultimatecalendar.ui.components.CalendarSnackbarHost
import com.alforjadigital.ultimatecalendar.ui.components.CreateFab
import com.alforjadigital.ultimatecalendar.ui.components.LocalCalendarNames
import com.alforjadigital.ultimatecalendar.ui.components.LocalFloatingBarSpace
import com.alforjadigital.ultimatecalendar.ui.components.LocalSnackbarHost
import com.alforjadigital.ultimatecalendar.ui.components.PeriodKey
import com.alforjadigital.ultimatecalendar.ui.components.ViewBar
import com.alforjadigital.ultimatecalendar.ui.month.MonthScreen
import com.alforjadigital.ultimatecalendar.ui.theme.Dimens
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import com.alforjadigital.ultimatecalendar.ui.timegrid.TimeGridScreen
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

/**
 * The app shell in Google Calendar's style: header, drawer, current view and Create button.
 * [navigation] carries the actions that leave the shell (search, editor, detail...); the shell
 * fills in the ones that change what it shows.
 */
@Composable
fun ShellScreen(
    navigation: ShellActions,
    viewModel: ShellViewModel = viewModel(),
    detailPane: DetailPane? = null,
    looks: CalendarLookViewModel = viewModel(),
    refresh: RefreshViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val refreshing by refresh.refreshing.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(refresh) {
        refresh.messages.collect { snackbar.showSnackbar(it.text(resources)) }
    }
    ShellContent(
        state.copy(refreshing = refreshing),
        navigation.copy(
            onSelectView = {
                viewModel.selectView(it)
                navigation.onSelectView(it)
            },
            onSelectDate = viewModel::selectDate,
            onToday = viewModel::goToToday,
            onPrevious = viewModel::previous,
            onNext = viewModel::next,
            onRefresh = refresh::refresh,
            onSetCalendarVisible = viewModel::setCalendarVisible,
            onCalendarPermissionAnswered = viewModel::calendarPermissionAnswered,
            onSaveCalendarLook = looks::save
        ),
        snackbarHost = snackbar,
        detailPane = detailPane
    )
}

/**
 * The shell around a view. [content] draws the period it is given (the view and the day it is
 * anchored on) and respects the padding (top bar, navigation bar); the shell animates between
 * periods, so during a transition [content] is shown twice, for the old and the new period.
 */
@Composable
fun ShellContent(
    state: ShellUiState,
    actions: ShellActions,
    modifier: Modifier = Modifier,
    snackbarHost: SnackbarHostState = remember { SnackbarHostState() },
    startWithDrawerOpen: Boolean = false,
    detailPane: DetailPane? = null,
    content: @Composable (PeriodKey, PaddingValues) -> Unit = { period, padding ->
        // While a view fades into another both are drawn: each gets its own view in the state, or
        // a week grid told it is the agenda would fail (it only pages whole days).
        val shown = if (period.view == state.view) state else state.copy(view = period.view)
        FloatingBarContent(padding) {
            ShellView(period.view, shown, actions, detailPane, it)
        }
    }
) {
    val initial = if (startWithDrawerOpen) DrawerValue.Open else DrawerValue.Closed
    val drawer = rememberDrawerState(initial)
    // Its own state: opening it on an unfolded screen must not leave the modal one open on fold.
    val sideDrawer = rememberDrawerState(initial)
    val scope = rememberCoroutineScope()
    val layout = currentAdaptiveLayout()
    val side = layout.navigation == NavigationStyle.SIDE_DRAWER
    val backPush = remember { mutableFloatStateOf(0f) }
    // System back: the drawer follows the gesture (a small slide and fade), then closes. The side
    // drawer covers nothing, so back leaves it alone.
    PredictiveBackHandler(enabled = !side && drawer.isOpen) { progress ->
        try {
            progress.collect { backPush.floatValue = it.progress }
            drawer.close()
        } finally {
            backPush.floatValue = 0f
        }
    }
    // The side drawer stays beside the view after a choice, as in Google Calendar.
    val onClose: () -> Unit = { if (!side) scope.launch { drawer.close() } }
    val drawerContent = @Composable {
        ShellDrawer(
            state,
            actions,
            onClose = onClose,
            side = side,
            modifier = Modifier
                .graphicsLayer { translationX = -BACK_SLIDE_PX * backPush.floatValue }
                .alpha(1f - BACK_FADE * backPush.floatValue)
        )
    }
    val scaffold = @Composable {
        ShellScaffold(
            state,
            actions,
            snackbarHost,
            MenuButton(open = side && sideDrawer.isOpen) {
                scope.launch {
                    when {
                        !side -> drawer.open()
                        sideDrawer.isOpen -> sideDrawer.close()
                        else -> sideDrawer.open()
                    }
                }
            },
            content = content
        )
    }
    val names = remember(state.accounts) {
        state.accounts.flatMap { it.calendars }.associate { it.id to it.displayName }
    }
    CompositionLocalProvider(
        LocalSnackbarHost provides snackbarHost,
        LocalCalendarNames provides names
    ) {
        if (side) {
            SideDrawer(sideDrawer, drawerContent, modifier, scaffold)
        } else {
            ModalNavigationDrawer(drawerContent, modifier, drawer, content = scaffold)
        }
    }
}

/**
 * Lays [content] out edge to edge at the bottom: it draws behind the floating bar and the system's
 * own, and leaves that room after its last row ([LocalFloatingBarSpace]).
 */
@Composable
private fun FloatingBarContent(padding: PaddingValues, content: @Composable (Modifier) -> Unit) {
    val direction = LocalLayoutDirection.current
    CompositionLocalProvider(LocalFloatingBarSpace provides padding.calculateBottomPadding()) {
        content(
            Modifier.fillMaxSize().padding(
                start = padding.calculateStartPadding(direction),
                top = padding.calculateTopPadding(),
                end = padding.calculateEndPadding(direction)
            )
        )
    }
}

/** The drawer of wide windows, beside the view; only the menu button moves it. */
@Composable
private fun SideDrawer(
    state: DrawerState,
    drawerContent: @Composable () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    // A swipe would fight the views' own paging.
    DismissibleNavigationDrawer(drawerContent, modifier, state, gesturesEnabled = false, content)
}

/** The header's menu button: it opens the drawer, or shows and hides the side one. */
private class MenuButton(val open: Boolean, val onClick: () -> Unit)

/** The header, the Create button and the current view, with the room each window gives it. */
@Composable
private fun ShellScaffold(
    state: ShellUiState,
    actions: ShellActions,
    snackbarHost: SnackbarHostState,
    menu: MenuButton,
    content: @Composable (PeriodKey, PaddingValues) -> Unit
) {
    val layout = currentAdaptiveLayout()
    val floatingBar = layout.navigation == NavigationStyle.FLOATING_BAR
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                Box {
                    ShellTopBar(
                        state,
                        actions,
                        onOpenDrawer = menu.onClick,
                        menuOpen = menu.open
                    )
                    // Also the only sign of a refresh where the bar has no room for its button.
                    if (state.refreshing) RefreshProgress(Modifier.align(Alignment.BottomCenter))
                }
                if (state.calendarPermissionMissing) {
                    CalendarPermissionBanner(onResult = actions.onCalendarPermissionAnswered)
                }
            }
        },
        bottomBar = {
            if (floatingBar) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding(), Alignment.Center) {
                    ViewBar(state.view, actions.onSelectView, actions.onNewEvent)
                }
            }
        },
        floatingActionButton = {
            // Beside the views in the floating bar, when there is one.
            if (!floatingBar) CreateFab(onClick = actions.onNewEvent)
        },
        snackbarHost = { CalendarSnackbarHost(snackbarHost) }
    ) { padding ->
        Box(Modifier.fillMaxSize(), Alignment.TopCenter) {
            val anchor = if (state.view in PAGED_VIEWS) LocalDate.ofEpochDay(0) else state.date
            AnimatedPeriod(
                PeriodKey(state.view, anchor),
                Modifier
                    .widthIn(max = layout.contentMaxWidthDp(state.view)?.dp ?: Dp.Unspecified)
                    .fillMaxSize()
            ) { period -> content(period, padding) }
        }
    }
}

@Composable
private fun RefreshProgress(modifier: Modifier = Modifier) {
    val busy = stringResource(R.string.refresh_in_progress)
    LinearProgressIndicator(modifier.fillMaxWidth().semantics { contentDescription = busy })
}

/**
 * The view the shell shows. On a wide window the Agenda has the event detail beside it
 * ([detailPane]); everywhere else the detail opens full screen (see `AppNavigation`).
 */
@Composable
private fun ShellView(
    view: CalendarView,
    state: ShellUiState,
    actions: ShellActions,
    detailPane: DetailPane?,
    modifier: Modifier
) {
    when (view) {
        CalendarView.DAY, CalendarView.THREE_DAYS, CalendarView.WEEK ->
            TimeGridScreen(state, actions, modifier)

        CalendarView.AGENDA -> if (detailPane != null && currentAdaptiveLayout().agendaTwoPane) {
            AgendaMasterDetail(
                selected = detailPane.selected,
                list = { AgendaScreen(state, actions, it, detailPane.selected) },
                detail = detailPane.content,
                modifier = modifier
            )
        } else {
            AgendaScreen(state, actions, modifier)
        }

        CalendarView.MONTH -> MonthScreen(state, actions, modifier)
    }
}

/** Views that move through their own days: the shell only fades when they are chosen. */
private val PAGED_VIEWS = setOf(
    CalendarView.DAY,
    CalendarView.THREE_DAYS,
    CalendarView.WEEK,
    CalendarView.AGENDA,
    CalendarView.MONTH
)

private const val BACK_SLIDE_PX = 48f
private const val BACK_FADE = 0.3f
