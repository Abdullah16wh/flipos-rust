# FlipOS Native v2 (Rust Core + Kotlin Jetpack Compose)

A full ground-up native Android rebuild of **FlipOS** crafted for the **Retroid Pocket Flip 2** and Snapdragon Android handhelds.

## Architecture
- **Rust Native Systems & DSP Core (`rust/flipos_core` -> `libflipos_core.so` via `cargo-ndk` + JNI)**
  - Real-time Linux kernel telemetry: `/proc/stat` CPU %, per-cluster CPU MHz, Adreno KGSL GPU load & frequency, Snapdragon thermal zone SoC temperatures, `/proc/meminfo` RAM usage, and kernel uptime.
  - Direct sysfs hardware probing & batched root (`su`) controls for Fan PWM, Joystick RGB LEDs, and per-cluster clamped CPU/GPU clocks.
  - Procedural 16-bit PCM UI Sound Synthesizer (SteamOS Deck, OLED Minimal, and Retro Chime themes).
  - High-speed native filesystem scanner with ROM extension detection (`Switch`, `GC/Wii`, `3DS`, `PSP`, `DS`, `GBA`, `SNES`, `Disc ROM`, `APK`) and Konsole shell execution (`flipfetch`).
- **Kotlin + Jetpack Compose Native Shell (Zero WebView)**
  - **SteamOS 3 Big Picture Gaming Mode**: Dynamic ambient OLED hero glow, wide Continue Playing card + portrait carousel, LB/RB tabbed Library with platform filters, Game Details with per-game performance profiles, Left `STEAM` Menu, Right `•••` Quick Access Menu, 4-level MangoHUD overlay, selectable OLED boot splashes, and full hardware gamepad + analog stick navigation.
  - **SteamOS KDE Plasma Desktop Mode**: Draggable multi-window KDE Breeze window manager, Kickoff Start Menu, bottom Plasma taskbar + system tray, **Return to Gaming Mode** shortcut, and 7 built-in desktop apps (Dolphin File Manager, Konsole Terminal, System Monitor, App Center, Gamepad Diagnostic, System Settings, and Kate Notes).
  - **Default Android Home Launcher (`CATEGORY_HOME`)** support.

## Building the APK via GitHub Actions
Push this folder to a GitHub repository (`main` or `master`), open the **Actions** tab, and download `FlipOS-Native-RetroidFlip2-APK` from Artifacts.
