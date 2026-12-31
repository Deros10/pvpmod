package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

// menu pod prawym Shiftem: samo logo i ładny napis Konfiguracja
public class RightShiftConfigMenu extends Screen {
    private float hover;

    public RightShiftConfigMenu() { super(Text.literal("FaronBoost")); }

    private int bw() { return 188; }
    private int bh() { return 30; }
    private int bx() { return width / 2 - bw() / 2; }
    private int by() { return height / 2 + 18; }

    private boolean over(double mx, double my) {
        return mx >= bx() && mx < bx() + bw() && my >= by() && my < by() + bh();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 520.0);

        // Samo logo (bez ramki i kwadratu)
        int logo = 52;
        int lx = width / 2 - logo / 2;
        int ly = height / 2 - 48;
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                lx, ly, 0, 0, logo, logo, logo, logo);

        // Przycisk / napis Konfiguracja
        boolean isOver = over(mx, my);
        hover += ((isOver ? 1f : 0f) - hover) * 0.35f;

        int x = bx(), y = by(), w = bw(), h = bh();
        int glowAlpha = (int) ((isOver ? 55 : 22) + pulse * 18);
        c.fillGradient(x - 16, y - 6, x + w + 16, y + h + 6, (glowAlpha << 24) | rgb, 0x00000000);

        int lineW = (int) (w * (0.45f + hover * 0.55f));
        int lineX = width / 2 - lineW / 2;
        c.fillGradient(lineX, y + h - 2, width / 2, y + h - 1, 0x00000000, accent);
        c.fillGradient(width / 2, y + h - 2, lineX + lineW, y + h - 1, accent, 0x00000000);

        var m = c.getMatrices();
        m.push();
        float scale = 1.35f + hover * 0.1f;
        m.translate(width / 2f, y + 8, 0);
        m.scale(scale, scale, 1f);
        String label = (isOver ? "▸ " : "") + Lang.t("Konfiguracja");
        c.drawCenteredTextWithShadow(textRenderer, label, 0, 0, isOver ? 0xFFFFFFFF : accent);
        m.pop();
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
