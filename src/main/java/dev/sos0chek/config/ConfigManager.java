package dev.sos0chek.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;

    public ConfigManager() {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("sos0chek.json");
    }

    public void save() {
        JsonObject root = new JsonObject();
        JsonObject modules = new JsonObject();

        for (Module m : Sos0chekClient.moduleManager.getModules()) {
            JsonObject mod = new JsonObject();
            mod.addProperty("enabled", m.isEnabled());
            mod.addProperty("keybind", m.getKeyBind());
            if (m instanceof HudModule hm) {
                mod.addProperty("x", hm.getX());
                mod.addProperty("y", hm.getY());
            }
            modules.add(m.getName(), mod);
        }
        root.add("modules", modules);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, gson.toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!Files.exists(configPath)) return;
        try {
            JsonObject root = gson.fromJson(Files.readString(configPath), JsonObject.class);
            if (root == null || !root.has("modules")) return;

            JsonObject modules = root.getAsJsonObject("modules");
            for (Module m : Sos0chekClient.moduleManager.getModules()) {
                if (modules.has(m.getName())) {
                    JsonObject mod = modules.getAsJsonObject(m.getName());
                    if (mod.has("enabled")) m.setEnabled(mod.get("enabled").getAsBoolean());
                    if (mod.has("keybind")) m.setKeyBind(mod.get("keybind").getAsInt());
                    if (m instanceof HudModule hm) {
                        if (mod.has("x")) hm.setX(mod.get("x").getAsInt());
                        if (mod.has("y")) hm.setY(mod.get("y").getAsInt());
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
