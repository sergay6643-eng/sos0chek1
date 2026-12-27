package dev.sos0chek.module.utility;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class InventoryPresetModule extends Module {
    public static InventoryPresetModule INSTANCE;
    private static final Path PRESET_PATH = MinecraftClient.getInstance()
            .runDirectory.toPath().resolve("config/sos0chek_inventory_preset.json");

    private final List<SavedSlot> preset = new ArrayList<>();
    private boolean loading = false;
    private int loadIndex = 0;
    private long lastClickTime = 0;

    public InventoryPresetModule() {
        super("InventoryPreset", "Save & load inventory layout", Category.UTILITY);
        INSTANCE = this;
    }

    public static class SavedSlot {
        public String itemId;
        public int slot;
        public int count;
    }

    public void savePreset() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        preset.clear();
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            SavedSlot saved = new SavedSlot();
            saved.itemId = Registries.ITEM.getId(stack.getItem()).toString();
            saved.slot = i;
            saved.count = stack.getCount();
            preset.add(saved);
        }

        try {
            Files.createDirectories(PRESET_PATH.getParent());
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < preset.size(); i++) {
                SavedSlot s = preset.get(i);
                sb.append("  {\"item\":\"").append(s.itemId).append("\",")
                        .append("\"slot\":").append(s.slot).append(",")
                        .append("\"count\":").append(s.count).append("}");
                if (i < preset.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("]");
            Files.writeString(PRESET_PATH, sb.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadPreset() {
        if (loading || preset.isEmpty()) return;
        loading = true;
        loadIndex = 0;
    }

    @Override
    public void onTick() {
        if (!loading) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) return;

        long now = System.currentTimeMillis();
        if (now - lastClickTime < 200) return;

        if (loadIndex >= preset.size()) {
            loading = false;
            return;
        }

        SavedSlot saved = preset.get(loadIndex);
        int targetSlot = saved.slot;
        int sourceSlot = -1;

        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && Registries.ITEM.getId(stack.getItem()).toString().equals(saved.itemId)) {
                sourceSlot = i;
                break;
            }
        }

        if (sourceSlot != -1 && sourceSlot != targetSlot) {
            client.interactionManager.clickSlot(
                    client.player.playerScreenHandler.syncId,
                    sourceSlot,
                    0,
                    net.minecraft.screen.slot.SlotActionType.SWAP,
                    client.player
            );
            client.interactionManager.clickSlot(
                    client.player.playerScreenHandler.syncId,
                    targetSlot,
                    0,
                    net.minecraft.screen.slot.SlotActionType.SWAP,
                    client.player
            );
        }

        lastClickTime = now;
        loadIndex++;
    }

    public boolean isLoading() {
        return loading;
    }
}
