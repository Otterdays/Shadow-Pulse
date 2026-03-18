> [!IMPORTANT]
> **AI AGENT NOTICE**: DO NOT DELETE OR REMOVE EXISTING CONTENT. ALL CONTENT MUST BE PRESERVED. APPEND NEW DATA OR UPDATE SPECIFIC SECTIONS ONLY.

## System Overview
Shadow Pulse is a dark, atmospheric survival game for Android. The game focuses on light management, dodging void entities, and record-keeping with local persistence.

## Component Diagram
```mermaid
graph TD
    A[Main Activity] --> B[ShadowPulseGame Composable]
    B --> C[State Management (remember/mutableStateOf)]
    B --> D[Game Loop (LaunchedEffect)]
    B --> E[Persistence (SharedPreferences)]
    D --> F[Logic: Voids, Fragments, Life]
    B --> G[Renderer (Canvas + RadialGradient)]
    B --> H[VFX (Shake & Flash Offset)]
```

## Data Flow
1. **Input:** User touches screen to guide the light source (Drag detection).
2. **State:** Core composable updates character position, entity life, and scores.
3. **Storage:** High scores are saved/loaded via `SharedPreferences`.
4. **Loop:** A high-frequency `LaunchedEffect` loop updates physics and spawns.
5. **Rendering:** Custom `Canvas` handles the radial light bloom and entity visibility.
