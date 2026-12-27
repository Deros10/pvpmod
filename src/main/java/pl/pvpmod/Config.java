package pl.pvpmod;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Data {
        public boolean enabled = true, smallFire = true, noExplosions = true, web = true, noParticles = true, fps = true, coords = true, facing = true, ping = true, keys = false;
        public int font = 0, fireSize = 70, fireLow = 30, keysX = -1, keysY = -1;
        public int theme = 0, r = 255, g = 120, b = 40;
    }
    public static final String[] THEMES = {"Fiolet", "Ocean", "Las", "Ogień", "Róż", "Własny",
            "Czerwony", "Złoty", "Limonka", "Turkus", "Niebieski", "Biały"};
    private static final int[] COLORS = {0x9B6CFF, 0x22B8F0, 0x3DDC84, 0xFF6B35, 0xFF5FA2, 0,
            0xE5383B, 0xD9A404, 0x84CC16, 0x14B8A6, 0x3B5BFF, 0x9CA3AF};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpmod.json");
    public static Data data = new Data();

    public static int accent() {
        int rgb = data.theme >= 0 && data.theme < COLORS.length && data.theme != 5 ? COLORS[data.theme]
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
