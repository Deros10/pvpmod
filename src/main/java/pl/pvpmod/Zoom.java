package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public class Zoom {
    public static KeyBinding key;
    public static float level = 1, extra = 0;
    private static long last;
    private static boolean cinema, was, toggled, held;

    public static boolean active() {
        return Config.data.enabled && Config.data.zoom && key != null
                && (Config.data.zoomToggle ? toggled : key.isPressed());
    }

    private static float target() { return active() ? Math.max(1.5f, Config.data.zoomPower + extra) : 1; }

    public static float apply(float fov) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        level = Config.data.zoomSmooth ? level + (target() - level) * Math.min(1, dt * Config.data.zoomSpeed) : target();
        return fov / level;
    }

    public static void tick(MinecraftClient mc) {
        boolean press = key.isPressed() && mc.currentScreen == null;
        if (press && !held) toggled = !toggled;
        held = press;
        boolean now = active();
        if (now && !was) { cinema = mc.options.smoothCameraEnabled; if (Config.data.zoomCinema) mc.options.smoothCameraEnabled = true; }
        if (!now && was) { mc.options.smoothCameraEnabled = cinema; extra = 0; }
        was = now;
    }

    public static void hud(net.minecraft.client.gui.DrawContext c, MinecraftClient mc) {
        if (level < 1.05f) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        float f = Math.min(1, (level - 1) / 2);
        if (Config.data.zoomFrame)
            for (int i = 0; i < 24; i++) {
                int col = (int) ((24 - i) * 5 * f) << 24;
                c.fill(i, i, w - i, i + 1, col);
                c.fill(i, h - i - 1, w - i, h - i, col);
                c.fill(i, i + 1, i + 1, h - i - 1, col);
                c.fill(w - i - 1, i + 1, w - i, h - i - 1, col);
            }
        if (Config.data.zoomText && active())
            c.drawCenteredTextWithShadow(mc.textRenderer, String.format("%.1fx", level), w / 2, h / 2 + 18, 0xFFFFFFFF);
    }
}
