// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.di

import android.content.Context
import android.content.SharedPreferences
import com.alforjadigital.ultimatecalendar.data.invitations.AttendedEventRecord
import com.alforjadigital.ultimatecalendar.data.invitations.AttendedEvents
import com.alforjadigital.ultimatecalendar.data.invitations.InvitationResponses
import com.alforjadigital.ultimatecalendar.data.invitations.NotifiedInvitations
import com.alforjadigital.ultimatecalendar.data.invitations.OwnEditMarks
import com.alforjadigital.ultimatecalendar.data.invitations.SourceInvitationResponses
import com.alforjadigital.ultimatecalendar.data.settings.RepositoryInvitationCheckSettings
import com.alforjadigital.ultimatecalendar.data.settings.SettingsRepository
import com.alforjadigital.ultimatecalendar.data.source.CalendarSource
import com.alforjadigital.ultimatecalendar.data.source.OwnAddresses
import com.alforjadigital.ultimatecalendar.data.sync.AccountSyncTrigger
import com.alforjadigital.ultimatecalendar.data.sync.AndroidSyncEnvironment
import com.alforjadigital.ultimatecalendar.data.sync.CompositeSyncRequester
import com.alforjadigital.ultimatecalendar.data.sync.ContentResolverSyncTrigger
import com.alforjadigital.ultimatecalendar.data.sync.PreferencesSyncRequestLog
import com.alforjadigital.ultimatecalendar.data.sync.SourceSyncRequester
import com.alforjadigital.ultimatecalendar.data.sync.SyncEnvironment
import com.alforjadigital.ultimatecalendar.data.sync.SyncRequestLog
import com.alforjadigital.ultimatecalendar.domain.invitations.ChangeNotifications
import com.alforjadigital.ultimatecalendar.domain.invitations.InvitationNotifier
import com.alforjadigital.ultimatecalendar.domain.invitations.InvitationReReminders
import com.alforjadigital.ultimatecalendar.notify.AndroidInvitationNotifications
import com.alforjadigital.ultimatecalendar.notify.ChangeNotificationSettings
import com.alforjadigital.ultimatecalendar.notify.InvitationNotificationSurface
import com.alforjadigital.ultimatecalendar.notify.InvitationRecheck
import com.alforjadigital.ultimatecalendar.notify.SystemInvitationNotifier
import com.alforjadigital.ultimatecalendar.sync.InvitationCheckScheduler
import com.alforjadigital.ultimatecalendar.sync.InvitationCheckSettings
import com.alforjadigital.ultimatecalendar.sync.InvitationChecker
import com.alforjadigital.ultimatecalendar.sync.WorkManagerInvitationScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Named
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

/**
 * The bindings of the invitation check (T08).
 */
@Module
@InstallIn(SingletonComponent::class)
interface InvitationCheckBindingsModule {
    @Binds
    fun notifier(notifier: SystemInvitationNotifier): InvitationNotifier

    @Binds
    fun notifications(notifications: AndroidInvitationNotifications): InvitationNotificationSurface

    @Binds
    fun responses(responses: SourceInvitationResponses): InvitationResponses

    @Binds
    fun settings(settings: RepositoryInvitationCheckSettings): InvitationCheckSettings

    @Binds
    fun syncRequester(requester: CompositeSyncRequester): SourceSyncRequester

    @Binds
    fun syncEnvironment(environment: AndroidSyncEnvironment): SyncEnvironment

    @Binds
    fun syncRequestLog(log: PreferencesSyncRequestLog): SyncRequestLog

    @Binds
    fun syncTrigger(trigger: ContentResolverSyncTrigger): AccountSyncTrigger

    @Binds
    fun scheduler(scheduler: WorkManagerInvitationScheduler): InvitationCheckScheduler
}

/** The record of the events the user goes to (RF-07), for the check and for the app's writes. */
@Module
@InstallIn(SingletonComponent::class)
interface AttendedEventsBindingsModule {
    @Binds
    fun attendedRecord(events: AttendedEvents): AttendedEventRecord

    @Binds
    fun ownEditMarks(events: AttendedEvents): OwnEditMarks
}

@Module
@InstallIn(SingletonComponent::class)
object InvitationCheckModule {
    /** Where the time of the last sync request per account is kept. */
    @Provides
    @Named(PreferencesSyncRequestLog.FILE)
    fun syncRequestPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PreferencesSyncRequestLog.FILE, Context.MODE_PRIVATE)

    /** The optional notifications of Settings (RF-07), read when a check notifies. */
    @Provides
    fun changeNotificationSettings(settings: SettingsRepository) = ChangeNotificationSettings {
        settings.current().let { ChangeNotifications(it.notifyChanges, it.notifyCancellations) }
    }

    /** The user's aliases, so that an invitation sent to one of them can be answered. */
    @Provides
    fun ownAddresses(settings: InvitationCheckSettings) = OwnAddresses { settings.aliases() }

    /** After an answer from a notification: look again, with no sync request of its own. */
    @Provides
    fun recheck(checker: Provider<InvitationChecker>) = InvitationRecheck {
        checker.get().check(requestSync = false).let { }
    }

    @Provides
    @Singleton
    @Suppress("LongParameterList")
    fun checker(
        source: CalendarSource,
        syncRequester: SourceSyncRequester,
        notified: NotifiedInvitations,
        notifier: InvitationNotifier,
        settings: InvitationCheckSettings,
        clock: Clock,
        @IoDispatcher io: CoroutineDispatcher,
        reReminders: InvitationReReminders,
        attended: AttendedEventRecord
    ): InvitationChecker = InvitationChecker(
        source,
        syncRequester,
        notified,
        notifier,
        settings,
        clock,
        io,
        reReminders,
        attended
    )
}
