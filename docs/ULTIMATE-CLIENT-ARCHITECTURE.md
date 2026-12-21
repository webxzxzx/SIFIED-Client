# SIFIED Ultimate Client Architecture

## Foundation (current commit)
- `SifiedModule`: stable ID, display name, description, category, enable/disable lifecycle, per-module settings.
- `ModuleSetting<T>`: typed setting base with validation.
- `BooleanSetting` and `NumberSetting`: reusable validated setting types.
- `ModuleRegistry`: ordered registration, ID lookup, category filtering, and text search.
- Existing Click GUI remains in `SifiedClient.java`; registry-to-GUI integration is the next implementation step.

## Feature domains
Combat, Movement, Render, Player, World, HUD, Utility, Inventory, Performance, Customization, Advanced.

## Implementation stages
1. Module lifecycle, registry, typed settings and category model.
2. Event adapters for client tick, render, input and world lifecycle.
3. Register functional vanilla-safe foundation modules and connect them to GUI.
4. Save/load settings and profiles with validation and versioned config.
5. Upgrade Click GUI to registry-driven search, categories, module settings panels, keybinds and rounded animated styling.
6. Implement features domain-by-domain; feature catalog entries remain marked planned until working code exists.
7. Add diagnostics, compatibility checks, tests and performance profiling.

## Multiplayer-safe scope
Features should use client-side rendering, local UI, vanilla client options, and normal player input. No server exploit, packet manipulation, or anti-cheat bypass. Features that require online accounts, remote hosting, cloud sync, cosmetics services, or a launcher are separate services/apps and must not be presented as built-in working features without those components.

## Quality gates
- Compile against the repository's exact Minecraft/Fabric mappings after each change.
- Keep module IDs unique and settings bounded/validated.
- Avoid expensive work on render/tick loops; cache or throttle calculations.
- Keep planned features distinct from implemented modules in UI and docs.
- Test GUI at small and large resolutions, with mouse and keyboard navigation.
