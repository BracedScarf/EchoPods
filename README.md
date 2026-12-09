<div align="center">

<img src="docs/images/hero-banner.jpg" alt="EchoPods — Open-Source Wireless Earbud Controls & Telemetry for Android" width="100%" />

# EchoPods

**Open-source AirPods controls, Dynamic Island, live battery overlays, custom themes, 3-band hardware EQ, and telemetry for Android — 100% on-device with zero tracking.**

[![Release](https://img.shields.io/badge/Release-v1.1.0-0A84FF?style=for-the-badge)](https://github.com/BracedScarf/EchoPods/releases/tag/v1.1.0)
[![License: GPL v3](https://img.shields.io/badge/License-GPL%20v3.0-30D158?style=for-the-badge)](LICENSE)
[![Android 13+](https://img.shields.io/badge/Android-13%2B%20(API%2033%2B)-5AC8FA?style=for-the-badge)](#compatibility)
[![Zero Telemetry](https://img.shields.io/badge/Privacy-Zero%20Analytics-8C7AFF?style=for-the-badge)](SECURITY.md)

[Download APK (v1.1.0)](#download--install) · [Features](#features) · [Compatibility](#compatibility) · [Build from Source](#build-from-source) · [Legal & Disclaimer](#legal--trademark-disclaimer)

</div>

---

> [!IMPORTANT]
> **Trademark & Independence Notice:** **EchoPods** is an independent, community open-source project under **GNU GPL v3.0**. It is **not** affiliated with, endorsed by, or connected to **Apple Inc.** Terms such as `Apple®`, `AirPods®`, `AirPods Pro®`, `AirPods Max®`, and `Dynamic Island®` are used strictly to describe third-party hardware compatibility. Please review [DISCLAIMER.md](DISCLAIMER.md) and [NOTICE](NOTICE) before use or redistribution.

---

## What's New in v1.1.0

> Full changelog: [`CHANGELOG.md`](CHANGELOG.md) · [`v1.0.0...v1.1.0` diff](https://github.com/BracedScarf/EchoPods/compare/v1.0.0...v1.1.0)

- **10 Curated Custom Theme Presets:** Added `Crimson Noir` *(Red & Black)*, `Midnight Cobalt`, `Matrix Emerald`, `Solar Gold`, `Cyberpunk Neon`, `Royal Amethyst`, `Sunset Ember`, `Arctic Frost`, `Sakura Rose`, and `Stealth Mono` with preset-matched aurora backdrops.
- **Animated Setup Visuals:** Added `InterlockingGearsHero` canvas animation alongside the multi-step onboarding heroes, and unlocked Appearance settings before first earbud connection.
- **Navigation & UI Bug Fixes:** Fixed page-transition flashes and post-back fast-tap latency (`SwipeBackSceneStrategy` + `StyledListItem`), removed the top header gradient hairline artifact (`StyledScaffold`), guarded disconnected ANC `98%`/`Off` placeholders, fixed mismatched tile/card boxes, and removed the misplaced home top-bar theme button.

---

## Why EchoPods?

Wireless earbuds built for closed ecosystems leave Android users without battery rings, case-open popups, noise-control toggles, stem customization, conversational ducking, or firmware EQ tuning. **EchoPods** implements the on-device Bluetooth L2CAP (**AACP** / **RTBuddy**) and encrypted **BLE Continuity** protocols directly on Android—with zero background cloud servers, zero analytics, and a dual-world interface you can tailor to your phone.

---

## Features

### 1. Dual Design Systems & 10 Curated Custom Themes

<img src="docs/images/feature-dual-design.jpg" alt="EchoPods Spatial Liquid Glass vs Material 3 Expressive" width="100%" />

Switch seamlessly between two complete visual architectures with live `ThemeMorphHost` ripple transitions and custom `MotionSystem` physics:

- **Spatial Liquid Glass (Apple-inspired):** Deep obsidian canvas (`#05060A`), thin specular borders, progressive frosted-glass Haze top bars, and Kyant0 refractive lens controls.
- **Material 3 Expressive (Android-native):** Velvet indigo surfaces, `MaterialShapes` morphing containers (`SoftBurst`, `Cookie4Sided`, geometric pills), and tonal elevation.
- **10 One-Tap Custom Theme Presets:** Instant dark/AMOLED and light schemes with dynamic aurora glow (`EchoThemePreset` + `ThemePresetStrip`):
  - **Crimson Noir** *(Red & Black)* · **Midnight Cobalt** *(Blue & Black)* · **Matrix Emerald** *(Green & Black)* · **Solar Gold** *(Gold & Black)* · **Cyberpunk Neon** *(Pink & Cyan)* · **Royal Amethyst** *(Purple & Black)* · **Sunset Ember** *(Orange & Carbon)* · **Arctic Frost** *(Cyan & Slate)* · **Sakura Rose** *(Rose & Charcoal)* · **Stealth Mono** *(White & Black)*
- **Full Custom Engine:** Dynamic Wallpaper colors (`MaterialKolor`), full Hue/Saturation/Lightness sliders, contrast slider, AMOLED pure-black toggle, adjustable blur styles (`UltraThin` to `UltraThick`), and selectable typography (`Inter`, `Roboto Flex`, `Roboto Flex Expressive`, `System`).
- **Animated Onboarding Suite:** Six bespoke generative Canvas heroes (`EchoPodsOpeningHero`, `DualWorldMorphHero`, `LocalVaultShieldHero`, `StackScannerHero`, `InterlockingGearsHero`, `PermissionRadarHero`) guiding style selection, privacy verification, stack check, and permissions.

---

### 2. Acoustic Noise Control & Smart Gestures

<img src="docs/images/feature-anc-audio.jpg" alt="EchoPods Acoustic Noise Control, Conversational Awareness and Head Gestures" width="100%" />

- **Four Listening Modes:** Drag-and-tap refractive control across **Off** (when enabled on device), **Transparency**, **Adaptive Audio** (with continuous `AUTO_ANC_STRENGTH` tuning slider), and **Active Noise Cancellation**.
- **Conversational Awareness:** Automatically ducks media volume when speech is detected and smoothly restores playback volume afterward.
- **Ear Detection & Auto-Routing:** Instant automatic pause/resume on bud removal and insertion.
- **Head Gestures (Nod / Shake):** Uses live `RTBuddy` IMU sensor streams (`GestureDetector`) to nod to answer or shake to decline incoming phone calls hands-free.
- **Press & Hold + Stem Controls:** Customize single-bud long-press cycling, call controls, single-bud ANC allowance, microphone side selection, sleep-detection timer, and Personalized Volume.

---

### 3. Dynamic Island, Proximity Popups & System Widgets

<img src="docs/images/feature-overlays-widgets.svg" alt="EchoPods Dynamic Island, Proximity Card, Quick Settings Tile and Home Widgets" width="100%" />

- **Dynamic Island Overlay:** System-wide floating capsule supporting both **Compact** and **Expanded** layouts with live L/R battery rings, connection status, and inline listening-mode toggles—customizable in size, X/Y offset, and Accessibility overlay elevation (`TYPE_ACCESSIBILITY_OVERLAY`).
- **Case-Open Proximity Card:** Classic bottom-sheet popup triggered automatically via encrypted BLE Continuity (`0x004C`) packets when opening your charging case, showing L / R / Case percentages and charging state.
- **Android Quick Settings Tile (`AirPodsQSService`):** Cycle Off / Transparency / Adaptive / ANC directly from Android's shade; greys out cleanly when earbuds are disconnected.
- **Home-Screen Widgets:** Resizable **Battery Widget** (Phone, Left, Right, Case circular progress rings) and **Listening Mode Widget** for one-tap control from your launcher.
- **Persistent Telemetry Notification:** Live per-bud & case percentage readout in your notification shade.

---

### 4. Hardware EQ, Heart Rate, ELD Recording & Utilities

<img src="docs/images/feature-audio-health.svg" alt="EchoPods 3-Band EQ, Heart Rate Health Connect, ELD Mic Recorder and Camera Control" width="100%" />

- **3-Band Hardware Equalizer (`0x63`):** Sculpt Bass, Midrange, and Treble response directly on compatible earbud firmware (`firmware >= 9`).
- **Live Heart-Rate Monitor + Health Connect:** Streams optical heart-rate telemetry on supported earbuds (**AirPods Pro 3**) and optionally writes records to Android **Health Connect**.
- **ELD Audio & Mic Recorder:** Captures earbud **ELD** codec audio frames and saves decoded `.wav` recordings locally on-device (`firmware >= 8`).
- **Stem Camera Shutter Control:** Use your earbud stem press via Accessibility Service as a wireless camera shutter remote across supported camera apps.
- **Hearing Aid & Custom Transparency Tools:** Dedicated audiogram calibration (`UpdateHearingTest`), acoustic gain/balance/tone adjustments (`HearingAidAdjustments`), and Loud Sound Reduction UI *(experimental — ATT PSM `31` transport is still being stabilized)*.
- **ProxConnect & Rename:** Smart proximity/media auto-connect rules and AirPods device renaming (`0x1A`).

---

### 5. 100% On-Device Architecture & Privacy

<img src="docs/images/feature-privacy-architecture.svg" alt="EchoPods 100% On-Device Architecture and Theme Presets" width="100%" />

- **Zero Trackers / Zero Network Leaks:** Every AACP packet, BLE Continuity key (IRK), equalizer curve, recording, and Health Connect sample stays strictly inside your device's encrypted Room3/CBOR storage.
- **Rootless & LSPosed Paths:** Runs natively without root on supported modern Android builds, or pairs with an optional C++23 **LSPosed / Xposed** module (`libfluoride_hooks.so`) to fix older AOSP L2CAP bugs, spoof Vendor ID `0x004C` for multipoint/ATT, and integrate battery status into Android System Bluetooth settings.

---

## Compatibility

### Operating Mode Requirements

| Mode | Supported Android Devices / OS Versions |
| :--- | :--- |
| **Rootless (No Root Required)** | **Android 17+** (`API 37+`), **Oppo / OnePlus / Realme** on **Android 16+** (`API 36+`), and **Google Pixel** on **Android 16 March 2026+ (`CP1A`)** (`RootlessSupport.kt`) |
| **LSPosed / Xposed (Full Stack)** | **Android 13+** (`API 33+`) on rooted devices with LSPosed targeting Bluetooth & Settings (`libfluoride_hooks.so` + `KotlinModule`) |

### Feature Availability Matrix

| Feature | Rootless (Supported ROMs) | Rooted + LSPosed | Notes |
| :--- | :---: | :---: | :--- |
| Listening Modes (Off / Transparency / Adaptive / ANC) | ✅ | ✅ | Model-dependent |
| Battery Telemetry (App, Island, Card, Widget, QS Tile) | ✅ | ✅ | BLE `0x004C` + AACP |
| Ear Detection & Conversational Awareness | ✅ | ✅ | Ramped audio ducking |
| Head Gestures (Nod / Shake Call Control) | ✅ | ✅ | `RTBuddy` IMU telemetry |
| 3-Band Hardware Equalizer | ✅ | ✅ | Requires firmware `>= 9` |
| ELD Microphone Recorder | ✅ | ✅ | Requires firmware `>= 8` |
| Heart-Rate Monitor & Health Connect Sync | ✅ | ✅ | AirPods Pro 3 hardware |
| Stem Camera Control & ProxConnect | ✅ | ✅ | Uses Accessibility Service for shutter/overlay |
| Vendor ID `0x004C` Spoofing & Multipoint | ❌ | ⚪ | Optional toggle in Advanced Options |
| Hearing Aid / Custom Transparency Tuning | ⚠️ | ⚠️ | UI complete; ATT L2CAP (`PSM 31`) transport experimental |
| System Bluetooth Icon Integration | ❌ | ✅ | Hooks Android Settings `updateIcon` |

---

## Download & Install

> [!NOTE]
> The prebuilt release APK targets the **FOSS flavor** (`com.echopods.app`, Android 13+ / `minSdk 33`) signed with EchoPods' release key.

1. Download **`EchoPods-v1.1.0-release.apk`** from [**GitHub Releases (v1.1.0)**](https://github.com/BracedScarf/EchoPods/releases/tag/v1.1.0).
2. Verify the download integrity before installing:
   - **File:** `EchoPods-v1.1.0-release.apk`
   - **Size:** `10.85 MB` (`11,373,990` bytes)
   - **SHA-256:** `619C78041014757DC8D88A03880DBF287C4FBD8E32E1C6816E578873D347BB84`
   ```powershell
   Get-FileHash .\EchoPods-v1.1.0-release.apk -Algorithm SHA256
   ```
   ```bash
   sha256sum EchoPods-v1.1.0-release.apk
   ```
3. Install the APK on your Android device and follow the guided in-app onboarding (`Bluetooth`, `Notifications`, and optional `Phone`, `Health Connect`, `Display Over Other Apps`, and `Accessibility`).

---

## Build from Source

Requires **Android Studio / JDK 21** and Android **NDK `30.0.16248370`** (`CMake 3.22.1`) for building the native hooks in `:app`.

```bash
git clone https://github.com/BracedScarf/EchoPods.git
cd EchoPods/android

# Debug FOSS APK
./gradlew :app:assembleFossDebug

# Minified Release FOSS APK
./gradlew :app:assembleFossRelease
```

To sign release builds locally with your own key, create `android/local.properties` (automatically gitignored):

```properties
RELEASE_STORE_FILE=path/to/your.keystore
RELEASE_STORE_PASSWORD=your_store_password
RELEASE_KEY_ALIAS=your_alias
RELEASE_KEY_PASSWORD=your_key_password
```

---

## Project Structure

```text
EchoPods/
├── android/
│   ├── app/          # Jetpack Compose UI, Services, WindowManager Overlays, Room3, JNI/Xposed
│   ├── core/         # Bluetooth AACP, RTBuddy Protobuf, ATT, Encrypted BLE & Device Specs
│   ├── privileged/   # Standalone privileged CLI headset policy helper
│   └── buildSrc/     # Gradle build & versioning conventions
├── docs/images/      # Original vector & artwork graphics used in documentation
├── LICENSE           # GNU General Public License v3.0
├── NOTICE            # Upstream LibrePods copyright & GPL v3.0 modification summary
├── DISCLAIMER.md     # Trademark non-affiliation, no-warranty, and medical disclaimers
├── CHANGELOG.md      # Release history
├── CONTRIBUTING.md   # Contribution & local build guide
└── SECURITY.md       # Privacy commitment & vulnerability reporting
```

---

## Legal & Trademark Disclaimer

- **License:** Distributed under the [**GNU General Public License v3.0**](LICENSE). Corresponding full source code is published in this repository in compliance with GPL v3.0.
- **Upstream Attribution:** EchoPods builds upon [**LibrePods**](NOTICE) (`Copyright (C) 2025 LibrePods contributors`, GPL v3.0), `Kyant0/AndroidLiquidGlass` (Apache 2.0), `chrisbanes/haze` (Apache 2.0), and `MaterialKolor` (MIT). See [NOTICE](NOTICE) for full modification disclosures and credits.
- **Non-Affiliation & No Warranty:** See [DISCLAIMER.md](DISCLAIMER.md) for Apple trademark non-affiliation, **AS IS** no-warranty clauses, and non-medical-device notices for heart-rate and hearing-calibration features.
