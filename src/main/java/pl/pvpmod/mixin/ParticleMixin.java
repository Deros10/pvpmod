package pl.pvpmod.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvpmod.Config;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addBlockBreakParticles", at = @At("HEAD"), cancellable = true)
    private void pvp$broken(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (Config.data.enabled && Config.data.noParticles) ci.cancel();
    }

    @Inject(method = "addBlockBreakingParticles", at = @At("HEAD"), cancellable = true)
    private void pvp$breaking(BlockPos pos, Direction side, CallbackInfo ci) {
        if (Config.data.enabled && Config.data.noParticles) ci.cancel();
    }

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void pvp$explosion(ParticleEffect effect, double x, double y, double z,
                                 double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        var me = net.minecraft.client.MinecraftClient.getInstance().player;
        if (Config.data.enabled && Config.data.cpuParticles && me != null && me.squaredDistanceTo(x, y, z) > 16 * 16) {
            cir.setReturnValue(null);
            return;
        }
        if (Config.fighting() && Config.data.combatParticles || Config.data.enabled && Config.data.ultra || Config.boost() || Config.data.enabled && Config.data.noAll) cir.setReturnValue(null);
        else if (Config.data.enabled && Config.data.noExplosions && (effect.getType() == ParticleTypes.EXPLOSION
                || effect.getType() == ParticleTypes.EXPLOSION_EMITTER)) cir.setReturnValue(null);
    }

    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"), cancellable = true)
    private void pvp$totem(net.minecraft.entity.Entity entity, ParticleEffect effect, int age, CallbackInfo ci) {
        var d = Config.data;
        if (d.enabled && d.totem && d.totemNoParticles && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) ci.cancel();
    }
}
