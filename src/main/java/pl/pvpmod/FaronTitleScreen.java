package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla;
    private static final int BLUE = 0xFF38BDF8;
    private static final int BLUE_DEEP = 0xFF0284C7;
    private static final Identifier LOGO = Identifier.of("pvpmod", "logo.png");

    public FaronTitleScreen() { super(Text.literal("FaronClient")); }

    @Override
    protected void init() {
        int x = width / 2 - 104, y = height / 2 - 46;
        add("Tryb wieloosobowy", x, y, 208, () -> client.setScreen(new MultiplayerScreen(this)));
        add("Gra jednoosobowa", x, y + 26, 208, () -> client.setScreen(new SelectWorldScreen(this)));
        add("Konfiguracja", x, y + 52, 208, () -> client.setScreen(new MenuScreen()));
        add("Ustawienia MC", x, y + 78, 208, () -> client.setScreen(new OptionsScreen(this, client.options)));
        add("Wyjdź z gry", x, y + 104, 208, client::scheduleStop);
    }

    private void add(String text, int x, int y, int w, Runnable click) {
        addDrawableChild(new Ui.Button(x, y, w, text, click));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, 0xFF040D1E, 0xFF091E3A);
        long t = System.currentTimeMillis() / 55;
        for (int i = 0; i < 64; i++) {
            int px = i * 137 % Math.max(1, width), py = (int) ((i * 71 + t / (1 + i % 3)) % Math.max(1, height));
            c.fill(px, py, px + 2, py + 2, 0x5538BDF8);
        }
        c.fill(0, 0, width, 24, 0xD0050E1D);
        c.fill(0, 24, width, 25, BLUE);
        c.drawTextWithShadow(textRenderer, "FARONCLIENT", 10, 8, BLUE);
        c.drawTextWithShadow(textRenderer, "1.21.4  •  PVP", 18 + textRenderer.getWidth("FARONCLIENT"), 8, 0xFF7DD3FC);
        c.drawCenteredTextWithShadow(textRenderer, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd  HH:mm:ss")), width / 2, 8, 0xFFE0F2FE);

        int px = width / 2 - 120, py = height / 2 - 118, pw = 240, ph = 258;
        c.fill(px, py, px + pw, py + ph, 0xE6071326);
        c.drawBorder(px, py, pw, ph, 0x9938BDF8);
        c.fill(px, py, px + pw, py + 2, BLUE);

        int logoSize = 34;
        int logoX = width / 2 - logoSize / 2;
        int logoY = py + 10;
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);

        var m = c.getMatrices();
        m.push();
        m.translate(width / 2f, py + 48, 0);
        m.scale(1.85f, 1.85f, 1);
        c.drawCenteredTextWithShadow(textRenderer, "FARONCLIENT", 0, 0, BLUE);
        m.pop();
        c.drawCenteredTextWithShadow(textRenderer, "Prawy Shift: Konfiguracja", width / 2, py + 69, 0xFF93C5FD);
        c.drawCenteredTextWithShadow(textRenderer, "Nowoczesne GUI • Motyw Niebieski", width / 2, py + ph - 16, 0xFF60A5FA);
        for (var child : children()) ((net.minecraft.client.gui.widget.ClickableWidget) child).render(c, mx, my, delta);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
