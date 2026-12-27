package dev.sos0chek;

import dev.sos0chek.config.ConfigManager;
import dev.sos0chek.gui.ClickGuiScreen;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.ModuleManager;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class Sos0chekClient implements ClientModInitializer {
    public static final String MOD_ID = "sos0chek";
    public static final String MOD_NAME = "sos0chek";
    public static final String VERSION = "1.0.0";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    public static ModuleManager moduleManager;
    public static ConfigManager configManager;
    private static KeyBinding clickGuiKey;

    public static HudModule draggingHud = null;
    public static HudModule scalingHud = null;
    private static boolean draggingScale = false;
    private static int scaleTrackX = 0;
    private static int scaleTrackW = 1;

    private static double dragOffsetX = 0;
    private static double dragOffsetY = 0;
    private static boolean mouseLeftWasDown = false;
    private static boolean mouseRightWasDown = false;

    @Override
    public void onInitializeClient() {
        moduleManager = new ModuleManager();
        moduleManager.init();

        configManager = new ConfigManager();
        configManager.load();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sos0chek.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (Module m : moduleManager.getModules()) {
                if (m.isEnabled()) m.onTick();
            }
            while (clickGuiKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            if (context == null) return;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.currentScreen instanceof ChatScreen) return;
            for (Module m : moduleManager.getModules()) {
                if (m.isEnabled()) m.onRender(context, 0f);
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof ChatScreen)) return;

            ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) -> {
                renderHudLayout(context, mouseX, mouseY);
            });

            ScreenEvents.remove(screen).register(s -> {
                draggingHud = null;
                scalingHud = null;
                draggingScale = false;
                mouseLeftWasDown = false;
                mouseRightWasDown = false;
                configManager.save();
            });
        });
    }

    private static void renderHudLayout(DrawContext context, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        boolean rightClicked = rightDown && !mouseRightWasDown;
        boolean leftClicked = leftDown && !mouseLeftWasDown;
        boolean leftReleased = !leftDown && mouseLeftWasDown;

        // ПКМ по модулю -> открыть/переключить ползунок масштаба
        if (rightClicked && scalingHud == null) {
            List<Module> modules = moduleManager.getModules();
            for (int i = modules.size() - 1; i >= 0; i--) {
                Module m = modules.get(i);
                if (m instanceof HudModule hm) {
                    int vw = hm.getVisualWidth(client);
                    int vh = hm.getVisualHeight(client);
                    if (mouseX >= hm.getX() && mouseX <= hm.getX() + vw
                            && mouseY >= hm.getY() && mouseY <= hm.getY() + vh) {
                        scalingHud = hm;
                        break;
                    }
                }
            }
        } else if (rightClicked && scalingHud != null) {
            scalingHud = null;
            draggingScale = false;
        }

        // Если открыт ползунок масштаба — обрабатываем его в приоритете
        if (scalingHud != null) {
            int popupW = 130;
            int popupH = 26;
            int px = Math.min(scalingHud.getX(), client.getWindow().getScaledWidth() - popupW - 4);
            int py = scalingHud.getY() + scalingHud.getVisualHeight(client) + 4;
            if (py + popupH > client.getWindow().getScaledHeight() - 4) {
                py = Math.max(4, scalingHud.getY() - popupH - 4);
            }
            scaleTrackX = px + 8;
            scaleTrackW = popupW - 16;

            if (leftClicked && isInside(mouseX, mouseY, px, py, popupW, popupH)) {
                draggingScale = true;
            }

            if (draggingScale && leftDown) {
                float pct = (float) ((mouseX - scaleTrackX) / (double) Math.max(1, scaleTrackW));
                pct = Math.max(0f, Math.min(1f, pct));
                float newScale = 0.5f + pct * 1.5f; // 0.5 .. 2.0
                scalingHud.setScale(newScale);
            }

            if (leftReleased && draggingScale) {
                draggingScale = false;
                configManager.save();
            }
        }

        // Перетаскивание модуля ЛКМ (если не тянем ползунок масштаба)
        if (!draggingScale) {
            if (leftClicked) {
                List<Module> modules = moduleManager.getModules();
                for (int i = modules.size() - 1; i >= 0; i--) {
                    Module m = modules.get(i);
                    if (m instanceof HudModule hm) {
                        int vw = hm.getVisualWidth(client);
                        int vh = hm.getVisualHeight(client);
                        if (mouseX >= hm.getX() && mouseX <= hm.getX() + vw
                                && mouseY >= hm.getY() && mouseY <= hm.getY() + vh) {
                            draggingHud = hm;
                            dragOffsetX = mouseX - hm.getX();
                            dragOffsetY = mouseY - hm.getY();
                            break;
                        }
                    }
                }
            }

            if (draggingHud != null) {
                if (leftDown) {
                    int vw = draggingHud.getVisualWidth(client);
                    int vh = draggingHud.getVisualHeight(client);
                    int newX = (int) Math.round(mouseX - dragOffsetX);
                    int newY = (int) Math.round(mouseY - dragOffsetY);
                    newX = Math.max(0, Math.min(newX, client.getWindow().getScaledWidth() - vw));
                    newY = Math.max(0, Math.min(newY, client.getWindow().getScaledHeight() - vh));
                    draggingHud.setX(newX);
                    draggingHud.setY(newY);
                } else {
                    draggingHud = null;
                    configManager.save();
                }
            }
        }

        mouseLeftWasDown = leftDown;
        mouseRightWasDown = rightDown;

        // Подсказка
        String hint = "HUD Layout  •  LMB: drag  •  RMB: resize  •  Close chat to save";
        int hintWidth = SmoothFont.getWidth(hint) + 16;
        int hintX = (client.getWindow().getScaledWidth() - hintWidth) / 2;
        int hintY = 6;

        RenderUtils.roundedRect(context, hintX, hintY, hintWidth, 18, 5, 0xE618181E);
        RenderUtils.roundedOutline(context, hintX, hintY, hintWidth, 18, 5, 0x554F6BFF);
        SmoothFont.drawCentered(context, hint, hintX + hintWidth / 2, hintY + 5, 0xFF93C5FD);

        // Рисуем все HUD модули
        for (Module m : moduleManager.getModules()) {
            if (m instanceof HudModule hm) {
                int vw = hm.getVisualWidth(client);
                int vh = hm.getVisualHeight(client);
                boolean hovered = mouseX >= hm.getX() && mouseX <= hm.getX() + vw
                        && mouseY >= hm.getY() && mouseY <= hm.getY() + vh;
                boolean dragging = hm == draggingHud;
                hm.renderHudEdit(context, 0f, hovered, dragging);
            }
        }

        // Рисуем плавающий ползунок масштаба
        if (scalingHud != null) {
            int popupW = 130;
            int popupH = 26;
            int px = Math.min(scalingHud.getX(), client.getWindow().getScaledWidth() - popupW - 4);
            int py = scalingHud.getY() + scalingHud.getVisualHeight(client) + 4;
            if (py + popupH > client.getWindow().getScaledHeight() - 4) {
                py = Math.max(4, scalingHud.getY() - popupH - 4);
            }

            RenderUtils.roundedRect(context, px, py, popupW, popupH, 5, 0xF218181E);
            RenderUtils.roundedOutline(context, px, py, popupW, popupH, 5, 0xFF4F6BFF);

            String label = "Scale: " + String.format("%.1fx", scalingHud.getScale());
            SmoothFont.drawShadow(context, label, px + 8, py + 4, 0xFFE4E4E7);

            float pct = (scalingHud.getScale() - 0.5f) / 1.5f;
            RenderUtils.sliderTrack(context, px + 8, py + 17, popupW - 16, pct, 0xFF4F6BFF);
        }
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
