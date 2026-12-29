# STARS OS

A futuristic, customizable Android launcher & visual experience built with **Kotlin** and **Jetpack Compose**, tailored for the **Realme C21 (RMX3201)** while remaining compatible with Android 7.0+ (API 24+).

> **Important Transparency Notice:**  
> This repository delivers **STARS OS (Android Application / APK)** — a real, root-free launcher and customization suite. It is **not** a complete operating system and does not replace Android system partitions, the secure system lock screen, or the bootloader logo. See [`custom-rom/README.md`](custom-rom/README.md) for the separate, future Custom ROM research plan.

## Highlights

- **Home Screen & Launcher:** Multi-page pager, customizable 3–5 column grid, icon scaling, labels toggle, custom folders, real installed apps via `PackageManager`, app pinning & hiding, double-tap and swipe gestures.
- **Dynamic Wallpaper Engine:** 10 modes (Aurora, Animated Gradient, Flowing Waves, Liquid Glass, Glowing Neon, Geometric Grid, Abstract Shapes, Nebula Artwork, Silk Artwork, and Custom Photo via zero-permission Android Photo Picker), color palettes, particle density, tilt parallax, time-based theme, and battery-aware throttling.
- **Theme Engine:** 7 curated themes (Futuristic Dark, Premium Light, Midnight Blue, Neon Purple, Cyber Cyan, Emerald Green, Sunset Gradient) plus a live Custom RGB Mixer and Dark/Light override.
- **Edge Lighting & Smart Side Panel:** RGB/Rainbow/Neon/Gradient perimeter glow with 4 patterns, geometry sliders, notification flash pulse, and slide-out quick tools/media/recents panel.
- **Charging Animation:** 4 energy themes (Plasma Ring, Liquid Core, Electric Surge, Minimal Halo) driven by real `ACTION_BATTERY_CHANGED` telemetry (level, source, temperature, voltage, health).
- **Control Center & Volume Panel:** Real Wi-Fi panel, Bluetooth settings, Airplane mode readout, real `CameraManager` flashlight torch, DND & Auto-Rotate toggles (with honest permission checks), window/system brightness, media keys, and real `AudioManager` stream sliders.
- **Lock Screen Preview:** 4 animated clock layouts, 3 bundled font families (Space Grotesk, Plus Jakarta Sans, JetBrains Mono), live notification previews (when granted), decorative fingerprint halo, and **real `BiometricPrompt`** verification.
- **Motion & Gesture Engine:** Battery-conscious `SensorManager` (`SENSOR_DELAY_UI`) supporting tilt parallax, debounced shake actions, pickup detection, proximity pocket dim, and `DisplayManager` rotation transitions.
- **Original Synthesized Sound Engine:** Mathematically generated PCM harmonic sounds via `AudioTrack` (zero copyrighted assets) with independent ON/OFF switches and haptics.
- **15-Category Settings + RMX3201 Optimization:** Auto-saved via Jetpack DataStore Preferences, Low-Power Mode for Helio G35 / 3GB RAM devices, reset to default, and live device compatibility report.

## Build & Installation

1. Clone this repository and open it in **Android Studio** (AGP 9.x / JDK 17+).
2. Build a debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Install on your device:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
5. Optional: Set **STARS OS** as your default Home app under **Settings → Default apps → Home app**, and optionally grant **Notification Access** or **Modify System Settings** inside the app's Privacy & Permissions screen.

## Realme C21 (RMX3201) Compatibility

| Feature | Mode | Notes |
| --- | --- | --- |
| Launcher, Drawer, Folders | System Role | Works root-free via `ROLE_HOME` |
| Wallpapers, Themes, Edge Glow, Sounds | In-App | Auto-throttles in Low-Power Mode or ≤20% battery |
| Charging FX & Telemetry | In-App | Uses `ACTION_BATTERY_CHANGED` (active while foreground) |
| Live Weather | In-App (Optional) | Uses Open-Meteo HTTPS API (no key / no location permission) |
| Notification Cards & Edge Flash | Permission | Optional `NotificationListenerService` |
| Global Brightness & Auto-Rotate | Permission | Optional `WRITE_SETTINGS` (falls back to window brightness) |
| Biometric Check | In-App | Real `BiometricPrompt` (API 28+) |
| Secure System Lock Screen / Boot Logo | Custom ROM Only | Not modifiable by ordinary third-party APKs |

## License

Released under the [MIT License](LICENSE).
