package pl.pvpmod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pvpmod.Config;

@Mixin(EntityRenderDispatcher.class)
public class CullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void pvp$cull(Entity e, Frustum f, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        var d = Config.data;
        var me = MinecraftClient.getInstance().player;
        if (!d.enabled || me == null || e == me) return;
        double dist = e.squaredDistanceTo(me);
        if (Config.fighting() && d.combatClutter && dist > 6 * 6 && (e instanceof ItemEntity
                || e instanceof ArmorStandEntity || e instanceof ItemFrameEntity)) {
            cir.setReturnValue(false);
            return;
        }
        if (d.srvPlayers && e instanceof PlayerEntity && dist > 32 * 32
                || d.srvStands && e instanceof ArmorStandEntity && dist > 12 * 12
                || d.srvFrames && e instanceof ItemFrameEntity && dist > 12 * 12
                || d.srvItems && e instanceof ItemEntity && dist > 12 * 12)
            cir.setReturnValue(false);
        if (d.cpuArrows && e instanceof net.minecraft.entity.projectile.ProjectileEntity && dist > 24 * 24
                || d.srvPaintings && e instanceof net.minecraft.entity.decoration.painting.PaintingEntity && dist > 12 * 12)
            cir.setReturnValue(false);
    }
}
