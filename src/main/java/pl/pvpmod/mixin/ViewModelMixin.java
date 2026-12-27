package pl.pvpmod.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(HeldItemRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void pvp$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                            ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        var d = Config.data;
        if (d.enabled && d.zoomHand && pl.pvpmod.Zoom.level > 1.3f) { ci.cancel(); return; }
        if (d.enabled && d.hideOff && hand == Hand.OFF_HAND) { ci.cancel(); return; }
        m.push();
        if (!d.enabled) return;
        int side = hand == Hand.MAIN_HAND ? 1 : -1;
        float s = d.vsize / 100f;
        m.translate(side * d.vx / 100f, d.vy / 100f, d.vz / 100f);
        float px = side * 0.56f, py = -0.52f, pz = -0.72f;
        m.translate(px, py, pz);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * d.vrot));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(d.vrx));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * d.vrz));
        m.scale(s, s, s);
        if (d.totem && item.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) {
            float t = d.tHand / 100f;
            m.translate(0, d.tHandY / 100f, 0);
            m.translate(px, py, pz);
            m.scale(t, t, t);
            m.translate(-px, -py, -pz);
        }
        m.translate(-px, -py, -pz);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void pvp$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                           ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }
}
