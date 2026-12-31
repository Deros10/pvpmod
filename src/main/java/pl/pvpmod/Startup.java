package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import org.lwjgl.opengl.GL11;
import java.util.Locale;

public class Startup {
    private static boolean welcomeShown;

    private static int detectHardwareRank(int cores, long ramMb) {
        String gpu = String.valueOf(GL11.glGetString(GL11.GL_RENDERER)).toLowerCase(Locale.ROOT);
        boolean dedicatedGpu = gpu.contains("rtx") || gpu.contains("gtx") || gpu.contains("rx ")
                || gpu.contains("radeon rx") || gpu.contains("arc ") || gpu.contains("apple m");
        boolean integratedOnly = !dedicatedGpu && (gpu.contains("intel") || gpu.contains("uhd")
                || gpu.contains("iris") || gpu.contains("vega") || gpu.contains("mesa"));

        int score = 0;
        if (cores >= 12) score += 2; else if (cores >= 6) score += 1;
        if (ramMb >= 3500) score += 2; else if (ramMb >= 2000) score += 1;
        if (dedicatedGpu) score += 2; else if (integratedOnly) score -= 1;

        if (score >= 5) return 2;
        if (score >= 2) return 1;
        return 0;
    }

    public static void tick(MinecraftClient mc) {
        var d = Config.data;
        if (mc.getOverlay() != null) return;
        // jednorazowa optymalizacja pod CPU, RAM i GPU
        if (d.autoOpt && !d.optDone) {
            var rt = Runtime.getRuntime();
            int cores = rt.availableProcessors();
            long ram = rt.maxMemory() >> 20;
            int rank = detectHardwareRank(cores, ram);
            var o = mc.options;
            o.getViewDistance().setValue(new int[]{6, 10, 14}[rank]);
            o.getSimulationDistance().setValue(new int[]{5, 6, 8}[rank]);
            o.getEntityShadows().setValue(false);
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            o.getBiomeBlendRadius().setValue(rank);
            o.getEnableVsync().setValue(false);
            o.getGraphicsMode().setValue(rank == 2 ? GraphicsMode.FANCY : GraphicsMode.FAST);
            if (rank == 0) {
                d.noAll = true;
                d.noAnim = true;
            }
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
