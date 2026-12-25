package dev.sos0chek.module;
public enum Category {
    HUD("HUD"), VISUALS("Visuals");
    private final String displayName;
    Category(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}