package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// Custom HUD: wszystkie elementy w jednym edytorze
public class HudScreen extends Screen {
    private static final String[] NAMES = {"Godzina", "Dzień", "Muzyka", "CPS", "Totemy", "Efekty", "WASD", "Zbroja", "FPS/XYZ"};
    private int selected = -1, grabX, grabY;
    private DrawContext last;

    public HudScreen() { super(Text.literal("Custom HUD")); }

    private boolean on(int i) {
        var d = Config.data;
        return i < 6 ? Elements.on(i) : i == 6 ? d.keys : i == 7 ? d.armor : d.fps || d.coords || d.facing || d.ping;
    }

    private void toggle(int i) {
        var d = Config.data;
        boolean v = !on(i);
        switch (i) {
            case 0 -> d.clock = v;
            case 1 -> d.day = v;
            case 2 -> d.music = v;
            case 3 -> d.cps = v;
            case 4 -> d.totems = v;
            case 5 -> d.effects = v;
            case 6 -> d.keys = v;
            case 7 -> d.armor = v;
            default -> { d.fps = v; d.coords = v; d.facing = v; d.ping = v; }
        }
    }

    // {x, y, szerokość, wysokość}
    private int[] box(int i) {
        var d = Config.data;
        if (i < 6) return Elements.box(last, client, i);
        if (i == 6) {
            int w = 58 * d.keysScale / 100, h = 38 * d.keysScale / 100;
            return d.keysX < 0 ? new int[]{2, PvPMod.infoHeight, w, h}
                    : new int[]{Math.min(d.keysX, width - w), Math.min(d.keysY, height - h), w, h};
        }
        if (i == 7) {
            int w = PvPMod.armorWidth(), h = PvPMod.armorHeight();
            return d.armorX < 0 ? new int[]{width / 2 + 95, height - h, w, h}
                    : new int[]{Math.min(d.armorX, width - w), Math.min(d.armorY, height - h), w, h};
        }
        int w = 90 * d.hudScale / 100;
        return new int[]{(d.hudRight ? width - w : 0) + d.infoX, d.infoY, w, Math.max(20, PvPMod.infoHeight - d.infoY)};
    }

    private void place(int i, int x, int y) {
        var d = Config.data;
        int[] b = box(i);
        x = Math.max(0, Math.min(width - b[2], x));
        y = Math.max(0, Math.min(height - b[3], y));
        // przyciąganie do środka
        if (Math.abs(x + b[2] / 2 - width / 2) < 5) x = width / 2 - b[2] / 2;
        if (i < 6) { d.ex[i] = x; d.ey[i] = y; }
        else if (i == 6) { d.keysX = x; d.keysY = y; }
        else if (i == 7) { d.armorX = x; d.armorY = y; }
        else { d.infoX = d.hudRight ? x - (width - b[2]) : x; d.infoY = y; }
    }

    private void resize(int i, int step) {
        var d = Config.data;
        if (i < 6) d.esize[i] = clamp(d.esize[i] + step);
        else if (i == 6) d.keysScale = clamp(d.keysScale + step);
        else if (i == 7) d.armorScale = clamp(d.armorScale + step);
        else d.hudScale = clamp(d.hudScale + step);
    }

    private static int clamp(int v) { return Math.max(50, Math.min(200, v)); }

    private void reset() {
        var d = Config.data;
        for (int i = 0; i < 6; i++) { d.ex[i] = -1; d.ey[i] = -1; d.esize[i] = 100; }
        d.keysX = d.keysY = d.armorX = d.armorY = -1;
        d.keysScale = d.armorScale = d.hudScale = 100;
        d.infoX = d.infoY = 0;
    }

    private int buttonX(int i) { return width / 2 - 162 + i % 5 * 65; }
    private int buttonY(int i) { return height / 2 - 4 + i / 5 * 18; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        last = c;
        for (int i = 0; i < NAMES.length; i++) {
            if (!on(i)) continue;
            int[] b = box(i);
            c.drawBorder(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, i == selected ? Config.accent() : 0x80FFFFFF);
            if (i == selected) c.drawTextWithShadow(textRenderer, NAMES[i], b[0], b[1] > 12 ? b[1] - 11 : b[1] + b[3] + 3, Config.accent());
        }
        c.fill(width / 2 - 170, height / 2 - 34, width / 2 + 170, height / 2 + 56, 0xD016161C);
        c.drawBorder(width / 2 - 170, height / 2 - 34, 340, 90, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Układ ekranu"), width / 2, height / 2 - 28, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Przeciągaj elementy, kółko myszy zmienia rozmiar"), width / 2, height / 2 - 16, 0xFFB0B0C0);
        for (int i = 0; i < 10; i++) {
            String label = i < 9 ? NAMES[i] : "Reset";
            c.fill(buttonX(i), buttonY(i), buttonX(i) + 63, buttonY(i) + 16, i < 9 && on(i) ? Config.accent() : 0xFF33333F);
            c.drawCenteredTextWithShadow(textRenderer, label, buttonX(i) + 31, buttonY(i) + 4, 0xFFFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("ESC = zapisz i wróć"), width / 2, height / 2 + 42, 0xFF808090);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = 0; i < 10; i++)
            if (mx >= buttonX(i) && mx < buttonX(i) + 63 && my >= buttonY(i) && my < buttonY(i) + 16) {
                if (i < 9) toggle(i); else reset();
                return true;
            }
        selected = -1;
        if (last == null) return true;
        for (int i = NAMES.length - 1; i >= 0; i--) {
            int[] b = box(i);
            if (on(i) && mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                selected = i;
                grabX = (int) mx - b[0];
                grabY = (int) my - b[1];
                break;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (selected >= 0) place(selected, (int) mx - grabX, (int) my - grabY);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (selected >= 0) resize(selected, vertical > 0 ? 10 : -10);
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
