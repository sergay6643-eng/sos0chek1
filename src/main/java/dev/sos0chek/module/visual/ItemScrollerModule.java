package dev.sos0chek.module.visual;

import dev.sos0chek.mixin.HandledScreenMixin;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class ItemScrollerModule extends Module {
    private static final long DELAY_MS = 200; // 4 тика — легально на FunTime
    private long lastClickTime = 0;
    private Slot lastSlot = null;

    public ItemScrollerModule() {
        super("ItemScroller", "Shift+drag fast item transfer (4 tick delay)", Category.VISUALS);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(client.currentScreen instanceof HandledScreen<?> screen)) return;
        if (client.player == null || client.interactionManager == null) return;

        long window = client.getWindow().getHandle();
        boolean shiftDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean leftMouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (!shiftDown || !leftMouseDown) {
            lastSlot = null;
            return;
        }

        Slot focusedSlot = ((HandledScreenMixin) screen).sos0chek$getFocusedSlot();
        if (focusedSlot == null || focusedSlot == lastSlot) return;

        long now = System.currentTimeMillis();
        if (now - lastClickTime < DELAY_MS) return;

        client.interactionManager.clickSlot(
                screen.getScreenHandler().syncId,
                focusedSlot.id,
                0,
                SlotActionType.QUICK_MOVE,
                client.player
        );

        lastClickTime = now;
        lastSlot = focusedSlot;
    }

    @Override
    public void onDisable() {
        lastSlot = null;
    }
}
