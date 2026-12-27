package dev.sos0chek.gui;

import dev.sos0chek.module.utility.InventoryPresetModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class PresetManagerScreen extends Screen {
    private final HandledScreen<?> parent;
    private TextFieldWidget nameField;
    private int page = 0;

    private static final int PANEL_W = 320;
    private static final int PANEL_H = 230;
    private static final int PAGE_SIZE = 4;
    private static final int ACCENT = 0xFF4F6BFF;

    public PresetManagerScreen(HandledScreen<?> parent) {
        super(Text.literal("Inventory Presets"));
        this.parent = parent;
    }

    private int getPanelX() { return (this.width - PANEL_W) / 2; }
    private int getPanelY() { return (this.height - PANEL_H) / 2; }

    @Override
    protected void init() {
        super.init();
        int px = getPanelX();
        int py = getPanelY();

        String defaultName = "Preset " + (InventoryPresetModule.INSTANCE.getPresetNames().size() + 1);
        nameField = new TextFieldWidget(this.textRenderer, px + 12, py + 30, 196, 18, Text.literal("Preset name"));
        nameField.setMaxLength(28);
        nameField.setText(defaultName);
        this.addDrawableChild(nameField);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80000000);

        int px = getPanelX();
        int py = getPanelY();

        RenderUtils.roundedRect(context, px, py, PANEL_W, PANEL_H, 8, 0xF218181E);
        RenderUtils.roundedOutline(context, px, py, PANEL_W, PANEL_H, 8, 0x28FFFFFF);

        // Header
        context.fill(px + 1, py + 1, px + PANEL_W - 1, py + 24, 0xFF1E1E26);
        context.fill(px + 1, py + 24, px + PANEL_W - 1, py + 25, 0xFF2E2E3A);
        SmoothFont.drawShadow(context, "Inventory Presets", px + 10, py + 8, ACCENT);

        // Close button
        int closeX = px + PANEL_W - 20;
        int closeY = py + 4;
        boolean closeHover = mouseX >= closeX && mouseX <= closeX + 16 && mouseY >= closeY && mouseY <= closeY + 16;
        RenderUtils.roundedRect(context, closeX, closeY, 16, 16, 4, closeHover ? 0xFF4A2328 : 0xFF272732);
        SmoothFont.drawCentered(context, "x", closeX + 8, closeY + 4, closeHover ? 0xFFF87171 : 0xFFA1A1AA);

        // Name field + Save button
        nameField.setX(px + 12);
        nameField.setY(py + 30);
        nameField.setWidth(196);
        nameField.setHeight(18);

        // Draw Save button
        int saveX = px + 214;
        int saveY = py + 30;
        int saveW = 94;
        int saveH = 18;
        boolean saveHover = mouseX >= saveX && mouseX <= saveX + saveW && mouseY >= saveY && mouseY <= saveY + saveH;
        RenderUtils.roundedRect(context, saveX, saveY, saveW, saveH, 4, saveHover ? RenderUtils.lerpColor(ACCENT, 0xFFFFFFFF, 0.15f) : ACCENT);
        SmoothFont.drawCentered(context, "Save New", saveX + saveW / 2, saveY + 5, 0xFFFFFFFF);

        // Render TextFieldWidget on top
        super.render(context, mouseX, mouseY, delta);

        // Presets list
        List<String> names = InventoryPresetModule.INSTANCE.getPresetNames();
        int maxPage = Math.max(0, (names.size() - 1) / PAGE_SIZE);
        if (page > maxPage) page = maxPage;

        int listX = px + 12;
        int listY = py + 56;
        int rowW = PANEL_W - 24;
        int rowH = 20;

        if (names.isEmpty()) {
            SmoothFont.drawShadow(context, "No saved presets yet", listX + 4, listY + 8, 0xFF888899);
        } else {
            int start = page * PAGE_SIZE;
            for (int i = 0; i < PAGE_SIZE; i++) {
                int idx = start + i;
                if (idx >= names.size()) break;
                String name = names.get(idx);
                int rowY = listY + i * 24;

                RenderUtils.roundedRect(context, listX, rowY, rowW, rowH, 4, 0xFF202027);
                RenderUtils.roundedOutline(context, listX, rowY, rowW, rowH, 4, 0x18FFFFFF);

                SmoothFont.drawShadow(context, name, listX + 8, rowY + 6, 0xFFE4E4E7);

                // Load button
                int loadX = listX + rowW - 132;
                boolean loadHover = mouseX >= loadX && mouseX <= loadX + 58 && mouseY >= rowY + 1 && mouseY <= rowY + rowH - 1;
                RenderUtils.roundedRect(context, loadX, rowY + 1, 58, rowH - 2, 3, loadHover ? 0xFF256347 : 0xFF1E4D37);
                SmoothFont.drawCentered(context, "Load", loadX + 29, rowY + 6, 0xFF86EFAC);

                // Delete button
                int delX = listX + rowW - 68;
                boolean delHover = mouseX >= delX && mouseX <= delX + 62 && mouseY >= rowY + 1 && mouseY <= rowY + rowH - 1;
                RenderUtils.roundedRect(context, delX, rowY + 1, 62, rowH - 2, 3, delHover ? 0xFF5A252A : 0xFF3A1A1E);
                SmoothFont.drawCentered(context, "Delete", delX + 31, rowY + 6, 0xFFFCA5A5);
            }
        }

        // Pagination
        if (names.size() > PAGE_SIZE) {
            int navY = py + PANEL_H - 48;
            int prevX = px + 12;
            int nextX = px + PANEL_W - 52;
            boolean prevHover = mouseX >= prevX && mouseX <= prevX + 40 && mouseY >= navY && mouseY <= navY + 16;
            boolean nextHover = mouseX >= nextX && mouseX <= nextX + 40 && mouseY >= navY && mouseY <= navY + 16;

            RenderUtils.roundedRect(context, prevX, navY, 40, 16, 4, prevHover ? 0xFF323240 : 0xFF272732);
            RenderUtils.roundedRect(context, nextX, navY, 40, 16, 4, nextHover ? 0xFF323240 : 0xFF272732);
            SmoothFont.drawCentered(context, "<", prevX + 20, navY + 4, 0xFFD4D4D8);
            SmoothFont.drawCentered(context, ">", nextX + 20, navY + 4, 0xFFD4D4D8);
            SmoothFont.drawCentered(context, (page + 1) + " / " + (maxPage + 1), px + PANEL_W / 2, navY + 4, 0xFFA1A1AA);
        }

        SmoothFont.drawCentered(context, "ESC: back to inventory", px + PANEL_W / 2, py + PANEL_H - 16, 0xFF71717A);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();

        int px = getPanelX();
        int py = getPanelY();

        // Close X
        if (isInside(mouseX, mouseY, px + PANEL_W - 20, py + 4, 16, 16)) {
            this.close();
            return true;
        }

        // Save New
        if (isInside(mouseX, mouseY, px + 214, py + 30, 94, 18)) {
            String name = nameField.getText();
            InventoryPresetModule.INSTANCE.saveCurrentAs(name);
            return true;
        }

        List<String> names = InventoryPresetModule.INSTANCE.getPresetNames();
        int listX = px + 12;
        int listY = py + 56;
        int rowW = PANEL_W - 24;
        int rowH = 20;

        int start = page * PAGE_SIZE;
        for (int i = 0; i < PAGE_SIZE; i++) {
            int idx = start + i;
            if (idx >= names.size()) break;
            String name = names.get(idx);
            int rowY = listY + i * 24;

            int loadX = listX + rowW - 132;
            if (isInside(mouseX, mouseY, loadX, rowY + 1, 58, rowH - 2)) {
                InventoryPresetModule.INSTANCE.loadPreset(name);
                this.close();
                return true;
            }

            int delX = listX + rowW - 68;
            if (isInside(mouseX, mouseY, delX, rowY + 1, 62, rowH - 2)) {
                InventoryPresetModule.INSTANCE.deletePreset(name);
                return true;
            }
        }

        // Pagination
        if (names.size() > PAGE_SIZE) {
            int navY = py + PANEL_H - 48;
            if (isInside(mouseX, mouseY, px + 12, navY, 40, 16)) {
                if (page > 0) page--;
                return true;
            }
            if (isInside(mouseX, mouseY, px + PANEL_W - 52, navY, 40, 16)) {
                int maxPage = (names.size() - 1) / PAGE_SIZE;
                if (page < maxPage) page++;
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        MinecraftClient client = MinecraftClient.getInstance();
        client.setScreen(parent);
    }
}
