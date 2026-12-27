package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ScaleScreen extends Screen {
    public ScaleScreen() { super(Text.literal("GUI")); }

    @Override
    protected void init() {
        var d = Config.data;
        add(d.guiSplit ? "Osobna skala: TAK" : "Osobna skala: NIE", 6, 22, 150, () -> d.guiSplit = !d.guiSplit);
        row(0, () -> d.guiHud = Math.max(1, d.guiHud - 1), () -> d.guiHud = Math.min(6, d.guiHud + 1));
        row(1, () -> d.guiMenu = Math.max(1, d.guiMenu - 1), () -> d.guiMenu = Math.min(6, d.guiMenu + 1));
        row(2, () -> d.titleScale = Math.max(30, d.titleScale - 10), () -> d.titleScale = Math.min(200, d.titleScale + 10));
        row(3, () -> d.actionScale = Math.max(50, d.actionScale - 10), () -> d.actionScale = Math.min(200, d.actionScale + 10));
        row(4, () -> d.bossScale = Math.max(50, d.bossScale - 10), () -> d.bossScale = Math.min(150, d.bossScale + 10));
        add("Domyślne", 6, 160, 72, () -> { d.guiSplit = false; d.guiHud = 2; d.guiMenu = 3; d.titleScale = 100; d.actionScale = 100; d.bossScale = 100; });
        add("Gotowe", 84, 160, 72, this::close);
    }

    private void row(int i, Runnable less, Runnable more) {
        add("-", 6, 46 + i * 22, 20, less);
        add("+", 136, 46 + i * 22, 20, more);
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
        for (var child : children()) ((ButtonWidget) child).render(c, mx, my, delta);
        String[] rows = {"HUD: " + d.guiHud, "Menu: " + d.guiMenu, "Title: " + d.titleScale + "%",
                Lang.t("Pasek: ") + d.actionScale + "%", "Boss: " + d.bossScale + "%"};
        for (int i = 0; i < rows.length; i++) c.drawCenteredTextWithShadow(textRenderer, rows[i], 81, 52 + i * 22, 0xFFFFFFFF);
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
