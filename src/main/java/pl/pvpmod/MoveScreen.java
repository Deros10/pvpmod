package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MoveScreen extends Screen {
    private final boolean armor;

    public MoveScreen(boolean armor) { super(Text.literal("HUD")); this.armor = armor; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        var d = Config.data;
        Ui.panel(c, width / 2 - 165, height / 2 - 40, 330, 30);
        c.drawCenteredTextWithShadow(textRenderer, "Przeciągnij myszką, kółko = rozmiar. Prawy przycisk = domyślnie. ESC = wróć", width / 2, height / 2 - 30, 0xFFFFFFFF);
        if (armor) PvPMod.armor(c, client);
        else PvPMod.keys(c, client, d.keysX < 0 ? 2 : Math.min(d.keysX, width - 58), d.keysX < 0 ? 60 : Math.min(d.keysY, height - 38));
    }

    private void move(double mx, double my) {
        var d = Config.data;
        int w = armor ? PvPMod.armorWidth() : 58 * d.keysScale / 100, h = armor ? PvPMod.armorHeight() : 38 * d.keysScale / 100;
        int x = Math.max(0, Math.min(width - w, (int) mx - w / 2)), y = Math.max(0, Math.min(height - h, (int) my - h / 2));
        if (armor) { d.armorX = x; d.armorY = y; } else { d.keysX = x; d.keysY = y; }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        var d = Config.data;
        if (button != 1) move(mx, my);
        else if (armor) { d.armorX = -1; d.armorY = -1; }
        else { d.keysX = -1; d.keysY = -1; }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (button == 0) move(mx, my);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        var d = Config.data;
        int step = vertical > 0 ? 10 : -10;
        if (armor) d.armorScale = Math.max(50, Math.min(200, d.armorScale + step));
        else d.keysScale = Math.max(50, Math.min(250, d.keysScale + step));
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
