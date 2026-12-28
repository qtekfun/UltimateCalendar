// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.screenshots

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import com.alforjadigital.ultimatecalendar.R
import com.alforjadigital.ultimatecalendar.ui.MainActivity
import com.alforjadigital.ultimatecalendar.ui.components.VIEW_BAR_TAG
import java.util.Locale

/**
 * Drives the running app by what a person sees: the view switcher, the event rows, the tray. It
 * finds everything by its text or description in the language of the run ([l10n]), so it works
 * the same in English and in Spanish.
 */
class AppDriver(private val compose: ComposeTestRule, base: Context, locale: Locale) {
    private val l10n: Context = base.createConfigurationContext(
        Configuration(base.resources.configuration).apply { setLocale(locale) }
    )
    private var scenario: ActivityScenario<MainActivity>? = null

    fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    fun close() {
        scenario?.close()
        scenario = null
    }

    /** The system back button or gesture. */
    fun back() {
        scenario?.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /**
     * Switches the view with the floating bar of a phone, or with the drawer of a wide window (the
     * switcher of the top bar opens a popup the test cannot click reliably); [label] is the view's
     * string.
     */
    fun switchTo(label: Int) {
        val tab = hasText(l10n.getString(label)) and hasAnyAncestor(hasTestTag(VIEW_BAR_TAG))
        if (has(tab)) {
            compose.onNode(tab).performClick()
            compose.waitForIdle()
            return
        }
        val menu = hasContentDescription(l10n.getString(R.string.shell_open_drawer))
        if (has(menu)) {
            compose.onNode(menu).performClick()
            compose.waitForIdle()
        }
        compose.onAllNodes(hasText(l10n.getString(label)) and hasClickAction()).onFirst()
            .performClick()
        compose.waitForIdle()
        // A wide window's side drawer stays open after a choice: hide it for the screenshot.
        val hide = hasContentDescription(l10n.getString(R.string.shell_close_drawer))
        if (has(hide)) {
            compose.onNode(hide).performClick()
            compose.waitForIdle()
        }
    }

    fun openInvitations(pending: Int) {
        val description =
            l10n.resources.getQuantityString(R.plurals.shell_invitations_pending, pending, pending)
        waitForDescription(description)
        compose.onNodeWithContentDescription(description).performClick()
        compose.waitForIdle()
    }

    /** Opens the detail of the event with [title], scrolling the list to it if needed. */
    fun openEvent(title: String, scroll: Boolean = true) {
        waitForText(title)
        // The drawer is hidden by now, so the first scrollable is the view.
        if (scroll) {
            runCatching {
                compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(titled(title))
            }
        }
        compose.onAllNodes(titled(title)).onFirst().performClick()
        compose.waitForIdle()
    }

    /** Opens the editor from the detail of an event. */
    fun editOpenEvent() {
        compose.onNodeWithContentDescription(l10n.getString(R.string.detail_edit)).performClick()
        waitForText(l10n.getString(R.string.editor_title_edit))
    }

    /** Opens Settings from the drawer. */
    fun openSettings() {
        clickDescribed(R.string.shell_open_drawer)
        scrollToAndClick(R.string.shell_settings)
        waitForText(string(R.string.settings_appearance))
    }

    /** Opens the first-run wizard from the end of Settings. */
    fun openWizard() {
        scrollToAndClick(R.string.settings_setup_open)
        waitForText(string(R.string.wizard_title))
    }

    private fun clickDescribed(description: Int) {
        compose.onNodeWithContentDescription(string(description)).performClick()
        compose.waitForIdle()
    }

    private fun scrollToAndClick(label: Int) {
        val row = compose.onAllNodes(hasText(string(label)) and hasClickAction()).onFirst()
        // A row that does not scroll is already on the screen.
        runCatching { row.performScrollTo() }
        row.performClick()
        compose.waitForIdle()
    }

    fun string(id: Int): String = l10n.getString(id)

    fun waitForText(text: String) = waitUntil { has(titled(text)) }

    private fun waitForDescription(description: String) =
        waitUntil { has(hasContentDescription(description)) }

    /** Event rows may describe themselves instead of exposing their title as text. */
    private fun titled(text: String) =
        hasText(text) or hasContentDescription(text, substring = true)

    private fun has(matcher: SemanticsMatcher) =
        compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun waitUntil(condition: () -> Boolean) {
        compose.waitUntil(TIMEOUT_MS, condition)
        compose.waitForIdle()
    }

    /** The app's own content, without the system bars. */
    fun capture(): Bitmap {
        compose.waitForIdle()
        return compose.onRoot().captureToImage().asAndroidBitmap()
    }

    private companion object {
        const val TIMEOUT_MS = 30_000L
    }
}
