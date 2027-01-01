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
public class SidebarMixin {
    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), require = 0)
    private void pvp$before(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        var m = c.getMatrices();
        m.push();
        if (!Config.data.enabled) return;
        float s = Config.data.sbScale / 100f, x = c.getScaledWindowWidth(), y = c.getScaledWindowHeight() / 2f;
        m.translate(x, y - Config.data.sbY, 0);
        m.scale(s, s, 1);
        m.translate(-x, -y, 0);
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("RETURN"), require = 0)
    private void pvp$after(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
