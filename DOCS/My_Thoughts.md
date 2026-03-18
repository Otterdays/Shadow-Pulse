> [!IMPORTANT]
> **AI AGENT NOTICE**: DO NOT DELETE OR REMOVE EXISTING CONTENT. ALL CONTENT MUST BE PRESERVED. APPEND NEW DATA OR UPDATE SPECIFIC SECTIONS ONLY.

## 2026-03-11 - Project Initialization: Shadow Pulse
### Current Understanding
The user wants a dark, gloomy Android game built with Gradle and an advanced language (Kotlin). The project directory is currently empty. I need to create the project structure and follow the documentation mandates.

### Options Considered
- **Game Engine:** Custom Engine (using Canvas/SurfaceView) or Jetpack Compose. Jetpack Compose is more "advanced/modern" for UI, and I can use a custom Canvas for game rendering.
- **Language:** Kotlin is the obvious choice.
- **Gradle:** Kotlin DSL (`.gradle.kts`) is more modern and fits the "advanced" requirement.

### Decision & Rationale
- **Game Concept:** "Shadow Pulse" - A dark atmospheric survival game where you manage light.
- **Stack:** Kotlin, Gradle KTS, Jetpack Compose.
- **Architecture:** MVVM-lite. Using a state object to manage entity positions.

## 2026-03-11 - Expanding Game Logic
### Current Understanding
Base "pulsing light" is working. Need to add interaction: enemies and pickups.

### Options Considered
- **Collision Detection:** Simple distance check (radial).
- **Enemy AI:** Simple pursuit or random wandering. Pursuit feels more "gloomy" and oppressive.
- **Light Depletion:** Constant drain + drain on collision.

### Decision & Rationale
- Use a `GameState` data class (simplified as local states for now).
- Implement pursuit AI for "Void" enemies.
- Add "Pulse Fragments" as pickups.
- Light radius will be the "Life" metric. If it gets too small, Game Over.
- **Restart Logic:** Implemented a full state reset on tap after game over.

## 2026-03-11 - Build Modernization & Storage
### Current Understanding
The project reached a playable state. Now need to move to standard modern versions (Kotlin 2.2, AGP 9.1). Added persistence and visual polish.

### Options Considered
- **Persistence:** SQLite/Room or SharedPreferences. For a single high score, SharedPreferences is simpler and fits the KISS/DOTI principles.
- **Visuals:** Post-processing vs inline Canvas shaders. Chose `RadialGradientShader` for light and Cyan overlay for collection flashes.

### Decision & Rationale
- **Upgraded to AGP 9.1 / Gradle 9.3**: Embraced the latest Android tooling early.
- **Enabled AndroidX**: Mandatory for modern Compose.
- **Persistence**: Implemented `SharedPreferences` for High Score.
- **VFX**: Added screen shake and hit/collect feedback.
- **Doc Audit**: Fully updated SBOM, Architecture, and Milestone tracking.

## 2026-03-11 - Lore & Logistics: The Enemy Gallery
### Current Understanding
The user wants to expand the game's depth with a gallery, more settings, and a new enemy type.

### Options Considered
- **New Enemy (Stalker):** A high-speed hunter that flickers in the dark.
- **Gallery Screen:** A dedicated UI section to read about the Void.
- **Visual Filters:** Adding digital grain/noise for atmosphere.

### Decision & Rationale
- **Enemy Gallery:** Implementing a "RESIDUAL DATA" screen accessible from the main menu. It will show discovered entities.
- **New Enemy: "Stalker":** 
    - Small (30px), extremely fast (7f+), flickers its alpha to simulate glitching.
    - Low visibility makes it a "jump scare" threat.
- **Atmospheric Filters:** 
    - **Digital Grain:** A shader-like overlay of random pixels to give a "lost footage" feel.
    - **FPS Counter:** Added as a technical setting.
- **UI State Expansion:** `GameState.GALLERY`.
