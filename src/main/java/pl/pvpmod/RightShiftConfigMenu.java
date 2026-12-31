package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

// menu pod prawym Shiftem: tylko logo i przycisk Konfiguracja
public class RightShiftConfigMenu extends Screen {
    private float hover;

    public RightShiftConfigMenu() { super(Text.literal("FaronBoost")); }

    private int bw() { return 164; }
    private int bh() { return 28; }
    private int bx() { return width / 2 - bw() / 2; }
    private int by() { return height / 2 + 24; }

    private boolean over(double mx, double my) {
        return mx >= bx() && mx < bx() + bw() && my >= by() && my < by() + bh();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 550.0);

        // Delikatna poświata na środku ekranu
        c.fill(0, 0, width, height, 0x70050814);
        c.fillGradient(width / 2 - 150, height / 2 - 105, width / 2 + 150, height / 2 + 105,
                ((int) (24 + pulse * 18) << 24) | rgb, 0x00000000);

        // Karta pod logo i przyciskiem
        int cw = 216, ch = 136;
        int cx = width / 2 - cw / 2;
        int cy = height / 2 - 66;
        for (int i = 5; i >= 1; i--) c.fill(cx - i, cy - i + 2, cx + cw + i, cy + ch + i + 2, ((8 * (6 - i)) << 24));
        c.fillGradient(cx, cy, cx + cw, cy + ch, 0xE60B1224, 0xF2060A14);
        c.drawBorder(cx, cy, cw, ch, (0x99 << 24) | rgb);
        c.fillGradient(cx + 1, cy + 1, cx + cw - 1, cy + 3, accent, (0x20 << 24) | rgb);

        // Logo z poświatą
        int logo = 46;
        int lx = width / 2 - logo / 2;
        int ly = cy + 12;
        c.fill(lx - 3, ly - 3, lx + logo + 3, ly + logo + 3, ((int) (28 + pulse * 24) << 24) | rgb);
        c.drawBorder(lx - 1, ly - 1, logo + 2, logo + 2, accent);
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                lx, ly, 0, 0, logo, logo, logo, logo);

        // Napis nad przyciskiem
        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, cy + 65, 0);
        m.scale(1.35f, 1.35f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FARONBOOST", 0, 0, 0xFFFFFFFF);
        m.pop();

        // Przycisk Konfiguracja
        boolean isOver = over(mx, my);
        hover += ((isOver ? 1f : 0f) - hover) * 0.35f;

        int x = bx(), y = by(), w = bw(), h = bh();
        int topBg = isOver ? 0xF422396B : 0xE0142240;
        c.fillGradient(x, y, x + w, y + h, topBg, 0xEC090E1B);
        c.drawBorder(x, y, w, h, ((int) (0x85 + hover * 0x7A) << 24) | rgb);
        c.fill(x + 1, y + 1, x + 4, y + h - 1, accent);
        c.fill(x + w - 4, y + 1, x + w - 1, y + h - 1, accent);

        String label = (isOver ? "▸  " : "") + Lang.t("Konfiguracja");
        c.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && over(mx, my)) {
            if (Config.data.sound) {
                client.getSoundManager().play(
                        net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            }
            client.setScreen(new MenuScreen());
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == 344) { close(); return true; }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
