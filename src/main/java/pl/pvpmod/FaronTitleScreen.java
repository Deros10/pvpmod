package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla = false;

    private static final int BTN_W = 220;
    private static final int BTN_H = 24;

    public FaronTitleScreen() {
        super(Text.literal("FaronBoost"));
    }

    @Override
    protected void init() {
        vanilla = false;
    }

    private int btnX() {
        return (width - BTN_W) / 2;
    }

    private int btnY() {
        return height / 2 + 12;
    }

    private boolean hitConfig(double mx, double my) {
        int bx = btnX();
        int by = btnY();
        return mx >= bx && mx < bx + BTN_W && my >= by && my < by + BTN_H;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Zwykłe tło Minecrafta (panoramę/tło ekranu głównego)
        renderBackground(context, mouseX, mouseY, delta);

        // Tytuł na górze
        context.drawCenteredTextWithShadow(textRenderer, "FaronBoost", width / 2, height / 2 - 36, 0xFFFFFFFF);

        // Pełny, nieprzezroczysty niebieski przycisk "Konfiguracja"
        int bx = btnX();
        int by = btnY();
        boolean hover = hitConfig(mouseX, mouseY);
        int fill = hover ? 0xFF1D4ED8 : 0xFF2563EB;

        context.fill(bx - 2, by - 2, bx + BTN_W + 2, by + BTN_H + 2, 0xFF0B1324);
        context.fill(bx - 1, by - 1, bx + BTN_W + 1, by + BTN_H + 1, 0xFF93C5FD);
        context.fill(bx, by, bx + BTN_W, by + BTN_H, fill);
        context.drawCenteredTextWithShadow(textRenderer, "Konfiguracja", bx + BTN_W / 2, by + 8, 0xFFFFFFFF);

        // Podpis w rogu
        context.fill(0, height - 18, 130, height, 0xFF0B1324);
        context.drawTextWithShadow(textRenderer, "FaronBoost Client", 8, height - 13, 0xFFFFFFFF);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Nieprzezroczyste tło, żeby nie przebijał świat z gry przez przezroczyste warstwy
        context.fill(0, 0, width, height, 0xFF18181B);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hitConfig(mouseX, mouseY)) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                mc.setScreen(new MenuScreen());
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                mc.setScreen(new TitleScreen());
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
