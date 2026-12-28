package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public class Scale {
    // skala dla danego ekranu; 0 = zostaw zwykłą
    public static int wanted(Screen screen) {
        var mc = MinecraftClient.getInstance();
        var d = Config.data;
        if (mc == null || mc.getWindow() == null) return 0;
        boolean split = d.enabled && d.guiSplit;
        boolean menu = screen instanceof MenuScreen;
        if (!split && !menu) return 0;
        int want = !split ? vanilla() : mc.world != null && (screen == null || screen instanceof ScaleScreen) ? d.guiHud : d.guiMenu;
        int w = mc.getWindow().getFramebufferWidth(), h = mc.getWindow().getFramebufferHeight();
        // okno moda ma 524 x 304, więc zmniejszamy skalę, gdy się nie mieści
        int max = menu ? Math.min(w / 564, h / 346) : Math.min(w / 320, h / 240);
        return Math.min(want, Math.max(1, max));
    }

    private static int vanilla() {
        var mc = MinecraftClient.getInstance();
        int auto = Math.max(1, Math.min(mc.getWindow().getFramebufferWidth() / 320, mc.getWindow().getFramebufferHeight() / 240));
        int set = mc.options.getGuiScale().getValue();
        return set == 0 ? auto : Math.min(set, auto);
    }

    public static void apply(Screen screen) {
        var mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null || mc.options == null) return;
        int s = wanted(screen);
        if (s == 0) s = vanilla();
        if (mc.getWindow().getScaleFactor() == s) return;
        mc.getWindow().setScaleFactor(s);
        if (mc.currentScreen == screen && screen != null)
            screen.resize(mc, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());
    }
}
