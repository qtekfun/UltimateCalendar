// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import com.alforjadigital.ultimatecalendar.data.local.dao.AccountCleanupDao
import com.alforjadigital.ultimatecalendar.data.local.dao.AttendedEventDao
import com.alforjadigital.ultimatecalendar.data.local.dao.CalendarSettingsDao
import com.alforjadigital.ultimatecalendar.data.local.dao.DavAccountDao
import com.alforjadigital.ultimatecalendar.data.local.dao.DavCalendarDao
import com.alforjadigital.ultimatecalendar.data.local.dao.DavEventDao
import com.alforjadigital.ultimatecalendar.data.local.dao.NotifiedInvitationDao
import com.alforjadigital.ultimatecalendar.data.local.dao.PendingCalendarOverrideDao
import com.alforjadigital.ultimatecalendar.data.local.dao.PendingOperationDao
import com.alforjadigital.ultimatecalendar.data.local.dao.PendingOperationRetryDao
import com.alforjadigital.ultimatecalendar.data.local.dao.ReRemindDao
import com.alforjadigital.ultimatecalendar.data.local.dao.SubscriptionDao
import com.alforjadigital.ultimatecalendar.data.local.dao.SubscriptionEventDao
import com.alforjadigital.ultimatecalendar.data.local.entity.AttendedEventEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.CalendarSettingsEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.DavAccountEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.DavCalendarEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.DavEventEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.NotifiedInvitationEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.PendingCalendarOverrideEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.PendingOperationEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.ReRemindEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.SubscriptionEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.SubscriptionEventEntity

@Database(
    entities = [
        CalendarSettingsEntity::class,
        NotifiedInvitationEntity::class,
        AttendedEventEntity::class,
        PendingCalendarOverrideEntity::class,
        DavAccountEntity::class,
        DavCalendarEntity::class,
        DavEventEntity::class,
        PendingOperationEntity::class,
        ReRemindEntity::class,
        SubscriptionEntity::class,
        SubscriptionEventEntity::class
    ],
    version = UltimateCalendarDatabase.VERSION,
    exportSchema = true
)
abstract class UltimateCalendarDatabase : RoomDatabase() {
    abstract fun calendarSettingsDao(): CalendarSettingsDao

    abstract fun notifiedInvitationDao(): NotifiedInvitationDao

    abstract fun attendedEventDao(): AttendedEventDao

    abstract fun davAccountDao(): DavAccountDao

    abstract fun davCalendarDao(): DavCalendarDao

    abstract fun davEventDao(): DavEventDao

    abstract fun pendingOperationDao(): PendingOperationDao

    abstract fun pendingOperationRetryDao(): PendingOperationRetryDao

    abstract fun reRemindDao(): ReRemindDao

    abstract fun accountCleanupDao(): AccountCleanupDao

    abstract fun pendingCalendarOverrideDao(): PendingCalendarOverrideDao

    abstract fun subscriptionDao(): SubscriptionDao

    abstract fun subscriptionEventDao(): SubscriptionEventDao

    companion object {
        const val VERSION = 9

        /**
         * Migrations from each released version to the next. There is no destructive fallback:
         * raising [VERSION] requires adding its migration here (checked by DatabaseSchemaTest).
         */
        val MIGRATIONS: Array<Migration> =
            arrayOf(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9
            )
    }
}
