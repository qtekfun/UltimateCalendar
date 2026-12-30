// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.sync.engine

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import com.alforjadigital.ultimatecalendar.data.local.UltimateCalendarDatabase
import com.alforjadigital.ultimatecalendar.data.local.entity.CalendarSettingsEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.DavAccountEntity
import com.alforjadigital.ultimatecalendar.data.local.entity.DavCalendarEntity
import com.alforjadigital.ultimatecalendar.data.remote.caldav.CalDav
import com.alforjadigital.ultimatecalendar.data.remote.caldav.DavChanges
import com.alforjadigital.ultimatecalendar.data.remote.caldav.DavCollection
import com.alforjadigital.ultimatecalendar.data.remote.caldav.DavResource
import com.alforjadigital.ultimatecalendar.data.remote.caldav.DavResult
import com.alforjadigital.ultimatecalendar.data.remote.caldav.then
import com.alforjadigital.ultimatecalendar.data.source.CalDavIds
import com.alforjadigital.ultimatecalendar.data.source.caldav.CalDavMapping
import com.alforjadigital.ultimatecalendar.sync.queue.OperationQueue
import java.time.Clock
import javax.inject.Inject

/**
 * Brings the server state into Room: the account's calendars, then the events of each calendar
 * that changed since its sync token (or, without sync tokens, since its ctag). Each calendar is
 * written in one transaction, so a pull cut off halfway leaves every calendar either as before
 * or fully updated.
 */
class PullSync @Inject constructor(
    private val database: UltimateCalendarDatabase,
    queue: OperationQueue,
    clock: Clock
) {
    private val accounts = database.davAccountDao()
    private val calendars = database.davCalendarDao()
    private val events = database.davEventDao()
    private val merger = EventMerger(database, queue, clock.zone)

    /** Pulls everything; returns the first failure, or null when all is up to date. */
    suspend fun pull(dav: CalDav, account: DavAccountEntity): DavResult<*>? {
        val result = home(dav, account)
            .then { home -> dav.read.calendars(home) }
            .then { collections -> DavResult.Success(saveCalendars(account, collections)) }
        if (result !is DavResult.Success) return result
        // A calendar the user switched off is not pulled; its rows stay, and switching it on
        // again resumes from its sync token.
        val off = switchedOff()
        return result.value.filterNot { (calendar, _) -> calendar.id in off }
            .firstNotNullOfOrNull { (calendar, ctag) ->
                pullCalendar(dav, account.id, calendar, ctag)
            }
    }

    /** The rows of the CalDAV calendars the user switched off (hidden, RF-12). */
    private suspend fun switchedOff(): Set<Long> = database.calendarSettingsDao().all()
        .filter { it.visible == false && CalDavIds.isCalDav(it.calendarId) }
        .map { CalDavIds.decode(it.calendarId) }
        .toSet()

    private suspend fun home(dav: CalDav, account: DavAccountEntity): DavResult<String> =
        account.calendarHome?.let { DavResult.Success(it) } ?: dav.read.profile().then { found ->
            accounts.update(
                account.copy(
                    calendarHome = found.home,
                    userAddresses = found.addresses.joinToString(","),
                    scheduling = found.schedules
                )
            )
            DavResult.Success(found.home)
        }

    /**
     * Saves the server calendars, keeping what only lives here (the last sync token and ctag),
     * and pairs each with the ctag the server has now. Calendars gone from the server go with
     * their events, unless one has unsent changes. A calendar met for the first time takes the
     * local overrides a backup restore left waiting for it.
     */
    private suspend fun saveCalendars(
        account: DavAccountEntity,
        collections: List<DavCollection>
    ): List<Pair<DavCalendarEntity, String?>> {
        val accountId = account.id
        val known = calendars.all(accountId).associateBy { it.href }
        val saved = collections.map { collection ->
            val old = known[collection.href]
            calendars.upsert(
                DavCalendarEntity(
                    accountId = accountId,
                    href = collection.href,
                    name = collection.name,
                    color = collection.color,
                    sortOrder = collection.order,
                    writable = collection.writable,
                    syncToken = old?.syncToken,
                    // The ctag of the last pull; the server's current one is compared with it.
                    ctag = old?.ctag
                )
            ) to collection.ctag
        }
        applyWaitingOverrides(account, saved.map { it.first })
        val onServer = collections.map { it.href }.toSet()
        known.values.filter { it.href !in onServer }
            .filter { gone ->
                events.inCalendar(gone.id).none {
                    it.dirtyFields != 0 ||
                        it.etag == null
                }
            }
            .forEach { calendars.delete(it.id) }
        return saved
    }

    /**
     * Gives the calendars the overrides restored from a backup for their account and name, and
     * forgets those. A name two calendars share is not guessed: it keeps waiting.
     */
    private suspend fun applyWaitingOverrides(
        account: DavAccountEntity,
        saved: List<DavCalendarEntity>
    ) {
        val accountName = CalDavMapping.accountName(account)
        val waiting = database.pendingCalendarOverrideDao().forAccount(accountName)
        val byName = saved.groupBy { it.name }
        waiting.forEach { row ->
            val calendar = byName[row.calendarName]?.singleOrNull() ?: return@forEach
            database.calendarSettingsDao().save(
                CalendarSettingsEntity(
                    CalDavIds.encode(calendar.id),
                    row.displayName,
                    row.color,
                    row.visible
                )
            )
            database.pendingCalendarOverrideDao().delete(accountName, row.calendarName)
        }
    }

    /**
     * Pulls one calendar: with its sync token when the server supports sync-collection, otherwise
     * (as for the calendars Deck publishes) every event with its ETag, and only when [ctag]
     * changed.
     */
    private suspend fun pullCalendar(
        dav: CalDav,
        accountId: Long,
        calendar: DavCalendarEntity,
        ctag: String?
    ): DavResult<*>? {
        if (calendar.syncToken == null && ctag != null && ctag == calendar.ctag) return null
        var full = calendar.syncToken == null
        var changes = dav.read.changes(calendar.href, calendar.syncToken)
        if (changes == DavResult.SyncTokenExpired) {
            full = true
            changes = dav.read.changes(calendar.href, null)
        }
        if (changes == DavResult.HttpError(UNSUPPORTED_REPORT)) {
            full = true
            changes = dav.read.allEvents(calendar.href).then {
                DavResult.Success(DavChanges(it, emptyList(), null))
            }
        }
        return changes.then { found -> fetchChanged(dav, calendar, found) }
            .then { (found, fetched) ->
                save(accountId, calendar, found, fetched, full)
                calendars.setCtag(calendar.id, ctag)
                DavResult.Success(Unit)
            }.takeIf { it !is DavResult.Success }
    }

    /** Downloads the events whose ETag differs from the local one, a batch at a time. */
    private suspend fun fetchChanged(
        dav: CalDav,
        calendar: DavCalendarEntity,
        changes: DavChanges
    ): DavResult<Pair<DavChanges, List<DavResource>>> {
        val local = events.inCalendar(calendar.id).associateBy { it.href }
        val stale = changes.changed.filter {
            it.etag == null || local[it.href]?.etag != it.etag
        }.map { it.href }
        val fetched = mutableListOf<DavResource>()
        for (batch in stale.chunked(BATCH)) {
            when (val result = dav.read.fetch(calendar.href, batch)) {
                is DavResult.Success -> fetched += result.value
                else -> return result.then { error("unreachable") }
            }
        }
        return DavResult.Success(changes to fetched)
    }

    /** On a full pull, events the server did not list are gone too, unless never uploaded. */
    private suspend fun save(
        accountId: Long,
        calendar: DavCalendarEntity,
        changes: DavChanges,
        fetched: List<DavResource>,
        full: Boolean
    ) = inTransaction {
        fetched.forEach { merger.apply(accountId, calendar, it) }
        val listed = changes.changed.map { it.href }.toSet()
        val missing = if (full) {
            events.inCalendar(calendar.id).filter {
                it.etag != null && it.href !in listed
            }.map { it.href }
        } else {
            emptyList()
        }
        (changes.deleted + missing).forEach { merger.gone(accountId, it) }
        calendars.setSyncToken(calendar.id, changes.syncToken)
    }

    private suspend fun <R> inTransaction(block: suspend () -> R): R =
        database.useWriterConnection { transactor -> transactor.immediateTransaction { block() } }

    private companion object {
        /** Events per calendar-multiget request. */
        const val BATCH = 50

        /** Sabre's answer to a REPORT the collection does not support. */
        const val UNSUPPORTED_REPORT = 415
    }
}
