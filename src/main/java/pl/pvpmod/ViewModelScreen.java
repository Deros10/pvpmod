package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// mały panel z boku, żeby ręce było widać podczas ustawiania
public class ViewModelScreen extends Screen {
    public ViewModelScreen() { super(Text.literal("ViewModel")); }

    @Override
    protected void init() {
        var d = Config.data;
        row(0, "Lewo / prawo", d.vx, -100, 100, v -> d.vx = v);
        row(1, "Góra / dół", d.vy, -100, 100, v -> d.vy = v);
        row(2, "Bliżej / dalej", d.vz, -100, 100, v -> d.vz = v);
        row(3, "Rozmiar %", d.vsize, 30, 150, v -> d.vsize = v);
        row(4, "Obrót w bok", d.vrot, -180, 180, v -> d.vrot = v);
        row(5, "Pochylenie", d.vrx, -180, 180, v -> d.vrx = v);
        row(6, "Przechył", d.vrz, -180, 180, v -> d.vrz = v);
        addDrawableChild(new Ui.Button(12, 182, 70, "Domyślne", () -> set(0, 0, 100)));
        addDrawableChild(new Ui.Button(85, 182, 70, "Małe ręce", () -> set(0, 0, 65)));
        addDrawableChild(new Ui.Button(158, 182, 50, "Nisko", () -> set(0, -25, 85)));
        addDrawableChild(new Ui.Button(12, 205, 120, d.hideOff ? "Druga ręka: ukryta" : "Druga ręka: widać",
                () -> { d.hideOff = !d.hideOff; clearAndInit(); }));
        addDrawableChild(new Ui.Button(136, 205, 72, "Gotowe", this::close));
    }

    private void row(int i, String name, int value, int min, int max, java.util.function.IntConsumer set) {
        addDrawableChild(new Ui.Slider(12, 28 + i * 22, 196, name, value, min, max, set));
    }

    private void set(int x, int y, int size) {
        var d = Config.data;
        d.vx = x; d.vy = y; d.vsize = size; d.vz = d.vrot = d.vrx = d.vrz = 0;
        clearAndInit();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        Ui.panel(c, 4, 6, 212, 225);
        c.drawCenteredTextWithShadow(textRenderer, "ViewModel", 110, 14, Config.accent());
        for (var child : children()) ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
