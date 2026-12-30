<!--
SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Changelog

All notable changes to UltimateCalendar. Written by hand in the release PR: move the notes of
`[Unreleased]` under `## [X.Y.Z] - YYYY-MM-DD` (see RELEASING.md). The Release workflow publishes
the notes of the tagged version.

## [Unreleased]

## [1.0.0-rc.19] - 2026-12-29

### Changed
- New package name: `com.alforjadigital.ultimatecalendar`. Android sees a new app: it installs next to the old one and does not take its data.

## [1.0.0-rc.18] - 2026-12-27

### Security
- The app only opens a secure web page when you sign in to Nextcloud, whatever the server asks for.
- A subscribed calendar made to be slow no longer blocks the app.

## [1.0.0-rc.17] - 2026-12-26

### Fixed
- With robust mode on, the settings always show how its notification stands. If you had hidden its icon or switched the notification off, the option no longer disappears: it says so and takes you to the system settings to change it.

## [1.0.0-rc.16] - 2026-12-26

### Changed
- The name under the icon follows the phone's language: Calendario in Spanish.

## [1.0.0-rc.15] - 2026-12-26

### Changed
- The fixed notification of robust mode no longer shows on the lock screen.

### Added
- "Hide its icon", next to robust mode: opens the Android setting that takes the notification's icon out of the status bar.

## [1.0.0-rc.14] - 2026-12-26

### Changed
- New app icon, in the style of the other apps of the suite.
- The setup guide now offers alarm mode and robust mode, and says when robust mode is recommended on your phone, so reminders arrive even if the phone closes apps.

## [1.0.0-rc.13] - 2026-12-26

### Changed
- The icon on the home screen now says Calendar. The app keeps its full name, UltimateCalendar, in the system settings and inside the app.

## [1.0.0-rc.12] - 2026-12-24

The home screen widgets, redesigned.

### Changed
- The Agenda widget shows the date beside the first event of each day, and names the month when it changes.
- The Month widget shows bars with the title of each event, as many as fit, and "+N" for the rest. Small ones keep the dots.
- Both widgets have a filled button for a new event, and take the wallpaper's tint and the launcher's corners. Their previews in the picker match.

## [1.0.0-rc.11] - 2026-12-23

Color also on phones whose dark theme is almost black.

### Changed
- Day, 3 days and Week open near the current hour when they show today, instead of always at 7:00.
- The previews in the widget picker follow the wallpaper and the dark theme, and the Month one shows a month.

### Fixed
- With the wallpaper colors, the dark theme was almost black on recent Android versions. It now uses the wallpaper's own dark tones.
- In the dark theme, the cards of settings and the first-run steps were darker than the background. Now they stand out from it.
- In the Week, a title with room for one line ended in a hyphen.
- The first-run test reminder kept saying it was scheduled after it had arrived.
- The text of the short lines in the event detail was not centered in its card.

## [1.0.0-rc.10] - 2026-12-23

The new look reaches widgets, settings and tablets.

### Changed
- The widgets follow the new look: the Agenda widget shows each event as a card in its color, with invitations outlined, and both use softer tinted backgrounds.
- Settings and the first-run steps have the new look too, and the steps already allowed stand out less than what is left to do.
- On tablets, the Month shows the events of the chosen day beside the month instead of below.

### Fixed
- In the Agenda widget an invitation without an answer had a filled mark, like an accepted one. Now it is only outlined.

## [1.0.0-rc.9] - 2026-12-23

A new look: more color, less black.

### Changed
- New look, the first step of a redesign: backgrounds tinted with your wallpaper instead of almost black, softer event colors with rounder corners, a new typeface and livelier motion. Pure black stays as the AMOLED option.
- On phones, a floating bar switches between Agenda, Day, Week and Month in one tap, with the "+" button beside it. Hold Week for 3 days. The header is simpler, with the month in large type, and "Today" appears when you move away from today.
- The Agenda groups the events of each day in cards and marks what is happening now and what starts within the hour.
- The Month has soft rounded days without lines, and tapping a day lists its events below.
- Day and Week are calmer: a softer grid, the current time in a pill and more room for titles. The Day view shows its week above, to jump to another day.
- The event detail opens with the event's color, invitations have large answer buttons, and the editor and settings group their fields in cards.

## [1.0.0-rc.8] - 2026-10-20

Sync right away once the local network is allowed.

### Fixed
- After you allowed local network access, the CalDAV account waited for its next scheduled sync. Now it syncs at once.

## [1.0.0-rc.7] - 2026-10-19

Reach a server on your local network on Android 17.

### Fixed
- On Android 17 the app could not reach a server on your local network (for example a home server reached through split DNS), and every sync timed out. Now, only when your server is on the local network, the app explains why it needs the "Nearby devices" permission and asks for it.

## [1.0.0-rc.6] - 2026-10-15

Zoom the hours of the day.

### Added
- Pinch with two fingers in the Day, 3 days and Week views to make the hours taller or shorter. The app remembers the zoom.

## [1.0.0-rc.5] - 2026-10-12

More room for the calendar on big screens.

### Changed
- On tablets and unfolded foldables the side menu is hidden and no longer takes room from the calendar: the menu button shows and hides it.

## [1.0.0-rc.4] - 2026-10-12

Answers to invitations reach the organizer sooner.

### Fixed
- An answer given from the notification could wait a long time before reaching the organizer, and Gmail kept showing the invitation as unanswered. The app now asks the account to sync at once and with higher priority, and keeps checking for a while until the answer has really been uploaded.

### Added
- The event detail tells you when your answer has not reached the organizer yet, and why, with a "Send now" button. The line goes away by itself once it has been sent.
## [1.0.0-rc.3] - 2026-10-07

Fixes from the second round of real-phone tests.

### Fixed
- An invitation to one of your other accounts on the phone now shows up and notifies even when its copy has not reached that account's calendar yet. Each of your accounts that an event invites gets its own invitation ("For <account>"), and answering is recorded in that account's own copy: if the copy is not there yet, the app asks the account to sync and answers when it arrives, telling you it is waiting.
- An invitation written to the calendar right after the app starts could go unnoticed until the next periodic check; the app now checks once when it starts watching for changes.
- The first check after updating may notify invitations to your other accounts that were already pending.

## [1.0.0-rc.2] - 2026-10-07

Fixes from the first real-phone tests of 1.0.0-rc.1.

### Added
- A refresh button: one tap syncs your Android accounts, the built-in CalDAV account and the subscriptions, and checks for new invitations. In the top bar on wide screens, in the menu on phones, and pull-to-refresh in the agenda.

### Fixed
- Invitations are now sent promptly: after creating or changing an event with guests, or answering an invitation, the app asks your account to sync right away instead of waiting for its next turn.
- Answering an invitation that was sent to one of your own address aliases always failed with "not sent"; it now works.
- An answer that could not be uploaded because the account was offline or had sync off is retried automatically, and the notification says "Accepted" and that the reply will be sent when the account syncs.
- Changes to events with guests on a CalDAV account sync after 2 seconds instead of 10.

## [1.0.0-rc.1] - 2026-10-06

First release candidate.

### Added
- Views like Google Calendar: agenda, day, 3 days, week and month, with adaptive layouts for tablets and foldables, and drag to move or resize events.
- Home-screen widgets: agenda and month.
- One inbox for every unanswered invitation, from every calendar on the phone, with Accept / Maybe / Decline from the app or from the notification. Optional notices when an event you are going to is moved or cancelled, and optional reminders to answer.
- Event reminders that survive sleep, reboots and time-zone changes, with snooze, dismiss, map and join actions, and recovery of reminders that did not arrive.
- Create and edit events with several reminders, time zones, attendees and repeat rules; for repeating events choose only this event, this and the following, or all.
- Works with every calendar on the phone (Google, DAVx5 and others, no Google Play Services), with a built-in CalDAV connection (Nextcloud) and with read-only ICS/webcal subscriptions.
- Search by title, place, description and attendees.
- Light, dark and pure-black AMOLED themes, dynamic colors, English and Spanish, TalkBack and large-font support.
- Encrypted backup of the settings and, optionally, the CalDAV sign-in.
