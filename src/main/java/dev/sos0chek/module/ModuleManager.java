package dev.sos0chek.module;

import dev.sos0chek.module.visual.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        register(new WatermarkModule());
        register(new CoordinatesModule());
        register(new FpsModule());
        register(new PingModule());
        register(new ArmorHudModule());
        register(new ArrayListModule());
        register(new FullbrightModule());
        register(new PotionsHudModule());
        register(new WorldVisualsModule());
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
}
    public void init() {
        register(new WatermarkModule());
        register(new CoordinatesModule());
        register(new FpsModule());
        register(new PingModule());
        register(new ArmorHudModule());
        register(new ArrayListModule());
        register(new FullbrightModule());
        register(new PotionsHudModule());
        register(new WorldVisualsModule());
        register(new ItemScrollerModule());
    }
