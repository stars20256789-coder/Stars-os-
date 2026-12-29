# STARS OS — Custom ROM Research & Roadmap (Separate Output)

> **Status:** Planning / Not Yet Built or Verified  
> Do **not** flash anything onto a Realme C21 (RMX3201) until a device-specific AOSP/LineageOS build has been compiled, tested, and verified on real hardware.

The main repository produces the **STARS OS Android Application (APK)** which runs safely without root. Features that truly require modifying Android system partitions belong in a **separate Custom ROM project**:

- System-level boot animation (`product/media/bootanimation.zip`)
- Replacement of the secure system lock screen / keyguard (`SystemUI`)
- In-display / hardware fingerprint animation overrides
- Global always-on edge lighting overlays inside `SystemUI`
- Built-in default system launcher, fonts, and privileged quick-settings tiles

## Prerequisites for RMX3201 Custom ROM Development
1. Verify exact hardware variant & installed Android / Realme UI firmware version (RMX3201 uses MediaTek Helio G35 / MT6765).
2. Confirm bootloader unlock status and backup stock firmware (`boot`, `vbmeta`, `super`, `nvram`).
3. Source verified open-source device tree, vendor blobs, and matching kernel source for MT6765 / RMX3201.
4. Set up a Linux build server (Ubuntu 22.04+, 32 GB+ RAM, 300+ GB SSD) with `repo` and AOSP/LineageOS toolchain.
5. Maintain STARS OS overlays (`Theme`, `SystemUI`, `Settings`, `bootanimation.zip`, `sounds`) in a separate repository/manifest so the APK and ROM stay cleanly decoupled.
