package pl.pvpmod.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(GameRenderer.class)
public class TotemMixin {
    // tylko obraz świata: GUI jest rysowane dopiero później
    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void pvp$blur(net.minecraft.client.render.RenderTickCounter t, CallbackInfo ci) {
        pl.pvpmod.MotionBlur.render();
    }

    @Inject(method = "renderFloatingItem", at = @At("HEAD"), cancellable = true)
    private void pvp$before(DrawContext c, float delta, CallbackInfo ci) {
        var d = Config.data;
        if (d.enabled && d.totem && d.totemHide) { ci.cancel(); return; }
        var m = c.getMatrices();
        m.push();
        if (!d.enabled || !d.totem) return;
        float cx = c.getScaledWindowWidth() / 2f, cy = c.getScaledWindowHeight() / 2f, s = d.tPop / 100f;
        m.translate(cx + d.tX * cx / 100f, cy + d.tY * cy / 100f, 0);
        m.scale(s, s, s);
        m.translate(-cx, -cy, 0);
    }

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void pvp$after(DrawContext c, float delta, CallbackInfo ci) {
        c.getMatrices().pop();
    }
}
