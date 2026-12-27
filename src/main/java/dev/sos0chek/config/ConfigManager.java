package dev.sos0chek.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.BooleanSetting;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.Slider;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class ConfigManager {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Path configDir;
    private String activeConfig = "default";

    public ConfigManager() {
        this.configDir = FabricLoader.getInstance().getConfigDir().resolve("sos0chek");
    }

    public String getActiveConfig() {
        return activeConfig;
    }

    public List<String> getConfigNames() {
        List<String> names = new ArrayList<>();
        if (Files.isDirectory(configDir)) {
            try (Stream<Path> stream = Files.list(configDir)) {
                stream.filter(Files::isRegularFile)
                        .map(p -> p.getFileName().toString())
                        .filter(f -> f.endsWith(".json"))
                        .map(f -> f.substring(0, f.length() - 5))
                        .forEach(names::add);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (!names.contains("default")) names.add("default");
        Collections.sort(names);
        return names;
    }

    private String sanitize(String name) {
        if (name == null) return "default";
        String s = name.trim().replaceAll("[^a-zA-Z0-9_\\-]", "_");
        if (s.isEmpty()) s = "default";
        return s;
    }

    private Path pathFor(String name) {
        return configDir.resolve(sanitize(name) + ".json");
    }

    public void save() {
        save(activeConfig);
    }

    public void save(String name) {
        String safe = sanitize(name);
        Path path = pathFor(safe);
        JsonObject root = new JsonObject();
        JsonObject modules = new JsonObject();

        for (Module m : Sos0chekClient.moduleManager.getModules()) {
            JsonObject mod = new JsonObject();
            mod.addProperty("enabled", m.isEnabled());
            mod.addProperty("keybind", m.getKeyBind());

            if (m instanceof HudModule hm) {
                mod.addProperty("x", hm.getX());
                mod.addProperty("y", hm.getY());
                mod.addProperty("scale", hm.getScale());
            }

            if (!m.getSliders().isEmpty()) {
                JsonObject slidersObj = new JsonObject();
                for (Slider s : m.getSliders()) {
                    slidersObj.addProperty(s.getName(), s.getValue());
                }
                mod.add("sliders", slidersObj);
            }

            if (!m.getBooleans().isEmpty()) {
                JsonObject boolObj = new JsonObject();
                for (BooleanSetting b : m.getBooleans()) {
                    boolObj.addProperty(b.getName(), b.getValue());
                }
                mod.add("booleans", boolObj);
            }

            modules.add(m.getName(), mod);
        }
        root.add("modules", modules);

        try {
            Files.createDirectories(configDir);
            Files.writeString(path, gson.toJson(root));
            activeConfig = safe;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        load(activeConfig);
    }

    public void load(String name) {
        String safe = sanitize(name);
        Path path = pathFor(safe);
        if (!Files.exists(path)) return;

        try {
            JsonObject root = gson.fromJson(Files.readString(path), JsonObject.class);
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
                        if (mod.has("scale")) hm.setScale(mod.get("scale").getAsFloat());
                    }

                    if (mod.has("sliders")) {
                        JsonObject slidersObj = mod.getAsJsonObject("sliders");
                        for (Slider s : m.getSliders()) {
                            if (slidersObj.has(s.getName())) {
                                s.setValue(slidersObj.get(s.getName()).getAsFloat());
                            }
                        }
                    }

                    if (mod.has("booleans")) {
                        JsonObject boolObj = mod.getAsJsonObject("booleans");
                        for (BooleanSetting b : m.getBooleans()) {
                            if (boolObj.has(b.getName())) {
                                b.setValue(boolObj.get(b.getName()).getAsBoolean());
                            }
                        }
                    }
                }
            }
            activeConfig = safe;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void delete(String name) {
        String safe = sanitize(name);
        if ("default".equals(safe)) return;
        Path path = pathFor(safe);
        try {
            Files.deleteIfExists(path);
            if (safe.equals(activeConfig)) {
                activeConfig = "default";
                load("default");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
