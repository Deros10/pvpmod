package pl.pajakmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class KeysScreen extends Screen {
    public KeysScreen() { super(Text.literal("WASD")); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        int x = Config.data.keysX, y = Config.data.keysY;
        if (x < 0) { x = 2; y = 60; }
        PajakMod.keys(c, client, Math.min(x, width - 58), Math.min(y, height - 38));
        c.drawCenteredTextWithShadow(textRenderer, "Przeciągnij myszką. Prawy przycisk = domyślnie. ESC = wróć", width / 2, height / 2, 0xFFFFFFFF);
    }

    private void move(double mx, double my) {
        Config.data.keysX = Math.max(0, Math.min(width - 58, (int) mx - 29));
        Config.data.keysY = Math.max(0, Math.min(height - 38, (int) my - 19));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 1) { Config.data.keysX = -1; Config.data.keysY = -1; } else move(mx, my);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0) move(mx, my);
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
