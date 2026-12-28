package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.IntConsumer;

// ciemne, neutralne okna i przyciski edytorów
public class Ui {
    public static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x + 1, y, x + w - 1, y + h, 0xF0121215);
        c.fill(x, y + 1, x + w, y + h - 1, 0xF0121215);
        c.drawBorder(x, y, w, h, 0xFF3A3A42);
    }

    private static void box(DrawContext c, int x, int y, int w, int h, boolean hover) {
        c.fill(x + 1, y, x + w - 1, y + h, hover ? 0xFF35353D : 0xFF222228);
        c.fill(x, y + 1, x + w, y + h - 1, hover ? 0xFF35353D : 0xFF222228);
    }

    private static void label(DrawContext c, Text t, int x, int y) {
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, t, x, y, 0xFFF0F0F4);
    }

    public static class Button extends ClickableWidget {
        private final Runnable click;

        public Button(int x, int y, int w, String text, Runnable click) {
            super(x, y, w, 20, Text.literal(Lang.t(text)));
            this.click = click;
        }

        @Override
        public void onClick(double mx, double my) { click.run(); }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            box(c, getX(), getY(), getWidth(), 20, isHovered());
            label(c, getMessage(), getX() + getWidth() / 2, getY() + 6);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder b) { }
    }

    public static class Slider extends SliderWidget {
        private final String name;
        private final int min, max;
        private final IntConsumer set;

        public Slider(int x, int y, int w, String name, int current, int min, int max, IntConsumer set) {
            super(x, y, w, 20, Text.literal(Lang.t(name) + ": " + current), (current - min) / (double) (max - min));
            this.name = name;
            this.min = min;
            this.max = max;
            this.set = set;
        }

        private int now() { return min + (int) Math.round(value * (max - min)); }

        @Override
        protected void updateMessage() { setMessage(Text.literal(Lang.t(name) + ": " + now())); }

        @Override
        protected void applyValue() { set.accept(now()); }

        @Override
        public void renderWidget(DrawContext c, int mx, int my, float delta) {
            box(c, getX(), getY(), getWidth(), 20, isHovered());
            label(c, getMessage(), getX() + getWidth() / 2, getY() + 4);
            int knob = getX() + 4 + (int) (value * (getWidth() - 12));
            c.fill(getX() + 4, getY() + 15, getX() + getWidth() - 4, getY() + 17, 0xFF4A4A54);
            c.fill(getX() + 4, getY() + 15, knob, getY() + 17, 0xFFE8E8EE);
            c.fill(knob, getY() + 13, knob + 4, getY() + 19, 0xFFFFFFFF);
        }
    }
}
