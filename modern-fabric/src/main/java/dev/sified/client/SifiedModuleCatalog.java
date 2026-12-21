package dev.sified.client;

import java.util.List;

/**
 * SIFIED feature catalogue. This is the in-client roadmap/registry for the planned
 * feature areas; entries are not advertised as implemented until their handlers exist.
 */
public final class SifiedModuleCatalog {
    private SifiedModuleCatalog() {}

    public record Module(String name, String category, String description, State state) {}
    public enum State { PLANNED, PARTIAL, IMPLEMENTED }

    public static final List<Module> MODULES = List.of(
        new Module("Launcher", "Core", "Profiles, versions, Java runtime, memory and launch options.", State.PLANNED),
        new Module("Dashboard", "Core", "Homepage, quick actions, recent servers and client status.", State.PLANNED),
        new Module("Module Manager", "Core", "Searchable modules, toggles, settings, keybinds and dependencies.", State.PARTIAL),
        new Module("HUD Editor", "Interface", "Drag, scale, align, color and save HUD layouts.", State.PLANNED),
        new Module("Performance", "Optimization", "FPS profile, render tuning, diagnostics and monitoring.", State.PARTIAL),
        new Module("Visual Customization", "Interface", "Purple themes, UI scaling, backgrounds, fonts and effects.", State.PARTIAL),
        new Module("Cosmetics", "Visuals", "Capes, wings, accessories, previews and visibility controls.", State.PLANNED),
        new Module("Crosshair", "Visuals", "Shape, size, thickness, color, opacity and hit effects.", State.PARTIAL),
        new Module("Animations", "Visuals", "First/third-person, item, block and movement animations.", State.PLANNED),
        new Module("Graphics", "Optimization", "Render distance, quality, particles, weather and shader options.", State.PLANNED),
        new Module("Audio", "Customization", "Volume, ambience, UI sounds and sound presets.", State.PLANNED),
        new Module("Multiplayer", "Online", "Server favorites, history, quick connect and status.", State.PLANNED),
        new Module("Friends", "Online", "Friend list, status, notifications and quick join.", State.PLANNED),
        new Module("World Hosting", "Online", "Private hosted worlds, invitations, access and host controls.", State.PLANNED),
        new Module("SkyBlock", "Game Modes", "Island, item, skill, event and statistics overlays.", State.PLANNED),
        new Module("Profiles", "Core", "Save, duplicate, import, export and switch configurations.", State.PLANNED),
        new Module("Keybinds", "Core", "Searchable shortcuts, mouse binds and conflict detection.", State.PLANNED),
        new Module("Settings", "Core", "Central graphics, performance, interface, audio and advanced settings.", State.PLANNED),
        new Module("Resource Packs", "Customization", "Manage, order, preview and profile resource packs.", State.PLANNED),
        new Module("Updates", "Core", "Client/module version checks, release notes and update preferences.", State.PLANNED),
        new Module("Notifications", "Interface", "Friend, update and module alerts with position and duration.", State.PLANNED),
        new Module("Accounts", "Online", "Microsoft authentication, account switching and session handling.", State.PLANNED),
        new Module("Extensions", "Developer", "Optional plugins, module API and extension compatibility.", State.PLANNED),
        new Module("Search", "Core", "Find modules, settings, binds, HUD elements and categories.", State.PLANNED),
        new Module("Diagnostics", "Developer", "Logs, crash details, config validation and performance reports.", State.PLANNED),
        new Module("Security & Compatibility", "Developer", "Version, dependency, config and extension safety checks.", State.PLANNED),
        new Module("User Experience", "Interface", "Responsive screens, accessibility, transitions and navigation.", State.PLANNED),
        new Module("Configuration Sync", "Core", "Backup, restore, versioning and transfer settings.", State.PLANNED),
        new Module("Client Information", "Core", "Client/game version, runtime, modules and performance stats.", State.PLANNED),
        new Module("Integration", "Developer", "Shared config framework, HUD, launcher and extension APIs.", State.PLANNED)
    );
}
