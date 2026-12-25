package dev.sos0chek.module.visual;

import dev.sos0chek.module.Category;
import dev.sos0chek.module.Module;
import dev.sos0chek.module.Slider;
import net.minecraft.client.MinecraftClient;

public class WorldVisualsModule extends Module {
    public static WorldVisualsModule INSTANCE;

    private final Slider timeSlider;
    private final Slider skyRSlider;
    private final Slider skyGSlider;
    private final Slider skyBSlider;
    private final Slider fogStartSlider;
    private final Slider fogEndSlider;

    public WorldVisualsModule() {
        super("WorldVisuals", "Time, sky color and fog distance", Category.VISUALS);
        INSTANCE = this;

        timeSlider = addSlider("Time", 0, 24000, 100, 6000);
        skyRSlider = addSlider("Sky R", 0, 255, 1, 120);
        skyGSlider = addSlider("Sky G", 0, 255, 1, 167);
        skyBSlider = addSlider("Sky B", 0, 255, 1, 255);
        fogStartSlider = addSlider("Fog Start", 0, 500, 1, 50);
        fogEndSlider = addSlider("Fog End", 2, 500, 1, 200);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) {
            client.world.getLevelProperties().setTimeOfDay(Math.round(timeSlider.getValue()));
        }
    }

    public int getSkyColorInt() {
        int r = Math.round(skyRSlider.getValue());
        int g = Math.round(skyGSlider.getValue());
        int b = Math.round(skyBSlider.getValue());
        return (r << 16) | (g << 8) | b;
    }

    public float getFogStart() {
        return fogStartSlider.getValue();
    }

    public float getFogEnd() {
        float start = fogStartSlider.getValue();
        float end = fogEndSlider.getValue();
        return Math.max(end, start + 1f);
    }
}
