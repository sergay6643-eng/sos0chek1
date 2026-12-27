package dev.sos0chek.module;

import dev.sos0chek.module.hud.*;
import dev.sos0chek.module.utility.*;
import dev.sos0chek.module.visual.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        // HUD
        register(new CoordinatesModule());
        register(new ArmorHudModule());
        register(new ArrayListModule());
        register(new PotionsHudModule());
        register(new IslandModule());

        // Visuals
        register(new FullbrightModule());
        register(new WorldVisualsModule());

        // Utility
        register(new ItemScrollerModule());
        register(new InventoryPresetModule());
        register(new ShulkerPreviewModule());
        register(new ItemCooldownsModule());
    }

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .toList();
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) {
                return clazz.cast(m);
            }
        }
        return null;
    }
}
