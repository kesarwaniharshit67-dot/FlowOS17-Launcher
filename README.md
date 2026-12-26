# FlowOS 17.1 — Living Flow OS Launcher (Android 10+ / ≤2GB RAM Tuned)

[![Release](https://img.shields.io/github/v/release/kesarwaniharshit67-dot/FlowOS17-Launcher?color=28D5A8&label=Release)](https://github.com/kesarwaniharshit67-dot/FlowOS17-Launcher/releases/tag/v17.1.0)
[![Android 10+](https://img.shields.io/badge/Android-10%2B%20(API%2029%2B)-3DDC84?logo=android&logoColor=white)](https://github.com/kesarwaniharshit67-dot/FlowOS17-Launcher/releases/tag/v17.1.0)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![APK Size](https://img.shields.io/badge/APK%20Size-2.3%20MB%20(R8)-8B5CF6)](https://drive.google.com/file/d/1vQR3uUQEJYjs53RGoA77ED7E62JZB_a6/view)

A native Android OS Launcher (Kotlin + Jetpack Compose + Material 3) modeled on **ColorOS 17's Living Flow Design**, rebuilt in **v17.1.0** for **Android 10+ (API 29+)** including **entry-level ≤2GB RAM phones** without compromising flagship glass visuals, customization, or animations.

> **Download Signed APK (2.3 MB)**: [FlowOS17-Launcher-v17.1.0-Android10plus-2GB.apk (Google Drive)](https://drive.google.com/file/d/1vQR3uUQEJYjs53RGoA77ED7E62JZB_a6/view) • [GitHub Release v17.1.0](https://github.com/kesarwaniharshit67-dot/FlowOS17-Launcher/releases/tag/v17.1.0)

## Core Engines

1. **Dual-Pipeline Luminous Rendering Engine** (`engine/LuminousRenderingEngine.kt`, `engine/BakedBlurEngine.kt`)
   - **Flagship (API 31+)**: GPU `RenderEffect` progressive blur + Contour Glow borders + Touch-Following Light.
   - **Android 10+ / ≤2GB RAM**: Pure-Kotlin **Baked StackBlur Engine** generates a 48×96 `RGB_565` backdrop (~9 KB per bitmap, max 4 cached ≈ 36 KB) rendered at ~0.2ms/frame GPU cost so glass overlays stay silky smooth on low-end GPUs.
   - Custom Glass Frost Opacity, Baked Blur Radius, Accent Color, and Monochrome Icon Matrix.

2. **Laminar Flow Engine** (`engine/LaminarFlowEngine.kt`)
   - Auto-detects `RAM`, `CPU cores`, `refresh rate`, `API level`, `isLowRamDevice`, and live JVM heap usage.
   - **Auto-routes ≤3.2GB RAM / low-RAM devices** to **2GB RAM Hyper-Lite (`FEATHER`)**: `RGB_565` 88px icons (50% less memory), 6 MB icon cache, baked 9 KB glass, strict `android:largeHeap="false"`.
   - Lifecycle-aware `Choreographer` FPS monitor & wallpaper animation loop pause completely when obscured or backgrounded.
   - `aggressiveGameBoostTrim()` trims LRU icon cache + clears baked blur cache cleanly before game launches.

3. **Flexible Feedback System** (`engine/FlexibleFeedback.kt`)
   - Velocity-adaptive spring physics with Reduced Motion accessibility gate.

## v17.1.0 Features

- **AI Game Mode (`ui/gamemode/GameSpaceOverlay.kt`)** — Honest zero-root game hub: auto-detects installed games via `ApplicationInfo.CATEGORY_GAME` + heuristics + user-pinned apps, live `ActivityManager` RAM-Ready score ring & JVM heap readout, 3 profiles (`Ultra Boost`, `Balanced`, `Eco Cool`), one-tap **Boost & Launch** (trims FlowOS memory caches before launching), plus DND & Display Rotation system shortcuts. *(Note: does not claim root CPU overclocking or kernel process killing.)*
- **Themes Studio & Engine Hub (`ui/settings/LauncherSettingsSheet.kt`)** — 6 one-tap presets (`Emerald`, `Cyber`, `Arctic`, `Titanium`, `Obsidian`, `Mist`), 6 accent swatches, Glass Frost & Blur sliders, 6 dynamic wallpapers (incl. `CYBER_GRID`), 5 Living Clock styles, Monochrome Icons, and live memory telemetry.
- **Upgraded Control Center (`ui/controlcenter/ControlCenterOverlay.kt`)** — 2×1 Hero Pill Toggles (Wi-Fi & 5G Data), circular toggles with Game Space shortcut, live RAM-Ready readout + one-tap trim strip, interactive comet seek bar Media Card, and Notification Center swipe switching.
- **Flux Lock Screen & AOD (`ui/lockscreen/FluxLockScreen.kt`)** — 5 draggable Living Clock styles tinted to the active theme accent, 6 weather scenes, live battery/charging pill, Stack/List notifications, and tap-to-toggle AOD dim mode.
- **Flux Home Screen (`ui/home/HomeScreen.kt`)** — Multi-page smooth pager, Smart Folders cycling `2×2 → 2×1 → 1×1`, Widget Picker, 2-finger pinch-out badge-clear ripple, and Games editor shortcut.
- **App Drawer (`ui/drawer/AppDrawerSheet.kt`)** — Bottom search bar with **SafeCalc** (`engine/SafeCalc.kt`) recursive-descent inline math evaluator, alphabet jump rail, auto-categories, and **PBKDF2-SHA256 PIN-Locked App Vault** (`security/PinVaultCrypto.kt`, random 16-byte salt, 12,000 iterations, constant-time verify, zero hardcoded PIN).
- **Live Alerts / Fluid Cloud Capsule** — Status bar capsule including live `GAME_BOOST` readiness, Music, Train PNR, and Fast Charging cards.
- **Safety** — Non-Compose `:crash` fallback `CrashActivity` + `allowBackup="false"` + minimal launcher permissions.

## Build Release APK

```bash
gradle --no-daemon :app:assembleRelease -x lintVitalAnalyzeRelease -x lintVitalRelease
```

Requirements: Android 10+ (`minSdk = 29`, `compileSdk = 34`, `targetSdk = 34`), version `17.1.0` (`versionCode = 4`).
