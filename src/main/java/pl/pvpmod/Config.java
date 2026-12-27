package pl.pvpmod;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Data {
        public boolean enabled = true, smallFire = true, noExplosions = true, web = true, noParticles = true, fps = true, coords = true, facing = true, ping = true, keys = false;
        public boolean hitbox = false, hbPlayers = true, hbMobs = true, hbItems = false, hbArrows = true, hbSelf = false, hbEye = false, hbLook = false;
        public boolean srvPlayers = false, srvStands = false, srvFrames = false, srvItems = false;
        public boolean overlay = false, ovFill = true, ovRainbow = false, totem = false, totemHide = false, totemNoParticles = false;
        public int ovColor = 2, ovAlpha = 30, tPop = 50, tX = 0, tY = 0, tHand = 70, tHandY = 0, crossScale = 100;
        public boolean blur = false, blurMove = false, crossOutline = true, crossDynamic = false, crossTarget = true, crossRainbow = false;
        public int blurPower = 50, crossShape = 0, crossThick = 1, crossAlpha = 100;
        public String grid = "0".repeat(121);
        public boolean armorSlots = true, armorHand = false, armorWarn = true, hideOff = false, cross = false, crossDot = true;
        public int hbColor = 0, hbTarget = 4, hbHurt = 6, hbRange = 48, armorScale = 100, armorDur = 1, vrx = 0, vrz = 0, bright = 2, crossSize = 4, crossGap = 2, crossColor = 0;
        public boolean armor = true, armorVertical = false, armorPercent = true, noAll = false, noAnim = false;
        public int armorX = -1, armorY = -1;
        public boolean fpsBoost = false, colorOn = false, saved = false, oShadows = true;
        public int nameColor = 0, valueColor = 0, sat = 6, tone = 0, vx = 0, vy = 0, vz = 0, vsize = 100, vrot = 0, oBlend = 2, oView = 12;
        public double oDist = 1.0;
        public String oClouds = "FANCY";
        public int font = 0, fireSize = 70, fireLow = 30, keysX = -1, keysY = -1;
        public int theme = 0, r = 255, g = 120, b = 40;
    }
    public static final String[] THEMES = {"Fiolet", "Ocean", "Las", "Ogień", "Róż", "Własny",
            "Czerwony", "Złoty", "Limonka", "Turkus", "Niebieski", "Biały"};
    private static final int[] COLORS = {0x9B6CFF, 0x22B8F0, 0x3DDC84, 0xFF6B35, 0xFF5FA2, 0,
            0xE5383B, 0xD9A404, 0x84CC16, 0x14B8A6, 0x3B5BFF, 0x9CA3AF};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpmod.json");
    public static Data data = new Data();

    public static final int[] PALETTE = {0xFFFFFFFF, 0xFF4DA6FF, 0xFF55FFFF, 0xFF55FF77, 0xFFFFE055,
            0xFFFF9933, 0xFFFF5555, 0xFFFF77CC, 0xFFB077FF, 0xFFAAAAAA};

    public static boolean boost() { return data.enabled && data.fpsBoost; }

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
