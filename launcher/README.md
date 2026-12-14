# GALAXY Launcher (module `launcher`)

A quiet daily launcher for the GALAXY OS project, written to the Phase 0 package rules.
It is a **separate app module** (Phase 4, "separate component, never silent"), not part of `:app`.

## Status: written, never built, never run

This was written in an environment with no Android SDK, Gradle or network. Nothing here has
been compiled, installed or tested on a device. Unit tests exist (`AppSearchTest`,
`PinningTest`) but have not been executed. Treat everything below as intended behavior until
you have run it.

## What it does

- **Home:** clock and date, up to 6 pinned apps anchored at the bottom (thumb reach), an
  **All apps** button. Swiping up also opens All apps; the button means the gesture is never the only way in.
- **All apps:** search first. Ranking: exact name, name prefix, start of any word, anywhere in the name.
  The keyboard action opens the top result. Optional (off by default): open the app when exactly one
  matches after two characters.
- **Press and hold an app:** Pin to home / Unpin, Hide / Unhide, App info.
  Hiding never deletes anything; the toast says how to bring the app back (Settings, Show hidden apps).
- **Settings:** keyboard on open, open-on-single-match, show hidden apps, default home app.
- **Back** returns to Home. **Home button** while open returns to the Home screen.
- Dark only, tokens from section 4.4. Strings are in resources; layouts use start/end.
  Rows and buttons are 48dp or larger, and text follows the system font scale.

## Permissions and special access

- `<uses-permission>`: **none**. Not requested: `QUERY_ALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`,
  accessibility, notification listener, device admin, VPN, `INTERNET`.
- `<queries>` for MAIN/LAUNCHER activities is declared so launchable apps are visible. It is not a permission.
- Uninstall is not offered directly (it would need `REQUEST_DELETE_PACKAGES`). App info opens the
  system screen, where the person can uninstall.
- The Home role is only ever requested through the system screen. The launcher never sets itself as default.
- No notification blocking, app blocking or usage statistics, consistent with the v0.1 exclusions.

## Add it to the project

1. Copy the `launcher/` folder next to `app/`.
2. `settings.gradle.kts`: add `include(":launcher")`.
3. The module applies its plugins without versions, so the root `build.gradle.kts` must already declare them
   (your `:app` setup probably does). If not, add:

   ```kotlin
   plugins {
       id("com.android.application") version "8.13.2" apply false
       id("org.jetbrains.kotlin.android") version "2.2.21" apply false
       id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
   }
   ```
4. Sync, then `./gradlew :launcher:assembleDebug :launcher:testDebugUnitTest`.

Versions are copied from section 3.3 of the Phase 0 package. The Compose BOM mapping was unconfirmed
there, so bump versions one at a time if sync complains.

## Please confirm

- **Application id** `com.galaxyos.launcher` (change before any public release, like `com.galaxyos.app`).
- **Separate module vs inside `:app`:** I followed the plan (separate, optional component).
- **Pin limit of 6.** Chosen so Home still fits at 360dp with 1.5x text; the list scrolls if it does not.

## Verify first (not checked here)

1. **App list without `QUERY_ALL_PACKAGES`.** The design relies on LauncherApps plus the `<queries>` entry.
   Test on an API 30+ emulator both as a normal app and as the default home app. If the list is empty or
   partial, tell me before adding any permission.
2. **Home role flow:** the system dialog on API 29+, and the settings fallback on API 26-28.
3. **Swipe-up vs the pinned list:** with 6 pinned apps at 1.5x font scale on a 360dp-wide emulator.
4. **Release (R8) build** passes the same smoke test as debug.
5. Gradle sync resolves every dependency version.

## Known gaps

- Current user only; work-profile apps are not listed.
- No reordering of pinned apps, no alphabet fast-scroll, no accent-insensitive search.
- Icons are cached per process and refresh after the process restarts.
- No instrumented or Compose UI tests yet; manual QA checklist below.

## Manual smoke test

1. Install on API 26 and API 36 emulators; open from the app list; confirm Home renders with no crash.
2. Pin 6 apps, try a 7th (item is disabled and says the limit). Unpin one, pin another.
3. Search "ca", press the keyboard action, confirm the top result opens and Back returns to Home.
4. Hide an app, confirm it leaves All apps; turn on Show hidden apps, confirm it returns tagged "hidden".
5. Install and uninstall an app while the launcher is open; the list updates without a restart.
6. Airplane mode: everything above still works.
7. Font scale 1.5x at 360dp: no clipped text; TalkBack announces "Open <app>" and the long-press options.
8. Set as home app through the prompt, press Home from another app, confirm you land on Home.
