package dev.sos0chek.gui;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.HUD;

    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 280;
    private static final int SIDEBAR_WIDTH = 120;
    private static final int HEADER_HEIGHT = 26;

    public ClickGuiScreen() {
        super(Text.literal("sos0chek"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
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
        }

        context.drawTextWithShadow(this.textRenderer, "Click: toggle | Right Shift: close", panelX + 10, panelY + PANEL_HEIGHT - 14, 0xFF667788);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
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
        }
        return super.mouseClicked(click, doubled);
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
