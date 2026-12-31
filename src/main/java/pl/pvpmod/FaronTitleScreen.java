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

    public FaronTitleScreen() { super(Text.literal("FaronBoost")); }

    @Override
    protected void init() {
        int btnW = 248;
        int x = width / 2 - btnW / 2;
        int y = height / 2 - 12;
        addBtn(x, y, btnW, 27, "Tryb wieloosobowy", true, () -> client.setScreen(new MultiplayerScreen(this)));
        addBtn(x, y + 33, btnW, 27, "Gra jednoosobowa", false, () -> client.setScreen(new SelectWorldScreen(this)));
        addBtn(x, y + 66, btnW, 26, "Ustawienia MC", false, () -> client.setScreen(new OptionsScreen(this, client.options)));
        addBtn(x, y + 98, btnW, 23, "Wyjdź z gry", false, client::scheduleStop);
    }

    private void addBtn(int x, int y, int w, int h, String label, boolean primary, Runnable action) {
        addDrawableChild(new FancyButton(x, y, w, h, label, primary, action));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();

        float targetX = (mx - width / 2f) / Math.max(1f, width / 2f);
        float targetY = (my - height / 2f) / Math.max(1f, height / 2f);
        smoothMx += (targetX - smoothMx) * 0.25f;
        smoothMy += (targetY - smoothMy) * 0.25f;
        int pxShift = (int) (smoothMx * 14);
        int pyShift = (int) (smoothMy * 10);

        // 1. Głębokie tło + zorzowe fale światła
        c.fillGradient(0, 0, width, height, 0xFF050916, 0xFF010207);
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 650.0);
        for (int wv = 0; wv < 3; wv++) {
            int wy = height / 4 + wv * height / 5 + (int) (Math.sin(ms / (1200.0 + wv * 350.0) + wv) * 28) + pyShift / 2;
            c.fillGradient(0, wy, width, wy + 44, 0x00000000, ((16 + wv * 5) << 24) | rgb);
            c.fillGradient(0, wy + 44, width, wy + 88, ((16 + wv * 5) << 24) | rgb, 0x00000000);
        }

        // 2. Siatka i cząsteczki
        for (int gx = (pxShift % 36 + 36) % 36; gx < width; gx += 36) c.fill(gx, 25, gx + 1, height, 0x0BFFFFFF);
        for (int gy = 25 + (pyShift % 36 + 36) % 36; gy < height; gy += 36) c.fill(0, gy, width, gy + 1, 0x0BFFFFFF);

        long t = ms / 36;
        for (int i = 0; i < 110; i++) {
            int sx = (i * 157 + pxShift * (1 + i % 3)) % Math.max(1, width);
            if (sx < 0) sx += width;
            int sy = (int) ((i * 89 + t / (1 + i % 3) + pyShift) % Math.max(1, height));
            if (sy < 26) sy += height - 26;
            int alpha = (i % 5 == 0) ? 0xD8 : 0x58;
            int sz = (i % 9 == 0) ? 2 : 1;
            c.fill(sx, sy, sx + sz, sy + sz, (alpha << 24) | rgb);
        }

        // 3. Górny pasek stanu
        c.fill(0, 0, width, 24, 0xEC060A15);
        c.fillGradient(0, 24, width / 2, 25, 0x00000000, accent);
        c.fillGradient(width / 2, 24, width, 25, accent, 0x00000000);
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"), 10, 4, 0, 0, 16, 16, 16, 16);
        c.drawTextWithShadow(textRenderer, "FaronBoost", 31, 8, accent);
        c.drawTextWithShadow(textRenderer, "1.21.4", 39 + textRenderer.getWidth("FaronBoost"), 8, 0xFF93A8CE);
        String clock = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss"));
        c.drawCenteredTextWithShadow(textRenderer, clock, width / 2, 8, 0xFFF6F9FF);
        c.drawTextWithShadow(textRenderer, "Fabric  •  Boost", width - textRenderer.getWidth("Fabric  •  Boost") - 10, 8, 0xFF849BC4);

        // 4. Karta główna z podwójną ramką i poświatą
        int cw = 290, ch = 286;
        int cx = width / 2 - cw / 2 + pxShift / 4;
        int cy = height / 2 - ch / 2 + 8 + pyShift / 4;

        c.fillGradient(cx - 42, cy - 26, cx + cw + 42, cy + ch + 26, ((int) (18 + pulse * 14) << 24) | rgb, 0x00000000);
        for (int i = 7; i >= 1; i--) c.fill(cx - i, cy - i + 3, cx + cw + i, cy + ch + i + 3, ((9 * (8 - i)) << 24));
        c.fillGradient(cx, cy, cx + cw, cy + ch, 0xE60B1228, 0xF2060A16);
        c.drawBorder(cx, cy, cw, ch, ((int) (0x90 + pulse * 0x40) << 24) | rgb);
        c.drawBorder(cx + 3, cy + 3, cw - 6, ch - 6, 0x26FFFFFF);
        c.fillGradient(cx + 1, cy + 1, cx + cw - 1, cy + 4, accent, (0x20 << 24) | rgb);

        int logoSize = 34;
        int lx = cx + cw / 2 - logoSize / 2;
        int ly = cy + 13;
        c.fill(lx - 2, ly - 2, lx + logoSize + 2, ly + logoSize + 2, ((int) (30 + pulse * 24) << 24) | rgb);
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                lx, ly, 0, 0, logoSize, logoSize, logoSize, logoSize);

        var m = c.getMatrices();
        m.push();
        m.translate(cx + cw / 2f, cy + 54, 0);
        m.scale(2.25f, 2.25f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FaronBoost", 0, 0, 0xFFFFFFFF);
        m.pop();

        c.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4  •  RAM • CPU • PvP", cx + cw / 2, cy + 80, 0xFFA7BBE0);

        var rt = Runtime.getRuntime();
        long ramGb = Math.max(1, Math.round((rt.maxMemory() >> 20) / 1024.0));
        int cores = rt.availableProcessors();
        c.drawCenteredTextWithShadow(textRenderer, "CPU: " + cores + " wątków   •   RAM: ~" + ramGb + " GB", cx + cw / 2, cy + 94, accent);

        c.fillGradient(cx + 26, cy + 108, cx + cw / 2, cy + 109, 0x00000000, (0x99 << 24) | rgb);
        c.fillGradient(cx + cw / 2, cy + 108, cx + cw - 26, cy + 109, (0x99 << 24) | rgb, 0x00000000);

        // Stopka
        c.drawTextWithShadow(textRenderer, "Prawy Shift", cx + cw / 2 - textRenderer.getWidth("Prawy Shift") - 26, cy + ch - 18, accent);
        c.drawTextWithShadow(textRenderer, "w grze: menu moda", cx + cw / 2 - 22, cy + ch - 18, 0xFF92A7CC);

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
            hoverAnim += ((isHovered() ? 1f : 0f) - hoverAnim) * 0.35f;
            int accent = Config.accent();
            int rgb = accent & 0xFFFFFF;
            var tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;

            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int baseBg = primary ? 0xDC17284E : 0xC610192E;
            int hoverBg = 0xF4223769;
            int bg = hoverAnim > 0.45f ? hoverBg : baseBg;

            c.fillGradient(x, y, x + w, y + h, bg, 0xEA080D1B);
            int borderAlpha = (int) (0x66 + hoverAnim * 0x99);
            c.drawBorder(x, y, w, h, (borderAlpha << 24) | rgb);

            if (hoverAnim > 0.05f || primary) {
                int barW = (int) (3 + hoverAnim * 2);
                c.fill(x, y + 1, x + barW, y + h - 1, accent);
            }

            String text = (isHovered() ? "▸  " : "") + Lang.t(label);
            int textColor = isHovered() ? 0xFFFFFFFF : (primary ? 0xFFF0F6FF : 0xFFD9E4F7);
            c.drawCenteredTextWithShadow(tr, text, x + w / 2, y + (h - 8) / 2 + 1, textColor);
        }

        @Override
        protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b) { }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
