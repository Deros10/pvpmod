package pl.pvpmod.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void pvp$before(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        m.push();
        if (Config.data.enabled && Config.data.smallFire) {
            float s = Config.data.fireSize / 100f;
            m.translate(0f, -Config.data.fireLow / 100f, 0f);
            m.scale(s, s, 1f);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void pvp$after(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        m.pop();
    }
}
