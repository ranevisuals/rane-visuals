package ru.ranevisuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class RaneConfigScreen extends Screen {
    private static final int W = 250;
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
        int y = 40;
        int s = 24;
        int i = 0;

        addDrawableChild(btn(t("HUD-панель", cfg.hudEnabled), x, y + s * i++, W, 20, b -> toggle(c -> c.hudEnabled = !c.hudEnabled)));
        addDrawableChild(btn(t("FPS", cfg.showFps), x, y + s * i++, W, 20, b -> toggle(c -> c.showFps = !c.showFps)));
        addDrawableChild(btn(t("Координаты", cfg.showCoords), x, y + s * i++, W, 20, b -> toggle(c -> c.showCoords = !c.showCoords)));
        addDrawableChild(btn(t("Направление", cfg.showDirection), x, y + s * i++, W, 20, b -> toggle(c -> c.showDirection = !c.showDirection)));
        addDrawableChild(btn(t("Сервер и пинг", cfg.showServer), x, y + s * i++, W, 20, b -> toggle(c -> c.showServer = !c.showServer)));

        int bx = x + 20;
        int by = y + s * i;
        addDrawableChild(btn("◀", bx, by, 45, 20, b -> move(-12, 0)));
        addDrawableChild(btn("▶", bx + 45, by, 45, 20, b -> move(12, 0)));
        addDrawableChild(btn("▲", bx + 90, by, 45, 20, b -> move(0, -12)));
        addDrawableChild(btn("▼", bx + 135, by, 45, 20, b -> move(0, 12)));
        i++;

        addDrawableChild(btn("Сбросить позицию", x, y + s * i, W, 20, b -> {
            cfg.x = 8;
            cfg.y = 8;
            cfg.save();
            MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
        }));
        i++;

        addDrawableChild(btn("Готово", x, y + s * i, W, 20, b -> {
            cfg.save();
            close();
        }));
    }

    private String t(String name, boolean on) {
        return name + " · " + (on ? "вкл" : "выкл");
    }

    private void toggle(Consumer<RaneConfig> setter) {
        setter.accept(cfg);
        cfg.save();
        MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
    }

    private void move(int dx, int dy) {
        cfg.x = Math.max(0, cfg.x + dx);
        cfg.y = Math.max(0, cfg.y + dy);
        cfg.save();
        MinecraftClient.getInstance().setScreen(new RaneConfigScreen());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFF00E5FF);
    }
}
