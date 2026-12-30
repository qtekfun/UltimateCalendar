// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatecalendar.data.calendar.CalendarRepository
import com.alforjadigital.ultimatecalendar.data.settings.AppSettings
import com.alforjadigital.ultimatecalendar.data.settings.SettingsRepository
import com.alforjadigital.ultimatecalendar.domain.model.CalendarInfo
import com.alforjadigital.ultimatecalendar.domain.settings.SettingsRules
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * The settings screen's state. Each setting is one call: the values are mended by the
 * repository and [SettingsRules], so there is nothing to compute here.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    calendarRepository: CalendarRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        repository.settings.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_MS),
            repository.current()
        )

    /** The calendars a default for new events can be picked from (RF-10). */
    val calendars: StateFlow<List<CalendarInfo>> =
        calendarRepository.calendars()
            .map { it.getOrNull().orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

    fun update(transform: (AppSettings) -> AppSettings) = repository.update(transform)

    /** Adds an own address; false if [text] is not an email address. */
    fun addOwnEmail(text: String): Boolean {
        val address = SettingsRules.alias(text) ?: return false
        update { it.copy(ownEmails = it.ownEmails + address) }
        return true
    }

    private companion object {
        const val STOP_MS = 5_000L
    }
}
