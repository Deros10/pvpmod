package pl.pajakmod;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Data {
        public boolean web = true, noParticles = true, fps = true, coords = true, facing = true, ping = true, keys = false;
        public int keysX = -1, keysY = -1;
        public int theme = 0, r = 255, g = 120, b = 40;
    }
    public static final String[] THEMES = {"Fiolet", "Ocean", "Las", "Ogień", "Róż", "Własny"};
    private static final int[] COLORS = {0x9B6CFF, 0x22B8F0, 0x3DDC84, 0xFF6B35, 0xFF5FA2};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pajakmod.json");
    public static Data data = new Data();

    public static int accent() {
        int rgb = data.theme >= 0 && data.theme < COLORS.length ? COLORS[data.theme]
                : (data.r << 16) | (data.g << 8) | data.b;
        return 0xFF000000 | rgb;
    }
    public static void load() {
        try {
            Data d = new Gson().fromJson(Files.readString(FILE), Data.class);
            if (d != null) data = d;
        } catch (Exception ignored) { }
    }
    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); } catch (Exception ignored) { }
    }
}
