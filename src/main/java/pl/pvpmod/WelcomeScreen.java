package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class WelcomeScreen extends Screen {
    private static final float DURATION_MS = 6500f;
    private long activeTimeMs;
    private long lastFrameMs = System.currentTimeMillis();
    private boolean openedMain;

    public WelcomeScreen() {
        super(Text.literal("FaronBoost"));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        long dt = Math.min(200L, Math.max(0L, now - lastFrameMs));
        lastFrameMs = now;

        // Liczymy czas tylko gdy okno jest aktywne (Alt+Tab nie psuje animacji)
        if (client == null || client.isWindowFocused()) {
            activeTimeMs += dt;
        }

        float progress = Math.min(1f, activeTimeMs / DURATION_MS);
        float pop = Math.min(1f, activeTimeMs / 900f);
        float ease = 1f - (1f - pop) * (1f - pop) * (1f - pop);

        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;

        // Tło + poświata
        c.fillGradient(0, 0, width, height, 0xFF060B19, 0xFF020309);
        int glowAlpha = (int) (22 + ease * 22);
        c.fillGradient(width / 2 - 260, height / 2 - 150, width / 2 + 260, height / 2 + 150,
                (glowAlpha << 24) | rgb, 0x00000000);

        // Delikatna siatka + cząsteczki
        for (int gx = 0; gx < width; gx += 36) c.fill(gx, 0, gx + 1, height, 0x09FFFFFF);
        for (int gy = 0; gy < height; gy += 36) c.fill(0, gy, width, gy + 1, 0x09FFFFFF);

        long t = activeTimeMs / 40;
        for (int i = 0; i < 70; i++) {
            int px = (i * 137 + (int) (t * (1 + i % 3))) % Math.max(1, width);
            int py = (i * 71 + (int) (Math.sin(t / 24.0 + i) * 10)) % Math.max(1, height);
            c.fill(px, py, px + 2, py + 2, (0x50 << 24) | rgb);
        }

        int cy = height / 2 - (int) ((1f - ease) * 24);

        // Karta powitalna
        int cw = Math.min(360, width - 24);
        int ch = 196;
        int cx = width / 2 - cw / 2;
        int cyCard = cy - 92;
        c.fillGradient(cx, cyCard, cx + cw, cyCard + ch, 0xDC0B1226, 0xEC070B17);
        c.drawBorder(cx, cyCard, cw, ch, (0x88 << 24) | rgb);
        c.fillGradient(cx + 1, cyCard + 1, cx + cw - 1, cyCard + 4, accent, (0x20 << 24) | rgb);

        // Logo i nazwa
        int iconSize = 36;
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                width / 2 - iconSize / 2, cyCard + 12, 0, 0, iconSize, iconSize, iconSize, iconSize);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, cyCard + 53, 0);
        float scale = 1.95f + ease * 0.35f;
        m.scale(scale, scale, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FaronBoost", 0, 0, accent);
        m.pop();

        c.drawCenteredTextWithShadow(textRenderer,
                "Witaj w modzie FaronBoost", width / 2, cyCard + 79, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer,
                "Przygotujemy pełną optymalizację pod twój sprzęt!", width / 2, cyCard + 93, 0xFFC7D8F5);
        c.drawCenteredTextWithShadow(textRenderer,
                "RAM  •  CPU  •  FPS  •  HUD  •  PvP w jednym miejscu", width / 2, cyCard + 107, 0xFF8AA2CE);

        // Pasek postępu
        int bw = cw - 36;
        int bx = width / 2 - bw / 2;
        int by = cyCard + 128;
        c.fill(bx, by, bx + bw, by + 9, 0xFF12192B);
        c.drawBorder(bx, by, bw, 9, (0x80 << 24) | rgb);
        int fillW = (int) ((bw - 2) * progress);
        if (fillW > 0) c.fill(bx + 1, by + 1, bx + 1 + fillW, by + 8, accent);

        String stage = progress < 0.33f ? "Analiza pamięci RAM i wątków CPU..."
                : progress < 0.72f ? "Strojenie renderowania, cząsteczek i HUD..."
                : "Wszystko gotowe — za chwilę otworzy się menu.";
        c.drawCenteredTextWithShadow(textRenderer, stage, width / 2, by + 16, 0xFF9FB4DC);
        c.drawCenteredTextWithShadow(textRenderer, "Kliknij lub naciśnij dowolny klawisz, aby pominąć", width / 2, cyCard + ch - 16, 0xFF6B7F9F);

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
