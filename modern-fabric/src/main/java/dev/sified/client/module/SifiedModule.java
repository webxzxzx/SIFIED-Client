package dev.sified.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Base lifecycle and settings contract for every SIFIED feature. */
public abstract class SifiedModule {
    private final String id, name, description;
    private final ModuleCategory category;
    private final List<ModuleSetting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected SifiedModule(String id, String name, String description, ModuleCategory category) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category);
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final ModuleCategory category() { return category; }
    public final boolean isEnabled() { return enabled; }
    public final List<ModuleSetting<?>> settings() { return Collections.unmodifiableList(settings); }

    protected final <T extends ModuleSetting<?>> T addSetting(T setting) {
        settings.add(Objects.requireNonNull(setting));
        return setting;
    }

    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }
    public final void toggle() { setEnabled(!enabled); }

    /** Called by the module manager when this feature is activated. */
    protected void onEnable() {}
    /** Called by the module manager when this feature is deactivated. */
    protected void onDisable() {}
}
