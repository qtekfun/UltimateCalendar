<!--
SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Releasing

Releases are manual and tag-driven: nothing opens release PRs for you.

## Versions

- The version lives in one place: `appVersion` in `gradle.properties`, as plain SemVer: `1.2.3`. There are no release candidates.
- The Android version code is derived from it, never set by hand: `(MAJOR*10000 + MINOR*100 + PATCH) * 100 + 99`. So `1.0.0` is `1000099`. The 99 keeps every version above the release candidates there were until December 2026.

## Signing (one time)

Releases are signed with the project's own key, and the builds are reproducible: F-Droid builds the same source, checks that its APK matches the one published here and then ships ours. That way the app can be updated from F-Droid or from here interchangeably.

1. Create the key, and keep the file and passwords somewhere safe and **backed up**: if the key is lost, users would have to uninstall to update.
   ```sh
   keytool -genkeypair -v -keystore ultimatecalendar-release.jks -alias ultimatecalendar \
     -keyalg RSA -keysize 4096 -validity 10000
   ```
2. Add these secrets to the repository (Settings → Actions → Secrets). Only the job that signs sees them, and nothing of the project runs there:
   - `UC_KEYSTORE_BASE64`: `base64 -w0 ultimatecalendar-release.jks`
   - `UC_KEYSTORE_PASSWORD`, `UC_KEY_ALIAS` (`ultimatecalendar`), `UC_KEY_PASSWORD`
3. For F-Droid, give them the certificate fingerprint (`AllowedAPKSigningKeys` in its metadata):
   ```sh
   keytool -list -v -keystore ultimatecalendar-release.jks -alias ultimatecalendar | grep SHA256
   ```

`./gradlew assembleRelease` always builds an unsigned APK, which is what F-Droid does before comparing.

## Making a release

1. Move the `[Unreleased]` notes in `CHANGELOG.md` under `## [X.Y.Z] - YYYY-MM-DD`.
2. Write a short summary for the stores in `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` and `es-ES/changelogs/<versionCode>.txt` (at most 500 characters). `tools/check-store-texts.sh --release` checks them, and the Release workflow runs it.
3. Set `appVersion=X.Y.Z` in `gradle.properties`.
4. Commit (`chore: release X.Y.Z`), merge to `master`, then tag and push the tag:
   ```sh
   git tag vX.Y.Z && git push origin vX.Y.Z
   ```
5. The **Release** workflow checks that the tag matches `appVersion`, runs `./gradlew check`, builds, signs and publishes a release with the APK, the bundle for Google Play (`.aab`, signed with the upload key), the SHA-256 of both and the notes of that version. Run by hand, it is a dry run that publishes nothing.
6. F-Droid picks the new tag up by itself (`UpdateCheckMode: Tags`).
7. The same workflow sends the version to Google Play, to internal testing and, once a person has released a first version in closed testing, there too: see [docs/google-play.md](docs/google-play.md).

## Screenshots and store assets

`fastlane/.../images/` come from the `Screenshots` UI test with made-up calendars (PLAN T29), never from real data.

## F-Droid

`fdroid/com.alforjadigital.ultimatecalendar.yml` is the metadata to submit to [fdroiddata](https://gitlab.com/fdroid/fdroiddata) after 1.0.0 (PLAN T32). It has no comments because fdroiddata's tools remove them. Before submitting, fill in `commit` (full hash of the release commit); `AllowedAPKSigningKeys` already has the fingerprint of the release key.
