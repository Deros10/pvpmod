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
public class CrosshairMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void pvp$blur(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        pl.pvpmod.MotionBlur.render();
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void pvp$hide(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        if (Config.data.enabled && Config.data.cross) ci.cancel();
    }
}
