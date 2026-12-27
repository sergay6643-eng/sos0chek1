package dev.sos0chek.module;

public class BooleanSetting {
    private final String name;
    private boolean value;

    public BooleanSetting(String name, boolean defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public String getName() { return name; }
    public boolean getValue() { return value; }
    public void setValue(boolean value) { this.value = value; }
    public void toggle() { this.value = !this.value; }
}
