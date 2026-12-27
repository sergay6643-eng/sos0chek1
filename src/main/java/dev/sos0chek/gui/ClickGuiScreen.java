package dev.sos0chek.gui;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.Slider;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.HUD;
    private Slider activeSlider = null;
    private TextFieldWidget configField;

    private final Map<String, Float> animMap = new HashMap<>();

    private static final int PANEL_WIDTH = 540;
    private static final int PANEL_HEIGHT = 340;
    private static final int RAIL_WIDTH = 44;
    private static final int HEADER_HEIGHT = 42;
    private static final int ACCENT = 0xFF4F6BFF;

    public ClickGuiScreen() {
        super(Text.literal("sos0chek"));
    }

    @Override
    protected void init() {
        super.init();
        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int contentX = panelX + RAIL_WIDTH + 14;
        int contentY = panelY + HEADER_HEIGHT + 14;
        int contentW = PANEL_WIDTH - RAIL_WIDTH - 28;

        configField = new TextFieldWidget(this.textRenderer, contentX, contentY + 26, contentW, 16, Text.literal("Config name"));
        configField.setMaxLength(32);
        configField.setText(Sos0chekClient.configManager.getActiveConfig());
        configField.setVisible(false);
        this.addDrawableChild(configField);
    }

    private float anim(String key, boolean target, float speed) {
        float cur = animMap.getOrDefault(key, target ? 1f : 0f);
        float next = cur + (target ? 1f : -1f) * speed;
        next = Math.max(0f, Math.min(1f, next));
        animMap.put(key, next);
        return next;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int contentX = panelX + RAIL_WIDTH + 14;
        int contentY = panelY + HEADER_HEIGHT + 14;
        int contentW = PANEL_WIDTH - RAIL_WIDTH - 28;
        int colW = (contentW - 10) / 2;

        if (activeSlider != null) {
            if (mouseDown) {
                updateSliderFromMouse(activeSlider, mouseX, contentX + 10, colW - 20);
            } else {
                activeSlider = null;
                Sos0chekClient.configManager.save();
            }
        }

        context.fill(0, 0, this.width, this.height, 0x99000000);

        // Shadow + main rounded panel
        RenderUtils.shadow(context, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 12, 0x99000000);
        RenderUtils.roundedRect(context, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 12, 0xF218181E);
        RenderUtils.roundedOutline(context, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, 12, 0x22FFFFFF);

        // Left icon rail
        RenderUtils.roundedRect(context, panelX + 6, panelY + 6, RAIL_WIDTH - 12, PANEL_HEIGHT - 12, 8, 0xFF202027);
        // Rail decorative icons
        RenderUtils.roundedRect(context, panelX + 15, panelY + 16, 14, 14, 4, 0xFF4F6BFF);
        RenderUtils.roundedRect(context, panelX + 16, panelY + 44, 12, 12, 3, 0xFF3A3A46);
        RenderUtils.roundedRect(context, panelX + 16, panelY + 66, 12, 12, 3, 0xFF3A3A46);
        RenderUtils.roundedRect(context, panelX + 16, panelY + 88, 12, 12, 3, 0xFF3A3A46);

        // Top header pill tabs
        int tabX = panelX + RAIL_WIDTH + 14;
        int tabY = panelY + 11;
        for (Category cat : Category.values()) {
            String label = cat.getDisplayName();
            int tw = SmoothFont.getWidth(label) + 22;
            boolean selected = cat == selectedCategory;
            boolean hover = mouseX >= tabX && mouseX <= tabX + tw && mouseY >= tabY && mouseY <= tabY + 20;

            float hAnim = anim("tab_" + cat.name(), hover || selected, 0.25f);
            int bg = selected ? ACCENT : RenderUtils.lerpColor(0xFF26262F, 0xFF32323D, hAnim);
            RenderUtils.roundedRect(context, tabX, tabY, tw, 20, 6, bg);
            SmoothFont.drawCentered(context, label, tabX + tw / 2, tabY + 5, selected ? 0xFFFFFFFF : 0xFFD4D4D8);
            tabX += tw + 6;
        }

        // Close button X
        int closeX = panelX + PANEL_WIDTH - 30;
        int closeY = panelY + 10;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + 20 && mouseY >= closeY && mouseY <= closeY + 20;
        RenderUtils.roundedRect(context, closeX, closeY, 20, 20, 6, closeHover ? 0xFF3A2328 : 0xFF26262F);
        SmoothFont.drawCentered(context, "x", closeX + 10, closeY + 5, closeHover ? 0xFFF87171 : 0xFFA1A1AA);

        if (selectedCategory == Category.CONFIGS) {
            configField.setVisible(true);
            configField.setX(contentX);
            configField.setY(contentY + 24);
            configField.setWidth(contentW);
            configField.setHeight(16);

            SmoothFont.drawShadow(context, "Active profile: " + Sos0chekClient.configManager.getActiveConfig(), contentX, contentY, 0xFF93C5FD);

            int btnY = contentY + 48;
            drawModernButton(context, mouseX, mouseY, contentX, btnY, 92, 20, "Save", ACCENT);
            drawModernButton(context, mouseX, mouseY, contentX + 98, btnY, 92, 20, "Load", 0xFF2D2D38);
            drawModernButton(context, mouseX, mouseY, contentX + 196, btnY, 92, 20, "Delete", 0xFF4A2328);

            SmoothFont.drawShadow(context, "Saved profiles", contentX, contentY + 78, 0xFFA1A1AA);

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = contentY + 94;
            int count = 0;
            for (String name : names) {
                if (count >= 8) break;
                boolean hover = mouseX >= contentX && mouseX <= contentX + contentW && mouseY >= rowY && mouseY <= rowY + 22;
                boolean active = name.equals(Sos0chekClient.configManager.getActiveConfig());

                RenderUtils.roundedRect(context, contentX, rowY, contentW, 22, 6,
                        active ? 0xFF242A4A : (hover ? 0xFF2B2B36 : 0xFF202027));
                if (active) {
                    RenderUtils.roundedRect(context, contentX + 4, rowY + 5, 3, 12, 2, ACCENT);
                }
                SmoothFont.drawShadow(context, name, contentX + 12, rowY + 6, active ? 0xFFFFFFFF : 0xFFD4D4D8);
                rowY += 26;
                count++;
            }
        } else {
            configField.setVisible(false);

            List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory);
            int[] colY = {contentY, contentY};
            int maxBottom = panelY + PANEL_HEIGHT - 16;

            for (int i = 0; i < modules.size(); i++) {
                Module module = modules.get(i);
                int col = i % 2;
                int cardX = contentX + col * (colW + 10);
                int cardY = colY[col];

                boolean hasSliders = module.isEnabled() && !module.getSliders().isEmpty();
                int cardH = 28 + (hasSliders ? module.getSliders().size() * 24 + 4 : 0);
                if (cardY + cardH > maxBottom) continue;

                boolean hover = mouseX >= cardX && mouseX <= cardX + colW && mouseY >= cardY && mouseY <= cardY + 28;
                float hAnim = anim("mod_" + module.getName(), hover, 0.25f);
                float tAnim = anim("toggle_" + module.getName(), module.isEnabled(), 0.25f);

                int cardBg = module.isEnabled()
                        ? RenderUtils.lerpColor(0xFF23232C, 0xFF2A2A38, hAnim)
                        : RenderUtils.lerpColor(0xFF1F1F26, 0xFF272732, hAnim);

                RenderUtils.roundedRect(context, cardX, cardY, colW, cardH, 8, cardBg);
                RenderUtils.roundedOutline(context, cardX, cardY, colW, cardH, 8, 0x18FFFFFF);

                SmoothFont.drawShadow(context, module.getName(), cardX + 10, cardY + 9, 0xFFF4F4F5);
                RenderUtils.toggle(context, cardX + colW - 34, cardY + 7, tAnim, ACCENT);

                if (hasSliders) {
                    int sY = cardY + 30;
                    int trackX = cardX + 10;
                    int trackW = colW - 20;
                    for (Slider slider : module.getSliders()) {
                        SmoothFont.drawShadow(context, slider.getName(), trackX, sY, 0xFFA1A1AA);
                        String val = slider.getFormattedValue();
                        int vw = SmoothFont.getWidth(val);
                        SmoothFont.drawShadow(context, val, cardX + colW - 10 - vw, sY, 0xFFE4E4E7);

                        float pct = (slider.getValue() - slider.getMin()) / (slider.getMax() - slider.getMin());
                        RenderUtils.sliderTrack(context, trackX, sY + 12, trackW, pct, ACCENT);
                        sY += 24;
                    }
                }

                colY[col] += cardH + 8;
            }
        }

        SmoothFont.drawShadow(context, "RMB/LMB: toggle & drag | Right Shift: close",
                panelX + RAIL_WIDTH + 14, panelY + PANEL_HEIGHT - 14, 0xFF71717A);

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawModernButton(DrawContext ctx, int mx, int my, int x, int y, int w, int h, String label, int bg) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        RenderUtils.roundedRect(ctx, x, y, w, h, 6, hover ? RenderUtils.lerpColor(bg, 0xFFFFFFFF, 0.12f) : bg);
        RenderUtils.roundedOutline(ctx, x, y, w, h, 6, 0x22FFFFFF);
        SmoothFont.drawCentered(ctx, label, x + w / 2, y + (h - 10) / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (selectedCategory == Category.CONFIGS && configField != null && configField.isVisible()) {
            if (super.mouseClicked(click, doubled)) return true;
        }

        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int contentX = panelX + RAIL_WIDTH + 14;
        int contentY = panelY + HEADER_HEIGHT + 14;
        int contentW = PANEL_WIDTH - RAIL_WIDTH - 28;
        int colW = (contentW - 10) / 2;

        // Close button
        int closeX = panelX + PANEL_WIDTH - 30;
        int closeY = panelY + 10;
        if (isInside(mouseX, mouseY, closeX, closeY, 20, 20)) {
            this.close();
            return true;
        }

        // Top category tabs
        int tabX = panelX + RAIL_WIDTH + 14;
        int tabY = panelY + 11;
        for (Category cat : Category.values()) {
            int tw = SmoothFont.getWidth(cat.getDisplayName()) + 22;
            if (isInside(mouseX, mouseY, tabX, tabY, tw, 20)) {
                selectedCategory = cat;
                return true;
            }
            tabX += tw + 6;
        }

        if (selectedCategory == Category.CONFIGS) {
            int btnY = contentY + 48;
            if (isInside(mouseX, mouseY, contentX, btnY, 92, 20)) {
                Sos0chekClient.configManager.save(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, contentX + 98, btnY, 92, 20)) {
                Sos0chekClient.configManager.load(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, contentX + 196, btnY, 92, 20)) {
                Sos0chekClient.configManager.delete(configField.getText());
                return true;
            }

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = contentY + 94;
            int count = 0;
            for (String name : names) {
                if (count >= 8) break;
                if (isInside(mouseX, mouseY, contentX, rowY, contentW, 22)) {
                    configField.setText(name);
                    return true;
                }
                rowY += 26;
                count++;
            }
            return true;
        }

        List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory);
        int[] colY = {contentY, contentY};
        int maxBottom = panelY + PANEL_HEIGHT - 16;

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % 2;
            int cardX = contentX + col * (colW + 10);
            int cardY = colY[col];

            boolean hasSliders = module.isEnabled() && !module.getSliders().isEmpty();
            int cardH = 28 + (hasSliders ? module.getSliders().size() * 24 + 4 : 0);
            if (cardY + cardH > maxBottom) continue;

            if (isInside(mouseX, mouseY, cardX, cardY, colW, 28)) {
                if (button == 0) {
                    module.toggle();
                    Sos0chekClient.configManager.save();
                }
                return true;
            }

            if (hasSliders) {
                int sY = cardY + 30;
                int trackX = cardX + 10;
                int trackW = colW - 20;
                for (Slider slider : module.getSliders()) {
                    if (button == 0 && isInside(mouseX, mouseY, trackX, sY + 8, trackW, 12)) {
                        activeSlider = slider;
                        updateSliderFromMouse(slider, mouseX, trackX, trackW);
                        return true;
                    }
                    sY += 24;
                }
            }
            colY[col] += cardH + 8;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void updateSliderFromMouse(Slider slider, double mouseX, int trackX, int trackW) {
        float pct = (float) ((mouseX - trackX) / (double) trackW);
        pct = Math.max(0f, Math.min(1f, pct));
        float value = slider.getMin() + pct * (slider.getMax() - slider.getMin());
        slider.setValue(value);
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
