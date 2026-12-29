# Contributing to STARS OS

Thank you for helping build STARS OS!

## Guidelines
1. Keep the app lightweight and battery-friendly for budget devices like the **Realme C21 (RMX3201)** (Helio G35, 3–4 GB RAM).
2. Respect Android security boundaries — never fake system toggles, biometric authentication, or claim third-party APKs replace core OS partitions.
3. Follow least-privilege permissions (use Android Photo Picker instead of broad storage permissions, and keep Notification Access strictly opt-in and local-only).
4. Use Kotlin + Jetpack Compose + Material 3 with centralized theme tokens.
5. Verify builds locally with `./gradlew :app:assembleDebug :app:testDebugUnitTest` before opening a Pull Request.

## Custom ROM Contributions
Custom ROM work (device trees, vendor blobs, AOSP/LineageOS overlays) belongs strictly in the `/custom-rom/` branch or directory — never mix unverified ROM claims with the standard APK release.
