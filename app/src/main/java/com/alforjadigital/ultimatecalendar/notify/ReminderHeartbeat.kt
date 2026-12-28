// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.notify

import javax.inject.Inject
import javax.inject.Singleton

/**
 * One beat (RF-08): brings back reminders that did not show and sets every alarm again, in case
 * the phone dropped them while the app was frozen. Nothing is shown and nothing goes online.
 */
@Singleton
class ReminderHeartbeat @Inject constructor(
    private val coordinator: ReminderCoordinator,
    private val recovery: MissedReminderRecovery,
    private val reReminders: ReRemindCoordinator
) : ReminderBeat {
    override suspend fun beat() {
        recovery.recover()
        coordinator.replan()
        // The re-reminders of unanswered invitations (T40) are set again and recovered too.
        reReminders.reconcileStored()
    }
}
