package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.util.Identifier;
import pl.pvpmod.mixin.GameRendererInvoker;

public class Effects {
    private static boolean colorApplied;

    public static void tick(MinecraftClient mc) {
        var d = Config.data;
        if (d.enabled && d.colorOn && mc.world != null) {
            ((GameRendererInvoker) mc.gameRenderer).pvp$setPost(Identifier.of("pvpmod", "g" + d.tone + "_" + d.bright + "_" + d.sat));
            colorApplied = true;
        } else if (colorApplied) {
            mc.gameRenderer.clearPostProcessor();
            colorApplied = false;
        }
        var o = mc.options;
        if (Config.boost() && !d.saved) {
            d.oShadows = o.getEntityShadows().getValue();
            d.oClouds = o.getCloudRenderMode().getValue().name();
            d.oBlend = o.getBiomeBlendRadius().getValue();
            d.oView = o.getViewDistance().getValue();
            d.oDist = o.getEntityDistanceScaling().getValue();
            o.getEntityShadows().setValue(false);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getBiomeBlendRadius().setValue(0);
            o.getViewDistance().setValue(Math.min(d.oView, 8));
            o.getEntityDistanceScaling().setValue(0.5);
            d.saved = true;
            o.write();
            Config.save();
        } else if (!Config.boost() && d.saved) {
            o.getEntityShadows().setValue(d.oShadows);
            o.getCloudRenderMode().setValue(CloudRenderMode.valueOf(d.oClouds));
            o.getBiomeBlendRadius().setValue(d.oBlend);
            o.getViewDistance().setValue(d.oView);
            o.getEntityDistanceScaling().setValue(d.oDist);
            d.saved = false;
            o.write();
            Config.save();
        }
    }
}
