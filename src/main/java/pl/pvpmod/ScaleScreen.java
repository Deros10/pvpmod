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
        int cx = width / 2, cy = height / 2;
        add(d.guiSplit ? "ON" : "OFF", cx - 40, cy - 46, 80, () -> d.guiSplit = !d.guiSplit);
        add("-", cx - 80, cy - 14, 20, () -> d.guiHud = Math.max(1, d.guiHud - 1));
        add("+", cx + 60, cy - 14, 20, () -> d.guiHud = Math.min(6, d.guiHud + 1));
        add("-", cx - 80, cy + 16, 20, () -> d.guiMenu = Math.max(1, d.guiMenu - 1));
        add("+", cx + 60, cy + 16, 20, () -> d.guiMenu = Math.min(6, d.guiMenu + 1));
        add("OK", cx - 40, cy + 46, 80, this::close);
    }

    private void add(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> {
            click.run();
            Config.save();
            Scale.apply(this);
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        for (var child : children()) ((ButtonWidget) child).render(c, mx, my, delta);
        var d = Config.data;
        c.drawCenteredTextWithShadow(textRenderer, "HUD: " + d.guiHud, width / 2, height / 2 - 8, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer, (d.english ? "Menus: " : "Menu: ") + d.guiMenu, width / 2, height / 2 + 22, 0xFFFFFFFF);
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public boolean shouldPause() { return false; }
}
