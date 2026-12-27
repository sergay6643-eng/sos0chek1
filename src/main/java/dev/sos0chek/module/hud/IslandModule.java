package dev.sos0chek.module.hud;

import dev.sos0chek.Sos0chekClient;
import dev.sos0chek.module.BooleanSetting;
import dev.sos0chek.module.HudModule;
import dev.sos0chek.utils.RenderUtils;
import dev.sos0chek.utils.SmoothFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class IslandModule extends HudModule {
    private static final int HEIGHT = 24;
    private static final int PADDING = 12;
    private static final int DOT_SIZE = 6;
    private static final int GAP = 10;

    private final BooleanSetting showWatermark;
    private final BooleanSetting showFps;
    private final BooleanSetting showPing;
    private final BooleanSetting showCoords;
    private final BooleanSetting showDot;
    private final BooleanSetting snapCenter;

    private float smoothWidth = -1f;

    public IslandModule() {
        super("DynamicIsland", "Modern iOS-style island");
        this.y = 8;

        showWatermark = addBoolean("Watermark", true);
        showFps = addBoolean("FPS", true);
        showPing = addBoolean("Ping", true);
        showCoords = addBoolean("Coords", false);
        showDot = addBoolean("Status Dot", true);
        snapCenter = addBoolean("Center Snap", true);

        setEnabled(true);
    }

    public void setSnapCenter(boolean value) {
        snapCenter.setValue(value);
    }

    public boolean isSnapCenter() {
        return snapCenter.getValue();
    }

    @Override
    public int getX() {
        if (snapCenter.getValue()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getWindow() != null) {
                int vw = getVisualWidth(client);
                return Math.max(0, (client.getWindow().getScaledWidth() - vw) / 2);
            }
            return 8;
        }
        return super.getX();
    }

    @Override
    public int getY() {
        return super.getY();
    }

    private int getFps(MinecraftClient client) {
        return client.getCurrentFps();
    }

    private int getPing(MinecraftClient client) {
        int ping = 0;
        if (client.player != null && client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        return ping;
    }

    private int fpsColor(int fps) {
        if (fps >= 120) return 0xFF4ADE80;
        if (fps >= 60) return 0xFF60A5FA;
        if (fps >= 30) return 0xFFFACC15;
        return 0xFFF87171;
    }

    private int pingColor(int ping) {
        if (ping <= 60) return 0xFF4ADE80;
        if (ping <= 120) return 0xFFFACC15;
        return 0xFFF87171;
    }

    private String brand() {
        return Sos0chekClient.MOD_NAME;
    }

    private String fpsVal(MinecraftClient client) {
        return String.valueOf(getFps(client));
    }

    private String fpsLabel() {
        return " FPS";
    }

    private String pingVal(MinecraftClient client) {
        return String.valueOf(getPing(client));
    }

    private String pingLabel() {
        return " ms";
    }

    private String coordsVal(MinecraftClient client) {
        if (client.player == null) return "0, 0, 0";
        return client.player.getBlockX() + ", " + client.player.getBlockY() + ", " + client.player.getBlockZ();
    }

    private int getTargetWidth(MinecraftClient client) {
        int w = PADDING * 2;
        boolean hasPrev = false;

        if (showDot.getValue()) {
            w += DOT_SIZE;
            hasPrev = true;
        }
        if (showWatermark.getValue()) {
            w += (hasPrev ? GAP : 0) + SmoothFont.getWidth(brand());
            hasPrev = true;
        }
        if (showFps.getValue()) {
            int fw = SmoothFont.getWidth(fpsVal(client)) + SmoothFont.getWidth(fpsLabel());
            w += (hasPrev ? GAP + 1 + GAP : 0) + fw;
            hasPrev = true;
        }
        if (showPing.getValue()) {
            int pw = SmoothFont.getWidth(pingVal(client)) + SmoothFont.getWidth(pingLabel());
            w += (hasPrev ? GAP + 1 + GAP : 0) + pw;
            hasPrev = true;
        }
        if (showCoords.getValue()) {
            int cw = SmoothFont.getWidth("XYZ ") + SmoothFont.getWidth(coordsVal(client));
            w += (hasPrev ? GAP + 1 + GAP : 0) + cw;
            hasPrev = true;
        }

        if (!hasPrev) return 44;
        return w;
    }

    private void updateSmoothWidth(MinecraftClient client) {
        float target = getTargetWidth(client);
        if (smoothWidth < 0f) {
            smoothWidth = target;
            return;
        }
        float diff = target - smoothWidth;
        if (Math.abs(diff) < 0.25f) {
            smoothWidth = target;
        } else {
            smoothWidth += diff * 0.22f;
        }
    }

    @Override
    public void onTick() {
        updateSmoothWidth(MinecraftClient.getInstance());
    }

    @Override
    public int getWidth(MinecraftClient client) {
        if (smoothWidth < 0f) smoothWidth = getTargetWidth(client);
        return Math.max(24, Math.round(smoothWidth));
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return HEIGHT;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;

        updateSmoothWidth(client);

        int ix = getX();
        int iy = getY();
        int w = getWidth(client);
        int h = getHeight(client);
        int radius = h / 2;

        // Мягкая тень под капсулой
        RenderUtils.roundedRect(context, ix, iy + 3, w, h, radius, 0x30000000);
        RenderUtils.roundedRect(context, ix, iy + 1, w, h, radius, 0x55000000);

        // Основной фон Dynamic Island
        RenderUtils.roundedRect(context, ix, iy, w, h, radius, 0xF5060609);
        RenderUtils.roundedOutline(context, ix, iy, w, h, radius, 0x2EFFFFFF);

        // Стеклянный блик сверху и снизу
        context.fill(ix + radius, iy + 1, ix + w - radius, iy + 2, 0x24FFFFFF);
        context.fill(ix + radius, iy + h - 1, ix + w - radius, iy + h, 0x10FFFFFF);

        int fps = getFps(client);
        int ping = getPing(client);

        boolean any = showWatermark.getValue() || showFps.getValue()
                || showPing.getValue() || showCoords.getValue();

        if (!any && !showDot.getValue()) return;

        int cursorX = ix + PADDING;
        int centerY = iy + (h - 9) / 2;

        boolean hasPrev = false;

        if (showDot.getValue()) {
            int dotColor;
            boolean danger = fps < 30 || ping > 150;
            boolean warn = fps < 60 || ping > 100;

            if (danger) {
                long t = System.currentTimeMillis();
                int pulse = (int) (140 + 115 * Math.sin(t / 180.0));
                dotColor = (pulse << 24) | 0xF87171;
            } else if (warn) {
                dotColor = 0xFFFACC15;
            } else {
                dotColor = 0xFF4ADE80;
            }

            // Ореол вокруг точки
            int haloColor = (dotColor & 0x00FFFFFF) | 0x40000000;
            RenderUtils.roundedRect(context, cursorX - 2, iy + (h - DOT_SIZE) / 2 - 2,
                    DOT_SIZE + 4, DOT_SIZE + 4, (DOT_SIZE + 4) / 2, haloColor);

            // Точка
            RenderUtils.roundedRect(context, cursorX, iy + (h - DOT_SIZE) / 2,
                    DOT_SIZE, DOT_SIZE, DOT_SIZE / 2, dotColor);

            cursorX += DOT_SIZE;
            hasPrev = true;
        }

        if (showWatermark.getValue()) {
            if (hasPrev) cursorX += GAP;
            SmoothFont.drawShadow(context, brand(), cursorX, centerY, 0xFFF8FAFC);
            cursorX += SmoothFont.getWidth(brand());
            hasPrev = true;
        }

        if (showFps.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 7, cursorX + 1, iy + h - 7, 0x26FFFFFF);
                cursorX += 1 + GAP;
            }
            String val = fpsVal(client);
            String lbl = fpsLabel();
            SmoothFont.drawShadow(context, val, cursorX, centerY, fpsColor(fps));
            cursorX += SmoothFont.getWidth(val);
            SmoothFont.drawShadow(context, lbl, cursorX, centerY, 0xFF94A3B8);
            cursorX += SmoothFont.getWidth(lbl);
            hasPrev = true;
        }

        if (showPing.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 7, cursorX + 1, iy + h - 7, 0x26FFFFFF);
                cursorX += 1 + GAP;
            }
            String val = pingVal(client);
            String lbl = pingLabel();
            SmoothFont.drawShadow(context, val, cursorX, centerY, pingColor(ping));
            cursorX += SmoothFont.getWidth(val);
            SmoothFont.drawShadow(context, lbl, cursorX, centerY, 0xFF94A3B8);
            cursorX += SmoothFont.getWidth(lbl);
            hasPrev = true;
        }

        if (showCoords.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 7, cursorX + 1, iy + h - 7, 0x26FFFFFF);
                cursorX += 1 + GAP;
            }
            String prefix = "XYZ ";
            String val = coordsVal(client);
            SmoothFont.drawShadow(context, prefix, cursorX, centerY, 0xFF94A3B8);
            cursorX += SmoothFont.getWidth(prefix);
            SmoothFont.drawShadow(context, val, cursorX, centerY, 0xFFE4E4E7);
        }
    }
}
