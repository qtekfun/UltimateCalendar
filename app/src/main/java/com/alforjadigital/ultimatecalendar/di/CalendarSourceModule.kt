// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.di

import com.alforjadigital.ultimatecalendar.data.invitations.OwnEditMarks
import com.alforjadigital.ultimatecalendar.data.invitations.PendingAnswerRetry
import com.alforjadigital.ultimatecalendar.data.invitations.ReplyStatus
import com.alforjadigital.ultimatecalendar.data.invitations.SourceReplyStatus
import com.alforjadigital.ultimatecalendar.data.source.CalendarSource
import com.alforjadigital.ultimatecalendar.data.source.CompositeCalendarSource
import com.alforjadigital.ultimatecalendar.data.source.InvitationSyncingSource
import com.alforjadigital.ultimatecalendar.data.source.OwnEditMarkingSource
import com.alforjadigital.ultimatecalendar.data.source.ProviderAccess
import com.alforjadigital.ultimatecalendar.data.source.ProviderCalendarSource
import com.alforjadigital.ultimatecalendar.data.source.ReplyRetryingSource
import com.alforjadigital.ultimatecalendar.data.source.caldav.CalDavCalendarSource
import com.alforjadigital.ultimatecalendar.data.source.caldav.CalDavSyncTrigger
import com.alforjadigital.ultimatecalendar.data.source.caldav.RandomUidFactory
import com.alforjadigital.ultimatecalendar.data.source.caldav.UidFactory
import com.alforjadigital.ultimatecalendar.data.source.provider.ContentResolverGateway
import com.alforjadigital.ultimatecalendar.data.source.provider.ProviderGateway
import com.alforjadigital.ultimatecalendar.data.source.provider.ProviderPendingUploads
import com.alforjadigital.ultimatecalendar.data.source.subscription.SubscriptionCalendarSource
import com.alforjadigital.ultimatecalendar.data.subscriptions.SubscriptionScheduler
import com.alforjadigital.ultimatecalendar.data.sync.InvitationSyncs
import com.alforjadigital.ultimatecalendar.data.sync.PendingUploads
import com.alforjadigital.ultimatecalendar.data.sync.ProviderReplyUploads
import com.alforjadigital.ultimatecalendar.data.sync.ReplyDelivery
import com.alforjadigital.ultimatecalendar.data.sync.ReplyRetry
import com.alforjadigital.ultimatecalendar.data.sync.ReplyUploads
import com.alforjadigital.ultimatecalendar.data.sync.SourceSyncRequester
import com.alforjadigital.ultimatecalendar.sync.CalDavSyncScheduler
import com.alforjadigital.ultimatecalendar.sync.WorkManagerCalDavScheduler
import com.alforjadigital.ultimatecalendar.sync.WorkManagerPendingAnswers
import com.alforjadigital.ultimatecalendar.sync.WorkManagerReplyRetry
import com.alforjadigital.ultimatecalendar.sync.WorkManagerSubscriptionScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * The calendar source the app uses: the Android calendar provider, the app's own CalDAV calendars
 * and the read-only subscriptions, side by side (see [CompositeCalendarSource]).
 */
@Module
@InstallIn(SingletonComponent::class)
interface CalendarSourceModule {
    @Binds
    @Singleton
    fun gateway(gateway: ContentResolverGateway): ProviderGateway

    @Binds
    fun pendingUploads(uploads: ProviderPendingUploads): PendingUploads

    @Binds
    fun replyUploads(uploads: ProviderReplyUploads): ReplyUploads

    @Binds
    fun replyRetry(retry: WorkManagerReplyRetry): ReplyRetry

    @Binds
    fun pendingAnswers(retry: WorkManagerPendingAnswers): PendingAnswerRetry

    @Binds
    fun replyStatus(status: SourceReplyStatus): ReplyStatus

    @Binds
    fun uids(factory: RandomUidFactory): UidFactory

    @Binds
    fun scheduler(scheduler: WorkManagerCalDavScheduler): CalDavSyncScheduler

    @Binds
    fun trigger(scheduler: WorkManagerCalDavScheduler): CalDavSyncTrigger

    @Binds
    fun subscriptionScheduler(scheduler: WorkManagerSubscriptionScheduler): SubscriptionScheduler

    companion object {
        @Provides
        @Singleton
        fun source(
            provider: ProviderCalendarSource,
            caldav: CalDavCalendarSource,
            subscriptions: SubscriptionCalendarSource
        ): CompositeCalendarSource = CompositeCalendarSource(provider, caldav, subscriptions)

        @Provides
        @Singleton
        fun calendarSource(
            composite: CompositeCalendarSource,
            ownEdits: OwnEditMarks,
            syncs: InvitationSyncs,
            delivery: ReplyDelivery
        ): CalendarSource = OwnEditMarkingSource(
            ReplyRetryingSource(InvitationSyncingSource(composite, syncs), delivery),
            ownEdits
        )

        /**
         * Asks an account to sync soon after the app writes an invitation or an answer;
         * [ReplyDelivery] then follows each answer until it is uploaded.
         */
        @Provides
        @Singleton
        fun invitationSyncs(
            requester: SourceSyncRequester,
            @IoDispatcher io: CoroutineDispatcher
        ): InvitationSyncs = InvitationSyncs(requester, CoroutineScope(SupervisorJob() + io))

        @Provides
        fun providerAccess(composite: CompositeCalendarSource): ProviderAccess = composite
    }
}
