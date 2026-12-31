package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla;
    private final List<Btn> buttons = new ArrayList<>();
    private final long opened = System.currentTimeMillis();

    // przycisk z płynnym podświetleniem
    static class Btn {
        int x, y, w, h;
        final String text;
        final boolean main;
        final Runnable click;
        float glow;

        Btn(String text, int x, int y, int w, int h, boolean main, Runnable click) {
            this.text = text; this.x = x; this.y = y; this.w = w; this.h = h; this.main = main; this.click = click;
        }

        boolean over(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }

        void draw(DrawContext c, net.minecraft.client.font.TextRenderer font, int mx, int my) {
            glow += ((over(mx, my) ? 1f : 0f) - glow) * 0.2f;
            int g = (int) (glow * 3);
            for (int i = 4; i > 0; i--)
                round(c, x - i - g, y - i, w + (i + g) * 2, h + i * 2, ((int) (glow * 22) << 24) | 0x38BDF8);
            round(c, x - g, y, w + g * 2, h, mix(main ? 0xFF38BDF8 : 0xFF1E4E8C, 0xFF7DD3FC, glow));
            round(c, x - g + 1, y + 1, w + g * 2 - 2, h - 2, mix(main ? 0xFF1D5FD1 : 0xFF0B1A36, main ? 0xFF2F7BF0 : 0xFF163764, glow));
            c.fill(x - g + 4, y + 2, x + w + g - 4, y + 3, 0x30FFFFFF);
            c.drawCenteredTextWithShadow(font, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        }
    }

    public FaronTitleScreen() { super(Text.literal("FaronClient")); }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) {
            int x = a >>> s & 255, y = b >>> s & 255;
            out |= (int) (x + (y - x) * t) << s;
        }
        return out;
    }

    static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        c.fill(x, y + 3, x + w, y + h - 3, color);
        c.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        c.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    // pełne (nieprzezroczyste) tło: zorza, gwiazdy i spadające gwiazdy
    static void background(DrawContext c, int w, int h) {
        double t = (System.currentTimeMillis() % 3_600_000L) / 1000.0;
        c.fillGradient(0, 0, w, h, 0xFF050B22, 0xFF0A2350);
        int[] colors = {0x2563EB, 0x06B6D4, 0x6366F1};
        for (int band = 0; band < 3; band++) {
            for (int x = 0; x < w; x += 3) {
                int y = (int) (h * (0.24 + band * 0.17) + Math.sin(x * 0.012 + t * 0.6 + band * 2) * h * 0.08
                        + Math.sin(x * 0.031 - t * 0.9 + band) * h * 0.035);
                int tall = (int) (h * (0.15 + 0.05 * Math.sin(x * 0.02 + t + band)));
                c.fillGradient(x, y - tall / 3, x + 3, y, colors[band], 0x55000000 | colors[band]);
                c.fillGradient(x, y, x + 3, y + tall, 0x55000000 | colors[band], colors[band]);
            }
        }
        for (int i = 0; i < 110; i++) {
            int x = (int) ((i * 197L + 31) % Math.max(1, w)), y = (int) ((i * 113L + i * i * 7L) % Math.max(1, h));
            int a = (int) (70 + 150 * Math.abs(Math.sin(t * (0.6 + i % 5 * 0.25) + i)));
            int size = i % 17 == 0 ? 2 : 1;
            c.fill(x, y, x + size, y + size, a << 24 | 0xCFE8FF);
        }
        for (int k = 0; k < 2; k++) {
            double p = (t * 0.45 + k * 0.5) % 1.0;
            int sx = (int) (w * (0.15 + k * 0.45) + p * w * 0.35), sy = (int) (h * 0.05 + p * h * 0.3);
            for (int i = 0; i < 22; i++)
                c.fill(sx - i * 2, sy - i, sx - i * 2 + 2, sy - i + 1, (int) ((22 - i) * 9 * (1 - p)) << 24 | 0xBAE6FD);
        }
    }

    // logo z pulsującą poświatą i napis z falą kolorów
    static void logo(DrawContext c, net.minecraft.client.font.TextRenderer font, int cx, int top, String name) {
        double t = System.currentTimeMillis() % 100_000L / 1000.0;
        int bob = (int) Math.round(Math.sin(t * 1.6) * 3);
        for (int i = 9; i > 0; i--) {
            int r = 22 + i * 3 + (int) (Math.sin(t * 2) * 2);
            round(c, cx - r, top + 22 + bob - r, r * 2, r * 2, 0x0C38BDF8);
        }
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"), cx - 22, top + bob, 0, 0, 44, 44, 44, 44);
        var m = c.getMatrices();
        m.push();
        m.translate(cx, top + 54, 0);
        m.scale(2.4f, 2.4f, 1);
        int x = -font.getWidth(name) / 2;
        for (int i = 0; i < name.length(); i++) {
            String letter = name.substring(i, i + 1);
            float wave = (float) (0.5 + 0.5 * Math.sin(t * 3 - i * 0.55));
            c.drawTextWithShadow(font, letter, x, 0, mix(0xFFFFFFFF, 0xFF38BDF8, wave));
            x += font.getWidth(letter);
        }
        m.pop();
    }

    @Override
    protected void init() {
        buttons.clear();
        int cx = width / 2, cy = height / 2;
        buttons.add(new Btn("Tryb jednoosobowy", cx - 126, cy - 8, 122, 24, false, () -> client.setScreen(new SelectWorldScreen(this))));
        buttons.add(new Btn("Tryb wieloosobowy", cx + 4, cy - 8, 122, 24, false, () -> client.setScreen(new MultiplayerScreen(this))));
        buttons.add(new Btn("Ustawienia", cx - 126, cy + 22, 122, 24, false, () -> client.setScreen(new OptionsScreen(this, client.options))));
        buttons.add(new Btn("Wyjdź z gry", cx + 4, cy + 22, 122, 24, false, client::scheduleStop));
        buttons.add(new Btn("Konfiguracja", cx - 126, cy + 54, 252, 30, true, () -> client.setScreen(new MenuScreen())));
        buttons.add(new Btn("Zwykłe menu", width - 90, height - 24, 82, 18, false, () -> { vanilla = true; client.setScreen(new TitleScreen()); }));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        background(c, width, height);
        int cx = width / 2, cy = height / 2;
        logo(c, textRenderer, cx, cy - 106, "FARON CLIENT");
        c.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4  •  Fabric", cx, cy - 26, 0xFF93C5FD);
        // przyciski wjeżdżają od dołu przy otwarciu
        float left = Math.max(0, 1 - (System.currentTimeMillis() - opened) / 450f);
        for (int i = 0; i < buttons.size(); i++) {
            Btn b = buttons.get(i);
            var m = c.getMatrices();
            m.push();
            m.translate(0, left * left * (30 + i * 12), 0);
            b.draw(c, textRenderer, mx, my);
            m.pop();
        }
        c.drawTextWithShadow(textRenderer, "Prawy Shift w grze: menu moda", 8, height - 14, 0xFF64A8E8);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        for (Btn b : buttons) {
            if (!b.over(mx, my)) continue;
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            b.click.run();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
