package ru.ranevisuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class RaneConfigScreen extends Screen {
    private static final int COL_W = 118;
    private static final int COL_GAP = 8;
    private static final int W = COL_W * 2 + COL_GAP;
    private static final int[] COLORS = {0xFF00E5FF, 0xFF9D4DFF, 0xFFFF3D8A, 0xFF3DFF7A, 0xFFFFC93D};
    private static final String[] COLOR_NAMES = {"бирюзовый", "фиолетовый", "розовый", "зелёный", "янтарный"};
    private static final String[] POS_NAMES = {"Главная панель", "Кейстроки", "CPS"};

    private final RaneConfig cfg = RaneConfig.get();

    public RaneConfigScreen() {
        super(Text.literal("Rane Visuals · настройки"));
    }

    private ButtonWidget btn(String label, int x, int y, int w, int h, ButtonWidget.PressAction action) {
        return ButtonWidget.builder(Text.literal(label), action).dimensions(x, y, w, h).build();
    }

    @Override
    protected void init() {
        int x = (this.width - W) / 2;
        int y = 34;
        int rowH = 22;
        int x2 = x + COL_W + COL_GAP;
        int row = 0;

        addDrawableChild(btn(t("HUD-панель", cfg.hudEnabled), x, y + rowH * row, COL_W, 20, b -> toggle(c -> c.hudEnabled = !c.hudEnabled)));
        addDrawableChild(btn(t("FPS", cfg.showFps), x2, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showFps = !c.showFps)));
        row++;
        addDrawableChild(btn(t("Координаты", cfg.showCoords), x, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showCoords = !c.showCoords)));
        addDrawableChild(btn(t("Направление", cfg.showDirection), x2, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showDirection = !c.showDirection)));
        row++;
        addDrawableChild(btn(t("Сервер и пинг", cfg.showServer), x, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showServer = !c.showServer)));
        addDrawableChild(btn(t("Часы", cfg.showClock), x2, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showClock = !c.showClock)));
        row++;
        addDrawableChild(btn(t("HP и броня", cfg.showHealth), x, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showHealth = !c.showHealth)));
        addDrawableChild(btn(t("Кейстроки", cfg.showKeystrokes), x2, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showKeystrokes = !c.showKeystrokes)));
        row++;
        addDrawableChild(btn(t("CPS", cfg.showCps), x, y + rowH * row, COL_W, 20, b -> toggle(c -> c.showCps = !c.showCps)));
        row++;

        addDrawableChild(btn("Позиция: " + POS_NAMES[clampPos()], x, y + rowH * row, COL_W, 20, b -> {
            cfg.activePos = (cfg.activePos + 1) % 3;
            cfg.save();
            MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
        }));
        int ax = x2 + 8;
        addDrawableChild(btn("◀", ax, y + rowH * row, 24, 20, b -> move(-12, 0)));
        addDrawableChild(btn("▶", ax + 26, y + rowH * row, 24, 20, b -> move(12, 0)));
        addDrawableChild(btn("▲", ax + 52, y + rowH * row, 24, 20, b -> move(0, -12)));
        addDrawableChild(btn("▼", ax + 78, y + rowH * row, 24, 20, b -> move(0, 12)));
        row++;

        addDrawableChild(btn("Цвет: " + colorName(), x, y + rowH * row, COL_W, 20, b -> {
            int idx = colorIndex();
            cfg.accentColor = COLORS[(idx + 1) % COLORS.length];
            cfg.save();
            MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
        }));
        addDrawableChild(btn("Сбросить позицию", x2, y + rowH * row, COL_W, 20, b -> {
            resetPos();
            cfg.save();
            MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
        }));
        row++;

        addDrawableChild(btn("Готово", x, y + rowH * row, W, 20, b -> {
            cfg.save();
            close();
        }));
    }

    private int clampPos() {
        return Math.max(0, Math.min(2, cfg.activePos));
    }

    private String t(String name, boolean on) {
        return name + " · " + (on ? "вкл" : "выкл");
    }

    private int colorIndex() {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == cfg.accentColor) {
                return i;
            }
        }
        return 0;
    }

    private String colorName() {
        return COLOR_NAMES[colorIndex()];
    }

    private void toggle(Consumer<RaneConfig> setter) {
        setter.accept(cfg);
        cfg.save();
        MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
    }

    private void move(int dx, int dy) {
        switch (clampPos()) {
            case 1 -> {
                cfg.keysX = Math.max(0, cfg.keysX + dx);
                cfg.keysY = Math.max(0, cfg.keysY + dy);
            }
            case 2 -> {
                cfg.cpsX = Math.max(0, cfg.cpsX + dx);
                cfg.cpsY = Math.max(0, cfg.cpsY + dy);
            }
            default -> {
                cfg.x = Math.max(0, cfg.x + dx);
                cfg.y = Math.max(0, cfg.y + dy);
            }
        }
        cfg.save();
        MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
    }

    private void resetPos() {
        switch (clampPos()) {
            case 1 -> {
                cfg.keysX = 8;
                cfg.keysY = 90;
            }
            case 2 -> {
                cfg.cpsX = 8;
                cfg.cpsY = 150;
            }
            default -> {
                cfg.x = 8;
                cfg.y = 8;
            }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFF00E5FF);
    }
}
