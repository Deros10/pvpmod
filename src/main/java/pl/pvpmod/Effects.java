package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.util.Identifier;
import pl.pvpmod.mixin.GameRendererInvoker;

public class Effects {
    private static boolean colorApplied;
    private static int timer;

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
        if (mc.player != null && (mc.player.hurtTime > 0
                || o.attackKey.isPressed() && mc.targetedEntity instanceof net.minecraft.entity.LivingEntity))
            Config.fightUntil = System.currentTimeMillis() + 8000;
        if (d.enabled && d.autoFps && mc.world != null) {
            if (d.autoBase == 0) d.autoBase = o.getViewDistance().getValue();
            if (++timer >= 80 && mc.currentScreen == null && mc.isWindowFocused()) {
                timer = 0;
                int view = o.getViewDistance().getValue(), fps = mc.getCurrentFps();
                int target = Math.min(d.autoTarget, o.getMaxFps().getValue() - 10);
                if (fps < target && view > 4) o.getViewDistance().setValue(view - 1);
                else if (fps > target * 3 / 2 && view < d.autoBase) o.getViewDistance().setValue(view + 1);
            }
        } else if (!d.autoFps && d.autoBase != 0) {
            o.getViewDistance().setValue(d.autoBase);
            d.autoBase = 0;
            o.write();
            Config.save();
        }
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
