package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class RightShiftConfigMenu extends Screen {
    private final Screen parent;
    private static final int ACCENT = 0xFF38BDF8;
    private static final int PANEL_BG = 0xE6071326;

    public RightShiftConfigMenu(Screen parent) {
        super(Text.literal("Konfiguracja"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = 196;
        int x = (width - w) / 2;
        int y = (height - 118) / 2 + 28;

        addDrawableChild(new Ui.Button(x, y, w, "Konfiguracja (pełne GUI)", () -> {
            if (client != null) client.setScreen(new MenuScreen());
        }));

        addDrawableChild(new Ui.Button(x, y + 24, w,
                "Mod: " + (Config.data.enabled ? "WŁĄCZONY" : "WYŁĄCZONY"), () -> {
            Config.data.enabled = !Config.data.enabled;
            Config.save();
            clearAndInit();
        }));

        addDrawableChild(new Ui.Button(x, y + 48, w, "Zamknij", this::close));
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x88020611);

        int pw = 220;
        int ph = 118;
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        c.fill(px, py, px + pw, py + ph, PANEL_BG);
        c.drawBorder(px, py, pw, ph, 0xAA38BDF8);
        c.fill(px, py, px + pw, py + 2, ACCENT);

        c.drawCenteredTextWithShadow(textRenderer, "FARONCLIENT", width / 2, py + 9, ACCENT);
        c.drawCenteredTextWithShadow(textRenderer, "Szybkie menu • Prawy Shift", width / 2, py + 21, 0xFF93C5FD);

        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
