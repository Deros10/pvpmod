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
        return height / 2 + 28;
    }

    private boolean hitConfig(double mx, double my) {
        int bx = btnX();
        int by = btnY();
        return mx >= bx && mx < bx + BTN_W && my >= by && my < by + BTN_H;
    }

    private void drawBoltIcon(DrawContext context, int cx, int cy, int size) {
        float s = size / 24f;
        int[][] pts = {{4, -10}, {-5, 1}, {1, 1}, {-3, 11}, {8, -1}, {2, -1}};
        int minY = Math.round(cy - 10 * s);
        int maxY = Math.round(cy + 11 * s);

        for (int py = minY; py <= maxY; py++) {
            int left = Integer.MAX_VALUE;
            int right = Integer.MIN_VALUE;
            for (int i = 0; i < pts.length; i++) {
                int[] p1 = pts[i];
                int[] p2 = pts[(i + 1) % pts.length];
                float y1 = cy + p1[1] * s;
                float y2 = cy + p2[1] * s;
                if ((y1 <= py && y2 > py) || (y2 <= py && y1 > py)) {
                    float x1 = cx + p1[0] * s;
                    float x2 = cx + p2[0] * s;
                    int ix = Math.round(x1 + (py - y1) * (x2 - x1) / (y2 - y1));
                    left = Math.min(left, ix);
                    right = Math.max(right, ix);
                }
            }
            if (left <= right) {
                context.fill(left, py, right + 1, py + 1, 0xFFBAE6FD);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int accent = 0xFF2563EB;
        int accentHover = 0xFF1D4ED8;
        int panelBg = 0xFF0E1320;

        context.fill(0, 0, width, height, 0xFF090D16);
        context.fillGradient(0, 0, width, height / 2, 0xFF132244, 0xFF090D16);

        int logoBox = 64;
        int lx = (width - logoBox) / 2;
        int ly = height / 2 - 84;
        context.fill(lx - 2, ly - 2, lx + logoBox + 2, ly + logoBox + 2, 0xFF60A5FA);
        context.fillGradient(lx, ly, lx + logoBox, ly + logoBox, 0xFF2563EB, 0xFF1E1B4B);
        drawBoltIcon(context, width / 2, ly + logoBox / 2, 46);

        String title = "FaronBoost";
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, ly + logoBox + 12, 0xFFFFFFFF);

        int bx = btnX();
        int by = btnY();
        boolean hover = hitConfig(mouseX, mouseY);

        // Pełny, nieprzezroczysty niebieski przycisk bez przezroczystej nakładki
        context.fill(bx - 1, by - 1, bx + BTN_W + 1, by + BTN_H + 1, 0xFF93C5FD);
        context.fill(bx, by, bx + BTN_W, by + BTN_H, hover ? accentHover : accent);
        context.drawCenteredTextWithShadow(textRenderer, "Konfiguracja", bx + BTN_W / 2, by + 8, 0xFFFFFFFF);

        // Minimalny pasek statusu na dole bez mieszania z waniliowym menu
        context.fill(0, height - 20, width, height, panelBg);
        context.drawTextWithShadow(textRenderer, "FaronBoost Client", 8, height - 14, 0xFF93C5FD);

        super.render(context, mouseX, mouseY, delta);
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
