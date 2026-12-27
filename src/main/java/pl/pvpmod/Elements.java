package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

// zegar (0), dzień (1) i muzyka (2): można je przesuwać i powiększać
public class Elements {
    public static boolean on(int i) {
        var d = Config.data;
        return i == 0 ? d.clock : i == 1 ? d.day : d.music;
    }

    public static String text(MinecraftClient mc, int i) {
        if (i == 0) return Lang.t("Godzina: ") + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        if (i == 1) return Lang.t("Dzień: ") + (mc.world == null ? 1 : mc.world.getTimeOfDay() / 24000 + 1);
        Music.poll();
        return "♫ " + (Music.song.isEmpty() ? Lang.t("Włącz Spotify lub YouTube Music") : Music.song);
    }

    // zwraca {x, y, szerokość, wysokość}
    public static int[] box(DrawContext c, MinecraftClient mc, int i) {
        var d = Config.data;
        int w = (mc.textRenderer.getWidth(text(mc, i)) + 12) * d.esize[i] / 100, h = 17 * d.esize[i] / 100;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        int x = d.ex[i] < 0 ? sw - w - 4 : Math.min(d.ex[i], sw - w);
        int y = d.ey[i] < 0 ? 4 + i * 22 : Math.min(d.ey[i], sh - h);
        return new int[]{x, y, w, h};
    }

    public static void draw(DrawContext c, MinecraftClient mc, int i) {
        if (!on(i)) return;
        int[] b = box(c, mc, i);
        float s = Config.data.esize[i] / 100f;
        var m = c.getMatrices();
        m.push();
        m.translate(b[0], b[1], 0);
        m.scale(s, s, 1);
        int w = mc.textRenderer.getWidth(text(mc, i)) + 12;
        c.fill(0, 0, w, 17, 0x90000000);
        c.fill(0, 0, 2, 17, Config.accent());
        c.drawTextWithShadow(mc.textRenderer, text(mc, i), 7, 5, 0xFFFFFFFF);
        m.pop();
    }
}
