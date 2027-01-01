package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(PlayerListHud.class)
public class TabScaleMixin {
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void pvp$before(DrawContext c, int width, Scoreboard board, ScoreboardObjective objective, CallbackInfo ci) {
        var m = c.getMatrices();
        m.push();
        if (!Config.data.enabled) return;
        float s = Config.data.tabScale / 100f;
        m.translate(width / 2f, 0, 0);
        m.scale(s, s, 1);
        m.translate(-width / 2f, 0, 0);
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void pvp$after(DrawContext c, int width, Scoreboard board, ScoreboardObjective objective, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
