# FlipOS Native v4 — Authentic SteamOS 3 + KDE Plasma 6 (Rust + Kotlin Compose)

A ground-up native Android rebuild engineered to match the authentic visual architecture, navigation language, and depth of **SteamOS 3 Gaming Mode** and **KDE Plasma 6 Breeze Dark Desktop Mode** on the **Retroid Pocket Flip 2**.

## What Makes v4 Authentic (Not a Generic Material App)
- **Valve SteamOS 3 Visual System**: True slate-navy surface hierarchy (`#0E141B` / `#171D25` / `#23262E` / `#3D4450`), sharp `3dp`–`4dp` console capsule geometry, crisp **solid white active-focus rows** in menus/settings, animated pulsing white focus rings on game capsules, and custom Valve-style flat track sliders, notched step bars, pill toggles, and segmented controls.
- **Rust Native Systems & DSP Core (`rust/flipos_core` via `cargo-ndk` + JNI)**: Live `/proc/stat` CPU %, per-cluster CPU MHz, Adreno KGSL GPU load/clock, Snapdragon thermal zones, `/proc/meminfo`, batched root (`su`) sysfs controls for fan/RGB/clocks, native storage browsing with ROM tagging, shell execution (`flipfetch`), and procedural 44.1 kHz PCM SteamOS UI sound effects.
- **Authentic Gaming Mode**:
  - **Home**: Full-bleed ambient hero stage, Wide *Recent* capsule + vertical 2:3 game capsules with Deck Verified badges, **What's New** system activity cards, and **Collections** with 2×2 collage artwork tiles.
  - **Library**: LB/RB tabs (*All*, *Favorites*, *Emulators*, *Streaming*, *Android Apps*, *Collections*), emulator platform filters, live search, and dynamic D-pad grid tracking.
  - **Game Details**: Full-bleed hero, iconic green `PLAY` strip with Cloud/Last Played/Play Time/Size/Verified columns, toolbar (Controller, Properties, Pin to Desktop, Favorite, App Info), and tabbed **Overview / Performance / Controller / Info** pages.
  - **Storage Manager**: Real `StatFs` internal & microSD stacked color-coded storage bar (Games, Emulators, Apps, System, Free).
  - **Left `STEAM` Menu** & **7-Tab Right `•••` Quick Access Menu**: Notifications Center, Quick Settings, Performance (0–4 MangoHUD + Frame Limit + Scaling Filter + Live Sparklines), Internet & Bluetooth (paired devices), Battery & Power, Controller & RGB, and Help/Shortcuts.
  - **MangoHUD Levels 1–4**: Level 1 FPS badge, Level 2 horizontal Steam Deck top telemetry strip + frametime line, Level 3 detailed vertical box, Level 4 full developer HUD.
  - **5 Animated Boot Screens + Custom Image Studio + OLED Sleep Mode + Optional 4-Digit Gamepad Lock Screen PIN**.
- **Authentic KDE Plasma 6 Breeze Dark Desktop Mode**:
  - Draggable **and resizable** Breeze Dark multi-window manager, **Right-Click / X Context Menu**, 5 selectable Plasma wallpapers, live Desktop Widgets, **real installed Android apps & emulators right on the desktop**, two-pane **Kickoff** launcher, real **System Tray flyouts** (Wi-Fi, Bluetooth, Battery, Audio, Notifications), and 60fps **Left Stick Virtual Mouse Cursor** (Hold A to click/drag/resize, Right Stick to scroll, X for context menu, LB/RB to switch windows).
