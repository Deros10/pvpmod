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
    private float smoothMx, smoothMy;

    public FaronTitleScreen() { super(Text.literal("FaronClient")); }

    @Override
    protected void init() {
        int btnW = 228;
        int x = width / 2 - btnW / 2;
        int y = height / 2 - 14;
        addBtn(x, y, btnW, 24, "Tryb wieloosobowy", true, () -> client.setScreen(new MultiplayerScreen(this)));
        addBtn(x, y + 30, btnW, 24, "Gra jednoosobowa", false, () -> client.setScreen(new SelectWorldScreen(this)));
        addBtn(x, y + 60, btnW, 24, "Ustawienia MC", false, () -> client.setScreen(new OptionsScreen(this, client.options)));
        addBtn(x, y + 90, btnW, 22, "Wyjdź z gry", false, client::scheduleStop);
    }

    private void addBtn(int x, int y, int w, int h, String label, boolean primary, Runnable action) {
        addDrawableChild(new FancyButton(x, y, w, h, label, primary, action));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();

        // Płynny ruch pod myszkę (paralaksa)
        float targetX = (mx - width / 2f) / Math.max(1f, width / 2f);
        float targetY = (my - height / 2f) / Math.max(1f, height / 2f);
        smoothMx += (targetX - smoothMx) * 0.08f;
        smoothMy += (targetY - smoothMy) * 0.08f;
        int pxShift = (int) (smoothMx * 10);
        int pyShift = (int) (smoothMy * 8);

        // 1. Tło: głęboki granat + poświata w kolorze motywu
        c.fillGradient(0, 0, width, height, 0xFF070B18, 0xFF020308);
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 700.0);
        int auraAlpha = (int) (26 + pulse * 18);
        c.fillGradient(width / 2 - 220 + pxShift, height / 2 - 150 + pyShift,
                width / 2 + 220 + pxShift, height / 2 + 150 + pyShift,
                (auraAlpha << 24) | rgb, 0x00000000);

        // 2. Subtelna siatka + gwiazdy/iskry
        for (int gx = (pxShift % 32 + 32) % 32; gx < width; gx += 32) {
            c.fill(gx, 25, gx + 1, height, 0x0CFFFFFF);
        }
        for (int gy = 25 + (pyShift % 32 + 32) % 32; gy < height; gy += 32) {
            c.fill(0, gy, width, gy + 1, 0x0CFFFFFF);
        }
        long t = ms / 40;
        for (int i = 0; i < 95; i++) {
            int sx = (i * 157 + pxShift * (1 + i % 3)) % Math.max(1, width);
            if (sx < 0) sx += width;
            int sy = (int) ((i * 89 + t / (1 + i % 3) + pyShift) % Math.max(1, height));
            if (sy < 26) sy += height - 26;
            int alpha = (i % 5 == 0) ? 0xC0 : 0x55;
            int sz = (i % 8 == 0) ? 2 : 1;
            c.fill(sx, sy, sx + sz, sy + sz, (alpha << 24) | rgb);
        }

        // 3. Górny pasek stanu
        c.fill(0, 0, width, 24, 0xE0070B16);
        c.fillGradient(0, 24, width / 2, 25, 0x00000000, accent);
        c.fillGradient(width / 2, 24, width, 25, accent, 0x00000000);
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"), 10, 4, 0, 0, 16, 16, 16, 16);
        c.drawTextWithShadow(textRenderer, "FARONCLIENT", 31, 8, accent);
        c.drawTextWithShadow(textRenderer, "1.21.4", 39 + textRenderer.getWidth("FARONCLIENT"), 8, 0xFF8DA2C8);
        String clock = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss"));
        c.drawCenteredTextWithShadow(textRenderer, clock, width / 2, 8, 0xFFF2F6FF);
        c.drawTextWithShadow(textRenderer, "Fabric  •  FaronBoost", width - textRenderer.getWidth("Fabric  •  FaronBoost") - 10, 8, 0xFF7D93BA);

        // 4. Szklana karta główna
        int cw = 268, ch = 258;
        int cx = width / 2 - cw / 2 + pxShift / 3;
        int cy = height / 2 - ch / 2 + 6 + pyShift / 3;

        for (int i = 6; i >= 1; i--) {
            c.fill(cx - i, cy - i + 3, cx + cw + i, cy + ch + i + 3, ((8 * (7 - i)) << 24));
        }
        c.fillGradient(cx, cy, cx + cw, cy + ch, 0xD80C1329, 0xE8070B18);
        c.drawBorder(cx, cy, cw, ch, (0x85 << 24) | rgb);
        c.fillGradient(cx + 1, cy + 1, cx + cw - 1, cy + 3, accent, (0x20 << 24) | rgb);

        // Logo + tytuł
        int logoSize = 30;
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                cx + cw / 2 - logoSize / 2, cy + 13, 0, 0, logoSize, logoSize, logoSize, logoSize);

        var m = c.getMatrices();
        m.push();
        m.translate(cx + cw / 2f, cy + 50, 0);
        m.scale(2.15f, 2.15f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "FARONCLIENT", 0, 0, 0xFFFFFFFF);
        m.pop();

        c.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4  •  PvP & FPS Edition", cx + cw / 2, cy + 75, 0xFF9FB2D6);
        c.fillGradient(cx + 28, cy + 89, cx + cw / 2, cy + 90, 0x00000000, (0x80 << 24) | rgb);
        c.fillGradient(cx + cw / 2, cy + 89, cx + cw - 28, cy + 90, (0x80 << 24) | rgb, 0x00000000);

        // Stopka w karcie
        c.drawTextWithShadow(textRenderer, "Prawy Shift", cx + cw / 2 - textRenderer.getWidth("Prawy Shift") - 26, cy + ch - 18, accent);
        c.drawTextWithShadow(textRenderer, "w grze: menu moda", cx + cw / 2 - 22, cy + ch - 18, 0xFF889BC0);

        // 5. Render przycisków
        for (var child : children()) {
            ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
        }
    }

    private static class FancyButton extends net.minecraft.client.gui.widget.ClickableWidget {
        private final String label;
        private final boolean primary;
        private final Runnable action;
        private float hoverAnim;

        FancyButton(int x, int y, int w, int h, String label, boolean primary, Runnable action) {
            super(x, y, w, h, Text.literal(label));
            this.label = label;
            this.primary = primary;
            this.action = action;
        }

        @Override
        public void onClick(double mx, double my) {
            if (Config.data.sound) {
                net.minecraft.client.MinecraftClient.getInstance().getSoundManager().play(
                        net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            }
            action.run();
        }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            hoverAnim += ((isHovered() ? 1f : 0f) - hoverAnim) * 0.2f;
            int accent = Config.accent();
            int rgb = accent & 0xFFFFFF;
            var tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;

            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int baseBg = primary ? 0xCC162444 : 0xB811182B;
            int hoverBg = 0xE61D2E56;
            int bg = hoverAnim > 0.5f ? hoverBg : baseBg;

            c.fillGradient(x, y, x + w, y + h, bg, 0xE00A0F1D);
            int borderAlpha = (int) (0x55 + hoverAnim * 0xAA);
            c.drawBorder(x, y, w, h, (borderAlpha << 24) | rgb);

            if (hoverAnim > 0.05f || primary) {
                int barW = (int) (3 + hoverAnim * 2);
                c.fill(x, y + 1, x + barW, y + h - 1, accent);
            }

            String text = (isHovered() ? "▸  " : "") + Lang.t(label);
            int textColor = isHovered() ? 0xFFFFFFFF : (primary ? 0xFFEAF2FF : 0xFFD3DDF0);
            c.drawCenteredTextWithShadow(tr, text, x + w / 2, y + (h - 8) / 2 + 1, textColor);
        }

        @Override
        protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b) { }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
