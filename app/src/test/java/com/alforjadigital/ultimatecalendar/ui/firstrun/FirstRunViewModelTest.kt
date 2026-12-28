// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.firstrun

import com.alforjadigital.ultimatecalendar.data.settings.FakePreferences
import com.alforjadigital.ultimatecalendar.data.settings.SettingsRepository
import com.alforjadigital.ultimatecalendar.domain.firstrun.TestDelivery
import com.alforjadigital.ultimatecalendar.notify.TestReminder
import io.mockk.every
import io.mockk.mockk
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FirstRunViewModelTest {
    private val settings =
        SettingsRepository(FakePreferences(), FakePreferences(), FakePreferences())
    private val at = Instant.parse("2026-12-23T18:37:00Z")

    @Test
    fun `the test reminder is followed until it arrives, however many checks it takes`() = runTest {
        val waiting = TestDelivery.Waiting(at)
        val arrived = TestDelivery.OnTime(at, at)
        val test = mockk<TestReminder> {
            every { delivery() } returnsMany listOf(waiting, waiting, waiting, arrived)
        }
        val viewModel = FirstRunViewModel(mockk(), test, settings)

        viewModel.followTest()

        assertEquals(arrived, viewModel.delivery.value)
    }

    @Test
    fun `robust mode turned on in the wizard is kept as the setting its service follows`() {
        val test = mockk<TestReminder> { every { delivery() } returns null }
        val viewModel = FirstRunViewModel(mockk(), test, settings)

        viewModel.updateSettings { it.copy(robustMode = true) }

        assertTrue(settings.current().robustMode)
        assertFalse(settings.current().alarmClock)
    }
}
