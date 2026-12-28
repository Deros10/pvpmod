package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(BossBarHud.class)
public class BossMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void pvp$bossBefore(DrawContext c, CallbackInfo ci) {
        float s = Config.data.enabled ? Config.data.bossScale / 100f : 1f;
        float x = c.getScaledWindowWidth() / 2f, y = 0f;
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(s, s, 1);
        c.getMatrices().translate(-x, -y, 0);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void pvp$bossAfter(DrawContext c, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
