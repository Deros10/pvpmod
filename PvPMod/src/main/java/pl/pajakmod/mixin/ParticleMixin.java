package pl.pajakmod.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pajakmod.Config;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void pajak$broken(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (Config.data.noParticles) ci.cancel();
    }

    @Inject(method = "addBlockBreakingParticles", at = @At("HEAD"), cancellable = true)
    private void pajak$breaking(BlockPos pos, Direction side, CallbackInfo ci) {
        if (Config.data.noParticles) ci.cancel();
    }
}
