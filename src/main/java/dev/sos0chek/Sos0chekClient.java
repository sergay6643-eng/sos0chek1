package dev.sos0chek;

import dev.sos0chek.config.ConfigManager;
import dev.sos0chek.gui.ClickGuiScreen;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Sos0chekClient implements ClientModInitializer {
    public static final String MOD_ID = "sos0chek";
    public static final String MOD_NAME = "sos0chek";
    public static final String VERSION = "1.0.0";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    public static ModuleManager moduleManager;
    public static ConfigManager configManager;
    private static KeyBinding clickGuiKey;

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
            for (Module m : moduleManager.getModules()) {
                if (m.isEnabled()) m.onRender(context, 0f);
            }
        });
    }
}
