package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.util.List;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla = false;

    private record NavButton(String pl, String en, int x, int y, int w, int h, boolean primary, Runnable action) {}

    private List<NavButton> buttons = List.of();

    public FaronTitleScreen() {
        super(Text.literal("FARON CLIENT"));
    }

    private boolean isEn() {
        try {
            return Config.data != null && Config.data.english;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private String label(String pl, String en) {
        String text = isEn() ? en : pl;
        try {
            String mapped = Lang.t(text);
            return (mapped == null || mapped.isBlank()) ? text : mapped;
        } catch (Throwable ignored) {
            return text;
        }
    }

    @Override
    protected void init() {
        vanilla = false;

        int cx = width / 2;
        int subW = 166;
        int subH = 24;
        int gapX = 12;
        int gapY = 8;

        int row1Y = height / 2 + 6;
        int row2Y = row1Y + subH + gapY;

        int cfgW = subW * 2 + gapX;
        int cfgH = 34;
        int cfgY = row2Y + subH + 12;

        buttons = List.of(
                new NavButton("Tryb jednoosobowy", "Singleplayer", cx - subW - gapX / 2, row1Y, subW, subH, false,
                        () -> client.setScreen(new SelectWorldScreen(this))),
                new NavButton("Tryb wieloosobowy", "Multiplayer", cx + gapX / 2, row1Y, subW, subH, false,
                        () -> client.setScreen(new MultiplayerScreen(this))),
                new NavButton("Ustawienia", "Options", cx - subW - gapX / 2, row2Y, subW, subH, false,
                        () -> client.setScreen(new OptionsScreen(this, client.options))),
                new NavButton("Wyjdź z gry", "Quit Game", cx + gapX / 2, row2Y, subW, subH, false,
                        () -> client.scheduleStop()),
                new NavButton("Konfiguracja", "Configuration", cx - cfgW / 2, cfgY, cfgW, cfgH, true,
                        () -> client.setScreen(new MenuScreen()))
        );
    }

    public static void drawBadgeLogo(DrawContext context, int cx, int cy, int size) {
        int r = Math.max(4, size / 5);
        int x0 = cx - size / 2;
        int y0 = cy - size / 2;
        int x1 = x0 + size;
        int y1 = y0 + size;

        // Poświata za odznaką
        context.fillGradient(x0 - 14, y0 - 14, x1 + 14, y1 + 14, 0x3338BDF8, 0x00000000);

        // Zaokrąglona ramka (jasny błękit)
        fillRounded(context, x0 - 2, y0 - 2, size + 4, size + 4, r + 2, 0xFF7DD3FC);
        // Wnętrze z gradientem fiolet -> granat
        fillRoundedGradient(context, x0, y0, size, size, r, 0xFF4C1D95, 0xFF090B24);

        // Błyskawica w środku
        float s = size / 24f;
        int[][] pts = {
                {5, -10}, {-5, 2}, {1, 2}, {-4, 10}, {6, -2}, {0, -2}
        };
        int minY = Math.round(cy - 10 * s);
        int maxY = Math.round(cy + 10 * s);
        for (int py = minY; py <= maxY; py++) {
            int left = Integer.MAX_VALUE;
            int right = Integer.MIN_VALUE;
            for (int i = 0; i < pts.length; i++) {
                int[] a = pts[i];
                int[] b = pts[(i + 1) % pts.length];
                float yA = cy + a[1] * s;
                float yB = cy + b[1] * s;
                if ((yA <= py && yB > py) || (yB <= py && yA > py)) {
                    float xA = cx + a[0] * s;
                    float xB = cx + b[0] * s;
                    int ix = Math.round(xA + (py - yA) * (xB - xA) / (yB - yA));
                    left = Math.min(left, ix);
                    right = Math.max(right, ix);
                }
            }
            if (left <= right) {
                float t = (py - minY) / (float) Math.max(1, maxY - minY);
                int col = t < 0.5f ? 0xFFE0F2FE : 0xFF38BDF8;
                context.fill(left, py, right + 1, py + 1, col);
            }
        }
    }

    private static void fillRounded(DrawContext context, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            context.fill(x + in, y + i, x + w - in, y + i + 1, color);
            context.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        context.fill(x, y + r, x + w, y + h - r, color);
    }

    private static void fillRoundedGradient(DrawContext context, int x, int y, int w, int h, int r, int top, int bot) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int in = 0;
            if (row < r) {
                in = r - (int) Math.round(Math.sqrt(r * r - (r - row - 0.5) * (r - row - 0.5)));
            } else if (row >= h - r) {
                int d = h - 1 - row;
                in = r - (int) Math.round(Math.sqrt(r * r - (r - d - 0.5) * (r - d - 0.5)));
            }
            float t = row / (float) Math.max(1, h - 1);
            int col = lerpColor(top, bot, t);
            context.fill(x + in, y + row, x + w - in, y + row + 1, col);
        }
    }

    private static int lerpColor(int a, int b, float t) {
        int aa = (a >>> 24) & 0xFF, ba = (b >>> 24) & 0xFF;
        int ar = (a >>> 16) & 0xFF, br = (b >>> 16) & 0xFF;
        int ag = (a >>> 8) & 0xFF, bg = (b >>> 8) & 0xFF;
        int ab = a & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24)
                | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8)
                | (int) (ab + (bb - ab) * t);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int cx = width / 2;
        int logoY = Math.max(46, height / 2 - 84);

        drawBadgeLogo(context, cx, logoY, 48);

        // FARON CLIENT
        String left = "FARON ";
        String right = "CLIENT";
        int totalW = textRenderer.getWidth(left + right);
        float scale = 2.0f;
        context.getMatrices().push();
        context.getMatrices().translate(cx - (totalW * scale) / 2f, logoY + 34, 0);
        context.getMatrices().scale(scale, scale, 1f);
        context.drawTextWithShadow(textRenderer, left, 0, 0, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, right, textRenderer.getWidth(left), 0, 0xFF38BDF8);
        context.getMatrices().pop();

        context.drawCenteredTextWithShadow(textRenderer, "Minecraft 1.21.4 • Fabric", cx, logoY + 56, 0xFF93C5FD);

        for (NavButton btn : buttons) {
            boolean hover = mouseX >= btn.x && mouseX < btn.x + btn.w && mouseY >= btn.y && mouseY < btn.y + btn.h;
            if (btn.primary) {
                fillRounded(context, btn.x - 2, btn.y - 2, btn.w + 4, btn.h + 4, 7, hover ? 0xFFBAE6FD : 0xFF60A5FA);
                fillRoundedGradient(context, btn.x, btn.y, btn.w, btn.h, 6,
                        hover ? 0xFF3B82F6 : 0xFF2563EB,
                        hover ? 0xFF1D4ED8 : 0xFF1E40AF);
                context.drawCenteredTextWithShadow(textRenderer, label(btn.pl, btn.en),
                        btn.x + btn.w / 2, btn.y + (btn.h - 8) / 2, 0xFFFFFFFF);
            } else {
                fillRounded(context, btn.x - 1, btn.y - 1, btn.w + 2, btn.h + 2, 6, hover ? 0xFF60A5FA : 0xFF1E3A8A);
                fillRounded(context, btn.x, btn.y, btn.w, btn.h, 5, hover ? 0xFF172554 : 0xFF0B1326);
                context.drawCenteredTextWithShadow(textRenderer, label(btn.pl, btn.en),
                        btn.x + btn.w / 2, btn.y + (btn.h - 8) / 2, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF07132B, 0xFF040917);

        long t = System.currentTimeMillis();
        for (int band = 0; band < 3; band++) {
            int baseY = height / 4 + band * (height / 5);
            int col = band == 1 ? 0x2606B6D4 : 0x222563EB;
            for (int xPos = 0; xPos < width; xPos += 6) {
                int wave = (int) (Math.sin(xPos * 0.014 + t / 750.0 + band * 1.9) * 24);
                context.fill(xPos, baseY + wave, xPos + 6, baseY + wave + 28, col);
            }
        }

        for (int i = 0; i < 42; i++) {
            int sx = (int) ((i * 131 + t / (35 + (i % 4) * 10)) % Math.max(1, width));
            int sy = (int) ((i * 73 + Math.cos(t / 900.0 + i) * 8 + height) % Math.max(1, height));
            context.fill(sx, sy, sx + 2, sy + 2, (i % 5 == 0) ? 0xCCFFFFFF : 0x6693C5FD);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (NavButton btn : buttons) {
                if (mouseX >= btn.x && mouseX < btn.x + btn.w && mouseY >= btn.y && mouseY < btn.y + btn.h) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc != null && client == null) {
                        client = mc;
                    }
                    btn.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
