package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// małe menu pod prawym Shiftem
public class RightShiftConfigMenu extends Screen {
    private static final int BLUE = 0xFF1E90FF;

    public RightShiftConfigMenu() { super(Text.literal("FaronClient")); }

    private int bx() { return width / 2 - 70; }
    private int by() { return height / 2 + 14; }

    private boolean over(double mx, double my) {
        return mx >= bx() && mx < bx() + 140 && my >= by() && my < by() + 26;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int cx = width / 2, cy = height / 2;
        // logo: błyskawica moda
        c.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured,
                net.minecraft.util.Identifier.of("pvpmod", "icon.png"), cx - 22, cy - 62, 0, 0, 44, 44, 44, 44);
        var m = c.getMatrices();
        m.push();
        m.translate(cx, cy - 10, 0);
        m.scale(1.8f, 1.8f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "FARON CLIENT", 0, 0, 0xFFFFFFFF);
        m.pop();
        int color = over(mx, my) ? 0xFF55B4FF : BLUE;
        c.fill(bx() + 3, by(), bx() + 137, by() + 26, color);
        c.fill(bx(), by() + 3, bx() + 3, by() + 23, color);
        c.fill(bx() + 137, by() + 3, bx() + 140, by() + 23, color);
        c.fill(bx() + 1, by() + 1, bx() + 3, by() + 25, color);
        c.fill(bx() + 137, by() + 1, bx() + 139, by() + 25, color);
        c.drawCenteredTextWithShadow(textRenderer, Lang.t("Konfiguracja"), cx, by() + 9, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && over(mx, my)) client.setScreen(new MenuScreen());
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
