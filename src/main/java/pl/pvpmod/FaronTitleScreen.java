package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla;

    public FaronTitleScreen() { super(Text.literal("FaronClient")); }

    @Override
    protected void init() {
        int cardW = 248;
        int x = width / 2 - cardW / 2 + 14;
        int w = cardW - 28;
        int y = height / 2 - 22;
        addDrawableChild(new Ui.Button(x, y, w, "Tryb wieloosobowy", () -> client.setScreen(new MultiplayerScreen(this))));
        addDrawableChild(new Ui.Button(x, y + 26, w, "Gra jednoosobowa", () -> client.setScreen(new SelectWorldScreen(this))));
        addDrawableChild(new Ui.Button(x, y + 52, w, "Ustawienia MC", () -> client.setScreen(new OptionsScreen(this, client.options))));
        addDrawableChild(new Ui.Button(x, y + 78, w, "Wyjdź z gry", client::scheduleStop));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 650.0);

        // 1. Głębokie tło + delikatny glow pod kartą
        c.fillGradient(0, 0, width, height, 0xFF070C1A, 0xFF020409);
        int glowW = 360, glowH = 260;
        int glowAlpha = (int) (24 + pulse * 18);
        c.fillGradient(width / 2 - glowW / 2, height / 2 - glowH / 2,
                width / 2 + glowW / 2, height / 2 + glowH / 2,
                (glowAlpha << 24) | rgb, 0x00000000);

        // 2. Animowane cząsteczki i poziome pasy światła
        long t = ms / 45;
        for (int i = 0; i < 90; i++) {
            int px = (i * 151 + (int) (Math.sin(t / 30.0 + i) * 8)) % Math.max(1, width);
            int py = (int) ((i * 83 + t / (1 + i % 3)) % Math.max(1, height));
            int size = (i % 6 == 0) ? 2 : 1;
            int a = (i % 4 == 0) ? 0xA0 : 0x55;
            c.fill(px, py, px + size, py + size, (a << 24) | rgb);
        }
        for (int k = 0; k < 3; k++) {
            int ly = (int) ((t * (1 + k) + k * 140) % Math.max(1, height));
            c.fillGradient(0, ly, width, ly + 1, 0x00000000, (0x28 << 24) | rgb);
        }

        // 3. Górny pasek stanu
        c.fill(0, 0, width, 24, 0xD8080D1B);
        c.fill(0, 24, width, 25, accent);
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"), 8, 4, 0, 0, 16, 16, 16, 16);
        c.drawTextWithShadow(textRenderer, "FARONCLIENT", 28, 8, accent);
        c.drawTextWithShadow(textRenderer, "1.21.4", 36 + textRenderer.getWidth("FARONCLIENT"), 8, 0xFF8899BB);
        String clock = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss"));
        c.drawCenteredTextWithShadow(textRenderer, clock, width / 2, 8, 0xFFE8F0FF);
        c.drawTextWithShadow(textRenderer, "Fabric", width - textRenderer.getWidth("Fabric") - 10, 8, 0xFF7B93B8);

        // 4. Główna karta menu
        int cw = 248, ch = 228;
        int cx = width / 2 - cw / 2;
        int cy = height / 2 - ch / 2 + 4;

        // miękki cień karty
        for (int i = 5; i >= 1; i--) {
            int sa = (10 * (6 - i)) << 24;
            c.fill(cx - i, cy - i + 2, cx + cw + i, cy + ch + i + 2, sa);
        }
        c.fill(cx, cy, cx + cw, cy + ch, 0xE80A1022);
        c.drawBorder(cx, cy, cw, ch, (0x90 << 24) | rgb);
        // akcentowy pasek na górze karty
        c.fillGradient(cx + 1, cy + 1, cx + cw - 1, cy + 4, accent, (0x30 << 24) | rgb);

        // Logo + napis FARONCLIENT
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                width / 2 - 14, cy + 12, 0, 0, 28, 28, 28, 28);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, cy + 45, 0);
        m.scale(2.15f, 2.15f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "FARONCLIENT", 0, 0, accent);
        m.pop();

        c.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4  •  FaronBoost", width / 2, cy + 70, 0xFF9EB0D0);
        c.fill(cx + 24, cy + 83, cx + cw - 24, cy + 84, (0x45 << 24) | rgb);

        // Stopka w karcie
        c.drawCenteredTextWithShadow(textRenderer, "Prawy Shift w grze: menu moda", width / 2, cy + ch - 18, 0xFF7D90B5);

        // 5. Przyciski z delikatną ramką aktywnego motywu
        for (var child : children()) {
            var w = (net.minecraft.client.gui.widget.ClickableWidget) child;
            w.render(c, mx, my, delta);
            if (w.isHovered()) {
                c.drawBorder(w.getX(), w.getY(), w.getWidth(), w.getHeight(), accent);
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
