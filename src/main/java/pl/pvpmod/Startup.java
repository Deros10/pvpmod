package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.CloudRenderMode;

public class Startup {
    private static boolean welcomeShown;

    public static void tick(MinecraftClient mc) {
        var d = Config.data;
        if (mc.getOverlay() != null) return;
        // jednorazowa optymalizacja pod komputer
        if (d.autoOpt && !d.optDone) {
            var rt = Runtime.getRuntime();
            int cores = rt.availableProcessors();
            long ram = rt.maxMemory() >> 20;
            int rank = cores >= 12 && ram >= 3500 ? 2 : cores >= 6 && ram >= 2000 ? 1 : 0;
            var o = mc.options;
            o.getViewDistance().setValue(new int[]{6, 10, 14}[rank]);
            o.getSimulationDistance().setValue(new int[]{5, 6, 8}[rank]);
            o.getEntityShadows().setValue(false);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getBiomeBlendRadius().setValue(rank);
            o.getEnableVsync().setValue(false);
            o.write();
            d.optDone = true;
            Config.save();
        }
        if (d.enabled && d.faronTitle && !FaronTitleScreen.vanilla && mc.currentScreen instanceof TitleScreen) {
            if (!welcomeShown) {
                welcomeShown = true;
                mc.setScreen(new WelcomeScreen());
            } else {
                mc.setScreen(new FaronTitleScreen());
            }
        }
    }
}
