package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import java.util.HashSet;
import java.util.Set;

// jedno naciśnięcie klawisza = jedna wiadomość lub komenda
public class Macros {
    private static final Set<Integer> held = new HashSet<>();

    public static void tick(MinecraftClient mc) {
        if (!Config.data.enabled || mc.player == null) return;
        for (var m : Config.data.macros) {
            if (m.key < 0) continue;
            boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key);
            if (!down) { held.remove(m.key); continue; }
            if (!held.add(m.key) || mc.currentScreen != null || m.text.isBlank()) continue;
            if (m.text.startsWith("/")) mc.player.networkHandler.sendChatCommand(m.text.substring(1));
            else mc.player.networkHandler.sendChatMessage(m.text);
        }
    }
}
