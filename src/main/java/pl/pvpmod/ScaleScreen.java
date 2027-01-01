package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// Skala interfejsu: suwaki na dole, podgląd na żywo wyżej
public class ScaleScreen extends Screen {
    private final int[] old;

    public ScaleScreen() {
        super(Text.literal("Skala"));
        var d = Config.data;
        old = new int[]{d.tabScale, d.titleScale, d.sbScale, d.sbY, d.guiHud, d.guiMenu, d.guiSplit ? 1 : 0};
    }

    @Override
    protected void init() {
        var d = Config.data;
        int l = width / 2 - 154, r = width / 2 + 4, y = height - 92;
        addDrawableChild(new Ui.Slider(l, y, 150, "Lista graczy %", d.tabScale, 50, 200, v -> d.tabScale = v));
        addDrawableChild(new Ui.Slider(r, y, 150, "Tytuł %", d.titleScale, 30, 200, v -> d.titleScale = v));
        addDrawableChild(new Ui.Slider(l, y + 22, 150, "Tabela wyników %", d.sbScale, 50, 200, v -> d.sbScale = v));
        addDrawableChild(new Ui.Slider(r, y + 22, 150, "Tabela góra/dół", d.sbY, -100, 100, v -> d.sbY = v));
        addDrawableChild(new Ui.Slider(l, y + 44, 150, "Skala HUD", d.guiHud, 1, 6, v -> { d.guiHud = v; d.guiSplit = true; }));
        addDrawableChild(new Ui.Slider(r, y + 44, 150, "Skala menu", d.guiMenu, 1, 6, v -> { d.guiMenu = v; d.guiSplit = true; }));
        addDrawableChild(new Ui.Button(l, y + 66, 98, "Domyślne", () -> {
            d.tabScale = d.titleScale = d.sbScale = 100; d.sbY = 0; d.guiSplit = false; d.guiHud = 2; d.guiMenu = 3;
            clearAndInit();
        }));
        addDrawableChild(new Ui.Button(l + 105, y + 66, 98, "Zapisz", () -> { Config.save(); leave(); }));
        addDrawableChild(new Ui.Button(l + 210, y + 66, 98, "Anuluj", this::close));
    }

    private void leave() { client.setScreen(new MenuScreen()); }

    @Override
    public void close() {
        var d = Config.data;
        d.tabScale = old[0]; d.titleScale = old[1]; d.sbScale = old[2]; d.sbY = old[3];
        d.guiHud = old[4]; d.guiMenu = old[5]; d.guiSplit = old[6] == 1;
        leave();
    }

    private void text(DrawContext c, String s, float x, float y, float scale, int color) {
        var m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1);
        c.drawCenteredTextWithShadow(textRenderer, s, 0, 0, color);
        m.pop();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        var d = Config.data;
        c.fill(0, 0, width, height, 0xC0060C1C);
        var m = c.getMatrices();
        float tab = d.tabScale / 100f;
        m.push();
        m.translate(width / 2f, 6, 0);
        m.scale(tab, tab, 1);
        c.fill(-55, -2, 55, 32, 0xA0000000);
        c.drawCenteredTextWithShadow(textRenderer, "Nagłówek", 0, 1, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, "Gracz709  ▂▄▆", 0, 11, 0xFF55FF55);
        c.drawCenteredTextWithShadow(textRenderer, "Stopka", 0, 21, 0xFFFFFFFF);
        m.pop();
        float t = d.titleScale / 100f, mid = Math.min(height / 2f - 20, height - 150);
        text(c, "Przykładowy tytuł", width / 2f, mid, 3 * t, 0xFFFFFFFF);
        text(c, "Przykładowy podtytuł", width / 2f, mid + 30 * t, 1.5f * t, 0xFFDDDDDD);
        float sb = d.sbScale / 100f;
        m.push();
        m.translate(width - 2, height / 2f - 30 - d.sbY, 0);
        m.scale(sb, sb, 1);
        c.fill(-92, 0, 0, 34, 0x90000000);
        c.drawCenteredTextWithShadow(textRenderer, "Tabela wyników", -46, 2, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "Gracz1", -89, 13, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "10", -15, 13, 0xFFFF5555);
        c.drawTextWithShadow(textRenderer, "Gracz2", -89, 23, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "7", -9, 23, 0xFFFF5555);
        m.pop();
        Ui.panel(c, width / 2 - 162, height - 98, 324, 94);
        for (var child : children()) ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
