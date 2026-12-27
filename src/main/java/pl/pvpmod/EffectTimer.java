package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import java.util.ArrayList;
import java.util.Collections;

// czas i poziom na zwykłych ikonach efektów w prawym górnym rogu
public class EffectTimer {
    public static void draw(DrawContext c, MinecraftClient mc) {
        if (!Config.data.effects || mc.player == null) return;
        var list = new ArrayList<StatusEffectInstance>(mc.player.getStatusEffects());
        list.sort(Collections.reverseOrder()); // ta sama kolejność co w grze
        int good = 0, bad = 0;
        for (StatusEffectInstance e : list) {
            if (!e.shouldShowIcon()) continue;
            boolean beneficial = e.getEffectType().value().isBeneficial();
            int x = c.getScaledWindowWidth() - 25 * (beneficial ? ++good : ++bad);
            int y = (beneficial ? 1 : 27) + (mc.isDemo() ? 15 : 0);
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : sec >= 60 ? sec / 60 + ":" + String.format("%02d", sec % 60) : String.valueOf(sec);
            var m = c.getMatrices();
            m.push();
            m.translate(0, 0, 200);
            c.drawCenteredTextWithShadow(mc.textRenderer, time, x + 12, y + 15, !e.isInfinite() && sec <= 10 ? 0xFFFF5555 : 0xFFFFFFFF);
            if (e.getAmplifier() > 0 && e.getAmplifier() < 10) {
                String level = new String[]{"II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"}[e.getAmplifier() - 1];
                c.drawTextWithShadow(mc.textRenderer, level, x + 23 - mc.textRenderer.getWidth(level), y + 2, 0xFFFFE055);
            }
            m.pop();
        }
    }
}
