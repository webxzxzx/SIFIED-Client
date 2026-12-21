# SIFIED Client — Module Architecture & Roadmap

SIFIED is an original Minecraft client project inspired by the feature organization and polish of clients such as OneClient. It must not copy OneClient's proprietary code, branding, assets, or exact UI. The visual identity is SIFIED purple/yellow.

## Build targets

- **Modern:** Minecraft Java 1.21.11, Fabric, Java 21. In-game client mod and HUD/UI.
- **Legacy:** Minecraft Java 1.8.9, Forge. Separate implementation; modern Fabric classes cannot be reused directly.
- **Launcher:** A separate desktop/mobile-capable application. A Fabric/Forge mod cannot manage Java runtimes, Microsoft login, installation folders, or launch arguments by itself.

## Architecture

Each module should implement a shared module contract:
- stable module ID, display name, category, description
- enabled state and optional keybind
- typed settings with defaults and validation
- lifecycle hooks (initialize, tick, render, shutdown)
- compatibility/availability status
- serialization to the profile configuration

Suggested packages:
- `core`: module registry, events, settings, profile/config services, compatibility checks
- `gui`: click GUI, module list, search, module settings panels, theme and navigation
- `hud`: HUD registry, editor, anchors, scale, opacity, colors, preview
- `modules.performance`: safe graphics presets, FPS/memory diagnostics, particles/entity/render options
- `modules.visual`: crosshair, animations and visual-only customization
- `modules.multiplayer`: server favorites/history and client-side convenience tools
- `modules.skyblock`: opt-in overlays; avoid assumptions about server APIs
- `integrations`: resource packs, supported extension hooks and compatibility checks
- `config`: profiles, import/export, backups and schema versioning
- `diagnostics`: logs, config validation, runtime and crash details

## Feature phases

### Phase 1 — Core in-game foundation
- Reliable module registry and settings
- Purple/yellow Click GUI, category navigation, module search
- Keybind manager and conflict detection
- Profiles and config save/load
- HUD framework with drag/scale/opacity/visibility
- FPS, keystrokes, armor and crosshair modules

### Phase 2 — Performance and visuals
- Conservative / Balanced / Aggressive performance profiles
- Adjustable view/simulation distance, particles, clouds, entity distance, shadows, VSync and FPS cap
- FPS and memory diagnostics
- Crosshair shape/size/thickness/color/opacity and hit feedback
- Visual toggles and compatible animation settings

Performance settings can reduce visual quality or features and cannot guarantee a particular FPS; hardware, world complexity, shaders, mods and thermal throttling matter. Avoid fake "RAM cleaner" or unsafe JVM tweaks.

### Phase 3 — Client convenience
- Server favorites and recent connections
- Resource-pack management shortcuts
- Notifications and update/version information
- Settings search, reset, backup/restore and profile import/export
- Compatibility diagnostics and optional extension API

### Phase 4 — Separate launcher
- Minecraft installation/version management
- Game directory and profile management
- Java runtime selection and memory allocation
- Launch arguments and startup logs
- Microsoft account authentication via official secure flows (never store passwords)
- Update checking and launch status

### Features requiring external services or separate research
- Friends presence, invitations, world hosting, cosmetics/capes, synchronized profiles, news and SkyBlock live data require APIs, servers, permissions, or service infrastructure. They should be designed as optional integrations, not falsely represented as working offline features.

## Engineering rules
- Implement one phase at a time and compile/test after each change.
- Never claim a module is complete until its UI, behavior, persistence and compatibility have been tested.
- Keep Minecraft-version-specific code in separate source sets/projects.
- Prefer official Fabric/Forge APIs and avoid modifying multiplayer/server behavior.
