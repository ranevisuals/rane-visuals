package ru.ranevisuals.hud;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class HudRenderer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();

    public static void register() {
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> safeRender(ctx));
    }

    public static void onTick(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        int left = mc.options.attackKey.wasPressed();
        for (int i = 0; i < left; i++) {
            leftClicks.add(now);
        }
        int right = mc.options.useKey.wasPressed();
        for (int i = 0; i < right; i++) {
            rightClicks.add(now);
        }
    }

    private static int countCps(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.pollFirst();
        }
        return clicks.size();
    }

    private record Line(String text, int color) {
    }

    private static void safeRender(DrawContext ctx) {
        try {
            render(ctx);
        } catch (Exception e) {
            RaneVisualsClient.LOGGER.error("Rane Visuals HUD error", e);
        }
    }

    private static void render(DrawContext ctx) {
        RaneConfig cfg = RaneConfig.get();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }
        if (cfg.hudEnabled) {
            renderMain(ctx, cfg, mc);
        }
        if (cfg.showKeystrokes) {
            renderKeystrokes(ctx, cfg, mc);
        }
        if (cfg.showCps) {
            renderCps(ctx, cfg, mc);
        }
    }

    private static void renderMain(DrawContext ctx, RaneConfig cfg, MinecraftClient mc) {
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
        if (cfg.showClock) {
            lines.add(new Line("Время: " + TIME.format(LocalTime.now()), 0xFFFFFFFF));
        }
        if (cfg.showHealth) {
            lines.add(new Line(String.format("HP %.1f · Броня %d", mc.player.getHealth(), mc.player.getArmor()), 0xFFFFFFFF));
        }
        if (lines.isEmpty()) {
            return;
        }
        drawPanel(ctx, mc, cfg.x, cfg.y, lines, cfg.accentColor);
    }

    private static void drawPanel(DrawContext ctx, MinecraftClient mc, int x, int y, List<Line> lines, int accent) {
        int pad = 6;
        int lineH = mc.textRenderer.fontHeight + 3;
        int w = 0;
        for (Line l : lines) {
            w = Math.max(w, mc.textRenderer.getWidth(l.text()));
        }
        int boxW = w + pad * 2;
        int boxH = lines.size() * lineH + pad * 2 - 2;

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

    private static void renderKeystrokes(DrawContext ctx, RaneConfig cfg, MinecraftClient mc) {
        int cell = 16;
        int gap = 2;
        int w = cell * 3 + gap * 2;
        int x = cfg.keysX;
        int y = cfg.keysY;
        int accent = cfg.accentColor;

        drawKey(ctx, mc, x + cell + gap, y, cell, "W", mc.options.forwardKey.isPressed(), accent);
        drawKey(ctx, mc, x, y + cell + gap, cell, "A", mc.options.leftKey.isPressed(), accent);
        drawKey(ctx, mc, x + cell + gap, y + cell + gap, cell, "S", mc.options.backKey.isPressed(), accent);
        drawKey(ctx, mc, x + 2 * (cell + gap), y + cell + gap, cell, "D", mc.options.rightKey.isPressed(), accent);
        drawKey(ctx, mc, x, y + 2 * (cell + gap), w, "ПРОБЕЛ", mc.options.jumpKey.isPressed(), accent);
        int half = (w - 2) / 2;
        drawKey(ctx, mc, x, y + 3 * (cell + gap), half, "ЛКМ", mc.options.attackKey.isPressed(), accent);
        drawKey(ctx, mc, x + half + 2, y + 3 * (cell + gap), half, "ПКМ", mc.options.useKey.isPressed(), accent);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient mc, int x, int y, int w, String label, boolean pressed, int accent) {
        int h = 16;
        int bg = pressed ? accent : 0x940B0B14;
        int fg = pressed ? 0xFF0B0B14 : 0xFFFFFFFF;
        ctx.fill(x, y, x + w, y + h, bg);
        int tx = x + (w - mc.textRenderer.getWidth(label)) / 2;
        int ty = y + (h - mc.textRenderer.fontHeight) / 2;
        ctx.drawText(mc.textRenderer, label, tx, ty, fg, true);
    }

    private static void renderCps(DrawContext ctx, RaneConfig cfg, MinecraftClient mc) {
        long now = System.currentTimeMillis();
        String text = "ЛКМ: " + countCps(leftClicks, now) + " · ПКМ: " + countCps(rightClicks, now);
        List<Line> lines = new ArrayList<>();
        lines.add(new Line(text, 0xFFFFFFFF));
        drawPanel(ctx, mc, cfg.cpsX, cfg.cpsY, lines, cfg.accentColor);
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
