package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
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
        super(Text.literal("FARON BOOST"));
    }

    private boolean isEn() {
        try {
            return Config.data != null && Config.data.english;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private String t(String pl, String en) {
        String label = isEn() ? en : pl;
        try {
            String mapped = Lang.t(label);
            return (mapped == null || mapped.isBlank()) ? label : mapped;
        } catch (Throwable ignored) {
            return label;
        }
    }

    @Override
    protected void init() {
        vanilla = false;

        int cfgW = 244;
        int cfgH = 34;
        int cfgX = (width - cfgW) / 2;
        int cfgY = height / 2 + 12;

        int subW = 118;
        int subH = 24;
        int gap = 8;
        int row1Y = cfgY + cfgH + 10;
        int row2Y = row1Y + subH + gap;

        buttons = List.of(
                new NavButton("Konfiguracja", "Configuration", cfgX, cfgY, cfgW, cfgH, true,
                        () -> client.setScreen(new MenuScreen())),
                new NavButton("Jednoosobowy", "Singleplayer", width / 2 - subW - gap / 2, row1Y, subW, subH, false,
                        () -> client.setScreen(new SelectWorldScreen(this))),
                new NavButton("Multiplayer", "Multiplayer", width / 2 + gap / 2, row1Y, subW, subH, false,
                        () -> client.setScreen(new MultiplayerScreen(this))),
                new NavButton("Ustawienia", "Options", width / 2 - subW - gap / 2, row2Y, subW, subH, false,
                        () -> client.setScreen(new OptionsScreen(this, client.options))),
                new NavButton("Wyjście", "Quit Game", width / 2 + gap / 2, row2Y, subW, subH, false,
                        () -> client.scheduleStop())
        );
    }

    private void drawBolt(DrawContext context, int cx, int cy, int size) {
        float s = size / 24f;
        int[][] pts = {
                {5, -12}, {-6, 1}, {1, 1}, {-4, 12}, {8, -2}, {1, -2}
        };

        // Delikatna niebieska poświata wokół błyskawicy
        int glow = 0x552563EB;
        for (int ox = -2; ox <= 2; ox++) {
            for (int oy = -2; oy <= 2; oy++) {
                if (ox == 0 && oy == 0) continue;
                fillPoly(context, cx + ox, cy + oy, s, pts, glow);
            }
        }

        // Główny gradient błyskawicy (jasny błękit -> głęboki niebieski)
        int minY = Math.round(cy - 12 * s);
        int maxY = Math.round(cy + 12 * s);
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
                float t = (py - minY) / (float) Math.max(1, maxY - minY);
                int col = t < 0.45f ? 0xFF93C5FD : (t < 0.8f ? 0xFF3B82F6 : 0xFF1D4ED8);
                context.fill(left, py, right + 1, py + 1, col);
            }
        }

        // Jasna krawędź dla ostrości
        for (int i = 0; i < pts.length; i++) {
            int[] a = pts[i];
            int[] b = pts[(i + 1) % pts.length];
            int x1 = Math.round(cx + a[0] * s);
            int y1 = Math.round(cy + a[1] * s);
            int x2 = Math.round(cx + b[0] * s);
            int y2 = Math.round(cy + b[1] * s);
            context.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 1, Math.max(y1, y2) + 1, 0xFFDBEAFE);
        }
    }

    private void fillPoly(DrawContext context, int cx, int cy, float s, int[][] pts, int color) {
        int minY = Math.round(cy - 12 * s);
        int maxY = Math.round(cy + 12 * s);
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
                context.fill(left, py, right + 1, py + 1, color);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // Poświata za logo i tytułem
        int centerX = width / 2;
        int logoY = Math.max(46, height / 2 - 74);
        context.fillGradient(centerX - 150, logoY - 36, centerX + 150, logoY + 54, 0x332563EB, 0x00000000);

        drawBolt(context, centerX, logoY, 64);

        // Duży napis FARON BOOST jak w stylu z inspiracji
        context.getMatrices().push();
        context.getMatrices().translate(centerX, logoY + 34, 0);
        context.getMatrices().scale(2.15f, 2.15f, 1f);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FARON BOOST"), 0, 0, 0xFFFFFFFF);
        context.getMatrices().pop();

        // Cienka niebieska linia pod tytułem
        context.fill(centerX - 86, logoY + 58, centerX + 86, logoY + 60, 0xFF3B82F6);

        // Przyciski
        for (NavButton btn : buttons) {
            boolean hover = mouseX >= btn.x && mouseX < btn.x + btn.w && mouseY >= btn.y && mouseY < btn.y + btn.h;

            if (btn.primary) {
                // Cień + pełny niebieski przycisk Konfiguracja
                context.fill(btn.x - 2, btn.y + 2, btn.x + btn.w + 2, btn.y + btn.h + 4, 0xAA040B1A);
                context.fill(btn.x - 2, btn.y - 2, btn.x + btn.w + 2, btn.y + btn.h + 2, hover ? 0xFFDBEAFE : 0xFF60A5FA);
                context.fillGradient(btn.x, btn.y, btn.x + btn.w, btn.y + btn.h,
                        hover ? 0xFF3B82F6 : 0xFF2563EB,
                        hover ? 0xFF1D4ED8 : 0xFF1E40AF);

                String text = t(btn.pl, btn.en);
                context.getMatrices().push();
                context.getMatrices().translate(btn.x + btn.w / 2f, btn.y + (btn.h - 8) / 2f, 0);
                context.getMatrices().scale(1.18f, 1.18f, 1f);
                context.drawCenteredTextWithShadow(textRenderer, text, 0, 0, 0xFFFFFFFF);
                context.getMatrices().pop();
            } else {
                int border = hover ? 0xFF60A5FA : 0xFF1E3A8A;
                int bg = hover ? 0xFF172554 : 0xFF0D1526;
                context.fill(btn.x - 1, btn.y - 1, btn.x + btn.w + 1, btn.y + btn.h + 1, border);
                context.fill(btn.x, btn.y, btn.x + btn.w, btn.y + btn.h, bg);
                context.fill(btn.x, btn.y, btn.x + 3, btn.y + btn.h, hover ? 0xFF93C5FD : 0xFF2563EB);
                context.drawCenteredTextWithShadow(textRenderer, t(btn.pl, btn.en),
                        btn.x + btn.w / 2, btn.y + (btn.h - 8) / 2, hover ? 0xFFFFFFFF : 0xFFCBD5E1);
            }
        }

        // Lewy dolny róg: FaronBoost
        context.drawTextWithShadow(textRenderer, "FaronBoost", 10, height - 14, 0xFF60A5FA);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF070E1D, 0xFF030711);
        // Subtelna siatka / pasy w tle dla głębi
        for (int yPos = 0; yPos < height; yPos += 28) {
            context.fill(0, yPos, width, yPos + 1, 0x143B82F6);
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
