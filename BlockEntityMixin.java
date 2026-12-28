package pl.pvpmod.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pvpmod.Config;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityMixin {
    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void pvp$far(BlockEntity be, float delta, MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        var me = MinecraftClient.getInstance().player;
        if (Config.data.enabled && Config.data.cpuChests && me != null
                && be.getPos().getSquaredDistance(me.getPos()) > 24 * 24) ci.cancel();
    }
}
