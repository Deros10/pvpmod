package pl.pvpmod;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class FaronTitleScreen {

    public static class Btn {
        public int x;
        public int y;
        public int w;
        public int h;
        public String label;
        public boolean hovered;
        public boolean active = true;

        public Btn(int x, int y, int w, int h, String label) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.label = label;
        }

        public boolean isHovered(double mouseX, double mouseY) {
            return active && mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        }

        public boolean clicked(double mouseX, double mouseY, int button) {
            return button == 0 && isHovered(mouseX, mouseY);
        }

        public void render(DrawContext context, TextRenderer textRenderer, int mouseX, int mouseY) {
            hovered = isHovered(mouseX, mouseY);
            int bg = !active ? 0xAA1E293B : (hovered ? 0xFF2563EB : 0xFF0F234A);
            int border = hovered ? 0xFF7DD3FC : 0xFF1D4ED8;

            context.fill(x, y, x + w, y + h, bg);
            context.fill(x, y, x + w, y + 1, border);
            context.fill(x, y + h - 1, x + w, y + h, border);
            context.fill(x, y, x + 1, y + h, border);
            context.fill(x + w - 1, y, x + w, y + h, border);

            if (textRenderer != null && label != null) {
                int color = active ? 0xFFFFFFFF : 0xFF94A3B8;
                context.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + (h - 8) / 2, color);
            }
        }
    }

    public static void drawBadgeLogo(DrawContext context, int cx, int cy, int size) {
        int r = Math.max(4, size / 5);
        int x0 = cx - size / 2;
        int y0 = cy - size / 2;
        int x1 = x0 + size;
        int y1 = y0 + size;

        context.fillGradient(x0 - 14, y0 - 14, x1 + 14, y1 + 14, 0x3338BDF8, 0x00000000);

        fillRounded(context, x0 - 2, y0 - 2, size + 4, size + 4, r + 2, 0xFF7DD3FC);
        fillRoundedGradient(context, x0, y0, size, size, r, 0xFF4C1D95, 0xFF090B24);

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

    private static void fillRounded(DrawContext context, int x, int y, int width, int height, int radius, int color) {
        fillRoundedGradient(context, x, y, width, height, radius, color, color);
    }

    private static void fillRoundedGradient(
            DrawContext context,
            int x,
            int y,
            int width,
            int height,
            int radius,
            int topColor,
            int bottomColor
    ) {
        int r = Math.max(0, Math.min(radius, Math.min(width / 2, height / 2)));
        context.fillGradient(x + r, y, x + width - r, y + height, topColor, bottomColor);
        context.fillGradient(x, y + r, x + r, y + height - r, topColor, bottomColor);
        context.fillGradient(x + width - r, y + r, x + width, y + height - r, topColor, bottomColor);

        for (int dy = 0; dy < r; dy++) {
            float yRatio = height <= 1 ? 0f : dy / (float) Math.max(1, height - 1);
            int rowColor = lerpColor(topColor, bottomColor, yRatio);
            int span = (int) Math.floor(Math.sqrt(r * r - (r - dy) * (r - dy)));
            context.fill(x + r - span, y + dy, x + r, y + dy + 1, rowColor);
            context.fill(x + width - r, y + dy, x + width - r + span, y + dy + 1, rowColor);

            int by = y + height - 1 - dy;
            float bRatio = height <= 1 ? 0f : (by - y) / (float) Math.max(1, height - 1);
            int botRowColor = lerpColor(topColor, bottomColor, bRatio);
            context.fill(x + r - span, by, x + r, by + 1, botRowColor);
            context.fill(x + width - r, by, x + width - r + span, by + 1, botRowColor);
        }
    }

    private static int lerpColor(int a, int b, float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        int aA = (a >>> 24) & 0xFF;
        int rA = (a >>> 16) & 0xFF;
        int gA = (a >>> 8) & 0xFF;
        int bA = a & 0xFF;

        int aB = (b >>> 24) & 0xFF;
        int rB = (b >>> 16) & 0xFF;
        int gB = (b >>> 8) & 0xFF;
        int bB = b & 0xFF;

        int outA = Math.round(aA + (aB - aA) * clamped);
        int outR = Math.round(rA + (rB - rA) * clamped);
        int outG = Math.round(gA + (gB - gA) * clamped);
        int outB = Math.round(bA + (bB - bA) * clamped);
        return (outA << 24) | (outR << 16) | (outG << 8) | outB;
    }
}
