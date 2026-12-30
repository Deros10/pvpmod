package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class RightShiftConfigMenu extends Screen {
    private final Screen parent;
    private static final int BLUE_FILL = 0xFF0EA5E9;
    private static final int BLUE_HOVER = 0xFF38BDF8;
    private static final int BLUE_BORDER = 0xFF7DD3FC;
    private static final Identifier ICON = Identifier.of("pvpmod", "icon.png");

    private int btnX, btnY, btnW, btnH;

    public RightShiftConfigMenu(Screen parent) {
        super(Text.literal("Konfiguracja"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        btnW = 220;
        btnH = 44;
        btnX = (width - btnW) / 2;
        btnY = height / 2 + 12;
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverButton(mouseX, mouseY)) {
            if (client != null) client.setScreen(new MenuScreen());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isOverButton(double mx, double my) {
        return mx >= btnX && mx <= btnX + btnW && my >= btnY && my <= btnY + btnH;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x88020611);

        int logoSize = 48;
        int logoX = (width - logoSize) / 2;
        int logoY = height / 2 - 92;
        c.drawTexture(RenderLayer::getGuiTextured, ICON, logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, height / 2f - 28, 0);
        m.scale(1.8f, 1.8f, 1f);
        c.drawCenteredTextWithShadow(textRenderer, "FARONBOOST", 0, 0, 0xFFFFFFFF);
        m.pop();

        boolean hover = isOverButton(mx, my);
        c.fill(btnX, btnY, btnX + btnW, btnY + btnH, hover ? BLUE_HOVER : BLUE_FILL);
        c.drawBorder(btnX, btnY, btnW, btnH, BLUE_BORDER);
        c.drawCenteredTextWithShadow(textRenderer, "Konfiguracja", width / 2, btnY + (btnH - 8) / 2, 0xFF041322);

        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
