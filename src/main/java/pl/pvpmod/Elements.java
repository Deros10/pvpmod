package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

// zegar (0), dzień (1) i muzyka (2): można je przesuwać i powiększać
public class Elements {
    public static boolean on(int i) {
        var d = Config.data;
        return i == 0 ? d.clock : i == 1 ? d.day : i == 2 ? d.music : i == 3 ? d.cps : i == 4 ? d.totems : i == 5 ? d.effects : d.invHud;
    }

    public static String text(MinecraftClient mc, int i) {
        if (i == 0) return Lang.t("Godzina: ") + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        if (i == 1) return Lang.t("Dzień: ") + (mc.world == null ? 1 : mc.world.getTimeOfDay() / 24000 + 1);
        if (i == 5) return Lang.t("Efekty");
        if (i == 3) return "CPS: " + clicks.size();
        if (i == 4) return Lang.t("Totemy: ") + (mc.player == null ? 0 : mc.player.getInventory().count(net.minecraft.item.Items.TOTEM_OF_UNDYING));
        Music.poll();
        return Music.song.isEmpty() ? Lang.t("Włącz Spotify lub YouTube Music") : Music.song;
    }

    private static final java.util.ArrayDeque<Long> clicks = new java.util.ArrayDeque<>();
    private static boolean down;

    // liczy kliknięcia lewym z ostatniej sekundy
    public static void tick(MinecraftClient mc) {
        boolean now = mc.options.attackKey.isPressed();
        long t = System.currentTimeMillis();
        if (now && !down) clicks.add(t);
        down = now;
        while (!clicks.isEmpty() && t - clicks.peek() > 1000) clicks.poll();
    }

    private static String[] lines(MinecraftClient mc, int i) {
        if (i == 5 && mc.player != null && !mc.player.getStatusEffects().isEmpty()) {
            return mc.player.getStatusEffects().stream().map(e -> {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : sec / 60 + ":" + String.format("%02d", sec % 60);
                return e.getEffectType().value().getName().getString()
                        + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "") + "  " + time;
            }).toArray(String[]::new);
        }
        String t = text(mc, i);
        int cut = t.indexOf(" - ");
        if (i != 2 || cut < 0 || !Config.data.musicArtist) return new String[]{t};
        // Spotify podaje "Wykonawca - Tytuł"
        return new String[]{t.substring(cut + 3), t.substring(0, cut)};
    }

    private static int width(MinecraftClient mc, int i) {
        if (i == 6) return new int[]{9, 3, 27}[Config.data.invLayout] * 18 + 4;
        if (i == 2) return 180;
        if (i == 5) return Math.max(1, EffectTimer.count(mc)) * 25;
        int w = 0;
        for (String l : lines(mc, i)) w = Math.max(w, mc.textRenderer.getWidth(l));
        return w + (i == 2 ? 36 : 12);
    }

    private static int height(MinecraftClient mc, int i) { return i == 6 ? new int[]{3, 9, 1}[Config.data.invLayout] * 18 + 4 : i == 2 ? 30 : i == 5 ? 24 : 17; }

    // zwraca {x, y, szerokość, wysokość}
    public static int[] box(DrawContext c, MinecraftClient mc, int i) {
        var d = Config.data;
        int w = width(mc, i) * d.esize[i] / 100, h = height(mc, i) * d.esize[i] / 100;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        int x = d.ex[i] < 0 ? sw - w - 4 : Math.min(d.ex[i], sw - w);
        int y = d.ey[i] < 0 ? 4 + i * 32 : Math.min(d.ey[i], sh - h);
        return new int[]{x, y, w, h};
    }

    public static void draw(DrawContext c, MinecraftClient mc, int i) {
        if (!on(i)) return;
        if (i == 5 && !(mc.currentScreen instanceof HudEditScreen) && (mc.player == null || mc.player.getStatusEffects().isEmpty())) return;
        int[] b = box(c, mc, i);
        float s = Config.data.esize[i] / 100f;
        var m = c.getMatrices();
        m.push();
        m.translate(b[0], b[1], 0);
        m.scale(s, s, 1);
        var d = Config.data;
        if (i == 6) {
            int cols = new int[]{9, 3, 27}[d.invLayout], rows = 27 / cols;
            int w6 = cols * 18 + 4, h6 = rows * 18 + 4;
            // style: 0 ciemny, 1 jak w grze, 2 motyw
            if (!d.noBg[i]) c.fill(0, 0, w6, h6, d.invStyle == 1 ? 0xFFC6C6C6 : d.invStyle == 2 ? 0x90000000 | Config.accent() & 0xFFFFFF : 0x90101014);
            for (int k = 0; k < 27 && mc.player != null; k++) {
                var stack = mc.player.getInventory().getStack(9 + k);
                if (d.invHide && stack.isEmpty()) continue;
                // w pionie rzędy ekwipunku stają się kolumnami
                int col = d.invLayout == 1 ? k / 9 : k % cols, row = d.invLayout == 1 ? k % 9 : k / cols;
                int ix = 3 + col * 18, iy = 3 + row * 18;
                if (!d.noBg[i]) c.fill(ix - 1, iy - 1, ix + 17, iy + 17, d.invStyle == 1 ? 0xFF8B8B8B : 0x20FFFFFF);
                c.drawItem(stack, ix, iy);
                c.drawStackOverlay(mc.textRenderer, stack, ix, iy);
            }
            m.pop();
            return;
        }
        if (i == 5) {
            EffectTimer.draw(c, mc, !d.noBg[i], !d.noShadow[i]);
            m.pop();
            return;
        }
        int w = width(mc, i), h = height(mc, i);
        int bg = i != 2 || d.musicStyle == 0 ? 0xC0101016 : d.musicStyle == 1 ? Config.accent() & 0xFFFFFF | 0xB0000000 : 0x30000000;
        if (!d.noBg[i]) {
            c.fill(1, 0, w - 1, h, bg);
            c.fill(0, 1, 1, h - 1, bg);
            c.fill(w - 1, 1, w, h - 1, bg);
        }
        boolean sh = !d.noShadow[i];
        String[] l = lines(mc, i);
        if (i == 2) {
            if (!d.noBg[i]) c.fill(4, 4, 26, 26, 0x50FFFFFF);
            for (int k = 0; k < 4; k++) {
                int bar = d.musicBars && !Music.song.isEmpty()
                        ? 4 + (int) (Math.abs(Math.sin(System.currentTimeMillis() / (170.0 + k * 45) + k)) * 12) : 6;
                c.fill(7 + k * 5, 23 - bar, 10 + k * 5, 23, 0xFFFFFFFF);
            }
            c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(l[0], 144), 31, l.length > 1 ? 6 : 11, 0xFFFFFFFF, sh);
            if (l.length > 1) c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(l[1], 144), 31, 17, 0xFFB8B8C8, sh);
        } else {
            for (int k = 0; k < l.length; k++) c.drawText(mc.textRenderer, l[k], 6, 5 + k * 11, 0xFFFFFFFF, sh);
        }
        m.pop();
    }
}
