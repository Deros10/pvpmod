package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class RightShiftConfigMenu extends Screen {
    private final Screen parent;
    private static final int BLUE = 0xFF38BDF8;
    private static final int BG = 0xF0061124;
    private static final Identifier LOGO = Identifier.of("pvpmod", "logo.png");

    public RightShiftConfigMenu(Screen parent) {
        super(Text.literal("Konfiguracja"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = 180;
        int x = (width - w) / 2;
        int y = (height - 136) / 2 + 64;

        addDrawableChild(ButtonWidget.builder(Text.literal("Konfiguracja"), btn -> {
            if (client != null) client.setScreen(new MenuScreen());
        }).dimensions(x, y, w, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), btn -> close())
                .dimensions(x, y + 30, w, 20).build());
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x77020611);

        int pw = 212;
        int ph = 136;
        int px = (width - pw) / 2;
        int py = (height - ph) / 2;

        c.fill(px, py, px + pw, py + ph, BG);
        c.drawBorder(px, py, pw, ph, BLUE);
        c.fill(px, py, px + pw, py + 2, BLUE);

        int logoSize = 32;
        int logoX = width / 2 - logoSize / 2;
        int logoY = py + 10;
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);

        c.drawCenteredTextWithShadow(textRenderer, Text.literal("Konfiguracja"), width / 2, py + 48, BLUE);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
