package pl.pvpmod;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Macro {
        public String text = "";
        public int key = -1;
    }

    public static class Data {
        public boolean enabled = true, smallFire = true, noExplosions = true, web = true, noParticles = true, fps = true, coords = true, facing = true, ping = true, keys = false;
        public boolean hitbox = false, hbPlayers = true, hbMobs = true, hbItems = false, hbArrows = true, hbSelf = false, hbEye = false, hbLook = false;
        public boolean srvPlayers = false, srvStands = false, srvFrames = false, srvItems = false;
        public boolean music = false, cps = false, totems = false, musicArtist = true, musicBars = true;
        public boolean cpuChests = false, srvOrbs = false, srvPaintings = false, srvFalling = false;
        public int musicStyle = 0;
        public boolean zoom = true, zoomSmooth = true, zoomCinema = false, zoomScroll = true, zoomFrame = true, zoomText = true;
        public boolean cpuParticles = false, cpuArrows = false;
        public boolean[] noBg = new boolean[7], noShadow = new boolean[7];
        public int zoomPower = 4, zoomSpeed = 14, zoomStep = 1, keysScale = 100;
        public java.util.List<Macro> macros = new java.util.ArrayList<>();
        public boolean invHud = false, invHide = false;
        public int invLayout = 0, invStyle = 0, animType = 0;
        public int style = 0;
        public boolean autoSprint = false, shShift = false, shEmpty = false, shCount = false;
        public int shX = 0, shY = 0;
        public java.util.List<String> fav = new java.util.ArrayList<>();
        public boolean ultra = false, uAo = true, uShadows = true, uFancy = true;
        public int bg = 0, uView = 12, uSim = 12, uBlend = 2;
        public double uDist = 1.0;
        public boolean shNames = false, shBorder = true;
        public int shScale = 100, shAlpha = 90, shPos = 0;
        public boolean fancy = true, combat = false, combatParticles = true, combatAnim = true, combatClutter = true, combatText = true;
        public int tabScale = 100, sbScale = 100, sbY = 0;
        public boolean autoFps = false;
        public int infoX = 0, infoY = 0, logHidden = 0;
        public int autoTarget = 60, autoBase = 0;
        public boolean faronTitle = true, autoOpt = true, optDone = false;
        public boolean zoomReady = false;
        public boolean zoomToggle = false, zoomHand = true, effects = false, shulker = true;
        public int[] ex = {-1, -1, -1, -1, -1, -1, -1}, ey = {-1, -1, -1, -1, -1, -1, -1}, esize = {100, 100, 100, 100, 100, 100, 100};
        public int titleScale = 100, actionScale = 100, bossScale = 100;
        public boolean english = false, guiSplit = false, clock = false, day = false;
        public int guiHud = 2, guiMenu = 3;
        public boolean rounded = true, sound = true, anim = true, dim = false, hudShadow = true, hudBg = false, hudRight = false;
        public int menuAlpha = 100, hudScale = 100;
        public boolean overlay = false, ovFill = true, ovRainbow = false, totem = false, totemHide = false, totemNoParticles = false;
        public int ovColor = 2, ovAlpha = 30, tPop = 50, tX = 0, tY = 0, tHand = 70, tHandY = 0, crossScale = 100;
        public boolean blur = false, blurMove = false, crossOutline = true, crossDynamic = false, crossTarget = true, crossRainbow = false;
        public int blurPower = 35, crossShape = 0, crossThick = 1, crossAlpha = 100;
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
            "Czerwony", "Złoty", "Limonka", "Turkus", "Niebieski", "Biały",
            "Krwisty", "Koral", "Brzoskwinia", "Bursztyn", "Oliwka", "Mięta", "Szmaragd", "Morski",
            "Błękit", "Szafir", "Indygo", "Lawenda", "Śliwka", "Magenta", "Malina", "Grafit", "Tęcza",
            "Neon róż", "Neon zieleń", "Lód", "Ogień smoka", "Galaktyka", "Cukierek", "Toksyczny", "Królewski", "Pomarańcza", "Akwamaryn", "Wiśnia", "Srebro"};
    private static final int[] COLORS = {0x9B6CFF, 0x22B8F0, 0x3DDC84, 0xFF6B35, 0xFF5FA2, 0,
            0xE5383B, 0xD9A404, 0x84CC16, 0x14B8A6, 0x3B5BFF, 0x9CA3AF,
            0xB91C1C, 0xFF7F6E, 0xFFAB76, 0xF59E0B, 0x808A2C, 0x6EE7B7, 0x059669, 0x0E7490,
            0x60A5FA, 0x1D4ED8, 0x6366F1, 0xC4B5FD, 0x7E22CE, 0xD946EF, 0xE11D6A, 0x4B5563, -1,
            0xFF2D95, 0x39FF14, 0x9BE7FF, 0xFF4500, 0x7C3AED, 0xFF9ECF, 0xB6E300, 0x4338CA, 0xFF8A00, 0x2DD4BF, 0xBE123C, 0xCBD5E1};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpmod.json");
    public static Data data = new Data();

    public static final int[] PALETTE = {0xFFFFFFFF, 0xFF4DA6FF, 0xFF55FFFF, 0xFF55FF77, 0xFFFFE055,
            0xFFFF9933, 0xFFFF5555, 0xFFFF77CC, 0xFFB077FF, 0xFFAAAAAA};

    public static long fightUntil;

    public static boolean fighting() {
        return data.enabled && data.combat && System.currentTimeMillis() < fightUntil;
    }

    public static boolean boost() { return data.enabled && data.fpsBoost; }

    public static int accent() {
        int rgb = data.theme >= 0 && data.theme < COLORS.length && data.theme != 5 ? COLORS[data.theme]
                : (data.r << 16) | (data.g << 8) | data.b;
        if (rgb == -1) rgb = java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 5000 / 5000f, 0.7f, 1f);
        return 0xFF000000 | rgb;
    }
    public static void load() {
        try {
            Data d = new Gson().fromJson(Files.readString(FILE), Data.class);
            if (d != null) {
                if (d.ex == null || d.ex.length < 7) { d.ex = new Data().ex; d.ey = new Data().ey; d.esize = new Data().esize; }
                if (d.noBg == null || d.noBg.length < 7 || d.noShadow == null || d.noShadow.length < 7) { d.noBg = new boolean[7]; d.noShadow = new boolean[7]; }
                if (!d.zoomReady) { d.zoom = true; d.zoomFrame = false; d.zoomReady = true; }
                d.cpuChests = false; d.cpuParticles = false; d.cpuArrows = false;
                if (d.macros == null) d.macros = new java.util.ArrayList<>();
                if (d.fav == null) d.fav = new java.util.ArrayList<>();
                d.blurPower = Math.min(d.blurPower, 60);
                data = d;
            }
        } catch (Exception ignored) { }
    }
    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); } catch (Exception ignored) { }
    }
}
