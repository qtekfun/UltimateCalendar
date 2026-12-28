// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.di

import com.alforjadigital.ultimatecalendar.data.reminders.CalendarReminderEventSource
import com.alforjadigital.ultimatecalendar.data.settings.RepositoryReminderSettings
import com.alforjadigital.ultimatecalendar.domain.invitations.InvitationReReminders
import com.alforjadigital.ultimatecalendar.domain.reminders.ReminderEventSource
import com.alforjadigital.ultimatecalendar.notify.AndroidInvitationReReminderAlarms
import com.alforjadigital.ultimatecalendar.notify.InvitationReReminderAlarms
import com.alforjadigital.ultimatecalendar.notify.PreferencesShownReminders
import com.alforjadigital.ultimatecalendar.notify.PreferencesSnoozedReminders
import com.alforjadigital.ultimatecalendar.notify.ReRemindCoordinator
import com.alforjadigital.ultimatecalendar.notify.ReminderBeat
import com.alforjadigital.ultimatecalendar.notify.ReminderHeartbeat
import com.alforjadigital.ultimatecalendar.notify.ReminderSettingsSource
import com.alforjadigital.ultimatecalendar.notify.ShownReminders
import com.alforjadigital.ultimatecalendar.notify.SnoozedReminders
import com.alforjadigital.ultimatecalendar.notify.SystemZone
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.ZoneId

@Module
@InstallIn(SingletonComponent::class)
interface ReminderBindingsModule {
    /** The occurrences of the app's one calendar source, with their reminders (RF-08). */
    @Binds
    fun events(source: CalendarReminderEventSource): ReminderEventSource

    @Binds
    fun reReminders(coordinator: ReRemindCoordinator): InvitationReReminders

    @Binds
    fun reReminderAlarms(alarms: AndroidInvitationReReminderAlarms): InvitationReReminderAlarms

    @Binds
    fun beat(heartbeat: ReminderHeartbeat): ReminderBeat

    @Binds
    fun settings(settings: RepositoryReminderSettings): ReminderSettingsSource

    @Binds
    fun shown(shown: PreferencesShownReminders): ShownReminders

    @Binds
    fun snoozed(snoozed: PreferencesSnoozedReminders): SnoozedReminders
}

@Module
@InstallIn(SingletonComponent::class)
object ReminderModule {
    @Provides
    fun systemZone(): SystemZone = SystemZone { ZoneId.systemDefault() }
}
