package dev.sos0chek.module.visual;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.Slider;
import net.minecraft.client.MinecraftClient;

public class WorldVisualsModule extends Module {
    public static WorldVisualsModule INSTANCE;

    private final Slider timeSlider;

    public WorldVisualsModule() {
        super("WorldVisuals", "Time of day", Category.VISUALS);
        INSTANCE = this;

        timeSlider = addSlider("Time", 0, 24000, 100, 6000);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) {
            client.world.getLevelProperties().setTimeOfDay(Math.round(timeSlider.getValue()));
        }
    }
}
