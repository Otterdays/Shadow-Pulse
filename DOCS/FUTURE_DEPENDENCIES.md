# Future Dependencies & Technologies

This document tracks potential modern technologies and dependencies to enhance the **Shadow Pulse** visual experience and system architecture.

## 🎨 Visual & Atmosphere Enhancements

### 1. AGSL Runtime Shaders (Android Graphics Shading Language)
*   **Target**: High-end visual effects and post-processing.
*   **Potential Uses**:
    *   **Chromatic Aberration**: Color bleeding effect when taking damage.
    *   **VHS/CRT Scanlines**: Retro-digital atmospheric filter.
    *   **Distortion Ripples**: Spatial warping around "Eclipse" or "Stalker" entities.
    *   **Heat Haze**: Atmospheric distortion for "Overdrive" mode.
*   **Why**: Hardware-accelerated GPU shaders provide "pro-level" visuals without CPU overhead.

### 2. Lottie for Compose (`com.airbnb.android:lottie-compose`)
*   **Target**: Complex, high-fidelity UI animations.
*   **Potential Uses**:
    *   **Startup Sequence**: Glitchy, high-tech "booting" sequence.
    *   **Data Decryption**: Animated terminal text/visuals in the Gallery.
    *   **Discovery Alerts**: More dynamic and polished encounter notifications.
*   **Why**: Insanely complex vector animations that are lightweight and run at 60fps.

### 3. GraphicsLayer 3D Tilt (Compose Native)
*   **Target**: UI depth and reactivity.
*   **Potential Uses**:
    *   **Parallax HUD**: HUD elements slightly tilt in 3D space based on player movement.
    *   **Floating Gallery**: Interactive depth for lore cards in the Residual Data screen.
*   **Why**: Standard Compose functionality that makes the UI feel "alive" and physical.

---

## 🏗️ System & Architecture Modernization

### 1. Jetpack DataStore (`androidx.datastore:datastore-preferences`)
*   **Target**: Replacing SharedPreferences with a modern, reactive persistence layer.
*   **Potential Uses**:
    *   **Reactive Settings**: Instant UI updates when toggling screen shakes or FPS.
    *   **State Persistence**: More robust handling of discovery data and high scores.
*   **Why**: Safe, asynchronous, and built on Coroutines/Flow to prevent UI jank.

### 2. Glance for App Widgets (Optional)
*   **Target**: Home screen integration.
*   **Potential Uses**:
    *   **Integrity Monitor**: A home screen widget showing your latest "Resonance Record" or discovery count.
*   **Why**: Modern way to build widgets using Compose-like syntax.

### 3. Hilt (Dependency Injection)
*   **Target**: Scaling the codebase if it moves beyond a single Activity.
*   **Why**: Standard for modern Android development to handle decoupling and testability.

---

## 🚀 Interactive Exploration Ideas
*   **Physics-Based Particle Engine**: Moving beyond simple linear movement to support vortexes, gravity wells, and bursts.
*   **Dynamic Audio Engine**: Integrating `ExoPlayer` or `Oboe` for low-latency, dynamic atmospheric soundscapes.
