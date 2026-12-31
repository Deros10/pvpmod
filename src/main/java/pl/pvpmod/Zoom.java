package pl.pvpmod;

import net.minecraft.client.MinecraftClient;

public class Zoom {
    private static boolean down() {
        var mc = MinecraftClient.getInstance();
        return mc.currentScreen == null && net.minecraft.client.util.InputUtil.isKeyPressed(mc.getWindow().getHandle(), 67);
    }
    public static float level = 1, extra = 0;
    private static long last;
    private static boolean cinema, was, toggled, held;

    public static boolean active() {
        return Config.data.enabled && Config.data.zoom
                && (Config.data.zoomToggle ? toggled : down());
    }

    public static float apply(float fov) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        float target = active() ? Math.max(1.5f, Config.data.zoomPower + extra) : 1;
        level = Config.data.zoomSmooth ? level + (target - level) * Math.min(1, dt * Config.data.zoomSpeed) : target;
        return fov / level;
    }

    public static void tick(MinecraftClient mc) {
        boolean press = down();
        if (press && !held) toggled = !toggled;
        held = press;
        boolean now = active();
        if (now && !was) { cinema = mc.options.smoothCameraEnabled; if (Config.data.zoomCinema) mc.options.smoothCameraEnabled = true; }
        if (!now && was) { mc.options.smoothCameraEnabled = cinema; extra = 0; }
        was = now;
    }

    public static void hud(net.minecraft.client.gui.DrawContext c, MinecraftClient mc) {
        if (!active()) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (Config.data.zoomFrame)
            for (int i = 0; i < 20; i++) c.drawBorder(i, i, w - 2 * i, h - 2 * i, (20 - i) * 5 << 24);
        if (Config.data.zoomText)
            c.drawCenteredTextWithShadow(mc.textRenderer, String.format("%.1fx", level), w / 2, h / 2 + 18, 0xFFFFFFFF);
    }
}
