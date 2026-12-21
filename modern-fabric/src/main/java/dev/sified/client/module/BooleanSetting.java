package dev.sified.client.module;

/** On/off setting for modules and client options. */
public final class BooleanSetting extends ModuleSetting<Boolean> {
    public BooleanSetting(String id, String label, boolean initialValue) {
        super(id, label, initialValue);
    }
    @Override protected boolean isValid(Boolean value) { return value != null; }
}
