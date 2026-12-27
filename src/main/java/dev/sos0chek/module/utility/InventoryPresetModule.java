package dev.sos0chek.module.utility;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventoryPresetModule extends Module {
    public static InventoryPresetModule INSTANCE;

    private static final long CLICK_DELAY_MS = 300; // 6 тиков
    private static final int INV_SIZE = 36;

    private final Path presetsPath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, List<SavedSlot>> presets = new LinkedHashMap<>();
    private final List<SavedSlot> activePreset = new ArrayList<>();

    private boolean loading = false;
    private int loadIndex = 0;
    private int phase = 0;
    private int curSrcSlotId = -1;
    private int curDstSlotId = -1;
    private long lastClickTime = 0;

    public InventoryPresetModule() {
        super("InventoryPreset", "Save & load multiple inventory layouts", Category.UTILITY);
        INSTANCE = this;
        this.presetsPath = FabricLoader.getInstance().getConfigDir().resolve("sos0chek_presets.json");
        loadFromDisk();
    }

    public static class SavedSlot {
        public String itemId;
        public String components;
        public int slot;
        public int count;
    }

    private boolean matches(ItemStack stack, SavedSlot saved) {
        if (stack.isEmpty()) return false;
        if (!Registries.ITEM.getId(stack.getItem()).toString().equals(saved.itemId)) return false;
        if (saved.components != null && !stack.getComponents().toString().equals(saved.components)) return false;
        return true;
    }

    public List<String> getPresetNames() {
        return new ArrayList<>(presets.keySet());
    }

    public void saveCurrentAs(String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        if (name == null || name.trim().isEmpty()) name = "Preset";
        name = name.trim();

        List<SavedSlot> list = new ArrayList<>();
        for (int i = 0; i < INV_SIZE; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            SavedSlot saved = new SavedSlot();
            saved.itemId = Registries.ITEM.getId(stack.getItem()).toString();
            saved.components = stack.getComponents().toString();
            saved.slot = i;
            saved.count = stack.getCount();
            list.add(saved);
        }

        presets.put(name, list);
        saveToDisk();

        client.player.sendMessage(Text.literal("§aPreset '" + name + "' saved (" + list.size() + " items)"), true);
    }

    public void deletePreset(String name) {
        if (name == null) return;
        presets.remove(name);
        saveToDisk();
    }

    private void loadFromDisk() {
        presets.clear();
        if (!Files.exists(presetsPath)) return;
        try {
            String json = Files.readString(presetsPath);
            JsonObject root = gson.fromJson(json, JsonObject.class);
            if (root == null) return;

            for (String key : root.keySet()) {
                JsonArray array = root.getAsJsonArray(key);
                if (array == null) continue;
                List<SavedSlot> list = new ArrayList<>();
                for (int i = 0; i < array.size(); i++) {
                    JsonObject obj = array.get(i).getAsJsonObject();
                    SavedSlot s = new SavedSlot();
                    s.itemId = obj.has("item") ? obj.get("item").getAsString() : null;
                    s.components = obj.has("components") ? obj.get("components").getAsString() : null;
                    s.slot = obj.has("slot") ? obj.get("slot").getAsInt() : i;
                    s.count = obj.has("count") ? obj.get("count").getAsInt() : 1;
                    if (s.itemId != null) list.add(s);
                }
                presets.put(key, list);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveToDisk() {
        try {
            Files.createDirectories(presetsPath.getParent());
            JsonObject root = new JsonObject();
            for (Map.Entry<String, List<SavedSlot>> entry : presets.entrySet()) {
                JsonArray array = new JsonArray();
                for (SavedSlot s : entry.getValue()) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("item", s.itemId);
                    obj.addProperty("components", s.components);
                    obj.addProperty("slot", s.slot);
                    obj.addProperty("count", s.count);
                    array.add(obj);
                }
                root.add(entry.getKey(), array);
            }
            Files.writeString(presetsPath, gson.toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadPreset(String name) {
        if (name == null) return;
        List<SavedSlot> list = presets.get(name);
        if (list == null || list.isEmpty()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) client.player.sendMessage(Text.literal("§cPreset is empty!"), true);
            return;
        }

        activePreset.clear();
        activePreset.addAll(list);
        loading = true;
        loadIndex = 0;
        phase = 0;
        lastClickTime = 0;

        if (!isEnabled()) setEnabled(true);
    }

    public boolean isLoading() {
        return loading;
    }

    private Slot findSlot(HandledScreen<?> screen, MinecraftClient client, int invIndex) {
        if (client.player == null) return null;
        for (Slot slot : screen.getScreenHandler().slots) {
            if (slot.inventory == client.player.getInventory() && slot.getIndex() == invIndex) {
                return slot;
            }
        }
        return null;
    }

    @Override
    public void onTick() {
        if (!loading) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null) {
            loading = false;
            return;
        }
        if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
            loading = false;
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastClickTime < CLICK_DELAY_MS) return;

        int syncId = screen.getScreenHandler().syncId;

        if (phase == 1) {
            client.interactionManager.clickSlot(syncId, curDstSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 0;
            loadIndex++;
            lastClickTime = now;
            return;
        } else if (phase == 2) {
            client.interactionManager.clickSlot(syncId, curDstSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 3;
            lastClickTime = now;
            return;
        } else if (phase == 3) {
            client.interactionManager.clickSlot(syncId, curSrcSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 0;
            loadIndex++;
            lastClickTime = now;
            return;
        }

        while (loadIndex < INV_SIZE) {
            SavedSlot saved = null;
            for (SavedSlot s : activePreset) {
                if (s.slot == loadIndex) {
                    saved = s;
                    break;
                }
            }
            if (saved == null) {
                loadIndex++;
                continue;
            }

            ItemStack curDst = client.player.getInventory().getStack(loadIndex);
            if (matches(curDst, saved)) {
                loadIndex++;
                continue;
            }

            int srcInv = -1;
            for (int j = loadIndex + 1; j < INV_SIZE; j++) {
                ItemStack st = client.player.getInventory().getStack(j);
                if (matches(st, saved)) {
                    srcInv = j;
                    break;
                }
            }
            if (srcInv == -1) {
                for (int j = 0; j < loadIndex; j++) {
                    ItemStack st = client.player.getInventory().getStack(j);
                    if (matches(st, saved)) {
                        srcInv = j;
                        break;
                    }
                }
            }
            if (srcInv == -1) {
                loadIndex++;
                continue;
            }

            Slot srcSlot = findSlot(screen, client, srcInv);
            Slot dstSlot = findSlot(screen, client, loadIndex);
            if (srcSlot == null || dstSlot == null) {
                loadIndex++;
                continue;
            }

            if (loadIndex <= 8) {
                client.interactionManager.clickSlot(syncId, srcSlot.id, loadIndex, SlotActionType.SWAP, client.player);
                loadIndex++;
                lastClickTime = now;
                return;
            } else if (srcInv <= 8) {
                client.interactionManager.clickSlot(syncId, dstSlot.id, srcInv, SlotActionType.SWAP, client.player);
                loadIndex++;
                lastClickTime = now;
                return;
            } else {
                curSrcSlotId = srcSlot.id;
                curDstSlotId = dstSlot.id;
                boolean dstEmpty = curDst.isEmpty();

                client.interactionManager.clickSlot(syncId, curSrcSlotId, 0, SlotActionType.PICKUP, client.player);
                phase = dstEmpty ? 1 : 2;
                lastClickTime = now;
                return;
            }
        }

        loading = false;
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§aPreset loaded!"), true);
        }
    }
}
