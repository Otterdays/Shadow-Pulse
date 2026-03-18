# Changelog

> [!IMPORTANT]
> **AI AGENT NOTICE**: DO NOT DELETE OR REMOVE EXISTING CONTENT. ALL CONTENT MUST BE PRESERVED. APPEND NEW DATA OR UPDATE SPECIFIC SECTIONS ONLY.

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
### Added
- [2026-03-18] README overhaul: badges, feature/control tables, tech stack, doc links.

- Initial project structure and documentation.
- "Shadow Pulse" game concept initialization.
- Core game logic: Void enemies, Pulse fragments, and Life system.
- Tap-to-restart logic for the Game Over screen.
- High Score persistence using SharedPreferences.
- Visual polish: Dynamic screen shake, cyan collection flash, particle trails, and radial bloom.
- UI: Pause menu, Settings button, and a dedicated Settings Panel.
- "Enemy Discovered" notification system with UI overlay.
- Entity progression tracking (persists discovered types in SharedPreferences).
- Data decryption mechanic in the GALLERY: enemies must be encountered to see their lore.
- HUD Overhaul: Glassmorphic UI elements, refined typography, and modern pause/settings buttons.
- `material-icons-extended` dependency for rounded interface icons.

### Fixed
- Fixed build failure in `MainActivity.kt` due to conflicting declarations (`entities`, `particles`, `time`, `pulseValue`).
- Resolved `time` reference in `ShadowRenderer` by passing it as a parameter.
- Corrected type mismatches in flicker logic (explicit Float conversion).
- Removed redundant `Offset` extension functions causing compiler warnings.
- Fixed `STALKER` enemy behavior (was being treated as a pickup).

### Changed
- Updated Gradle to 9.3.1 and Android Gradle Plugin (AGP) to 9.1.0.
- Migrated Build DSL to modern `compilerOptions` and enabled AndroidX support.
- Updated Kotlin to 2.2.20 and migrated to the official Compose Compiler Gradle plugin.
