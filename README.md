<!--
SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# UltimateCalendar

[![CI](https://github.com/alforjadigital/UltimateCalendar/actions/workflows/ci.yml/badge.svg)](https://github.com/alforjadigital/UltimateCalendar/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/alforjadigital/UltimateCalendar?sort=semver)](https://github.com/alforjadigital/UltimateCalendar/releases/latest)
[![License: GPL-3.0-or-later](https://img.shields.io/badge/license-GPL--3.0--or--later-blue.svg)](LICENSE)
<!-- F-Droid badge: add after the app is accepted into fdroiddata (PLAN T32). -->

<p align="center">
  <a href="https://github.com/alforjadigital/UltimateCalendar/releases/latest"><img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="80"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/alforjadigital/UltimateCalendar"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a>
</p>

A beautiful, free calendar for Android: the look of Google Calendar, the invitations inbox of Apple Calendar, and reminders that arrive even on phones that kill apps.

- Works with every calendar on your phone: Google, [DAVx⁵](https://www.davx5.com/) (Nextcloud and any CalDAV server) and more — no Google Play Services needed. A built-in CalDAV connection (Settings › Accounts › Connect a CalDAV server, for Nextcloud) syncs its own calendars next to them: you log in using your browser, the app keeps only a revocable app password, encrypted with the Android Keystore, and talks only to the server you typed, over HTTPS. The encrypted settings backup can, if you choose, carry that sign-in too. You can also subscribe to read-only ICS / `webcal` calendars by address (Settings → Calendar subscriptions): the app downloads the addresses you add, over HTTPS only, and nothing else. Without an account or a subscription the app makes no network request.
- Agenda, day, 3-day, week and month views.
- One inbox for all unanswered invitations, from every account, with Accept / Maybe / Decline right from the notification.
- Reminders that recover: if the system put the app to sleep, missed reminders are shown as soon as it wakes.
- Recurring events, attendees, time zones, dark and AMOLED themes, English and Spanish.
- Free software (GPL-3.0-or-later), no ads, no tracking.

<p align="center">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_agenda.png" alt="The agenda: a week of events from several calendars" width="19%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_week.png" alt="The week view with a repeating event and overlapping events" width="19%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_event_detail.png" alt="An event with its attendees and the Accept, Maybe and Decline buttons" width="19%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5_invitations.png" alt="The invitations inbox with two pending invitations" width="19%">
<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7_day_dark.png" alt="The day view in dark mode" width="19%">
</p>

<sub>All the images come from the `Screenshots` UI test, which draws invented calendars and events: nothing in them is real data. They are made by `tools/take-screenshots.sh` on an emulator.</sub>

Part of the Ultimate family with [UltimateTasks](https://github.com/alforjadigital/UltimateTasks) and [UltimateDeck](https://github.com/alforjadigital/UltimateDeck).

> Status: in development. See [SPEC.md](SPEC.md) and [PLAN.md](PLAN.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Releases: [RELEASING.md](RELEASING.md). Privacy: [PRIVACY.md](PRIVACY.md).

## License

[GPL-3.0-or-later](LICENSE). The typeface is a modified subset of Google Sans Flex under the [SIL Open Font License 1.1](app/src/main/assets/licenses/calendar_sans.txt); this project is not affiliated with Google.
