package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

// menu pod prawym Shiftem
public class RightShiftConfigMenu extends Screen {
    private FaronTitleScreen.Btn config;

    public RightShiftConfigMenu() { super(Text.literal("FaronClient")); }

    @Override
    protected void init() {
        config = new FaronTitleScreen.Btn("Konfiguracja", width / 2 - 80, height / 2 + 14, 160, 30, true,
                () -> client.setScreen(new MenuScreen()));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        FaronTitleScreen.background(c, width, height);
        FaronTitleScreen.logo(c, textRenderer, width / 2, height / 2 - 78, "FARON CLIENT");
        config.draw(c, textRenderer, mx, my);
        c.drawCenteredTextWithShadow(textRenderer, "ESC lub prawy Shift, aby wrócić do gry", width / 2, height / 2 + 58, 0xFF93C5FD);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && config.over(mx, my)) config.click.run();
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
