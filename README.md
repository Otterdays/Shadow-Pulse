# Shadow Pulse

> **Survive the void.** Manage your light. Collect fragments. Don't let the shadows touch you.

A dark, atmospheric survival game for Android. You are a pulse of light in an endless void—dodge pursuing entities, gather resonance fragments to stay alive, and push your high score as difficulty ramps.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-7F52FF?logo=kotlin)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-3DDC84)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)

---

## Features

| | |
|---|---|
| **Phase Shift** | Double-tap to dash through enemies—destroys Void & Stalker on impact |
| **Resonance Pulse** | Long-press to emit a wave that annihilates everything in radius |
| **Overdrive** | Collect 8 fragments in one combo → 4 seconds of invulnerability & free abilities |
| **Gallery** | Discover enemy types to decrypt lore entries (Residual Data) |
| **High Score** | Local persistence via SharedPreferences |

**Visuals:** Radial bloom, particle trails, screen shake, digital grain, glassmorphic HUD.

---

## Controls

| Action | Input |
|--------|-------|
| Move | Drag |
| Dash (Phase Shift) | Double-tap |
| Pulse Wave | Long-press |

---

## Requirements

- **Android Studio** (Ladybug or newer recommended)
- **JDK 17**
- **Android SDK** (API 24+)
- **Gradle 9.3+** (wrapper included)

---

## Quick Start

```bash
git clone https://github.com/Otterdays/Shadow-Pulse.git
cd Shadow-Pulse
```

1. Open the project in **Android Studio**
2. Sync Gradle
3. Run on an emulator or physical device (API 24+)

---

## Tech Stack

| Layer | Stack |
|-------|-------|
| Language | Kotlin 2.2.20 |
| UI | Jetpack Compose (Material 3) |
| Build | Gradle 9.3.1, AGP 9.1.0 |
| Persistence | SharedPreferences |

---

## Documentation

| Doc | Description |
|-----|-------------|
| [GAMEPLAY](DOCS/GAMEPLAY.md) | Combat, Overdrive, threat levels |
| [ARCHITECTURE](DOCS/ARCHITECTURE.md) | System overview & data flow |
| [ROADMAP](DOCS/ROADMAP.md) | Phases, features, philosophy |
| [CHANGELOG](DOCS/CHANGELOG.md) | Version history |

---

## License

Proprietary. All rights reserved.
