# Arco rebrand notes (fork of Dial)

Arco is now based on the full Dial codebase (`Dial-main`, a fork of BitChord),
copied into this repository on 2026-12-30 and rebranded in place. Dial is only
kept as the upstream project in `NOTICE.md` / credits; the app identifies as
Arco everywhere else.

## What was copied

Everything from `Dial-main`: `app/` (Android), `shared/` and `sharedUi/`
(Kotlin Multiplatform modules the app depends on), `desktopApp/`, `native/`
(C++ DSP sources), `backend/` (Listen Together server), `website/`, `docs/`,
`scripts/`, `third_party/`, `.github/`, `gradle/` wrapper and license files.

The previous hand-written Phase 1–6 Arco prototype was moved out of the way to
`C:\Users\Admin\arco-original-p1-6-backup` (source only, no build output).

## Rebrand mapping

| Before (Dial / BitChord) | After (Arco) |
|---|---|
| package `com.music.bitchord`, dirs `com/music/bitchord` | `com.envyslxughter.arco`, dirs `com/envyslxughter/arco` |
| `com.steeben.dial`, `com.steeben.bitchord` (application ids, debug actions) | `com.envyslxughter.arco` |
| `BitChord`, `BitChordApplication`, `BitChordIcons` | `Arco`, `ArcoApplication`, `ArcoIcons` |
| `bitchord` (scheme, prefs, resource names, backend scripts) | `arco` (`arco://`, `arco_settings`, `arco-deploy.sh`, …) |
| `DIAL` / `Dial` as standalone words (app name, logo text, `AppFont.DIAL`) | `ARCO` / `Arco` (`AppFont.ARCO`) |
| `ic_dial_logo`, `dial-logo`, `support-dial`, `dial.js`, `dial.svg`, `dial-key-transfer` | `ic_arco_logo`, `arco-logo`, `support-arco`, `arco.js`, `arco.svg`, `arco-key-transfer` |
| `steeben` (non-package leftovers) | `envyslxughter` |
| root project name, `app_name` in all locales | `Arco` |

Lowercase `dial` as a feature word (Speed Dial, dial tiles, `dial_menu_*`,
`MainDial`, `MixesDial`, …) was intentionally left alone: it is the name of
Dial's speed-dial home screen, not the old brand.

## Deliberately left pointing at upstream

Attribution sources were preserved, and project/self links were repointed
to the Arco repo:

- `https://github.com/envy-slxughter/arco` (release update check,
  `data/AppUpdateChecker.kt`, `desktopApp/.../DesktopUpdateChecker.kt`,
  `SettingsSheet.REPO_URL`, Discord presence, Last.fm user agent, Jellyfin
  issues links, the `Arco` user-agent in `ArcoApplication`).
- `https://github.com/shteeeb/Dial` and `https://github.com/kushagrasinghx/BitChord`
  in `NOTICE.md`, credit links, docs and the `LICENSE`.
- `https://shteeeb.github.io/Dial/` website links in `README.md`.
- `.github/workflows/*` repository guards (`github.repository == 'shteeeb/Dial'`).
- The Listen Together default server (`arco-listen-together.onrender.com`)
  is still Dial's hosted server; the screen now shows "coming soon".

Consequences to decide on later:

- **Launcher icon / logo** (`res/drawable/ic_arco_logo.xml`, `mipmap-*`, widget
  marks, splash logos) is now Arco's own arch-with-a-dot mark, distinct from
  Dial's grid.
- `README.md`, `NOTICE.md`, `docs/`, `website/` are Dial's documents with the
  brand swapped; they still describe Dial-only details (releases, domain, donate
  link) and should be pruned.
- Translation files (`values-*/strings.xml`) contain translated strings where
  the standalone word "Dial" was replaced by "Arco"; brand names inside
  resource *keys* (lowercase `dial_*`) were kept.


## Build tooling added on this machine

- SDK packages installed: `cmake;3.22.1`, `ndk;27.0.12077973`,
  `platforms;android-36`, `platforms;android-37.0` (plus existing
  `build-tools;36.0.0/37.0.0`, `platform-tools`).
- `local.properties`: `sdk.dir=C\:\\Users\\Admin\\dev\\android-sdk`.
- JDK 17 at `C:\Users\Admin\dev\jdk17\jdk-17.0.21.1+2` (Gradle 8.11.1 wrapper
  is downloaded on first run).
- `:desktopApp` is only included when `-PwithDesktop` is passed, because it
  requires a Java 21 toolchain that is not installed here.
- Android 17 is the first minor-versioned SDK: the platform package is
  `platforms;android-37.0` (hash `android-37.0`), while `compileSdk = 37`
  alone asks for `android-37`. `compileSdkMinor = 0` was added next to
  `compileSdk = 37` in `app/build.gradle.kts` so AGP 8.10.1 resolves the
  installed `android-37.0` platform. AGP also auto-installed
  `build-tools;35.0.0`. `android.suppressUnsupportedCompileSdk=36,37,37.0` and
  `android.builder.sdkDownload=false` were appended to `gradle.properties`
  (the latter stops AGP from trying to re-install SDK packages on its own).
- Android build command used: `.\gradlew.bat :app:assembleDevDebug -Parm64Only`
  (`-Parm64Only` keeps the native build to arm64-v8a; omit it for the universal
  APK with armeabi-v7a + arm64-v8a + x86_64).

## Build result (2026-12-30)

- `:app:assembleDevDebug -Parm64Only` → **BUILD SUCCESSFUL** (14 m 3 s).
- APK: `app/build/outputs/apk/dev/debug/app-dev-arm64-v8a-debug.apk`
  (114.1 MB), `package com.envyslxughter.arco`, versionName `2.0.6.1`
  (versionCode 113), label `Arco` in every locale, targetSdk 36,
  compileSdk 37, native code arm64-v8a only.
- Installed over adb on the connected PJE110 and launched
  (`com.envyslxughter.arco/.LauncherDark`), process stayed up with no fatal
  exceptions.

## Changes on 2026-12-30 (second pass)

- The Dial 3x4 square-grid mark was replaced by Arco's own mark: an arch
  (a semicircular band on two short legs) with a dot in the doorway and a
  faint inner arc. It now covers the launcher icon drawables/mipmap PNGs,
  `ic_arco_logo.xml` (app + composeResources copy), the splash logo
  drawables, the `SquareLogo` composable and the widget logo drawing.
- The update checker, `SettingsSheet.REPO_URL` and the Discord/Last.fm/
  Jellyfin project links now point at `https://github.com/envy-slxughter/arco`.
- The Listen Together screen shows a "Coming soon" placeholder (its default
  server is still Dial's hosted server).
- The old prototype backup was removed.
