package client.podium.setting;

import java.util.Locale;

public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private final boolean integer;
    private final int decimalPlaces;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        this(name, "", defaultValue, min, max, step);
    }

    public NumberSetting(String name, String description, double defaultValue,
                         double min, double max, double step) {
        super(name, description, defaultValue);

        if (!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException("Invalid bounds for setting '" + name + "'");
        }
        if (!Double.isFinite(step) || step <= 0.0) {
            throw new IllegalArgumentException("Step must be finite and greater than zero for '" + name + "'");
        }

        this.min = min;
        this.max = max;
        this.step = step;
        this.integer = isWhole(step) && step >= 1.0 && isWhole(min) && isWhole(max);
        this.decimalPlaces = decimalPlaces(step);

        this.value = normalize(defaultValue);
    }

    @Override
    public void setValue(Double nextValue) {
        if (nextValue == null || !Double.isFinite(nextValue)) {
            return;
        }
        super.setValue(normalize(nextValue));
    }

    private double normalize(double raw) {
        double bounded = Math.max(min, Math.min(max, raw));
        double steps = Math.round((bounded - min) / step);
        double snapped = min + steps * step;
        return Math.max(min, Math.min(max, snapped));
    }

    private static boolean isWhole(double value) {
        return Math.abs(value - Math.rint(value)) < 1.0E-9;
    }

    private static int decimalPlaces(double value) {
        String text = Double.toString(value).toLowerCase(Locale.ROOT);
        int exponent = text.indexOf('e');
        String mantissa = exponent >= 0 ? text.substring(0, exponent) : text;
        int point = mantissa.indexOf('.');
        return point < 0 ? 0 : Math.min(8, mantissa.length() - point - 1);
    }

    public int getIntValue() { return (int) Math.round(value); }
    public long getLongValue() { return Math.round(value); }
    public float getFloatValue() { return value.floatValue(); }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }
    public boolean isInteger() { return integer; }

    public String format() {
        if (integer) {
            return String.valueOf(getIntValue());
        }
        return String.format(Locale.ROOT, "%." + decimalPlaces + "f", value);
    }

    @Override
    public String serialize() {
        return Double.toString(value);
    }

    @Override
    public void deserialize(String raw) {
        try {
            setValue(Double.parseDouble(raw));
        } catch (NumberFormatException ignored) {
            // Keep the current value when a config contains malformed data.
        }
    }
}
