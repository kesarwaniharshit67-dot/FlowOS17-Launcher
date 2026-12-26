# Contributing to FlowOS 17.1 Launcher

FlowOS 17.1 is an open-source Android launcher (Kotlin + Jetpack Compose) tuned for Android 10+ and ≤2GB RAM devices. All source files are open under the [MIT License](LICENSE).

## Quick Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/kesarwaniharshit67-dot/FlowOS17-Launcher.git
   cd FlowOS17-Launcher
   ```
2. Open in **Android Studio** (JDK 17, Android SDK 34) or build via CLI:
   ```bash
   gradle :app:assembleDebug
   ```
3. For a compact R8 release build:
   ```bash
   gradle :app:assembleRelease
   ```

## Architecture
- `engine/` — `LuminousRenderingEngine`, `BakedBlurEngine` (48×96 `RGB_565` StackBlur), `LaminarFlowEngine`, `FlexibleFeedback`, `SafeCalc`
- `security/` — `PinVaultCrypto` (`PBKDF2WithHmacSHA256`, random 16-byte salt)
- `data/` — `AppRepository`, `LauncherPrefs` (DataStore), `SystemStatusRepository`
- `ui/` — `home/`, `drawer/`, `controlcenter/`, `lockscreen/`, `gamemode/`, `settings/`, `shelf/`, `theme/`, `components/`

## Pull Requests
- Keep ≤2GB RAM memory discipline (`largeHeap="false"`, `RGB_565` icons on `FEATHER`, pause background animations when obscured).
- Never commit `.keystore`, `.jks`, `.apk`, or secret files.
