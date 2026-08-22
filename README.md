# LockVault (Android)

A professional **App Locker** for Android, built with **Kotlin** + **Material 3**.
Protect any installed app behind a **4-digit PIN** or a **3×3 pattern**.

> Developer: **ur._vishal__** · [Instagram](https://www.instagram.com/ur._vishal__)

---

## What's implemented

- **Onboarding** — create your lock on first launch (choose PIN or pattern, set + confirm).
- **Change lock** — verify your current lock, then set a new PIN/pattern.
- **Master switch** — enable/disable the locker from Settings.
- **App selection** — searchable list of every installed launcher app; toggle which ones are protected.
- **Auto-lock delay** — immediately / 5s / 15s / 30s.
- **Guardian service** — a foreground service watches the active app and, when a protected app opens, paints a full-screen lock over it (PIN or pattern entry).
- **Permissions screen** — step-through granting of Usage Access and "Display over other apps".
- **About page** — developer credit with a working Instagram link.
- **Boot protection** — service restarts automatically after reboot if the locker is enabled.

---

## Opening the project

1. Clone / copy the `lockvault-android` folder onto your machine.
2. Open **Android Studio** → **Open** → select the `lockvault-android` folder
   (the one containing `settings.gradle.kts`).
3. Let Gradle sync finish (it will download the Android Gradle Plugin + dependencies).
4. Run on a device/emulator (minSdk 24 / Android 7.0+).

> Requires Android Studio with the Android SDK for API 34 (compileSdk). Java 17 JVM.

---

## Required permissions

LockVault needs **two** special permissions (no need for root):

1. **Usage Access** — so it can see which app is currently in the foreground
   (Settings → Apps → LockVault → Usage access).
2. **Display over other apps** (Overlay) — so it can draw the lock screen over a protected app.

The app walks you through these on first launch via its own **Permissions** screen.
If either is missing the dashboard shows a banner to grant it.

---

## Building the debug APK

**From Android Studio:** `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`.
The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

**From the command line** (in the `lockvault-android` folder):
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

Install it directly:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## Project structure

```
app/src/main/java/com/lockvault/app/   – Activities (Main, Setup, ChangeLock,
                                          SelectApps, Settings, About, Permissions)
app/src/main/java/com/lockvault/app/ui/    – PatternView, PinKeypad
app/src/main/java/com/lockvault/app/lock/  – LockService, LockOverlay, BootReceiver
app/src/main/java/com/lockvault/app/util/  – Prefs (storage), LockUtil (permissions)
```

PINs and patterns are stored only as **salted SHA-256 hashes** — never in plain text.

---

## Notes / limitations

- This is a demo-quality implementation of the app-locker category. The unlock
  state lives in memory: a protected app stays unlocked only while it is the
  active app, and re-locks when you switch away (returning within the auto-lock
  delay stays unlocked).
- Foreground detection relies on Usage Stats Access, which the user must grant.
- No network / advertising / tracking. 100% offline and private.

Developed with ❤️ by **ur._vishal__** — [@ur._vishal__](https://www.instagram.com/ur._vishal__)
