package dev.sified.client.module;

/** Bounded numeric setting with a defined step size. */
public final class NumberSetting extends ModuleSetting<Double> {
    private final double min, max, step;
    public NumberSetting(String id, String label, double initial, double min, double max, double step) {
        super(id, label, initial);
        if (min > max || step <= 0) throw new IllegalArgumentException("Invalid numeric range");
        this.min = min; this.max = max; this.step = step;
        if (!isValid(initial)) throw new IllegalArgumentException("Initial value out of range");
    }
    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }
    @Override protected boolean isValid(Double value) {
        return value != null && Double.isFinite(value) && value >= min && value <= max;
    }
}
