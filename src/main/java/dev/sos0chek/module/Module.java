package dev.sos0chek.module;
import net.minecraft.client.gui.DrawContext;
public abstract class Module {
    private final String name, description;
    private final Category category;
    private boolean enabled;
    private int keyBind = -1;
    public Module(String name, String description, Category category) {
        this.name = name; this.description = description; this.category = category;
    }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int key) { this.keyBind = key; }
    public void toggle() { this.enabled = !this.enabled; if (enabled) onEnable(); else onDisable(); }
    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) { this.enabled = enabled; if (enabled) onEnable(); else onDisable(); }
    }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onRender(DrawContext context, float tickDelta) {}
}