package pl.pvpmod;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Hitboxes {
    public static void render(WorldRenderContext ctx) {
        var d = Config.data;
        var mc = MinecraftClient.getInstance();
        if (!d.enabled || !d.hitbox || mc.world == null || ctx.consumers() == null) return;
        var lines = ctx.consumers().getBuffer(RenderLayer.getLines());
        var m = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(true);
        for (Entity e : mc.world.getEntities()) {
            boolean self = e == mc.player;
            boolean show = self ? d.hbSelf && !mc.options.getPerspective().isFirstPerson()
                    : e instanceof PlayerEntity ? d.hbPlayers : e instanceof LivingEntity ? d.hbMobs
                    : e instanceof ItemEntity ? d.hbItems : e instanceof ProjectileEntity && d.hbArrows;
            if (!show || e.isInvisible() || e.squaredDistanceTo(mc.player) > d.hbRange * d.hbRange) continue;
            int col = Config.PALETTE[e instanceof LivingEntity l && l.hurtTime > 0 ? d.hbHurt
                    : e == mc.targetedEntity ? d.hbTarget : d.hbColor];
            float r = (col >> 16 & 255) / 255f, g = (col >> 8 & 255) / 255f, b = (col & 255) / 255f;
            Box box = e.getBoundingBox().offset(e.getLerpedPos(delta).subtract(e.getPos())).offset(-cam.x, -cam.y, -cam.z);
            VertexRendering.drawBox(m, lines, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, r, g, b, 1f);
            double eye = box.minY + e.getStandingEyeHeight();
            if (d.hbEye && e instanceof LivingEntity)
                VertexRendering.drawBox(m, lines, box.minX, eye, box.minZ, box.maxX, eye + 0.01, box.maxZ, 1f, 0.2f, 0.2f, 1f);
            if (d.hbLook) {
                Vec3d look = e.getRotationVec(delta);
                float x = (float) ((box.minX + box.maxX) / 2), y = (float) eye, z = (float) ((box.minZ + box.maxZ) / 2);
                var entry = m.peek();
                lines.vertex(entry, x, y, z).color(0.3f, 0.5f, 1f, 1f).normal(entry, (float) look.x, (float) look.y, (float) look.z);
                lines.vertex(entry, x + (float) look.x * 2, y + (float) look.y * 2, z + (float) look.z * 2)
                        .color(0.3f, 0.5f, 1f, 1f).normal(entry, (float) look.x, (float) look.y, (float) look.z);
            }
        }
    }
}
