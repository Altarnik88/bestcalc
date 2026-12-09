<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/hero-dark-1440.png">
  <img src="docs/assets/hero-light-1440.png" alt="BestCalc on Android: the expression screen with live result, the function panel and the history sheet" width="100%">
</picture>

# BestCalc

**An Android calculator for long expressions. Type the whole formula, see the answer as you type, find the calculation again in the history.**

[Download](#download) · [Features](#features) · [Build from source](#build-from-source) · [How it works](#how-it-works) · English · [Русский](README.ru.md)

[![License: Apache-2.0](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/Altarnik88/bestcalc?color=FFC93C)](https://github.com/Altarnik88/bestcalc/releases/latest)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF.svg)](build.gradle.kts)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)](app/build.gradle.kts)
[![No internet permission](https://img.shields.io/badge/internet%20permission-none-lightgrey.svg)](app/src/main/AndroidManifest.xml)

</div>

BestCalc is built for the case a normal pocket calculator handles badly: many numbers and operations in one expression, such as prices with discounts, nested brackets, powers and percentages. You type the formula, edit it anywhere with the cursor, and the result is shown live. Everything is computed on the phone.

The interface is in Russian. The app is called «Калькулятор» on the home screen.

## Download

1. Download [bestcalc-1.0.0.apk](https://github.com/Altarnik88/bestcalc/releases/download/v1.0.0/bestcalc-1.0.0.apk) from the [latest release](https://github.com/Altarnik88/bestcalc/releases/latest).
2. Open the file on the phone. Android asks to allow installs from your browser or file manager. Allow it for this one install.
3. Needs Android 8.0 or newer.

Check the file before you install it:

```bash
sha256sum bestcalc-1.0.0.apk
# 921f274843c012b4e10d8281a3690ec4a4a76f65ac3ed511cc39cbe3059319bd
```

The APK is signed with the author's key (certificate SHA-256 `14d949adcdd6b1f3f362b7a983b74965b98e3bd8c4a67ec2e717c09aac3df80f`).

## Screenshots

Screenshots show the current design (the «Линейка» look) built from `main` and running in an Android 14 emulator. Release v1.0.0 still has the previous look; the next release ships this one.

| Expression and live result | Function deck | History |
| --- | --- | --- |
| <img src="docs/assets/main-dark.png" alt="Expression with live result and the history block above the display" width="220"> | <img src="docs/assets/functions-dark.png" alt="Function panel: sin, cos, tan, asin, acos, atan, ln, lg, root, pi, e, factorial" width="220"> | <img src="docs/assets/history-dark.png" alt="History grouped by day with a comment on one entry" width="220"> |

Light theme:

| Expression | Function deck | Settings |
| --- | --- | --- |
| <img src="docs/assets/main-light.png" alt="Light theme, expression screen" width="220"> | <img src="docs/assets/functions-light.png" alt="Light theme, function deck" width="220"> | <img src="docs/assets/settings-light.png" alt="Light theme, settings" width="220"> |

## Features

- **One long formula instead of one number at a time.** Up to 4096 characters. The result updates while you type, and `=` saves the calculation to the history.
- **Cursor anywhere in the formula.** Fix a number in the middle without retyping the rest.
- **Percent that means what people mean.** See the table below.
- **Scientific functions.** Tap `f(x)` or swipe in from the keypad edge: a two-row deck unfolds above the keys and pushes the display up, so digits stay reachable. `sin cos tan asin acos atan ln lg √ π e !` and the power `^`. The angle unit chip cycles RAD, DEG and GRAD.
- **History.** Grouped as Today, Yesterday and by date. Add a comment of up to 200 characters, copy an entry, put its expression or result back on the display, delete one entry or clear all. The last 500 entries are kept.
- **Settings.** Rounding (default 6 decimals), vibration strength, the live result field on or off, the history block above the display on or off, theme (system, dark, light), keep the screen on.
- **Offline, no ads, no purchases.** The app has no internet permission, only vibration. Backup and device transfer are switched off, so history stays on the phone.

### How percent works

| Expression | Result | Rule |
| --- | --- | --- |
| `1200+20%` | 1 440 | `a+b%` is `a × (1 + b/100)` |
| `7299-25%` | 5 474.25 | `a-b%` is `a × (1 - b/100)` |
| `200×10%` | 20 | `a×b%` is `a × b/100` |
| `200÷10%` | 2 000 | `a÷b%` is `a ÷ (b/100)` |
| `200-10%-10%` | 162 | chained percents apply left to right |

The first row was run in the app for the screenshots. The others are covered by the engine tests.

## Build from source

You need JDK 17 and the Android SDK with platform 35. Set `JAVA_HOME` and `ANDROID_HOME`.

```bash
git clone https://github.com/Altarnik88/bestcalc.git
cd bestcalc
./gradlew :app:assembleDebug
```

The debug APK is `app/build/outputs/apk/debug/app-debug.apk`. On Windows use `gradlew.bat`.

Tests for the expression engine (plain JVM, no device needed):

```bash
./gradlew :engine:test
```

A signed release build needs your own key. Copy `keystore/keystore.properties.example` to `app/keystore.properties`, fill it in, and run `./gradlew :app:assembleRelease`. The key file and the properties file are in `.gitignore`.

## How it works

```text
:app     Compose UI, ViewModel, history in Room, settings in DataStore
  |
:engine  plain Kotlin/JVM: tokenizer -> parser -> expression tree -> evaluator
```

| Part | Where | What it does |
| --- | --- | --- |
| Engine | `engine/` | Parses and evaluates an expression, returns a value or a readable error. Knows nothing about Android. |
| Calculator screen | `app/.../ui/calculator` | Expression field, result field, keypad, function panel. |
| History | `app/.../ui/history`, `app/.../data` | Entries in a Room database, grouped by day. |
| Settings | `app/.../ui/settings`, `app/.../data` | Preferences in DataStore. |

## Known limits

- The interface is Russian only.
- Phones only for now. There is no unit converter, graphing or cloud sync.

## Design

The look is called «Линейка» (slide rule). The caret is a red hairline like the cursor glass of a slide rule, the expression sits on a fine scale, the equals key is signal yellow and operators are coral. Keys are large rounded slabs with a lip that sinks on press. Dark theme is night ink, light theme is warm paper. The launcher icon is an equals sign built from a slide rule: a fixed bar, a sliding bar with ticks and the red cursor.

Type: IBM Plex Sans (condensed-width instance, with Cyrillic) for the interface and IBM Plex Mono for the expression, both under the SIL Open Font License 1.1 ([docs/fonts/OFL-IBM-Plex.txt](docs/fonts/OFL-IBM-Plex.txt)).

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
