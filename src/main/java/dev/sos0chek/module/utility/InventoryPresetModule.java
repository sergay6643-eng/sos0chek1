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
import java.util.List;

public class InventoryPresetModule extends Module {
    public static InventoryPresetModule INSTANCE;

    private static final long CLICK_DELAY_MS = 300; // 6 тиков — безопасно для античита
    private static final int INV_SIZE = 36;         // 0-8 хотбар, 9-35 основной инвентарь

    private final Path presetPath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<SavedSlot> preset = new ArrayList<>();

    private boolean loading = false;
    private int loadIndex = 0;
    private int phase = 0;
    private int curSrcSlotId = -1;
    private int curDstSlotId = -1;
    private long lastClickTime = 0;

    public InventoryPresetModule() {
        super("InventoryPreset", "Save & load inventory layout", Category.UTILITY);
        INSTANCE = this;
        this.presetPath = FabricLoader.getInstance().getConfigDir().resolve("sos0chek_inventory_preset.json");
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

    public void savePreset() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        preset.clear();
        JsonArray array = new JsonArray();

        for (int i = 0; i < INV_SIZE; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            SavedSlot saved = new SavedSlot();
            saved.itemId = Registries.ITEM.getId(stack.getItem()).toString();
            saved.components = stack.getComponents().toString();
            saved.slot = i;
            saved.count = stack.getCount();
            preset.add(saved);

            JsonObject obj = new JsonObject();
            obj.addProperty("item", saved.itemId);
            obj.addProperty("components", saved.components);
            obj.addProperty("slot", saved.slot);
            obj.addProperty("count", saved.count);
            array.add(obj);
        }

        try {
            Files.createDirectories(presetPath.getParent());
            Files.writeString(presetPath, gson.toJson(array));
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§aPreset saved (" + preset.size() + " items)"), true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromDisk() {
        preset.clear();
        if (!Files.exists(presetPath)) return;
        try {
            String json = Files.readString(presetPath);
            JsonArray array = gson.fromJson(json, JsonArray.class);
            if (array == null) return;
            for (int i = 0; i < array.size(); i++) {
                JsonObject obj = array.get(i).getAsJsonObject();
                SavedSlot s = new SavedSlot();
                s.itemId = obj.has("item") ? obj.get("item").getAsString() : null;
                s.components = obj.has("components") ? obj.get("components").getAsString() : null;
                s.slot = obj.has("slot") ? obj.get("slot").getAsInt() : i;
                s.count = obj.has("count") ? obj.get("count").getAsInt() : 1;
                if (s.itemId != null) preset.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadPreset() {
        if (preset.isEmpty()) loadFromDisk();
        if (preset.isEmpty()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) client.player.sendMessage(Text.literal("§cPreset is empty!"), true);
            return;
        }
        loading = true;
        loadIndex = 0;
        phase = 0;
        lastClickTime = 0;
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

        // Продолжение серии PICKUP
        if (phase == 1) {
            // Целевой слот был пуст: кладём предмет из курсора
            client.interactionManager.clickSlot(syncId, curDstSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 0;
            loadIndex++;
            lastClickTime = now;
            return;
        } else if (phase == 2) {
            // Целевой слот был занят: кладём предмет и забираем старый
            client.interactionManager.clickSlot(syncId, curDstSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 3;
            lastClickTime = now;
            return;
        } else if (phase == 3) {
            // Возвращаем старый предмет в исходный слот
            client.interactionManager.clickSlot(syncId, curSrcSlotId, 0, SlotActionType.PICKUP, client.player);
            phase = 0;
            loadIndex++;
            lastClickTime = now;
            return;
        }

        // phase == 0: ищем следующий слот для установки
        while (loadIndex < INV_SIZE) {
            SavedSlot saved = null;
            for (SavedSlot s : preset) {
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

            // Ищем нужный предмет: сначала в необработанных слотах, потом в остальных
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
                // Предмета нет в инвентаре — пропускаем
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
                // Цель в хотбаре: 1 клик SWAP по srcSlot с кнопкой loadIndex
                client.interactionManager.clickSlot(syncId, srcSlot.id, loadIndex, SlotActionType.SWAP, client.player);
                loadIndex++;
                lastClickTime = now;
                return;
            } else if (srcInv <= 8) {
                // Источник в хотбаре, цель в основном: 1 клик SWAP по dstSlot с кнопкой srcInv
                client.interactionManager.clickSlot(syncId, dstSlot.id, srcInv, SlotActionType.SWAP, client.player);
                loadIndex++;
                lastClickTime = now;
                return;
            } else {
                // Оба слота в основном инвентаре (9-35): серия PICKUP
                curSrcSlotId = srcSlot.id;
                curDstSlotId = dstSlot.id;
                boolean dstEmpty = curDst.isEmpty();

                client.interactionManager.clickSlot(syncId, curSrcSlotId, 0, SlotActionType.PICKUP, client.player);
                phase = dstEmpty ? 1 : 2;
                lastClickTime = now;
                return;
            }
        }

        // Все слоты обработаны
        loading = false;
        if (client.player != null) {
            client.player.sendMessage(Text.literal("§aPreset loaded!"), true);
        }
    }
}
