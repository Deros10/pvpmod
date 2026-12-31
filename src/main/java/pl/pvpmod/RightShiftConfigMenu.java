package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class RightShiftConfigMenu extends Screen {
    private static final int BTN_W = 210;
    private static final int BTN_H = 30;

    public RightShiftConfigMenu() {
        super(Text.literal("Konfiguracja"));
    }

    private int btnX() {
        return (width - BTN_W) / 2;
    }

    private int btnY() {
        return height / 2 + 22;
    }

    private boolean hit(double mx, double my) {
        int bx = btnX();
        int by = btnY();
        return mx >= bx && mx < bx + BTN_W && my >= by && my < by + BTN_H;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int cx = width / 2;
        int logoY = height / 2 - 34;

        // Tylko logo na górze, bez dublowania napisu "Konfiguracja"
        FaronTitleScreen.drawBadgeLogo(context, cx, logoY, 44);

        // Jedyny napis "Konfiguracja" na niebieskim przycisku
        int bx = btnX();
        int by = btnY();
        boolean hover = hit(mouseX, mouseY);
        context.fill(bx - 1, by - 1, bx + BTN_W + 1, by + BTN_H + 1, hover ? 0xFFBAE6FD : 0xFF60A5FA);
        context.fillGradient(bx, by, bx + BTN_W, by + BTN_H,
                hover ? 0xFF3B82F6 : 0xFF2563EB,
                hover ? 0xFF1D4ED8 : 0xFF1E40AF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Konfiguracja"), bx + BTN_W / 2, by + 11, 0xFFFFFFFF);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Celowo puste: brak tła, żeby nie zasłaniało widoku gry
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hit(mouseX, mouseY)) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                mc.setScreen(new MenuScreen());
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
