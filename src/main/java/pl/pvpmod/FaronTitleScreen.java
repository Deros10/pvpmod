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
        super(Text.literal("Konfiguracja"));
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

        int btnW = 148;
        int btnH = 24;
        int gapX = 10;
        int gapY = 8;
        int centerX = width / 2;
        int row1Y = height / 2 + 10;
        int row2Y = row1Y + btnH + gapY;
        int cfgW = btnW * 2 + gapX;
        int cfgH = 28;
        int cfgY = row2Y + btnH + gapY + 2;

        buttons = List.of(
                new NavButton("Jednoosobowy", "Singleplayer", centerX - btnW - gapX / 2, row1Y, btnW, btnH, false,
                        () -> client.setScreen(new SelectWorldScreen(this))),
                new NavButton("Wieloosobowy", "Multiplayer", centerX + gapX / 2, row1Y, btnW, btnH, false,
                        () -> client.setScreen(new MultiplayerScreen(this))),
                new NavButton("Ustawienia", "Options", centerX - btnW - gapX / 2, row2Y, btnW, btnH, false,
                        () -> client.setScreen(new OptionsScreen(this, client.options))),
                new NavButton("Wyjście", "Quit Game", centerX + gapX / 2, row2Y, btnW, btnH, false,
                        () -> client.scheduleStop()),
                new NavButton("Konfiguracja", "Configuration", centerX - cfgW / 2, cfgY, cfgW, cfgH, true,
                        () -> client.setScreen(new MenuScreen()))
        );
    }

    private void drawPixelBolt(DrawContext context, int cx, int cy, int scale) {
        // Ostra błyskawica w stylu z nagłówka FaronBoost (bez prostokątnych ramek)
        int[][] rows = {
                {0, 0, 0, 0, 1, 1, 0, 0},
                {0, 0, 0, 1, 1, 1, 0, 0},
                {0, 0, 1, 1, 1, 0, 0, 0},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {1, 1, 1, 1, 1, 1, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0},
                {0, 0, 1, 1, 1, 0, 0, 0},
                {0, 1, 1, 1, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {1, 1, 0, 0, 0, 0, 0, 0}
        };

        int h = rows.length;
        int w = rows[0].length;
        int ox = cx - (w * scale) / 2;
        int oy = cy - (h * scale) / 2;

        // Cień pod błyskawicą
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                if (rows[r][c] == 1) {
                    context.fill(ox + c * scale + 2, oy + r * scale + 2, ox + (c + 1) * scale + 2, oy + (r + 1) * scale + 2, 0x88061433);
                }
            }
        }

        // Niebieski gradient błyskawicy
        for (int r = 0; r < h; r++) {
            int color = r < 3 ? 0xFF93C5FD : (r < 7 ? 0xFF3B82F6 : 0xFF1D4ED8);
            for (int c = 0; c < w; c++) {
                if (rows[r][c] == 1) {
                    context.fill(ox + c * scale, oy + r * scale, ox + (c + 1) * scale, oy + (r + 1) * scale, color);
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int centerX = width / 2;
        int headerY = Math.max(36, height / 2 - 86);

        // Poświata za logo
        context.fillGradient(centerX - 140, headerY - 36, centerX + 140, headerY + 56, 0x551D4ED8, 0x0007132B);

        // Twoje logo błyskawicy
        drawPixelBolt(context, centerX, headerY - 22, 4);

        // Duży napis "Konfiguracja" nad przyciskami
        String bigTitle = label("Konfiguracja", "Configuration");
        context.getMatrices().push();
        context.getMatrices().translate(centerX, headerY + 14, 0);
        context.getMatrices().scale(2.1f, 2.1f, 1f);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(bigTitle), 0, 0, 0xFFFFFFFF);
        context.getMatrices().pop();

        // Akcentowa linia pod dużym napisem
        context.fill(centerX - 88, headerY + 38, centerX + 88, headerY + 40, 0xFF60A5FA);

        // Przyciski
        for (NavButton btn : buttons) {
            boolean hover = mouseX >= btn.x && mouseX < btn.x + btn.w && mouseY >= btn.y && mouseY < btn.y + btn.h;

            if (btn.primary) {
                context.fill(btn.x - 2, btn.y - 2, btn.x + btn.w + 2, btn.y + btn.h + 2, hover ? 0xFFDBEAFE : 0xFF93C5FD);
                context.fillGradient(btn.x, btn.y, btn.x + btn.w, btn.y + btn.h,
                        hover ? 0xFF3B82F6 : 0xFF2563EB,
                        hover ? 0xFF1D4ED8 : 0xFF1E40AF);
                context.drawCenteredTextWithShadow(textRenderer, label(btn.pl, btn.en),
                        btn.x + btn.w / 2, btn.y + (btn.h - 8) / 2, 0xFFFFFFFF);
            } else {
                int border = hover ? 0xFF93C5FD : 0xFF2563EB;
                int bg = hover ? 0xFF1E3A8A : 0xFF0E1B36;
                context.fill(btn.x - 1, btn.y - 1, btn.x + btn.w + 1, btn.y + btn.h + 1, border);
                context.fill(btn.x, btn.y, btn.x + btn.w, btn.y + btn.h, bg);
                context.fill(btn.x, btn.y, btn.x + 4, btn.y + btn.h, hover ? 0xFFDBEAFE : 0xFF3B82F6);
                context.drawCenteredTextWithShadow(textRenderer, label(btn.pl, btn.en),
                        btn.x + btn.w / 2, btn.y + (btn.h - 8) / 2, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Pełne, kryjące niebieskie tło z animacją fal i cząstek
        context.fillGradient(0, 0, width, height, 0xFF0A2458, 0xFF06132E);

        long t = System.currentTimeMillis();
        int bandCount = 6;
        int bandH = Math.max(24, height / bandCount);
        for (int i = 0; i < bandCount; i++) {
            int shift = (int) (Math.sin(t / 900.0 + i * 1.1) * 18);
            int by = i * bandH + shift;
            context.fill(0, by, width, by + 2, 0x263B82F6);
        }

        for (int i = 0; i < 28; i++) {
            int px = (int) ((i * 97 + t / (22 + (i % 5) * 6)) % Math.max(1, width));
            int py = (int) ((i * 53 + Math.sin(t / 700.0 + i) * 14 + height) % Math.max(1, height));
            int size = (i % 3 == 0) ? 3 : 2;
            context.fill(px, py, px + size, py + size, (i % 4 == 0) ? 0x6693C5FD : 0x443B82F6);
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
