# FlowOS 17 — ColorOS 17 Living Flow OS Launcher

A native Android OS Launcher (Kotlin + Jetpack Compose + Material 3) designed after **ColorOS 17's Living Flow Design**, combining custom rendering, adaptive device optimization, and spring physics in one unified launcher.

## Core Engines

1. **Luminous Rendering Engine** (`engine/LuminousRenderingEngine.kt`)
   - Unified Liquid Acrylic material with top specular highlight, soft bottom reflection, and **Contour Glow** borders.
   - Real GPU progressive blur (`RenderEffect` on API 31+) on flagship devices, with graceful low-overdraw frosted fallback on mid-range and budget phones.
   - **Touch-Following Light** radial glow reacting at finger contact coordinates.

2. **Laminar Flow Engine** (`engine/LaminarFlowEngine.kt`)
   - Automatic device profiling (`RAM`, `CPU cores`, `refresh rate`, `API level`, `isLowRamDevice`).
   - **3 Adaptive Performance Tiers** (+ `Auto Optimize`):
     - `Liquid Acrylic Ultra` (Flagship: full GPU blur, contour glow, particles, 120–144Hz sync)
     - `Luminous Balanced` (Mid-Range: lightweight frosted acrylic, −30% GPU load)
     - `Fluid Feather Lite` (Budget/Older: zero offscreen blur, ultra-low RAM cache)
   - Auto-trimming LRU icon bitmap cache + `ComponentCallbacks2` memory pressure handling + live Choreographer FPS monitor.

3. **Flexible Feedback System** (`engine/FlexibleFeedback.kt`)
   - Velocity- and direction-adaptive spring physics (`flexiblePress`, `flexibleSpring`).
   - Subtle pressure tilt/compression toward touch origin with crisp haptic ticks.

## ColorOS 17 Features Included

- **Flux Lock Screen & Full-Screen AOD** with Living Clock (3 font styles, shrinks smoothly per notification), Stack/List frosted notification cards, and **Mountain Way** dynamic weather wallpaper (Sun / Rain / Snow / Aurora / Mist).
- **Flux Home Screen** with multi-page smooth pager, **Smart Large Folders** (2x2 one-tap app launch, long-press to resize), Living Clock widget, AI Mind Suggest card, Floating Dock, **2-finger pinch-out badge-clear luminous ripple**, and long-press editor bar.
- **App Drawer & Categories Pane** with **bottom-aligned search bar**, **Instant Alphabet Jump rail**, auto-categorized 2x2 smart folder cards, Hidden Vault tab, and **Global Floating Island Navigation Bar**.
- **Glassy Control Center & Notification Center** with **fully circular Quick Settings toggles**, contour glow, pill brightness/volume sliders, Media Player with **pulsing comet seek bar**, and horizontal swipe switching.
- **Live Alerts / Fluid Cloud Capsule** in the status bar (`Battery > Wi-Fi > Stacked Dual-SIM signal` layout), expandable with interactive Music, Train PNR, and Fast Charging modes.
- **Minus-One Flow Shelf** with Laminar Flow Live Device Optimizer (Free RAM, Live FPS, Cache %, one-tap memory trim), AI Mind Suggest, AI Daily Highlights, and Quick Note.
- **Global Floating Island Settings Hub** with live tier switcher, Flux Themes, Home Grid (4 or 5 columns), Icon Shape/Size/Hide Labels, Contour Glow/Blur toggles, Default Home chooser, and Notification Access launcher.

## Build & Install

```bash
gradle :app:assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`
Requirements: Android 8.0+ (API 26+), optimized up to Android 15/16/17.
