package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla;
    private static final int BLUE = 0xFF1E90FF;

    public FaronTitleScreen() { super(Text.literal("FaronClient")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 52;
        add("Tryb wieloosobowy", x, y, 200, () -> client.setScreen(new MultiplayerScreen(this)));
        add("Gra jednoosobowa", x, y + 24, 200, () -> client.setScreen(new SelectWorldScreen(this)));
        add("Ustawienia MC", x, y + 48, 98, () -> client.setScreen(new OptionsScreen(this, client.options)));
        add("Zwykłe menu", x + 102, y + 48, 98, () -> { vanilla = true; client.setScreen(new TitleScreen()); });
        add("Wyjdź z gry", x, y + 72, 200, client::scheduleStop);
    }

    private void add(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(new Ui.Button(x, y, w, text, click));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0xFF0A1A3A, 0xFF02040C);
        long t = System.currentTimeMillis() / 60;
        for (int i = 0; i < 60; i++) {
            int px = i * 137 % Math.max(1, width), py = (int) ((i * 71 + t / (1 + i % 3)) % Math.max(1, height));
            c.fill(px, py, px + 1, py + 1, 0x804DA6FF);
        }
        c.fill(0, 0, width, 22, 0xC0060A14);
        c.fill(0, 22, width, 23, BLUE);
        c.drawTextWithShadow(textRenderer, "FARONCLIENT", 8, 7, BLUE);
        c.drawTextWithShadow(textRenderer, "1.21.4", 16 + textRenderer.getWidth("FARONCLIENT"), 7, 0xFF7080A0);
        c.drawCenteredTextWithShadow(textRenderer, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss")), width / 2, 7, 0xFFFFFFFF);

        int x = width / 2 - 112, y = height / 2 - 108;
        c.fill(x, y, x + 224, y + 194, 0xE00A1020);
        c.drawBorder(x, y, 224, 194, 0x801E90FF);
        c.fill(x, y, x + 224, y + 2, BLUE);
        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, y + 12, 0);
        m.scale(2.2f, 2.2f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "FARONCLIENT", 0, 0, BLUE);
        m.pop();
        c.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4  |  Fabric  |  FaronBoost", width / 2, y + 36, 0xFF8090B0);
        c.drawCenteredTextWithShadow(textRenderer, "Prawy Shift w grze: menu moda", width / 2, y + 180, 0xFF607090);
        for (var child : children()) ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
