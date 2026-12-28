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
        add("Małe", 6, 185, 48, () -> preset(2, 80));
        add("Średnie", 57, 185, 48, () -> preset(3, 100));
        add("Duże", 108, 185, 48, () -> preset(4, 130));
    }

    private void slide(int i, String name, int min, int max, int value, java.util.function.IntConsumer set) {
        ScaleScreen screen = this;
        addDrawableChild(new SliderWidget(6, 46 + i * 22, 150, 20, Text.literal(Lang.t(name) + ": " + value), (value - min) / (double) (max - min)) {
            private int now() { return min + (int) Math.round(this.value * (max - min)); }

            @Override
            public void renderWidget(DrawContext c, int mx, int my, float delta) {
                int knob = getX() + (int) (this.value * (getWidth() - 6));
                c.fill(getX(), getY() + 1, getX() + getWidth(), getY() + 19, 0xFF1C1832);
                c.fill(getX(), getY() + 1, knob, getY() + 19, 0x90000000 | Config.accent() & 0xFFFFFF);
                c.fill(knob, getY() + 1, knob + 6, getY() + 19, 0xFFFFFFFF);
                c.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + getWidth() / 2, getY() + 6, 0xFFFFFFFF);
            }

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

    private void preset(int gui, int text) {
        var d = Config.data;
        d.guiSplit = true;
        d.guiHud = gui;
        d.guiMenu = gui;
        d.titleScale = d.actionScale = text;
        d.bossScale = Math.min(150, text);
    }

    // płaski przycisk w kolorze motywu
    private class Flat extends ClickableWidget {
        private final Runnable click;

        Flat(int x, int y, int w, Text text, Runnable click) {
            super(x, y, w, 20, text);
            this.click = click;
        }

        @Override
        public void onClick(double mx, double my) { click.run(); }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            c.fill(getX(), getY() + 1, getX() + getWidth(), getY() + 19, isHovered() ? Config.accent() : 0xFF2C2648);
            c.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + getWidth() / 2, getY() + 6, 0xFFFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b) { }
    }

    private void add(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(new Flat(x, y, w, Text.literal(Lang.t(text)), () -> {
            click.run();
            Config.save();
            Scale.apply(this);
            clearAndInit();
        }));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        var d = Config.data;
        c.fillGradient(2, 2, 162, 212, 0xF0241650, 0xF00C0A18);
        c.drawBorder(2, 2, 160, 210, Config.accent());
        c.fill(10, 38, 154, 39, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, "FaronBoost", 81, 26, 0xFFB0B0C8);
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
