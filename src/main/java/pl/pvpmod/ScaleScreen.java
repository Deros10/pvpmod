package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ScaleScreen extends Screen {
    public ScaleScreen() { super(Text.literal("GUI")); }

    @Override
    protected void init() {
        var d = Config.data;
        add(d.guiSplit ? "Osobna skala: TAK" : "Osobna skala: NIE", 6, 22, 150, () -> d.guiSplit = !d.guiSplit);
        slide(0, "HUD", 1, 6, d.guiHud, v -> d.guiHud = v);
        slide(1, "Menu", 1, 6, d.guiMenu, v -> d.guiMenu = v);
        slide(2, "Title %", 30, 200, d.titleScale, v -> d.titleScale = v);
        slide(3, "Pasek akcji %", 50, 200, d.actionScale, v -> d.actionScale = v);
        slide(4, "Boss %", 50, 150, d.bossScale, v -> d.bossScale = v);
        add("Domyślne", 6, 160, 72, () -> { d.guiSplit = false; d.guiHud = 2; d.guiMenu = 3; d.titleScale = 100; d.actionScale = 100; d.bossScale = 100; });
        add("Gotowe", 84, 160, 72, this::close);
    }

    private void slide(int i, String name, int min, int max, int value, java.util.function.IntConsumer set) {
        ScaleScreen screen = this;
        addDrawableChild(new SliderWidget(6, 46 + i * 22, 150, 20, Text.literal(Lang.t(name) + ": " + value), (value - min) / (double) (max - min)) {
            private int now() { return min + (int) Math.round(this.value * (max - min)); }

            @Override
            protected void updateMessage() { setMessage(Text.literal(Lang.t(name) + ": " + now())); }

            @Override
            protected void applyValue() { set.accept(now()); }

            // skala ekranu zmienia się po puszczeniu myszki, żeby suwak nie uciekał
            @Override
            public void onRelease(double mx, double my) {
                super.onRelease(mx, my);
                Config.save();
                Scale.apply(screen);
            }
        });
    }

    private void add(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.t(text)), b -> {
            click.run();
            Config.save();
            Scale.apply(this);
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        var d = Config.data;
        c.fill(2, 4, 160, 184, 0xD016161C);
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Rozmiar interfejsu"), 81, 10, Config.accent());
        for (var child : children()) ((ClickableWidget) child).render(c, mx, my, delta);
        // podgląd
        int cx = width / 2;
        sample(c, "Minecraft", cx, height / 2 - 30, 4f * d.titleScale / 100f);
        sample(c, Lang.t("Tak wygląda pasek akcji"), cx, height - 70, d.actionScale / 100f);
        sample(c, "Boss", cx, 6, d.bossScale / 100f);
        c.fill(cx - 91 * d.bossScale / 100, 20, cx + 91 * d.bossScale / 100, 20 + 5 * d.bossScale / 100, 0xFFD040A0);
        float k = Math.min(1f, (float) d.guiMenu / d.guiHud) * 0.6f;
        var m = c.getMatrices();
        m.push();
        m.translate(width - 176 * k - 6, height / 2f - 83 * k, 0);
        m.scale(k, k, 1);
        c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured,
                net.minecraft.util.Identifier.ofVanilla("textures/gui/container/inventory.png"), 0, 0, 0, 0, 176, 166, 256, 256);
        m.pop();
    }

    private void sample(DrawContext c, String text, int x, int y, float s) {
        var m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(s, s, 1);
        c.drawCenteredTextWithShadow(textRenderer, text, 0, 0, 0xFFFFFFFF);
        m.pop();
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public boolean shouldPause() { return false; }
}
