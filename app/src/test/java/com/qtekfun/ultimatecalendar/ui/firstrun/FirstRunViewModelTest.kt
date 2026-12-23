// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.ui.firstrun

import com.qtekfun.ultimatecalendar.domain.firstrun.TestDelivery
import com.qtekfun.ultimatecalendar.notify.TestReminder
import io.mockk.every
import io.mockk.mockk
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FirstRunViewModelTest {
    private val at = Instant.parse("2026-12-23T18:37:00Z")

    @Test
    fun `the test reminder is followed until it arrives, however many checks it takes`() = runTest {
        val waiting = TestDelivery.Waiting(at)
        val arrived = TestDelivery.OnTime(at, at)
        val test = mockk<TestReminder> {
            every { delivery() } returnsMany listOf(waiting, waiting, waiting, arrived)
        }
        val viewModel = FirstRunViewModel(mockk(), test)

        viewModel.followTest()

        assertEquals(arrived, viewModel.delivery.value)
    }
}
