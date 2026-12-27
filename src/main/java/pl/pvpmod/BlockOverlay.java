package pl.pvpmod;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class BlockOverlay {
    public static boolean render(WorldRenderContext ctx, WorldRenderContext.BlockOutlineContext o) {
        var d = Config.data;
        var world = MinecraftClient.getInstance().world;
        if (!d.enabled || !d.overlay || world == null || ctx.consumers() == null) return true;
        BlockPos p = o.blockPos();
        var shape = o.blockState().getOutlineShape(world, p);
        if (shape.isEmpty()) return true;
        Box b = shape.getBoundingBox().offset(p.getX() - o.cameraX(), p.getY() - o.cameraY(), p.getZ() - o.cameraZ()).expand(0.002);
        int col = d.ovRainbow ? java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 3000 / 3000f, 0.8f, 1f) : Config.PALETTE[d.ovColor];
        float r = (col >> 16 & 255) / 255f, g = (col >> 8 & 255) / 255f, bl = (col & 255) / 255f;
        var m = ctx.matrixStack();
        if (d.ovFill)
            VertexRendering.drawFilledBox(m, ctx.consumers().getBuffer(RenderLayer.getDebugFilledBox()),
                    b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, r, g, bl, d.ovAlpha / 100f);
        VertexRendering.drawBox(m, ctx.consumers().getBuffer(RenderLayer.getLines()),
                b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, r, g, bl, 1f);
        return false;
    }
}
