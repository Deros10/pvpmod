package pl.pajakmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] NAMES = {"Obrys pajęczyn", "Bez cząsteczek bloków", "Licznik FPS", "Koordynaty", "Klawisze WASD"};
    private static final int W = 300, H = 210;
    private int x, y;

    public MenuScreen() { super(Text.literal("PajakMod")); }

    @Override
    protected void init() { x = (width - W) / 2; y = (height - H) / 2; }

    private boolean get(int i) {
        var d = Config.data;
        return switch (i) { case 0 -> d.web; case 1 -> d.noParticles; case 2 -> d.fps; case 3 -> d.coords; default -> d.keys; };
    }
    private void toggle(int i) {
        var d = Config.data;
        switch (i) {
            case 0 -> d.web = !d.web;
            case 1 -> d.noParticles = !d.noParticles;
            case 2 -> d.fps = !d.fps;
            case 3 -> d.coords = !d.coords;
            default -> d.keys = !d.keys;
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int a = Config.accent();
        c.fill(0, 0, width, height, 0x80000000);
        c.fill(x - 1, y - 1, x + W + 1, y + H + 1, a);
        c.fill(x, y, x + W, y + H, 0xF0121218);
        c.fillGradient(x, y, x + W, y + 24, a, 0xFF121218);
        c.drawTextWithShadow(textRenderer, "PajakMod", x + 10, y + 8, 0xFFFFFFFF);

        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + 30 + i * 22;
            boolean hover = inside(mx, my, x + 8, ry, 180, 19);
            c.fill(x + 8, ry, x + 188, ry + 19, hover ? 0xFF2A2A36 : 0xFF1C1C25);
            c.drawTextWithShadow(textRenderer, NAMES[i], x + 14, ry + 6, 0xFFE8E8F0);
            int sx = x + 162;
            c.fill(sx, ry + 5, sx + 20, ry + 14, get(i) ? a : 0xFF55555F);
            int knob = get(i) ? sx + 11 : sx + 1;
            c.fill(knob, ry + 6, knob + 8, ry + 13, 0xFFFFFFFF);
        }
        for (int i = 0; i < Config.THEMES.length; i++) {
            int ry = y + 30 + i * 18;
            c.fill(x + 198, ry, x + 292, ry + 16, Config.data.theme == i ? a : 0xFF1C1C25);
            c.drawCenteredTextWithShadow(textRenderer, Config.THEMES[i], x + 245, ry + 4, 0xFFFFFFFF);
        }
        if (Config.data.theme == 5) {
            int[] v = {Config.data.r, Config.data.g, Config.data.b};
            int[] col = {0xFFE05050, 0xFF50D060, 0xFF5080F0};
            for (int i = 0; i < 3; i++) {
                int ry = y + 148 + i * 16;
                c.fill(x + 8, ry, x + 263, ry + 10, 0xFF1C1C25);
                c.fill(x + 8, ry, x + 8 + v[i], ry + 10, col[i]);
                c.drawTextWithShadow(textRenderer, String.valueOf(v[i]), x + 270, ry + 1, 0xFFFFFFFF);
            }
        }
        c.drawCenteredTextWithShadow(textRenderer, "ESC = zapisz i zamknij", x + W / 2, y + H - 11, 0xFF888899);
    }

    private static boolean inside(double mx, double my, int bx, int by, int w, int h) {
        return mx >= bx && mx < bx + w && my >= by && my < by + h;
    }

    private boolean slide(double mx, double my) {
        if (Config.data.theme != 5) return false;
        for (int i = 0; i < 3; i++) {
            if (!inside(mx, my, x + 4, y + 148 + i * 16, 264, 11)) continue;
            int v = Math.max(0, Math.min(255, (int) mx - x - 8));
            if (i == 0) Config.data.r = v; else if (i == 1) Config.data.g = v; else Config.data.b = v;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (int i = 0; i < NAMES.length; i++)
            if (inside(mx, my, x + 8, y + 30 + i * 22, 180, 19)) { toggle(i); return true; }
        for (int i = 0; i < Config.THEMES.length; i++)
            if (inside(mx, my, x + 198, y + 30 + i * 18, 94, 16)) { Config.data.theme = i; return true; }
        return slide(mx, my);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        return button == 0 && slide(mx, my);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
