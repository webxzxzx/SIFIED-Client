package dev.sified.client.module;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Single source of truth for registered modules; preserves GUI display order. */
public final class ModuleRegistry {
    private final Map<String, SifiedModule> modules = new LinkedHashMap<>();

    public void register(SifiedModule module) {
        String key = module.id().toLowerCase(Locale.ROOT);
        if (modules.putIfAbsent(key, module) != null)
            throw new IllegalArgumentException("Duplicate SIFIED module id: " + module.id());
    }

    public Optional<SifiedModule> find(String id) {
        return Optional.ofNullable(modules.get(id.toLowerCase(Locale.ROOT)));
    }

    public Collection<SifiedModule> all() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public Collection<SifiedModule> inCategory(ModuleCategory category) {
        return modules.values().stream().filter(m -> m.category() == category).toList();
    }

    public Collection<SifiedModule> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return modules.values().stream()
                .filter(m -> m.name().toLowerCase(Locale.ROOT).contains(q)
                        || m.description().toLowerCase(Locale.ROOT).contains(q)
                        || m.id().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }
}
