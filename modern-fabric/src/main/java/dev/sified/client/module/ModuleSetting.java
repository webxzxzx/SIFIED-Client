package dev.sified.client.module;

import java.util.Objects;

/** Small typed setting base; values are validated before being applied. */
public abstract class ModuleSetting<T> {
    private final String id;
    private final String label;
    private T value;

    protected ModuleSetting(String id, String label, T initialValue) {
        this.id = Objects.requireNonNull(id);
        this.label = Objects.requireNonNull(label);
        this.value = initialValue;
    }

    public String id() { return id; }
    public String label() { return label; }
    public T get() { return value; }
    public void set(T next) {
        if (!isValid(next)) throw new IllegalArgumentException("Invalid setting value for " + id);
        value = next;
    }
    protected abstract boolean isValid(T value);
}
