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
    private static final int HEIGHT = 22;
    private static final int PADDING = 11;
    private static final int DOT_SIZE = 6;
    private static final int GAP = 9;

    private final BooleanSetting showWatermark;
    private final BooleanSetting showFps;
    private final BooleanSetting showPing;
    private final BooleanSetting showDot;
    private final BooleanSetting showCoords;

    private boolean userMoved = false;

    public IslandModule() {
        super("DynamicIsland", "iOS-style island: watermark, FPS, ping, coords");
        showWatermark = addBoolean("Watermark", true);
        showFps = addBoolean("FPS", true);
        showPing = addBoolean("Ping", true);
        showCoords = addBoolean("Coords", false);
        showDot = addBoolean("Status Dot", true);
        setEnabled(true);
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        userMoved = true;
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        userMoved = true;
    }

    @Override
    public int getX() {
        if (!userMoved) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getWindow() != null) {
                int vw = getVisualWidth(client);
                return Math.max(0, (client.getWindow().getScaledWidth() - vw) / 2);
            }
        }
        return super.getX();
    }

    @Override
    public int getY() {
        if (!userMoved) return 6;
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

    private String brand() { return Sos0chekClient.MOD_NAME; }
    private String fpsText(MinecraftClient client) { return getFps(client) + " FPS"; }
    private String pingText(MinecraftClient client) { return getPing(client) + " ms"; }
    private String coordsText(MinecraftClient client) {
        if (client.player == null) return "0 / 0 / 0";
        return client.player.getBlockX() + " / " + client.player.getBlockY() + " / " + client.player.getBlockZ();
    }

    @Override
    public int getWidth(MinecraftClient client) {
        int w = PADDING;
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
            w += (hasPrev ? GAP + 1 + GAP : 0) + SmoothFont.getWidth(fpsText(client));
            hasPrev = true;
        }
        if (showPing.getValue()) {
            w += (hasPrev ? GAP + 1 + GAP : 0) + SmoothFont.getWidth(pingText(client));
            hasPrev = true;
        }
        if (showCoords.getValue()) {
            w += (hasPrev ? GAP + 1 + GAP : 0) + SmoothFont.getWidth(coordsText(client));
            hasPrev = true;
        }

        if (!hasPrev) {
            return 36; // минимальная капсула, если всё выключено
        }
        return w + PADDING;
    }

    @Override
    public int getHeight(MinecraftClient client) {
        return HEIGHT;
    }

    @Override
    public void renderContent(DrawContext context, float tickDelta, boolean editMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!editMode && client.player == null) return;

        int ix = getX();
        int iy = getY();
        int w = getWidth(client);
        int h = getHeight(client);

        RenderUtils.roundedRect(context, ix, iy, w, h, h / 2, 0xF0000000);
        RenderUtils.roundedOutline(context, ix, iy, w, h, h / 2, 0x30FFFFFF);
        context.fill(ix + h / 2, iy + 1, ix + w - h / 2, iy + 2, 0x18FFFFFF);

        boolean any = showWatermark.getValue() || showFps.getValue() || showPing.getValue() || showCoords.getValue();
        if (!any && !showDot.getValue()) {
            return;
        }

        int cursorX = ix + PADDING;
        int centerY = iy + (h - 9) / 2;
        int fps = getFps(client);
        int ping = getPing(client);

        if (showDot.getValue()) {
            int dotColor;
            if (fps < 30 || ping > 150) {
                long t = System.currentTimeMillis();
                int pulse = (int) (128 + 127 * Math.sin(t / 180.0));
                dotColor = (pulse << 24) | 0xF87171;
            } else if (fps < 60 || ping > 100) {
                dotColor = 0xFFFACC15;
            } else {
                dotColor = 0xFF4ADE80;
            }
            RenderUtils.roundedRect(context, cursorX, iy + (h - DOT_SIZE) / 2, DOT_SIZE, DOT_SIZE, DOT_SIZE / 2, dotColor);
            cursorX += DOT_SIZE;
        }

        boolean hasPrev = showDot.getValue();

        if (showWatermark.getValue()) {
            if (hasPrev) cursorX += GAP;
            SmoothFont.drawShadow(context, brand(), cursorX, centerY, 0xFFFFFFFF);
            cursorX += SmoothFont.getWidth(brand());
            hasPrev = true;
        }

        if (showFps.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 6, cursorX + 1, iy + h - 6, 0x33FFFFFF);
                cursorX += 1 + GAP;
            }
            SmoothFont.drawShadow(context, fpsText(client), cursorX, centerY, fpsColor(fps));
            cursorX += SmoothFont.getWidth(fpsText(client));
            hasPrev = true;
        }

        if (showPing.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 6, cursorX + 1, iy + h - 6, 0x33FFFFFF);
                cursorX += 1 + GAP;
            }
            SmoothFont.drawShadow(context, pingText(client), cursorX, centerY, pingColor(ping));
            cursorX += SmoothFont.getWidth(pingText(client));
            hasPrev = true;
        }

        if (showCoords.getValue()) {
            if (hasPrev) {
                cursorX += GAP;
                context.fill(cursorX, iy + 6, cursorX + 1, iy + h - 6, 0x33FFFFFF);
                cursorX += 1 + GAP;
            }
            SmoothFont.drawShadow(context, coordsText(client), cursorX, centerY, 0xFFE4E4E7);
        }
    }
}
