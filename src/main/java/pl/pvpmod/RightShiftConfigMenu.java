package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

// menu pod prawym Shiftem: szklana karta, podgląd sprzętu i szybkie akcje
public class RightShiftConfigMenu extends Screen {
    private float hoverCfg, hoverHud, hoverClose;

    public RightShiftConfigMenu() { super(Text.literal("FaronBoost")); }

    private int cw() { return 244; }
    private int ch() { return 188; }
    private int cx() { return width / 2 - cw() / 2; }
    private int cy() { return height / 2 - ch() / 2; }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int cfgX() { return cx() + 18; }
    private int cfgY() { return cy() + 102; }
    private int btnW() { return cw() - 36; }

    private int hudX() { return cx() + 18; }
    private int hudY() { return cy() + 128; }

    private int closeX() { return cx() + 18; }
    private int closeY() { return cy() + 152; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int accent = Config.accent();
        int rgb = accent & 0xFFFFFF;
        long ms = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(ms / 600.0);

        // Delikatne przyciemnienie i poświata za kartą
        c.fill(0, 0, width, height, 0x88040710);
        c.fillGradient(width / 2 - 190, height / 2 - 130, width / 2 + 190, height / 2 + 130,
                ((int) (20 + pulse * 14) << 24) | rgb, 0x00000000);

        int x = cx(), y = cy(), w = cw(), h = ch();

        // Cień i karta
        for (int i = 5; i >= 1; i--) c.fill(x - i, y - i + 2, x + w + i, y + h + i + 2, ((8 * (6 - i)) << 24));
        c.fillGradient(x, y, x + w, y + h, 0xEE0B1224, 0xF4060A14);
        c.drawBorder(x, y, w, h, (0xA0 << 24) | rgb);
        c.fillGradient(x + 1, y + 1, x + w - 1, y + 4, accent, (0x20 << 24) | rgb);

        // Logo + nazwa
        int logo = 32;
        c.drawTexture(RenderLayer::getGuiTextured, Identifier.of("pvpmod", "icon.png"),
                width / 2 - logo / 2, y + 12, 0, 0, logo, logo, logo, logo);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, y + 49, 0);
        m.scale(1.65f, 1.65f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FARONBOOST", 0, 0, 0xFFFFFFFF);
        m.pop();

        // Podsumowanie sprzętu (RAM / CPU / GPU)
        var rt = Runtime.getRuntime();
        long ramGb = Math.max(1, Math.round((rt.maxMemory() >> 20) / 1024.0));
        int cores = rt.availableProcessors();
        String gpuRaw = String.valueOf(GL11.glGetString(GL11.GL_RENDERER));
        String gpuShort = textRenderer.trimToWidth(gpuRaw.replace("ANGLE (", "").replace(")", ""), w - 28);

        c.fill(x + 14, y + 70, x + w - 14, y + 95, 0x90121C33);
        c.drawBorder(x + 14, y + 70, w - 28, 25, (0x45 << 24) | rgb);
        c.drawCenteredTextWithShadow(textRenderer, "CPU: " + cores + "w  •  RAM: ~" + ramGb + " GB", width / 2, y + 74, accent);
        c.drawCenteredTextWithShadow(textRenderer, gpuShort, width / 2, y + 85, 0xFFB8C8E8);

        // Przycisk 1: Konfiguracja
        boolean oCfg = inside(mx, my, cfgX(), cfgY(), btnW(), 22);
        hoverCfg += ((oCfg ? 1f : 0f) - hoverCfg) * 0.35f;
        drawActionBtn(c, cfgX(), cfgY(), btnW(), 22, Lang.t("Konfiguracja"), true, hoverCfg, accent, rgb);

        // Przycisk 2: Układ HUD
        boolean oHud = inside(mx, my, hudX(), hudY(), btnW(), 20);
        hoverHud += ((oHud ? 1f : 0f) - hoverHud) * 0.35f;
        drawActionBtn(c, hudX(), hudY(), btnW(), 20, Lang.t("Układ ekranu"), false, hoverHud, accent, rgb);

        // Przycisk 3: Zamknij
        boolean oClose = inside(mx, my, closeX(), closeY(), btnW(), 18);
        hoverClose += ((oClose ? 1f : 0f) - hoverClose) * 0.35f;
        drawActionBtn(c, closeX(), closeY(), btnW(), 18, Lang.t("Zamknij"), false, hoverClose, accent, rgb);
    }

    private void drawActionBtn(DrawContext c, int x, int y, int w, int h, String label,
                               boolean primary, float hover, int accent, int rgb) {
        int bgTop = hover > 0.45f ? 0xF01E325E : (primary ? 0xDC162647 : 0xC8111A2E);
        c.fillGradient(x, y, x + w, y + h, bgTop, 0xE8090E1B);
        c.drawBorder(x, y, w, h, ((int) (0x65 + hover * 0x95) << 24) | rgb);
        if (primary || hover > 0.08f) {
            c.fill(x, y + 1, x + (primary ? 4 : 3), y + h - 1, accent);
        }
        String txt = (hover > 0.45f ? "▸  " : "") + label;
        c.drawCenteredTextWithShadow(textRenderer, txt, x + w / 2, y + (h - 8) / 2 + 1,
                hover > 0.45f ? 0xFFFFFFFF : (primary ? 0xFFEAF3FF : 0xFFD0DDF2));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return true;
        if (inside(mx, my, cfgX(), cfgY(), btnW(), 22)) {
            playClick();
            client.setScreen(new MenuScreen());
        } else if (inside(mx, my, hudX(), hudY(), btnW(), 20)) {
            playClick();
            client.setScreen(new HudScreen());
        } else if (inside(mx, my, closeX(), closeY(), btnW(), 18)) {
            playClick();
            close();
        }
        return true;
    }

    private void playClick() {
        if (Config.data.sound) {
            client.getSoundManager().play(
                    net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == 344) { close(); return true; }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
