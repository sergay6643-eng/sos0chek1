package dev.sos0chek.gui;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.BooleanSetting;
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
    private static Category lastCategory = Category.HUD;
    private Category selectedCategory = lastCategory;
    private Slider activeSlider = null;
    private TextFieldWidget configField;
    private TextFieldWidget searchField;
    private final Map<String, Float> animMap = new HashMap<>();

    private static final int ACCENT = 0xFF4F6BFF;

    public ClickGuiScreen() {
        super(Text.literal("sos0chek"));
    }

    @Override
    protected void init() {
        super.init();

        configField = new TextFieldWidget(this.textRenderer, 0, 0, 100, 16, Text.literal("Config name"));
        configField.setMaxLength(32);
        configField.setText(Sos0chekClient.configManager.getActiveConfig());
        configField.setVisible(false);
        this.addDrawableChild(configField);

        searchField = new TextFieldWidget(this.textRenderer, 0, 0, 100, 16, Text.literal("Search..."));
        searchField.setMaxLength(32);
        searchField.setPlaceholder(Text.literal("Search..."));
        searchField.setVisible(false);
        this.addDrawableChild(searchField);
    }

    private float anim(String key, boolean target, float speed) {
        float cur = animMap.getOrDefault(key, target ? 1f : 0f);
        float next = cur + (target ? 1f : -1f) * speed;
        next = Math.max(0f, Math.min(1f, next));
        animMap.put(key, next);
        return next;
    }

    private int getPanelW() { return Math.min(420, this.width - 30); }
    private int getPanelH() { return Math.min(280, this.height - 30); }
    private int getPanelX() { return (this.width - getPanelW()) / 2; }
    private int getPanelY() { return (this.height - getPanelH()) / 2; }

    private int getCardHeight(Module module) {
        if (!module.isEnabled()) return 22;
        int sliders = module.getSliders().size();
        int bools = module.getBooleans().size();
        int extra = 0;
        if (bools > 0) extra += bools * 15 + 2;
        if (sliders > 0) extra += sliders * 17 + 2;
        return 22 + extra;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        int panelW = getPanelW();
        int panelH = getPanelH();
        int panelX = getPanelX();
        int panelY = getPanelY();

        int contentX = panelX + 10;
        int contentY = panelY + 30;
        int contentW = panelW - 20;
        int contentH = panelH - 44;
        int gap = 8;
        int colW = (contentW - gap) / 2;

        if (activeSlider != null) {
            if (mouseDown) {
                updateSliderFromMouse(activeSlider, mouseX, activeSliderTrackX, activeSliderTrackW);
            } else {
                activeSlider = null;
                Sos0chekClient.configManager.save();
            }
        }

        context.fill(0, 0, this.width, this.height, 0x80000000);

        RenderUtils.roundedRect(context, panelX, panelY, panelW, panelH, 8, 0xF218181E);
        RenderUtils.roundedOutline(context, panelX, panelY, panelW, panelH, 8, 0x28FFFFFF);

        context.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 25, 0xFF1E1E26);
        context.fill(panelX + 1, panelY + 25, panelX + panelW - 1, panelY + 26, 0xFF2E2E3A);
        SmoothFont.drawShadow(context, "sos0chek", panelX + 10, panelY + 8, ACCENT);

        int tabX = panelX + 78;
        int tabY = panelY + 4;
        int tabH = 18;
        for (Category cat : Category.values()) {
            String label = cat.getDisplayName();
            int tw = SmoothFont.getWidth(label) + 14;
            boolean selected = cat == selectedCategory;
            boolean hover = mouseX >= tabX && mouseX <= tabX + tw && mouseY >= tabY && mouseY <= tabY + tabH;

            if (selected) {
                RenderUtils.roundedRect(context, tabX, tabY, tw, tabH, 4, ACCENT);
                SmoothFont.drawCentered(context, label, tabX + tw / 2, tabY + 5, 0xFFFFFFFF);
            } else {
                int bg = hover ? 0xFF323240 : 0xFF272732;
                RenderUtils.roundedRect(context, tabX, tabY, tw, tabH, 4, bg);
                SmoothFont.drawCentered(context, label, tabX + tw / 2, tabY + 5, 0xFFD4D4D8);
            }
            tabX += tw + 4;
        }

        int closeX = panelX + panelW - 22;
        int closeY = panelY + 5;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + 16 && mouseY >= closeY && mouseY <= closeY + 16;
        RenderUtils.roundedRect(context, closeX, closeY, 16, 16, 4, closeHover ? 0xFF4A2328 : 0xFF272732);
        SmoothFont.drawCentered(context, "x", closeX + 8, closeY + 4, closeHover ? 0xFFF87171 : 0xFFA1A1AA);

        context.enableScissor(contentX, contentY, contentX + contentW, contentY + contentH);

        if (selectedCategory == Category.CONFIGS) {
            configField.setVisible(true);
            searchField.setVisible(false);

            configField.setX(contentX);
            configField.setY(contentY + 18);
            configField.setWidth(contentW);
            configField.setHeight(16);

            SmoothFont.drawShadow(context, "Active: " + Sos0chekClient.configManager.getActiveConfig(), contentX, contentY + 2, 0xFF93C5FD);

            int btnY = contentY + 40;
            drawModernButton(context, mouseX, mouseY, contentX, btnY, 80, 18, "Save", ACCENT);
            drawModernButton(context, mouseX, mouseY, contentX + 86, btnY, 80, 18, "Load", 0xFF2D2D38);
            drawModernButton(context, mouseX, mouseY, contentX + 172, btnY, 80, 18, "Delete", 0xFF4A2328);

            SmoothFont.drawShadow(context, "Saved profiles", contentX, contentY + 66, 0xFFA1A1AA);

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = contentY + 80;
            for (int i = 0; i < names.size() && i < 8; i++) {
                String name = names.get(i);
                if (rowY + 18 > contentY + contentH) break;
                boolean hover = mouseX >= contentX && mouseX <= contentX + contentW && mouseY >= rowY && mouseY <= rowY + 18;
                boolean active = name.equals(Sos0chekClient.configManager.getActiveConfig());

                RenderUtils.roundedRect(context, contentX, rowY, contentW, 18, 4,
                        active ? 0xFF242A4A : (hover ? 0xFF2B2B36 : 0xFF202027));
                if (active) {
                    context.fill(contentX + 2, rowY + 3, contentX + 4, rowY + 15, ACCENT);
                }
                SmoothFont.drawShadow(context, name, contentX + 8, rowY + 5, active ? 0xFFFFFFFF : 0xFFD4D4D8);
                rowY += 22;
            }
        } else {
            configField.setVisible(false);
            searchField.setVisible(true);
            searchField.setX(contentX);
            searchField.setY(contentY);
            searchField.setWidth(contentW);
            searchField.setHeight(16);

            contentY += 24;
            contentH -= 24;

            String query = searchField.getText().trim().toLowerCase();
            List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory).stream()
                    .filter(m -> query.isEmpty() || m.getName().toLowerCase().contains(query))
                    .toList();

            int[] colY = {contentY, contentY};

            for (int i = 0; i < modules.size(); i++) {
                Module module = modules.get(i);
                int col = i % 2;
                int cardX = contentX + col * (colW + gap);
                int cardY = colY[col];
                int cardH = getCardHeight(module);

                if (cardY + cardH > contentY + contentH) continue;

                boolean hover = mouseX >= cardX && mouseX <= cardX + colW && mouseY >= cardY && mouseY <= cardY + 22;
                float tAnim = anim("t_" + module.getName(), module.isEnabled(), 0.25f);

                int bg = module.isEnabled()
                        ? (hover ? 0xFF28283A : 0xFF222230)
                        : (hover ? 0xFF23232E : 0xFF1C1C24);

                RenderUtils.roundedRect(context, cardX, cardY, colW, cardH, 5, bg);
                RenderUtils.roundedOutline(context, cardX, cardY, colW, cardH, 5,
                        module.isEnabled() ? 0x554F6BFF : 0x18FFFFFF);

                if (module.isEnabled()) {
                    context.fill(cardX + 2, cardY + 4, cardX + 4, cardY + 18, ACCENT);
                }

                SmoothFont.drawShadow(context, module.getName(), cardX + 8, cardY + 7,
                        module.isEnabled() ? 0xFFFFFFFF : 0xFFD4D4D8);

                RenderUtils.toggle(context, cardX + colW - 28, cardY + 6, tAnim, ACCENT);

                if (module.isEnabled()) {
                    int sY = cardY + 24;
                    int trackX = cardX + 8;
                    int trackW = colW - 16;

                    for (BooleanSetting b : module.getBooleans()) {
                        SmoothFont.drawShadow(context, b.getName(), trackX, sY + 1, 0xFFD4D4D8);
                        RenderUtils.toggle(context, cardX + colW - 28, sY, b.getValue() ? 1f : 0f, ACCENT);
                        sY += 15;
                    }
                    if (!module.getBooleans().isEmpty()) sY += 2;

                    for (Slider slider : module.getSliders()) {
                        SmoothFont.drawShadow(context, slider.getName(), trackX, sY, 0xFFA1A1AA);
                        String val = slider.getFormattedValue();
                        int vw = SmoothFont.getWidth(val);
                        SmoothFont.drawShadow(context, val, cardX + colW - 8 - vw, sY, 0xFFE4E4E7);

                        float pct = (slider.getValue() - slider.getMin()) / (slider.getMax() - slider.getMin());
                        RenderUtils.sliderTrack(context, trackX, sY + 11, trackW, pct, ACCENT);
                        sY += 17;
                    }
                }

                colY[col] += cardH + 6;
            }
        }

        context.disableScissor();

        SmoothFont.drawShadow(context, "LMB: toggle / drag  •  Right Shift: close",
                panelX + 10, panelY + panelH - 13, 0xFF71717A);

        super.render(context, mouseX, mouseY, delta);
    }

    private int activeSliderTrackX = 0;
    private int activeSliderTrackW = 1;

    private void drawModernButton(DrawContext ctx, int mx, int my, int x, int y, int w, int h, String label, int bg) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + h;
        RenderUtils.roundedRect(ctx, x, y, w, h, 4, hover ? RenderUtils.lerpColor(bg, 0xFFFFFFFF, 0.12f) : bg);
        RenderUtils.roundedOutline(ctx, x, y, w, h, 4, 0x22FFFFFF);
        SmoothFont.drawCentered(ctx, label, x + w / 2, y + (h - 9) / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;

        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int panelW = getPanelW();
        int panelH = getPanelH();
        int panelX = getPanelX();
        int panelY = getPanelY();

        int contentX = panelX + 10;
        int contentY = panelY + 30;
        int contentW = panelW - 20;
        int contentH = panelH - 44;
        int gap = 8;
        int colW = (contentW - gap) / 2;

        int closeX = panelX + panelW - 22;
        int closeY = panelY + 5;
        if (isInside(mouseX, mouseY, closeX, closeY, 16, 16)) {
            this.close();
            return true;
        }

        int tabX = panelX + 78;
        int tabY = panelY + 4;
        for (Category cat : Category.values()) {
            int tw = SmoothFont.getWidth(cat.getDisplayName()) + 14;
            if (isInside(mouseX, mouseY, tabX, tabY, tw, 18)) {
                selectedCategory = cat;
                lastCategory = cat;
                if (cat == Category.CONFIGS) {
                    searchField.setFocused(false);
                    configField.setFocused(false);
                } else {
                    configField.setFocused(false);
                }
                return true;
            }
            tabX += tw + 4;
        }

        if (selectedCategory == Category.CONFIGS) {
            int btnY = contentY + 40;
            if (isInside(mouseX, mouseY, contentX, btnY, 80, 18)) {
                Sos0chekClient.configManager.save(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, contentX + 86, btnY, 80, 18)) {
                Sos0chekClient.configManager.load(configField.getText());
                return true;
            }
            if (isInside(mouseX, mouseY, contentX + 172, btnY, 80, 18)) {
                Sos0chekClient.configManager.delete(configField.getText());
                return true;
            }

            List<String> names = Sos0chekClient.configManager.getConfigNames();
            int rowY = contentY + 80;
            for (int i = 0; i < names.size() && i < 8; i++) {
                if (rowY + 18 > contentY + contentH) break;
                if (isInside(mouseX, mouseY, contentX, rowY, contentW, 18)) {
                    configField.setText(names.get(i));
                    return true;
                }
                rowY += 22;
            }
            return true;
        }

        contentY += 24;
        contentH -= 24;

        String query = searchField.getText().trim().toLowerCase();
        List<Module> modules = Sos0chekClient.moduleManager.getModulesByCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getName().toLowerCase().contains(query))
                .toList();

        int[] colY = {contentY, contentY};

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % 2;
            int cardX = contentX + col * (colW + gap);
            int cardY = colY[col];
            int cardH = getCardHeight(module);

            if (cardY + cardH > contentY + contentH) continue;

            if (isInside(mouseX, mouseY, cardX, cardY, colW, 22)) {
                if (button == 0) {
                    module.toggle();
                    Sos0chekClient.configManager.save();
                }
                return true;
            }

            if (module.isEnabled()) {
                int sY = cardY + 24;
                int trackX = cardX + 8;
                int trackW = colW - 16;

                for (BooleanSetting b : module.getBooleans()) {
                    if (button == 0 && isInside(mouseX, mouseY, trackX, sY - 2, trackW, 14)) {
                        b.toggle();
                        Sos0chekClient.configManager.save();
                        return true;
                    }
                    sY += 15;
                }
                if (!module.getBooleans().isEmpty()) sY += 2;

                for (Slider slider : module.getSliders()) {
                    if (button == 0 && isInside(mouseX, mouseY, trackX, sY + 7, trackW, 10)) {
                        activeSlider = slider;
                        activeSliderTrackX = trackX;
                        activeSliderTrackW = trackW;
                        updateSliderFromMouse(slider, mouseX, trackX, trackW);
                        return true;
                    }
                    sY += 17;
                }
            }

            colY[col] += cardH + 6;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void updateSliderFromMouse(Slider slider, double mouseX, int trackX, int trackW) {
        float pct = (float) ((mouseX - trackX) / (double) Math.max(1, trackW));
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
