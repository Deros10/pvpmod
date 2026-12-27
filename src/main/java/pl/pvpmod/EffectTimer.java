package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.Collections;

public class EffectTimer {
    public static int count(MinecraftClient mc) {
        return mc.player == null ? 0 : mc.player.getStatusEffects().size();
    }

    public static void draw(DrawContext c, MinecraftClient mc, boolean bg, boolean shadow) {
        if (mc.player == null) return;
        var list = new ArrayList<StatusEffectInstance>(mc.player.getStatusEffects());
        list.sort(Collections.reverseOrder());
        int x = 0;
        if (list.isEmpty()) c.drawText(mc.textRenderer, "0:30", 2, 15, 0xFFFFFFFF, shadow);
        for (StatusEffectInstance e : list) {
            if (bg) c.drawGuiTexture(RenderLayer::getGuiTextured, Identifier.ofVanilla("hud/effect_background"), x, 0, 24, 24);
            var sprite = mc.getStatusEffectSpriteManager().getSprite(e.getEffectType());
            c.drawSpriteStretched(RenderLayer::getGuiTextured, sprite, x + 3, 2, 18, 18);
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : sec >= 60 ? sec / 60 + ":" + String.format("%02d", sec % 60) : String.valueOf(sec);
            var m = c.getMatrices();
            m.push();
            m.translate(0, 0, 200);
            c.drawText(mc.textRenderer, time, x + 12 - mc.textRenderer.getWidth(time) / 2, 15,
                    !e.isInfinite() && sec <= 10 ? 0xFFFF5555 : 0xFFFFFFFF, shadow);
            if (e.getAmplifier() > 0) {
                String level = String.valueOf(e.getAmplifier() + 1);
                c.drawText(mc.textRenderer, level, x + 22 - mc.textRenderer.getWidth(level), 2, 0xFFFFE055, shadow);
            }
            m.pop();
            x += 25;
        }
    }
}
