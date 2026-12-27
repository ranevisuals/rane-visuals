package ru.ranevisuals.hud;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public class HudRenderer {

    public static void register() {
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> safeRender(ctx));
    }

    private static void safeRender(DrawContext ctx) {
        try {
            render(ctx);
        } catch (Exception e) {
            RaneVisualsClient.LOGGER.error("Rane Visuals HUD error", e);
        }
    }

    private record Line(String text, int color) {
    }

    private static void render(DrawContext ctx) {
        RaneConfig cfg = RaneConfig.get();
        if (!cfg.hudEnabled) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }

        List<Line> lines = new ArrayList<>();
        if (cfg.showFps) {
            lines.add(new Line("FPS " + mc.getCurrentFps(), 0xFFFFFFFF));
        }
        if (cfg.showCoords) {
            lines.add(new Line(String.format("XYZ %d %d %d",
                    (int) Math.floor(mc.player.getX()),
                    (int) Math.floor(mc.player.getY()),
                    (int) Math.floor(mc.player.getZ())), 0xFFFFFFFF));
        }
        if (cfg.showDirection) {
            lines.add(new Line("Направление: " + ru(mc.player.getHorizontalFacing().asString()), 0xFFFFFFFF));
        }
        if (cfg.showServer) {
            String addr = "одиночная игра";
            int ping = -1;
            if (mc.getCurrentServerEntry() != null) {
                addr = mc.getCurrentServerEntry().address;
            }
            if (mc.getNetworkHandler() != null && mc.player.getUuid() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) {
                    ping = entry.getLatency();
                }
            }
            lines.add(new Line(addr + (ping >= 0 ? " · " + ping + " мс" : ""), 0xFFFFFFFF));
        }
        if (lines.isEmpty()) {
            return;
        }

        int accent = cfg.accentColor;
        int pad = 6;
        int lineH = mc.textRenderer.fontHeight + 3;
        int w = 0;
        for (Line l : lines) {
            w = Math.max(w, mc.textRenderer.getWidth(l.text()));
        }
        int boxW = w + pad * 2;
        int boxH = lines.size() * lineH + pad * 2 - 2;
        int x = cfg.x;
        int y = cfg.y;

        ctx.fill(x, y, x + boxW, y + boxH, 0xA60B0B14);
        ctx.fill(x, y, x + boxW, y + 1, accent);
        ctx.fill(x, y, x + 1, y + boxH, accent);
        ctx.fill(x + boxW - 1, y, x + boxW, y + boxH, accent);

        int yy = y + pad;
        for (Line l : lines) {
            ctx.drawText(mc.textRenderer, l.text(), x + pad, yy, l.color(), true);
            yy += lineH;
        }
    }

    private static String ru(String dir) {
        return switch (dir) {
            case "north" -> "север";
            case "south" -> "юг";
            case "west" -> "запад";
            case "east" -> "восток";
            default -> dir;
        };
    }
}
