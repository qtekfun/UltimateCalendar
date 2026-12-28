// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.notify

import android.app.NotificationManager
import com.alforjadigital.ultimatecalendar.notify.KeepAliveIcon.State
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** The row that leads to the system settings of robust mode's notification. */
class KeepAliveIconTest {
    private fun row(importance: Int?, appNotifications: Boolean = true) =
        KeepAliveIcon.rowFor(true, appNotifications, importance)

    @Test
    fun `a minimised notification keeps its row, saying so`() {
        assertEquals(State.MINIMIZED, row(NotificationManager.IMPORTANCE_MIN))
    }

    @Test
    fun `a switched off notification keeps its row, saying so`() {
        assertEquals(State.CHANNEL_OFF, row(NotificationManager.IMPORTANCE_NONE))
    }

    @Test
    fun `all notifications off is told apart, as reminders do not show either`() {
        assertEquals(State.APP_OFF, row(NotificationManager.IMPORTANCE_LOW, false))
        assertEquals(State.APP_OFF, row(null, false))
    }

    @Test
    fun `the icon is offered to be hidden while it shows or before the channel exists`() {
        assertEquals(State.SHOWN, row(NotificationManager.IMPORTANCE_LOW))
        assertEquals(State.SHOWN, row(null))
    }

    @Test
    fun `there is no row while robust mode is off`() {
        assertNull(KeepAliveIcon.rowFor(false, true, NotificationManager.IMPORTANCE_LOW))
    }
}
