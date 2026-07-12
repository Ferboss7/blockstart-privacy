# Berth Keeper — Wear OS app

A dead-simple, watch-only Wear OS app for holding a berth number on screen.
Type a berth code on a custom keypad, press OK, and the code stays visible
full-screen — **including in Always-On Display** — until you clear it.

No phone companion, no network, no settings. Just: **keypad → big number → clear**.

## Features

- **Custom keypad** — digits `0–9`, the letter `S`, backspace and OK. Large,
  high-contrast, round-screen-friendly buttons that auto-size to the display.
- **Big display** — after OK, the code fills the screen, white on black,
  as large as it fits.
- **Clear** — one CLEAR button, or long-press anywhere. Wipes the code and
  jumps straight back to the keypad. No confirmation.
- **Persistence** — the code survives app restarts, screen timeouts and
  reboots (SharedPreferences). On launch, a stored code opens directly on the
  display screen; otherwise you land on the keypad.
- **Always-On Display (ambient)** — the code stays visible when the watch
  dims. In ambient it renders centered, dimmed gray on black, buttons hidden,
  with a small periodic position offset for burn-in protection
  (`AmbientLifecycleObserver`).
- **Haptics** — subtle tap feedback on every key press.
- Input capped at 5 characters. Keeps the screen on while interactive
  (`FLAG_KEEP_SCREEN_ON`).

## Tech

- Kotlin + Jetpack Compose for Wear OS (Wear Compose 1.4.1).
- `minSdk 30` (Wear OS 3+), `compileSdk 35`, `targetSdk 34`.
- Single module, no network access, only the `WAKE_LOCK` permission (required
  by the ambient APIs).

## Build

Requires Android Studio (Ladybug or newer) **or** a command-line Android SDK
with `ANDROID_HOME` set.

### Option A — Android Studio (easiest)

1. Open the `berth-keeper/` folder in Android Studio.
2. Let it sync Gradle (downloads the Android Gradle Plugin + SDK components).
3. **Build → Build APK(s)**, or run the `assembleDebug` Gradle task.

### Option B — command line

```bash
cd berth-keeper

# Point Gradle at your Android SDK (either export ANDROID_HOME…)
export ANDROID_HOME="$HOME/Android/Sdk"     # adjust to your machine
# …or create local.properties:
echo "sdk.dir=$HOME/Android/Sdk" > local.properties

./gradlew assembleDebug
```

The APK lands at:

```
app/build/outputs/apk/debug/app-debug.apk
```

> Note: this project was scaffolded in a sandbox without the Android SDK, so
> the APK is not pre-built — run one of the steps above on your PC to produce
> it. The Gradle wrapper, build scripts and sources are complete and buildable
> out of the box.

## Sideload to your watch

### 1. Enable Developer options on the watch

- **Settings → System → About → Versions**, tap **Build number** 7 times
  until it says you're a developer.
- Back to **Settings → Developer options**, enable **ADB debugging** and
  **Debug over Wi-Fi** (a.k.a. *Wireless debugging*).

### 2. Connect ADB over Wi-Fi

Put the watch and your PC on the **same Wi-Fi network**. On the watch,
**Developer options → Debug over Wi-Fi** shows an IP address and port, e.g.
`192.168.1.42:5555`.

```bash
# Newer watches show a pairing code (Wireless debugging → Pair new device):
adb pair 192.168.1.42:37000        # use the IP:port + code the watch shows

# Then connect:
adb connect 192.168.1.42:5555
adb devices                        # confirm the watch is listed
```

### 3. Install

```bash
adb -s 192.168.1.42:5555 install app/build/outputs/apk/debug/app-debug.apk
```

Open **Berth Keeper** from the watch app list. Type a berth (e.g. `S34`),
press **OK**, and it stays on screen — including when the watch dims.
Tap **CLEAR** (or long-press) to enter the next one.

## Project layout

```
berth-keeper/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml        # version catalog
├── gradlew / gradlew.bat            # Gradle wrapper
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/marina/berthkeeper/
        │   ├── MainActivity.kt       # ambient wiring + screen routing
        │   ├── BerthRepository.kt    # persistence
        │   ├── KeypadScreen.kt       # custom keypad
        │   └── DisplayScreen.kt      # big display + ambient rendering
        └── res/                      # theme, strings, launcher icon
```
