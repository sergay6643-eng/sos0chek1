package dev.sos0chek.module;

public class Slider {
    private final String name;
    private final float min;
    private final float max;
    private final float step;
    private float value;

    public Slider(String name, float min, float max, float step, float defaultValue) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = defaultValue;
    }

    public String getName() { return name; }
    public float getMin() { return min; }
    public float getMax() { return max; }
    public float getStep() { return step; }
    public float getValue() { return value; }

    public void setValue(float value) {
        float clamped = Math.max(min, Math.min(max, value));
        if (step > 0) {
            clamped = Math.round(clamped / step) * step;
        }
        this.value = Math.max(min, Math.min(max, clamped));
    }

    public String getFormattedValue() {
        if (step >= 1f) {
            return String.valueOf(Math.round(value));
        }
        return String.format("%.1f", value);
    }
}
