// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.firstrun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatecalendar.data.settings.AppSettings
import com.alforjadigital.ultimatecalendar.data.settings.SettingsRepository
import com.alforjadigital.ultimatecalendar.domain.firstrun.SetupPlan
import com.alforjadigital.ultimatecalendar.domain.firstrun.SetupStatus
import com.alforjadigital.ultimatecalendar.domain.firstrun.TestDelivery
import com.alforjadigital.ultimatecalendar.notify.TestReminder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Holds what the wizard shows: the system's state, the plan for it, the settings that keep the
 * reminders alive and the test reminder.
 */
@HiltViewModel
class FirstRunViewModel @Inject constructor(
    private val setup: SystemSetup,
    private val test: TestReminder,
    private val repository: SettingsRepository
) : ViewModel() {
    private val mutableStatus = MutableStateFlow<SetupStatus?>(null)
    val status: StateFlow<SetupStatus?> = mutableStatus.asStateFlow()

    private val mutableDelivery = MutableStateFlow(test.delivery())
    val delivery: StateFlow<TestDelivery?> = mutableDelivery.asStateFlow()

    /** Alarm mode and robust mode are settings: the same ones as in the settings screen. */
    val settings: StateFlow<AppSettings> = repository.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_MS),
        repository.current()
    )

    fun updateSettings(transform: (AppSettings) -> AppSettings) = repository.update(transform)

    /** Reads the system again: permissions change in other screens. */
    fun refresh() {
        viewModelScope.launch { mutableStatus.value = setup.status() }
    }

    fun plan(status: SetupStatus) = SetupPlan.of(status)

    fun label(packageName: String): String = setup.label(packageName)

    fun sendTest(title: String) {
        viewModelScope.launch {
            test.send(title)
            checkTest()
        }
    }

    /** Reads it again: it arrives through an alarm, outside the screen. */
    fun checkTest() {
        mutableDelivery.value = test.delivery()
    }

    /** Reads it every few seconds until it is known how it went. */
    suspend fun followTest() {
        while (mutableDelivery.value is TestDelivery.Waiting) {
            delay(CHECK_EVERY_MS)
            checkTest()
        }
    }

    private companion object {
        const val CHECK_EVERY_MS = 5_000L
        const val STOP_MS = 5_000L
    }
}
