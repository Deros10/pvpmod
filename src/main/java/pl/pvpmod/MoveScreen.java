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
        c.drawCenteredTextWithShadow(textRenderer, "Przeciągnij myszką w wybrane miejsce. ESC = wróć", width / 2, height / 2 - 30, 0xFFFFFFFF);
        String[] buttons = armor ? new String[]{"Domyślne miejsce", d.armorVertical ? "Układ: pionowy" : "Układ: poziomy",
                d.armorPercent ? "Procenty: tak" : "Procenty: nie"} : new String[]{"Domyślne miejsce"};
        for (int i = 0; i < buttons.length; i++) {
            int by = height / 2 - 14 + i * 20;
            c.fill(width / 2 - 70, by, width / 2 + 70, by + 16, 0xE0262630);
            c.drawCenteredTextWithShadow(textRenderer, buttons[i], width / 2, by + 4, 0xFFFFFFFF);
        }
        if (armor) PvPMod.armor(c, client);
        else PvPMod.keys(c, client, d.keysX < 0 ? 2 : Math.min(d.keysX, width - 58), d.keysX < 0 ? 60 : Math.min(d.keysY, height - 38));
    }

    private void move(double mx, double my) {
        var d = Config.data;
        int w = armor ? PvPMod.armorWidth() : 58, h = armor ? PvPMod.armorHeight() : 38;
        int x = Math.max(0, Math.min(width - w, (int) mx - w / 2));
        int y = Math.max(0, Math.min(height - h, (int) my - h / 2));
        if (armor) { d.armorX = x; d.armorY = y; } else { d.keysX = x; d.keysY = y; }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        var d = Config.data;
        for (int i = 0; i < (armor ? 3 : 1); i++) {
            int by = height / 2 - 14 + i * 20;
            if (mx < width / 2 - 70 || mx > width / 2 + 70 || my < by || my > by + 16) continue;
            if (i == 1) d.armorVertical = !d.armorVertical;
            else if (i == 2) d.armorPercent = !d.armorPercent;
            else if (armor) { d.armorX = -1; d.armorY = -1; }
            else { d.keysX = -1; d.keysY = -1; }
            return true;
        }
        move(mx, my);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        move(mx, my);
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
