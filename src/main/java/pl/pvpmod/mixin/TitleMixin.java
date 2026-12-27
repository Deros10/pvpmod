package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(InGameHud.class)
public class TitleMixin {
    @Inject(method = "renderTitleAndSubtitle", at = @At("HEAD"))
    private void pvp$titleBefore(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        float s = Config.data.enabled ? Config.data.titleScale / 100f : 1f;
        float x = c.getScaledWindowWidth() / 2f, y = c.getScaledWindowHeight() / 2f;
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(s, s, 1);
        c.getMatrices().translate(-x, -y, 0);
    }

    @Inject(method = "renderTitleAndSubtitle", at = @At("RETURN"))
    private void pvp$titleAfter(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        c.getMatrices().pop();
    }

    @Inject(method = "renderOverlayMessage", at = @At("HEAD"))
    private void pvp$barBefore(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        float s = Config.data.enabled ? Config.data.actionScale / 100f : 1f;
        float x = c.getScaledWindowWidth() / 2f, y = c.getScaledWindowHeight() - 60f;
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(s, s, 1);
        c.getMatrices().translate(-x, -y, 0);
    }

    @Inject(method = "renderOverlayMessage", at = @At("RETURN"))
    private void pvp$barAfter(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
