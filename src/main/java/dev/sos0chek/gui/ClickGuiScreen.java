package dev.sos0chek.gui;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.Slider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.HUD;
    private Slider activeSlider = null;
    private TextFieldWidget configField;

    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 300;
    private static final int SIDEBAR_WIDTH = 120;
    private static final int HEADER_HEIGHT = 26;

    public ClickGuiScreen() {
        super(Text.literal("sos0chek"));
    }

    @Override
    protected void init() {
        super.init();
        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int sidebarX = panelX;
        int sidebarY = panelY + HEADER_HEIGHT;
        int modulesX = sidebarX + SIDEBAR_WIDTH + 8;
        int modulesY = sidebarY + 8;
        int moduleWidth = PANEL_WIDTH - SIDEBAR_WIDTH - 16;

        configField = new TextFieldWidget(this.textRenderer, modulesX, modulesY + 14, moduleWidth, 16, Text.literal("Config name"));
        configField.setMaxLength(32);
        configField.setText(Sos0chekClient.configManager.getActiveConfig());
        configField.setVisible(false);
        this.addDrawableChild(configField);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (activeSlider != null) {
            if (mouseDown) {
                int panelX = (this.width - PANEL_WIDTH) / 2;
                int modulesX = panelX + SIDEBAR_WIDTH + 8;
                int moduleWidth = PANEL_WIDTH - SIDEBAR_WIDTH - 16;
                int trackX = modulesX + 8;
                int trackWidth = moduleWidth - 16;
                updateSliderFromMouse(activeSlider, mouseX, trackX, trackWidth);
            } else {
                activeSlider = null;
                Sos0chekClient.configManager.save();
            }
        }

        context.fill(0, 0, this.width, this.height, 0x80000000);

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;

        context.fill(panelX - 3, panelY - 3, panelX + PANEL_WIDTH + 3, panelY + PANEL_HEIGHT + 3, 0x40000000);
        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0xCC101418);
        drawBorder(context, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 0xFF2A3A4A);

        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + HEADER_HEIGHT, 0xFF1A2733);
        context.drawTextWithShadow(this.textRenderer, "sos0chek", panelX + 10, panelY + 9, 0xFF00D4FF);
        context.drawTextWithShadow(this.textRenderer, "v" + Sos0chekClient.VERSION, panelX + PANEL_WIDTH - 46, panelY + 9, 0xFF8899AA);

        int sidebarX = panelX;
        int sidebarY = panelY + HEADER_HEIGHT;
        context.fill(sidebarX, sidebarY, sidebarX + SIDEBAR_WIDTH, panelY + PANEL_HEIGHT, 0xCC0A1218);

        int catY = sidebarY + 8;
        for (Category cat : Category.values()) {
            boolean hover = mouseX >= sidebarX && mouseX <= sidebarX + SIDEBAR_WIDTH && mouseY >= catY && mouseY <= catY + 20;
            boolean selected = cat == selectedCategory;

            if (selected) {
                context.fill(sidebarX + 4, catY, sidebarX + SIDEBAR_WIDTH - 4, catY + 20, 0xFF203040);
                context.fill(sidebarX + 4, catY, sidebarX + 6, catY + 20, 0xFF00D4FF);
            } else if (hover) {
                context.fill(sidebarX + 4, catY, sidebarX + SIDEBAR_WIDTH - 4, catY + 20, 0xFF1A2833);
            }

            context.drawTextWithShadow(this.textRenderer, cat.getDisplayName(), sidebarX + 12, catY + 6, selected ? 0xFF00D4FF : 0xFFCCCCCC);
            catY += 24;
        }

        int modulesX = sidebarX + SIDEBAR_WIDTH + 8;
        int modulesY = sidebarY + 8;
        int moduleWidth = PANEL_WIDTH - SIDEBAR_WIDTH - 16;

        if (selectedCategory == Category.CONFIGS) {
            configField.setVisible(true);
            configField.setX(modulesX);
            configField.setY(modulesY + 14);
            configField.setWidth(moduleWidth);

            context.drawTextWithShadow(this.textRenderer,
                    "Active: " + Sos0chekClient.configManager.getActiveConfig(),
                    modulesX, modulesY, 0xFF00D4FF);

            int btnY = modulesY + 38;
            drawButton(context, mouseX, mouseY, modulesX, btnY, 70, 16, "Save", 0xFF1A3A4A, 0xFF00D4FF);
            drawButton(context, mouseX, mouseY, modulesX + 76, btnY, 70, 16, "Load", 0xFF1A3A4A, 0xFF00D4FF);
            drawButton(context, mouseX, mouseY, modulesX + 152, btnY, 70, 16, "Delete", 0xFF3A1A1A, 0xFFFF5555);

            context.drawTextWithShadow(this.textRenderer, "Saved configs:", modulesX, modulesY + 64, 0xFF8899AA);

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = modulesY + 78;
            int maxRows = 10;
            int count = 0;
            for (String name : names) {
                if (count >= maxRows) break;
                boolean hover = mouseX >= modulesX && mouseX <= modulesX + moduleWidth
                        && mouseY >= rowY && mouseY <= rowY + 16;
                boolean isActive = name.equals(Sos0chekClient.configManager.getActiveConfig());

                int rowBg = isActive ? 0xFF1A3A4A : (hover ? 0xFF1A2833 : 0xFF14202A);
                context.fill(modulesX, rowY, modulesX + moduleWidth, rowY + 16, rowBg);
                if (isActive) {
                    context.fill(modulesX, rowY, modulesX + 2, rowY + 16, 0xFF00D4FF);
                }
                context.drawTextWithShadow(this.textRenderer, name, modulesX + 8, rowY + 4, isActive ? 0xFF00D4FF : 0xFFCCCCCC);
                rowY += 18;
                count++;
            }
        } else {
            configField.setVisible(false);

            List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory);
            int modY = modulesY;
            for (Module module : modules) {
                boolean hover = mouseX >= modulesX && mouseX <= modulesX + moduleWidth && mouseY >= modY && mouseY <= modY + 18;

                int bg = module.isEnabled() ? 0xFF1A3A4A : (hover ? 0xFF1A2833 : 0xFF14202A);
                context.fill(modulesX, modY, modulesX + moduleWidth, modY + 18, bg);
                if (module.isEnabled()) {
                    context.fill(modulesX, modY, modulesX + 2, modY + 18, 0xFF00D4FF);
                }

                context.drawTextWithShadow(this.textRenderer, module.getName(), modulesX + 8, modY + 5, module.isEnabled() ? 0xFF00D4FF : 0xFFCCCCCC);
                modY += 22;

                if (module.isEnabled() && !module.getSliders().isEmpty()) {
                    int trackX = modulesX + 8;
                    int trackWidth = moduleWidth - 16;
                    for (Slider slider : module.getSliders()) {
                        String label = slider.getName() + ": " + slider.getFormattedValue();
                        context.drawTextWithShadow(this.textRenderer, label, modulesX + 8, modY, 0xFFAAAAAA);

                        int trackY = modY + 10;
                        context.fill(trackX, trackY, trackX + trackWidth, trackY + 4, 0xFF0A1218);

                        float pct = (slider.getValue() - slider.getMin()) / (slider.getMax() - slider.getMin());
                        int fillWidth = (int) (trackWidth * pct);
                        context.fill(trackX, trackY, trackX + fillWidth, trackY + 4, 0xFF00D4FF);

                        modY += 16;
                    }
                }
            }
        }

        context.drawTextWithShadow(this.textRenderer, "Click: toggle | Drag slider | Right Shift: close", panelX + 10, panelY + PANEL_HEIGHT - 14, 0xFF667788);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (selectedCategory == Category.CONFIGS && configField != null && configField.isVisible()) {
            if (super.mouseClicked(click, doubled)) {
                return true;
            }
        }

        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int sidebarX = panelX;
        int sidebarY = panelY + HEADER_HEIGHT;

        int catY = sidebarY + 8;
        for (Category cat : Category.values()) {
            if (mouseX >= sidebarX && mouseX <= sidebarX + SIDEBAR_WIDTH && mouseY >= catY && mouseY <= catY + 20) {
                selectedCategory = cat;
                return true;
            }
            catY += 24;
        }

        int modulesX = sidebarX + SIDEBAR_WIDTH + 8;
        int modulesY = sidebarY + 8;
        int moduleWidth = PANEL_WIDTH - SIDEBAR_WIDTH - 16;

        if (selectedCategory == Category.CONFIGS) {
            int btnY = modulesY + 38;
            if (isInside(mouseX, mouseY, modulesX, btnY, 70, 16)) {
                Sos0chekClient.configManager.save(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, modulesX + 76, btnY, 70, 16)) {
                Sos0chekClient.configManager.load(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, modulesX + 152, btnY, 70, 16)) {
                Sos0chekClient.configManager.delete(configField.getText());
                return true;
            }

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = modulesY + 78;
            int count = 0;
            for (String name : names) {
                if (count >= 10) break;
                if (isInside(mouseX, mouseY, modulesX, rowY, moduleWidth, 16)) {
                    configField.setText(name);
                    return true;
                }
                rowY += 18;
                count++;
            }
            return true;
        }

        List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory);
        int modY = modulesY;
        for (Module module : modules) {
            if (mouseX >= modulesX && mouseX <= modulesX + moduleWidth && mouseY >= modY && mouseY <= modY + 18) {
                if (button == 0) {
                    module.toggle();
                    Sos0chekClient.configManager.save();
                }
                return true;
            }
            modY += 22;

            if (module.isEnabled() && !module.getSliders().isEmpty()) {
                int trackX = modulesX + 8;
                int trackWidth = moduleWidth - 16;
                for (Slider slider : module.getSliders()) {
                    int trackY = modY + 10;
                    if (button == 0 && mouseX >= trackX && mouseX <= trackX + trackWidth
                            && mouseY >= trackY - 2 && mouseY <= trackY + 6) {
                        activeSlider = slider;
                        updateSliderFromMouse(slider, mouseX, trackX, trackWidth);
                        return true;
                    }
                    modY += 16;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void drawButton(DrawContext ctx, int mx, int my, int x, int y, int w, int h, String label, int bg, int textColor) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        ctx.fill(x, y, x + w, y + h, hover ? 0xFF203040 : bg);
        int tw = this.textRenderer.getWidth(label);
        ctx.drawTextWithShadow(this.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, textColor);
    }

    private void updateSliderFromMouse(Slider slider, double mouseX, int trackX, int trackWidth) {
        float pct = (float) ((mouseX - trackX) / (double) trackWidth);
        pct = Math.max(0f, Math.min(1f, pct));
        float value = slider.getMin() + pct * (slider.getMax() - slider.getMin());
        slider.setValue(value);
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        Sos0chekClient.configManager.save();
        super.close();
    }
}
