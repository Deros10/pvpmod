package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    private final int i;
    private DrawContext last;

    public HudEditScreen(int i) { super(Text.literal("HUD")); this.i = i; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        last = c;
        Elements.draw(c, client, i);
        var d = Config.data;
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Przeciągnij, aby przesunąć. Kółko myszy zmienia wielkość."), width / 2, height / 2 - 20, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, d.esize[i] + "%", width / 2, height / 2 - 6, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Prawy przycisk = domyślnie, ESC = wróć"), width / 2, height / 2 + 8, 0xFFB0B0B0);
    }

    private void move(double mx, double my) {
        if (last == null) return;
        int[] b = Elements.box(last, client, i);
        Config.data.ex[i] = Math.max(0, Math.min(width - b[2], (int) mx - b[2] / 2));
        Config.data.ey[i] = Math.max(0, Math.min(height - b[3], (int) my - b[3] / 2));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1) { Config.data.ex[i] = -1; Config.data.ey[i] = -1; Config.data.esize[i] = 100; }
        else move(mx, my);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0) move(mx, my);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Config.data.esize[i] = Math.max(50, Math.min(250, Config.data.esize[i] + (vertical > 0 ? 10 : -10)));
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
