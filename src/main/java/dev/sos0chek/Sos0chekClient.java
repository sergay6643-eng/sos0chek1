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
    private static double dragOffsetX = 0;
    private static double dragOffsetY = 0;
    private static boolean mouseWasDown = false;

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
                mouseWasDown = false;
                configManager.save();
            });
        });
    }

    private static void renderHudLayout(DrawContext context, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        long window = client.getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (down && !mouseWasDown) {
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
            if (down) {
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
        mouseWasDown = down;

        String hint = "HUD Layout  •  Drag with LMB  •  Close chat to save";
        int hintWidth = SmoothFont.getWidth(hint) + 16;
        int hintX = (client.getWindow().getScaledWidth() - hintWidth) / 2;
        int hintY = 6;

        RenderUtils.roundedRect(context, hintX, hintY, hintWidth, 18, 5, 0xE618181E);
        RenderUtils.roundedOutline(context, hintX, hintY, hintWidth, 18, 5, 0x554F6BFF);
        SmoothFont.drawCentered(context, hint, hintX + hintWidth / 2, hintY + 5, 0xFF93C5FD);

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
    }
}
