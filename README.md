# FlipOS Native v3 (Rust Core + Kotlin Jetpack Compose)

A rich, hardware-accelerated native SteamOS 3 + KDE Plasma Desktop OS shell built specifically for the **Retroid Pocket Flip 2** and Snapdragon Android handhelds.

## Highlights in v3
- **Rust Native Systems & DSP Engine (`rust/flipos_core` via `cargo-ndk` + JNI)**
  - Real-time `/proc/stat` CPU %, per-cluster CPU MHz, Adreno GPU load/clock, Snapdragon thermal zone SoC temp, `/proc/meminfo` RAM, sysfs hardware probing/control (fan PWM, stick RGB, per-cluster clamped CPU/GPU clocks), fast native filesystem scanning, shell execution (`flipfetch`), and procedural 44.1 kHz PCM SteamOS UI sound synthesis.
- **SteamOS 3 Big Picture Gaming Mode (Jetpack Compose)**
  - Custom animated vector **FlipOS & SteamOS logos** across top bar, drawers, boot screens, sleep mode, and desktop taskbar.
  - Smooth `AnimatedContent` route transitions, pulsing OLED focus halos, ambient dynamic hero glow, and live CPU/Temp sparkline graphs.
  - **Expanded Left `STEAM` Drawer** with full D-pad/joystick navigation, Gaming/System/Power sections, and live system status card.
  - **Expanded 6-Tab Right Quick Access Menu (`•••`)**: Quick Controls, Performance (with live sparkline graph), Internet & Bluetooth (with live paired devices list), Battery & Power, Controller & Stick RGB, and System & Boot Studio.
  - **5 Animated Boot-Up Screens + Custom Boot Studio**: Customize title, subtitle, accent color, animation style, wake-up animation, and pick your own custom PNG/JPG boot logo from Android storage.
  - **Animated OLED Sleep Mode**: Gentle burn-in-protection drift, live clock/date, battery & charging ring, Wi-Fi/BT status, and optional wake animation.
- **Full Joystick-Navigable SteamOS KDE Plasma Desktop Mode**
  - **Left Stick Virtual Mouse Cursor** (hold **A** to click & drag windows/sliders, **Right Stick** to scroll, **LB/RB** to cycle windows, **Start** for Kickoff menu, **Select** for System Tray).
  - **Installed Android Apps & Emulators right on the Desktop** with real app icons + pin/unpin support.
  - **Real KDE Plasma System Tray Flyouts** on the taskbar for **Internet (Wi-Fi)**, **Bluetooth (paired devices)**, **Battery & Power**, and **Audio**.
  - 7 draggable multi-window apps: Dolphin File Manager (with microSD + ROM tags), Konsole Terminal, System Monitor (live Rust graphs), Discover App Center, Gamepad Diagnostic, Kate Notes, and System Settings.
