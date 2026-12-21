package dev.sified.client.module;

import java.util.List;

/**
 * Registry entries for the current starter features.
 * Their render/game hooks remain in SifiedClient; these descriptors expose
 * consistent names, categories and settings for future GUI/config integration.
 */
public final class BuiltinModules {
    private BuiltinModules() {}

    public static ModuleRegistry createRegistry() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new DescribedModule("fps_hud", "FPS HUD", "FPS counter overlay (current GUI toggle)", ModuleCategory.HUD,
                List.of(new BooleanSetting("visible", "Visible", false))));
        registry.register(new DescribedModule("keystrokes", "Keystrokes", "Keyboard input HUD (toggle state currently available)", ModuleCategory.HUD,
                List.of(new BooleanSetting("visible", "Visible", false))));
        registry.register(new DescribedModule("armor_hud", "Armor HUD", "Armor status overlay (toggle state currently available)", ModuleCategory.HUD,
                List.of(new BooleanSetting("visible", "Visible", false))));
        registry.register(new DescribedModule("custom_crosshair", "Custom Crosshair", "Crosshair customization foundation", ModuleCategory.HUD,
                List.of(new BooleanSetting("enabled", "Enabled", false),
                      new NumberSetting("size", "Size", 5.0, 1.0, 20.0, 1.0),
                      new NumberSetting("thickness", "Thickness", 1.0, 1.0, 5.0, 0.5))));
        registry.register(new DescribedModule("extreme_fps", "Extreme FPS", "Apply and restore vanilla client performance options", ModuleCategory.PERFORMANCE,
                List.of(new BooleanSetting("enabled", "Enabled", false),
                      new NumberSetting("view_distance", "View Distance", 6.0, 2.0, 32.0, 1.0),
                      new NumberSetting("simulation_distance", "Simulation Distance", 4.0, 2.0, 32.0, 1.0))));
        return registry;
    }

    private static final class DescribedModule extends SifiedModule {
        DescribedModule(String id, String name, String description, ModuleCategory category, List<ModuleSetting<?>> settings) {
            super(id, name, description, category);
            settings.forEach(this::addSetting);
        }
    }
}
