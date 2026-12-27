package dev.sos0chek;

import dev.sos0chek.config.ConfigManager;
import dev.sos0chek.gui.ClickGuiScreen;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.ModuleManager;
import dev.sos0chek.module.hud.IslandModule;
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

    private static final int SNAP_RADIUS = 18;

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

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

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

        if (scalingHud != null) {
            int popupW = 130;
            int popupH = 26;
            int px = Math.min(scalingHud.getX(), screenW - popupW - 4);
            int py = scalingHud.getY() + scalingHud.getVisualHeight(client) + 4;
            if (py + popupH > screenH - 4) {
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
                float newScale = 0.5f + pct * 1.5f;
                scalingHud.setScale(newScale);
            }

            if (leftReleased && draggingScale) {
                draggingScale = false;
                configManager.save();
            }
        }

        int activeSnapX = -1;
        int activeSnapY = -1;
        boolean snapToTopCenter = false;
        boolean snapToCenter = false;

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

                    int rawX = (int) Math.round(mouseX - dragOffsetX);
                    int rawY = (int) Math.round(mouseY - dragOffsetY);
                    rawX = Math.max(0, Math.min(rawX, screenW - vw));
                    rawY = Math.max(0, Math.min(rawY, screenH - vh));

                    // Стандартные точки привязки (standard snap points)
                    int[][] anchors = {
                            {8, 8},                                      // 0: верх-лево
                            {(screenW - vw) / 2, 8},                     // 1: верх-центр
                            {screenW - vw - 8, 8},                       // 2: верх-право
                            {(screenW - vw) / 2, (screenH - vh) / 2},    // 3: центр экрана
                            {(screenW - vw) / 2, screenH - vh - 8},      // 4: низ-центр
                            {8, screenH - vh - 8},                       // 5: низ-лево
                            {screenW - vw - 8, screenH - vh - 8}         // 6: низ-право
                    };

                    int snappedX = rawX;
                    int snappedY = rawY;
                    int activeAnchor = -1;

                    for (int i = 0; i < anchors.length; i++) {
                        int ax = anchors[i][0];
                        int ay = anchors[i][1];
                        if (Math.abs(rawX - ax) <= SNAP_RADIUS && Math.abs(rawY - ay) <= SNAP_RADIUS) {
                            snappedX = ax;
                            snappedY = ay;
                            activeAnchor = i;
                            break;
                        }
                    }

                    if (draggingHud instanceof IslandModule island) {
                        if (activeAnchor == 1) {
                            island.setSnapCenter(true);
                            snappedX = (screenW - vw) / 2;
                            snappedY = 8;
                            snapToTopCenter = true;
                        } else if (activeAnchor == 3) {
                            island.setSnapCenter(true);
                            snappedX = (screenW - vw) / 2;
                            snappedY = (screenH - vh) / 2;
                            snapToCenter = true;
                        } else {
                            island.setSnapCenter(false);
                        }
                    }

                    draggingHud.setX(snappedX);
                    draggingHud.setY(snappedY);

                    activeSnapX = snappedX;
                    activeSnapY = snappedY;
                    if (activeAnchor != -1 && !snapToTopCenter && !snapToCenter) {
                        snapToCenter = true;
                    }
                } else {
                    draggingHud = null;
                    configManager.save();
                }
            }
        }

        mouseLeftWasDown = leftDown;
        mouseRightWasDown = rightDown;

        // Направляющие линии при привязке
        if (draggingHud != null && activeSnapX != -1) {
            if (snapToTopCenter || snapToCenter) {
                context.fill(screenW / 2, 0, screenW / 2 + 1, screenH, 0x664F6BFF);
            }
            if (activeSnapY != -1) {
                context.fill(0, activeSnapY, screenW, activeSnapY + 1, 0x444F6BFF);
            }
        }

        // Подсказка
        String hint = "HUD Layout  •  LMB: drag (snap to points)  •  RMB: resize  •  Close chat to save";
        int hintWidth = SmoothFont.getWidth(hint) + 16;
        int hintX = (screenW - hintWidth) / 2;
        int hintY = 28;

        RenderUtils.roundedRect(context, hintX, hintY, hintWidth, 18, 5, 0xE618181E);
        RenderUtils.roundedOutline(context, hintX, hintY, hintWidth, 18, 5, 0x554F6BFF);
        SmoothFont.drawCentered(context, hint, hintX + hintWidth / 2, hintY + 5, 0xFF93C5FD);

        // Стандартные точки привязки на экране
        drawSnapMarker(context, 8, 8);
        drawSnapMarker(context, screenW / 2, 8);
        drawSnapMarker(context, screenW - 8, 8);
        drawSnapMarker(context, screenW / 2, screenH / 2);
        drawSnapMarker(context, screenW / 2, screenH - 8);
        drawSnapMarker(context, 8, screenH - 8);
        drawSnapMarker(context, screenW - 8, screenH - 8);

        // Рисуем HUD модули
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

        // Плавающий ползунок масштаба
        if (scalingHud != null) {
            int popupW = 130;
            int popupH = 26;
            int px = Math.min(scalingHud.getX(), screenW - popupW - 4);
            int py = scalingHud.getY() + scalingHud.getVisualHeight(client) + 4;
            if (py + popupH > screenH - 4) {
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

    private static void drawSnapMarker(DrawContext context, int cx, int cy) {
        RenderUtils.roundedRect(context, cx - 2, cy - 2, 4, 4, 2, 0x884F6BFF);
        RenderUtils.roundedOutline(context, cx - 3, cy - 3, 6, 6, 3, 0x554F6BFF);
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
