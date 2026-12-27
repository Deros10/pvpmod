package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    private final int i;
    private DrawContext last;

    public HudEditScreen(int i) { super(Text.literal("HUD")); this.i = i; }

    @Override
    protected void init() {
        var d = Config.data;
        int cx = width / 2, cy = height / 2;
        addDrawableChild(new net.minecraft.client.gui.widget.SliderWidget(cx - 100, cy + 22, 200, 20,
                Text.literal(Lang.t("Wielkość %") + ": " + d.esize[i]), (d.esize[i] - 40) / 210.0) {
            @Override
            protected void updateMessage() { setMessage(Text.literal(Lang.t("Wielkość %") + ": " + d.esize[i])); }

            @Override
            protected void applyValue() { d.esize[i] = 40 + (int) Math.round(value * 210); }
        });
        button(d.noBg[i] ? "Tło: NIE" : "Tło: TAK", cx - 100, cy + 46, 98, () -> d.noBg[i] = !d.noBg[i]);
        button(d.noShadow[i] ? "Cień: NIE" : "Cień: TAK", cx + 2, cy + 46, 98, () -> d.noShadow[i] = !d.noShadow[i]);
        button("Domyślne", cx - 100, cy + 70, 98, () -> { d.ex[i] = -1; d.ey[i] = -1; d.esize[i] = 100; d.noBg[i] = false; d.noShadow[i] = false; });
        button("Gotowe", cx + 2, cy + 70, 98, this::close);
    }

    private void button(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(net.minecraft.client.gui.widget.ButtonWidget.builder(Text.literal(Lang.t(text)), b -> {
            click.run();
            if (client.currentScreen == this) clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        last = c;
        Elements.draw(c, client, i);
        var d = Config.data;
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Przeciągnij element myszką w dowolne miejsce"), width / 2, height / 2 + 6, 0xFFFFFFFF);
        for (var child : children()) ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
    }

    private void move(double mx, double my) {
        if (last == null) return;
        int[] b = Elements.box(last, client, i);
        Config.data.ex[i] = Math.max(0, Math.min(width - b[2], (int) mx - b[2] / 2));
        Config.data.ey[i] = Math.max(0, Math.min(height - b[3], (int) my - b[3] / 2));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0) move(mx, my);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (getFocused() != null && isDragging()) return super.mouseDragged(mx, my, button, dx, dy);
        if (button == 0) move(mx, my);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean r = super.mouseReleased(mx, my, button);
        setFocused(null);
        return r;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Config.data.esize[i] = Math.max(40, Math.min(250, Config.data.esize[i] + (vertical > 0 ? 10 : -10)));
        clearAndInit();
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
