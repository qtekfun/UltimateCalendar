// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.month

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatecalendar.domain.month.DayPanel
import com.alforjadigital.ultimatecalendar.domain.month.MonthDensity
import com.alforjadigital.ultimatecalendar.domain.month.MonthPage
import com.alforjadigital.ultimatecalendar.domain.month.MonthPages
import com.alforjadigital.ultimatecalendar.domain.navigation.CalendarView
import com.alforjadigital.ultimatecalendar.ui.components.LocalFloatingBarSpace
import com.alforjadigital.ultimatecalendar.ui.components.moveTo
import com.alforjadigital.ultimatecalendar.ui.shell.ShellActions
import com.alforjadigital.ultimatecalendar.ui.shell.ShellUiState
import com.alforjadigital.ultimatecalendar.ui.theme.CalendarShapes
import com.alforjadigital.ultimatecalendar.ui.theme.Spacing
import com.alforjadigital.ultimatecalendar.ui.theme.rememberReduceMotion
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** The Month view inside the shell, fed by [MonthViewModel] (RF-03). */
@Composable
fun MonthScreen(
    state: ShellUiState,
    actions: ShellActions,
    modifier: Modifier = Modifier,
    viewModel: MonthViewModel = viewModel()
) {
    val source = remember(viewModel) {
        object : MonthPageSource {
            override fun initial(month: YearMonth, firstDayOfWeek: DayOfWeek) =
                viewModel.emptyPage(month, firstDayOfWeek)

            override fun page(month: YearMonth, firstDayOfWeek: DayOfWeek) =
                viewModel.page(month, firstDayOfWeek)
        }
    }
    val callbacks = remember(actions, viewModel) {
        MonthCallbacks(
            onOpenEvent = actions.onOpenEvent,
            onOpenDay = { day ->
                actions.onSelectDate(day)
                actions.onSelectView(CalendarView.DAY)
            },
            onCreateAt = { day -> actions.onCreateAt(viewModel.quickCreateAt(day)) }
        )
    }
    MonthView(state, source, viewModel.zone(), callbacks, actions.onSelectDate, modifier)
}

/**
 * A vertical, swipeable run of month pages. The shell's selected date is followed by the pager
 * (Today, the date picker) and the date of the month it settles on after a swipe is reported
 * through [onSelectDate]. Each page reads its own month once and keeps its layout while it is on
 * screen. Where there is room, a tap on a day shows its events in a panel under or beside the month;
 * elsewhere it opens the day.
 */
@Composable
internal fun MonthView(
    state: ShellUiState,
    source: MonthPageSource,
    zone: ZoneId,
    callbacks: MonthCallbacks,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val date = state.date
    var sheet by remember { mutableStateOf<DaySheet?>(null) }
    // The page of the chosen day's month, as its pager page last read it.
    var shown by remember { mutableStateOf<MonthPage?>(null) }
    val floating = LocalFloatingBarSpace.current
    BoxWithConstraints(modifier) {
        val fontScale = LocalDensity.current.fontScale
        val panel = MonthDensity.panel(maxWidth.value, (maxHeight - floating).value, fontScale)
        val hasPanel = panel != null
        val pageCallbacks = remember(callbacks, onSelectDate, hasPanel) {
            if (hasPanel) {
                callbacks.copy(onOpenDay = onSelectDate, onShowDay = { onSelectDate(it.date) })
            } else {
                callbacks.copy(onShowDay = { sheet = it })
            }
        }
        val context = MonthContext(
            state.today,
            state.firstDayOfWeek,
            state.showWeekNumbers,
            zone,
            selected = date.takeIf { hasPanel }
        )
        val month: @Composable (Modifier) -> Unit = {
            MonthPager(date, source, context, pageCallbacks, onSelectDate, { shown = it }, it)
        }
        val events: @Composable (Shape, Modifier) -> Unit = { shape, size ->
            val day = remember(shown, date) { shown?.day(date) ?: DaySheet(date, emptyList()) }
            MonthDayPanel(day, zone, callbacks, shape, size)
        }
        MonthWithPanel(panel, floating, month, events)
    }
    sheet?.let { open ->
        MonthDaySheet(
            sheet = open,
            zone = zone,
            onOpenEvent = {
                sheet = null
                callbacks.onOpenEvent(it)
            },
            onOpenDay = {
                sheet = null
                callbacks.onOpenDay(open.date)
            },
            onDismiss = { sheet = null }
        )
    }
}

/** Puts the [month] and the [events] of the chosen day where [panel] says. */
@Composable
private fun MonthWithPanel(
    panel: DayPanel?,
    floating: Dp,
    month: @Composable (Modifier) -> Unit,
    events: @Composable (Shape, Modifier) -> Unit
) {
    when (panel) {
        is DayPanel.Beside -> Row {
            month(Modifier.weight(1f).padding(bottom = Spacing.s))
            events(
                CalendarShapes.card,
                Modifier
                    .padding(start = Spacing.s, end = Spacing.l, bottom = Spacing.l)
                    .width(panel.width.dp)
                    .fillMaxHeight()
            )
        }

        is DayPanel.Below -> Column {
            month(Modifier.weight(1f).padding(bottom = Spacing.s))
            events(CalendarShapes.sheet, Modifier.height(panel.height.dp + floating))
        }

        // The weeks fill the view: nothing scrolls, so nothing goes behind the floating bar.
        null -> month(Modifier.fillMaxSize().padding(bottom = floating))
    }
}

/** The events of [date] in this page, or null when it is not one of its days. */
private fun MonthPage.day(date: LocalDate): DaySheet? {
    val week = weeks.firstOrNull { date in it.days } ?: return null
    return DaySheet(date, week.barsOn(week.days.indexOf(date)))
}

/** The months themselves; [onPage] hears the page of [date]'s month whenever it is read. */
@Composable
@Suppress("LongParameterList")
private fun MonthPager(
    date: LocalDate,
    source: MonthPageSource,
    context: MonthContext,
    callbacks: MonthCallbacks,
    onSelectDate: (LocalDate) -> Unit,
    onPage: (MonthPage) -> Unit,
    modifier: Modifier
) {
    val firstDay = context.firstDayOfWeek
    var anchor by remember { mutableStateOf(date) }
    val pages = remember(anchor) { MonthPages(anchor) }
    val selected by rememberUpdatedState(date)
    val reduceMotion = rememberReduceMotion()
    key(pages) {
        val pager = rememberPagerState(pages.pageOf(date) ?: MonthPages.CENTER) {
            MonthPages.COUNT
        }
        LaunchedEffect(date) {
            val target = pages.pageOf(date)
            when {
                target == null -> anchor = date
                target != pager.currentPage -> pager.moveTo(target, reduceMotion)
            }
        }
        LaunchedEffect(pager) {
            snapshotFlow { pager.settledPage }.collect { page ->
                if (pages.monthAt(page) != YearMonth.from(selected)) {
                    onSelectDate(pages.dateAt(page, selected))
                }
            }
        }
        VerticalPager(pager, modifier) { page ->
            val month = pages.monthAt(page)
            val content by remember(month, firstDay) { source.page(month, firstDay) }
                .collectAsStateWithLifecycle(
                    remember(month, firstDay) { source.initial(month, firstDay) }
                )
            val isShown = month == YearMonth.from(date)
            LaunchedEffect(content.page, isShown) { if (isShown) onPage(content.page) }
            MonthPageContent(content.page, content.failed, context, callbacks)
        }
    }
}
