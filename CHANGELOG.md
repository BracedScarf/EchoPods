# Changelog

## v1.1.0 — Custom Theme Presets, Smooth Navigation & Setup Polish

### New Features & Upgrades
- **10 Curated Color Theme Presets (`EchoThemePreset`, `ThemePresetStrip`):** Added one-tap theme presets with custom dark/light schemes and dynamic aurora backdrops—**Crimson Noir** (Red & Black), **Midnight Cobalt** (Blue & Black), **Matrix Emerald** (Green & Black), **Solar Gold** (Gold & Black), **Cyberpunk Neon** (Pink & Cyan), **Royal Amethyst** (Purple & Black), **Sunset Ember** (Orange & Carbon), **Arctic Frost** (Cyan & Slate), **Sakura Rose** (Rose & Charcoal), and **Stealth Mono** (White & Black)—alongside Wallpaper Dynamic You and full HSL customizer controls.
- **Onboarding Interlocking Gears & Polish:** Added `InterlockingGearsHero` animated canvas graphic on onboarding/setup screens alongside `EchoPodsOpeningHero`, `DualWorldMorphHero`, `LocalVaultShieldHero`, `StackScannerHero`, and `PermissionRadarHero`.
- **Theme-Aware Backdrop & Hairline Fixes:** Removed the faint top divider gradient artifact in `StyledScaffold` and wired preset-aware aurora glow colors into `echoPodsBackdrop`.

### Bug Fixes
- **Navigation Flash & Back-Tap Latency Fixed:** Stabilized `SwipeBackSceneStrategy` keys, added opaque themed surface backing behind sliding layers, added pixel-calibrated spring visibility thresholds so back transitions settle immediately without blocking fast subsequent taps, and fixed stale closure capture in `StyledListItem`.
- **Disconnected ANC Readout & Card Descriptions Fixed:** Guarded uninitialized/disconnected ANC mode states so invalid `98%` / `Off` placeholders do not appear when earbuds are disconnected, and fixed list tile descriptions and background boxes.
- **Cleaned Top Bar Actions:** Removed the redundant theme-toggle button next to the Settings icon on the home device screen; Appearance & Theme settings remain accessible from Settings regardless of connection state.

---

## v1.0.0 — Initial EchoPods Build

- Rebranded package identity (`com.echopods.app`), adaptive icons, and strings across all 13 locales to **EchoPods**.
- Built Dual-World visual architecture (**Spatial Liquid Glass** vs. **Material 3 Expressive**) with `ThemeMorphHost` ripple transitions and custom `MotionSystem` springs.
- Full AACP (`0x1001`), RTBuddy Protobuf, and encrypted BLE Continuity (`0x004C`) pipeline supporting Listening Modes, Conversational Awareness, Head Gestures, Dynamic Island, Proximity Battery Card, Quick Settings Tile, Widgets, 3-Band EQ, ELD Recorder, Health Connect Heart Rate, and Stem Camera Control.
