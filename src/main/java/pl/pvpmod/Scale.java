package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public class Scale {
    // skala dla danego ekranu; 0 = zostaw zwykłą
    public static int wanted(Screen screen) {
        var mc = MinecraftClient.getInstance();
        var d = Config.data;
        if (mc == null || mc.getWindow() == null || !d.enabled || !d.guiSplit) return 0;
        int want = mc.world != null && (screen == null || screen instanceof ScaleScreen) ? d.guiHud : d.guiMenu;
        int max = Math.max(1, Math.min(mc.getWindow().getFramebufferWidth() / 320, mc.getWindow().getFramebufferHeight() / 240));
        return Math.min(want, max);
    }

    public static void apply(Screen screen) {
        var mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        int s = wanted(screen);
        if (s == 0) s = mc.getWindow().calculateScaleFactor(mc.options.getGuiScale().getValue(), mc.options.getForceUnicodeFont().getValue());
        if (mc.getWindow().getScaleFactor() == s) return;
        mc.getWindow().setScaleFactor(s);
        if (mc.currentScreen == screen && screen != null)
            screen.resize(mc, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
    }
}
