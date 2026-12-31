package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class WelcomeScreen extends Screen {
    private final long started = System.currentTimeMillis();
    private boolean openedMain;

    public WelcomeScreen() {
        super(Text.literal("FaronBoost"));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long elapsed = System.currentTimeMillis() - started;
        float progress = Math.min(1f, elapsed / 2600f);
        float pop = Math.min(1f, elapsed / 550f);
        float ease = 1f - (1f - pop) * (1f - pop) * (1f - pop);

        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;

        // Tło z poświatą
        c.fillGradient(0, 0, width, height, 0xFF060A16, 0xFF020308);
        int glowAlpha = (int) (20 + ease * 24);
        c.fillGradient(width / 2 - 240, height / 2 - 140, width / 2 + 240, height / 2 + 140,
                (glowAlpha << 24) | rgb, 0x00000000);

        // Animowane linie / cząsteczki
        long t = elapsed / 35;
        for (int i = 0; i < 65; i++) {
            int px = (i * 131 + (int) (t * (1 + i % 3))) % Math.max(1, width);
            int py = (i * 67 + (int) (Math.sin(t / 20.0 + i) * 12)) % Math.max(1, height);
            c.fill(px, py, px + 2, py + 2, (0x55 << 24) | rgb);
        }

        int cy = height / 2 - (int) ((1f - ease) * 28);

        // Ikona + tytuł
        int iconSize = 42;
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                width / 2 - iconSize / 2, cy - 76, 0, 0, iconSize, iconSize, iconSize, iconSize);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, cy - 22, 0);
        float scale = 2.0f + ease * 0.55f;
        m.scale(scale, scale, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FaronBoost", 0, 0, accent);
        m.pop();

        c.drawCenteredTextWithShadow(textRenderer,
                "Witaj w modzie FaronBoost", width / 2, cy + 12, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer,
                "Przygotujemy pełną optymalizację pod twój sprzęt: RAM, CPU i FPS!", width / 2, cy + 28, 0xFFB8C8E8);
        c.drawCenteredTextWithShadow(textRenderer,
                "Pełna optymalizacja pod RAM, CPU i wiele więcej — gotowy na PvP.", width / 2, cy + 44, 0xFF7D95C0);

        // Pasek postępu
        int bw = Math.min(280, width - 40);
        int bx = width / 2 - bw / 2;
        int by = cy + 68;
        c.fill(bx, by, bx + bw, by + 8, 0xFF141B2D);
        c.drawBorder(bx, by, bw, 8, (0x80 << 24) | rgb);
        int fillW = (int) ((bw - 2) * progress);
        if (fillW > 0) c.fill(bx + 1, by + 1, bx + 1 + fillW, by + 7, accent);

        String stage = progress < 0.35f ? "Sprawdzanie RAM i wątków CPU..."
                : progress < 0.75f ? "Strojenie HUD, cząsteczek i renderowania..."
                : "Gotowe! Uruchamianie menu FaronBoost...";
        c.drawCenteredTextWithShadow(textRenderer, stage, width / 2, by + 16, 0xFF9FB2D6);

        if (progress >= 1f && !openedMain && client != null) {
            openedMain = true;
            client.setScreen(new FaronTitleScreen());
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!openedMain && client != null) {
            openedMain = true;
            client.setScreen(new FaronTitleScreen());
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!openedMain && client != null) {
            openedMain = true;
            client.setScreen(new FaronTitleScreen());
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
