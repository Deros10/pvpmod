package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

public class MenuScreen extends Screen {
    private record Mod(String name, int cat, Item icon, BooleanSupplier on, Runnable flip) {}
    private record Hit(int x, int y, int w, int h, Runnable click, IntConsumer drag) {}
    private static final String[] TABS = {"Mody", "PvP", "Ekran", "FPS", "Motywy", "Czcionki", "Kolor HUD", "Nasycenie Kolorów", "ViewModel", "Celownik", "Serwer", "Sprzęt", "Ustawienia", "CPU", "Dodatki", "Changelog", "Walka", "Wygląd", "Bindy"};
    private static final int W = 560, H = 342;
    private static int tab;
    private static final int[] fpsHistory = new int[48];
    private static String page = "";
    private final List<Mod> mods = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging;
    private int edit = -1, capture = -1;
    private String search = "", tip, gain, tipName;
    private final long opened = System.currentTimeMillis();
    private DrawContext c;
    private int x, y, mx, my, scroll, bottom;

    public MenuScreen() {
        super(Text.literal("FaronBoost"));
        var d = Config.data;
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        var o = mc.options;
        mods.add(new Mod("Bez bujania", 2, Items.LEATHER_BOOTS, () -> !o.getBobView().getValue(), () -> o.getBobView().setValue(!o.getBobView().getValue())));
        mods.add(new Mod("Bez połysku", 3, Items.ENCHANTED_BOOK, () -> o.getGlintStrength().getValue() == 0, () -> o.getGlintStrength().setValue(o.getGlintStrength().getValue() == 0 ? 0.75 : 0.0)));
        mods.add(new Mod("Bez błysków", 3, Items.LIGHTNING_ROD, () -> o.getHideLightningFlashes().getValue(), () -> o.getHideLightningFlashes().setValue(!o.getHideLightningFlashes().getValue())));
        mods.add(new Mod("Bez ciemności", 2, Items.SCULK_SHRIEKER, () -> o.getDarknessEffectScale().getValue() == 0, () -> o.getDarknessEffectScale().setValue(o.getDarknessEffectScale().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Bez rozmycia menu", 3, Items.GLASS_PANE, () -> o.getMenuBackgroundBlurriness().getValue() == 0, () -> o.getMenuBackgroundBlurriness().setValue(o.getMenuBackgroundBlurriness().getValue() == 0 ? 5 : 0)));
        mods.add(new Mod("Auto FPS", 3, Items.RECOVERY_COMPASS, () -> d.autoFps, () -> d.autoFps = !d.autoFps));
        mods.add(new Mod("Dalecy gracze", 10, Items.PLAYER_HEAD, () -> d.srvPlayers, () -> d.srvPlayers = !d.srvPlayers));
        mods.add(new Mod("Mniej stojaków", 10, Items.ARMOR_STAND, () -> d.srvStands, () -> d.srvStands = !d.srvStands));
        mods.add(new Mod("Mniej ramek", 10, Items.ITEM_FRAME, () -> d.srvFrames, () -> d.srvFrames = !d.srvFrames));
        mods.add(new Mod("Mniej itemów", 10, Items.EMERALD, () -> d.srvItems, () -> d.srvItems = !d.srvItems));
        mods.add(new Mod("Mniejszy Totem", 1, Items.TOTEM_OF_UNDYING, () -> d.totem, () -> d.totem = !d.totem));
        mods.add(new Mod("Obrys bloku", 2, Items.GLASS, () -> d.overlay, () -> d.overlay = !d.overlay));
        mods.add(new Mod("Szybka grafika", 3, Items.OAK_LEAVES, () -> o.getGraphicsMode().getValue() == net.minecraft.client.option.GraphicsMode.FAST, () -> {
            var fast = net.minecraft.client.option.GraphicsMode.FAST;
            o.getGraphicsMode().setValue(o.getGraphicsMode().getValue() == fast ? net.minecraft.client.option.GraphicsMode.FANCY : fast);
            mc.worldRenderer.reload();
        }));
        mods.add(new Mod("Proste światło", 3, Items.TORCH, () -> !o.getAo().getValue(), () -> { o.getAo().setValue(!o.getAo().getValue()); mc.worldRenderer.reload(); }));
        mods.add(new Mod("Mała symulacja", 3, Items.REPEATER, () -> o.getSimulationDistance().getValue() <= 5, () -> o.getSimulationDistance().setValue(o.getSimulationDistance().getValue() <= 5 ? 12 : 5)));
        mods.add(new Mod("Mało chunków", 3, Items.GRASS_BLOCK, () -> o.getViewDistance().getValue() <= 6, () -> o.getViewDistance().setValue(o.getViewDistance().getValue() <= 6 ? 12 : 6)));
        mods.add(new Mod("Bliskie moby", 3, Items.ZOMBIE_HEAD, () -> o.getEntityDistanceScaling().getValue() <= 0.5, () -> o.getEntityDistanceScaling().setValue(o.getEntityDistanceScaling().getValue() <= 0.5 ? 1.0 : 0.5)));
        mods.add(new Mod("Bez zniekształceń", 3, Items.ENDER_EYE, () -> o.getDistortionEffectScale().getValue() == 0, () -> o.getDistortionEffectScale().setValue(o.getDistortionEffectScale().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Układ ekranu", 2, Items.FILLED_MAP, () -> true, () -> mc.setScreen(new HudScreen())));
        mods.add(new Mod("Skala interfejsu", 2, Items.PAINTING, () -> d.guiSplit, () -> d.guiSplit = !d.guiSplit));
        mods.add(new Mod("Muzyka", 2, Items.MUSIC_DISC_CAT, () -> d.music, () -> d.music = !d.music));
        mods.add(new Mod("Licznik CPS", 1, Items.WOODEN_SWORD, () -> d.cps, () -> d.cps = !d.cps));
        mods.add(new Mod("Licznik totemów", 1, Items.TOTEM_OF_UNDYING, () -> d.totems, () -> d.totems = !d.totems));
        mods.add(new Mod("Maks. jasność", 2, Items.GLOWSTONE, () -> o.getGamma().getValue() >= 1.0, () -> o.getGamma().setValue(o.getGamma().getValue() >= 1.0 ? 0.5 : 1.0)));
        mods.add(new Mod("Zoom", 1, Items.SPYGLASS, () -> d.zoom, () -> d.zoom = !d.zoom));
        mods.add(new Mod("Inventory HUD", 2, Items.CHEST, () -> d.invHud, () -> d.invHud = !d.invHud));
        mods.add(new Mod("FPS w walce", 3, Items.IRON_SWORD, () -> d.combat, () -> d.combat = !d.combat));
        mods.add(new Mod("Płaskie tekstury", 3, Items.PAPER, () -> o.getMipmapLevels().getValue() == 0, () -> {
            o.getMipmapLevels().setValue(o.getMipmapLevels().getValue() == 0 ? 4 : 0);
            mc.setMipmapLevels(o.getMipmapLevels().getValue());
            mc.reloadResources();
        }));
        mods.add(new Mod("Czas efektów", 1, Items.POTION, () -> d.effects, () -> d.effects = !d.effects));
        mods.add(new Mod("Podgląd shulkera", 1, Items.SHULKER_BOX, () -> d.shulker, () -> d.shulker = !d.shulker));
        mods.add(new Mod("Mniej obrazów", 10, Items.PAINTING, () -> d.srvPaintings, () -> d.srvPaintings = !d.srvPaintings));
        mods.add(new Mod("Motion Blur", 2, Items.FEATHER, () -> d.blur, () -> d.blur = !d.blur));
        mods.add(new Mod("Armor HUD", 1, Items.DIAMOND_CHESTPLATE, () -> d.armor, () -> d.armor = !d.armor));
        mods.add(new Mod("Hitboxy", 1, Items.ARMOR_STAND, () -> d.hitbox, () -> d.hitbox = !d.hitbox));
        mods.add(new Mod("Auto Sprint", 1, Items.DIAMOND_BOOTS, () -> d.autoSprint, () -> { d.autoSprint = !d.autoSprint; o.getSprintToggled().setValue(false); }));
        mods.add(new Mod("Stałe FOV", 1, Items.SPYGLASS, () -> o.getFovEffectScale().getValue() == 0, () -> o.getFovEffectScale().setValue(o.getFovEffectScale().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Bez przechyłu", 1, Items.SHIELD, () -> o.getDamageTiltStrength().getValue() == 0, () -> o.getDamageTiltStrength().setValue(o.getDamageTiltStrength().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Bez cząstek", 3, Items.BLAZE_POWDER, () -> d.noAll, () -> d.noAll = !d.noAll));
        mods.add(new Mod("Bez animacji", 3, Items.MAGMA_BLOCK, () -> d.noAnim, () -> d.noAnim = !d.noAnim));
        mods.add(new Mod("Bez chmur", 3, Items.WHITE_WOOL, () -> o.getCloudRenderMode().getValue() == CloudRenderMode.OFF,
                () -> o.getCloudRenderMode().setValue(o.getCloudRenderMode().getValue() == CloudRenderMode.OFF ? CloudRenderMode.FANCY : CloudRenderMode.OFF)));
        mods.add(new Mod("Bez cieni", 3, Items.COAL, () -> !o.getEntityShadows().getValue(), () -> o.getEntityShadows().setValue(!o.getEntityShadows().getValue())));
        mods.add(new Mod("Bez VSync", 3, Items.REDSTONE, () -> !o.getEnableVsync().getValue(), () -> o.getEnableVsync().setValue(!o.getEnableVsync().getValue())));
        mods.add(new Mod("Bez limitu FPS", 3, Items.SUGAR, () -> o.getMaxFps().getValue() >= 260, () -> o.getMaxFps().setValue(o.getMaxFps().getValue() >= 260 ? 120 : 260)));
        mods.add(new Mod("Ultra FPS", 3, Items.NETHER_STAR, () -> d.ultra, () -> ultra(!d.ultra)));
        mods.add(new Mod("FPS Boost", 3, Items.FIREWORK_ROCKET, () -> d.fpsBoost, () -> d.fpsBoost = !d.fpsBoost));
        mods.add(new Mod("Pajęczyny", 1, Items.COBWEB, () -> d.web, () -> d.web = !d.web));
        mods.add(new Mod("Mały Ogień", 1, Items.FLINT_AND_STEEL, () -> d.smallFire, () -> d.smallFire = !d.smallFire));
        mods.add(new Mod("Bez wybuchów", 1, Items.END_CRYSTAL, () -> d.noExplosions, () -> d.noExplosions = !d.noExplosions));
        mods.add(new Mod("Bez pyłu bloków", 1, Items.IRON_PICKAXE, () -> d.noParticles, () -> d.noParticles = !d.noParticles));
        mods.add(new Mod("Klawisze WASD", 2, Items.OAK_BUTTON, () -> d.keys, () -> d.keys = !d.keys));
        mods.add(new Mod("Licznik FPS", 2, Items.CLOCK, () -> d.fps, () -> d.fps = !d.fps));
        mods.add(new Mod("Koordynaty", 2, Items.MAP, () -> d.coords, () -> d.coords = !d.coords));
        mods.add(new Mod("Kierunek", 2, Items.COMPASS, () -> d.facing, () -> d.facing = !d.facing));
        mods.add(new Mod("Ping", 2, Items.ENDER_PEARL, () -> d.ping, () -> d.ping = !d.ping));
    }

    @Override
    protected void init() { x = (width - W) / 2; y = (height - H) / 2; }

    private static final java.util.Map<String, String> HELP = java.util.Map.ofEntries(
            java.util.Map.entry("Motion Blur", "Rozmywa obraz przy ruchu, gra wygląda płynniej"),
            java.util.Map.entry("Mniejszy Totem", "Zmniejsza totem w ręce i przy użyciu"),
            java.util.Map.entry("Obrys bloku", "Kolorowy blok, na który patrzysz"),
            java.util.Map.entry("Szybka grafika", "Prostsze liście i efekty, więcej FPS"),
            java.util.Map.entry("Proste światło", "Wyłącza gładkie oświetlenie"),
            java.util.Map.entry("Mała symulacja", "Gra liczy mniejszy obszar (tylko singleplayer)"),
            java.util.Map.entry("Mało chunków", "Zasięg widzenia 6, duży zysk FPS"),
            java.util.Map.entry("Bliskie moby", "Dalekie moby nie są rysowane"),
            java.util.Map.entry("Bez zniekształceń", "Bez falowania ekranu od nudności i portalu"),
            java.util.Map.entry("Dalecy gracze", "Nie rysuje graczy dalej niż 32 kratki"),
            java.util.Map.entry("Mniej stojaków", "Ukrywa stojaki (hologramy) dalej niż 12 kratek"),
            java.util.Map.entry("Mniej ramek", "Ukrywa ramki dalej niż 12 kratek"),
            java.util.Map.entry("Mniej itemów", "Ukrywa leżące przedmioty dalej niż 12 kratek"),
            java.util.Map.entry("Bez bujania", "Kamera nie buja się przy chodzeniu"),
            java.util.Map.entry("Bez połysku", "Wyłącza połysk zaklętych przedmiotów"),
            java.util.Map.entry("Bez błysków", "Niebo nie błyska podczas burzy"),
            java.util.Map.entry("Bez ciemności", "Wyłącza pulsowanie ciemności od Wardena"),
            java.util.Map.entry("Bez rozmycia menu", "Menu gry bez rozmywania tła"),
            java.util.Map.entry("Skala interfejsu", "Osobny rozmiar HUD, menu, title i bossa"),
            java.util.Map.entry("Muzyka", "Tytuł piosenki ze Spotify lub YouTube Music"),
            java.util.Map.entry("Zegar", "Prawdziwa godzina, można przesuwać"),
            java.util.Map.entry("Dzień w grze", "Numer dnia w świecie, można przesuwać"),
            java.util.Map.entry("Licznik CPS", "Kliknięcia na sekundę"),
            java.util.Map.entry("Licznik totemów", "Ile masz totemów w ekwipunku"),
            java.util.Map.entry("Auto Kucanie", "Kucanie działa jak przełącznik"),
            java.util.Map.entry("Maks. jasność", "Najwyższa zwykła jasność gry"),
            java.util.Map.entry("Napisy dźwięków", "Pokazuje skąd słychać dźwięki"),
            java.util.Map.entry("Dalekie skrzynie", "Nie rysuje skrzyń i tabliczek dalej niż 24 kratki"),
            java.util.Map.entry("Bez kulek XP", "Nie rysuje kulek doświadczenia"),
            java.util.Map.entry("Bez spadających", "Nie rysuje spadającego piasku i żwiru"),
            java.util.Map.entry("Mniej obrazów", "Ukrywa obrazy dalej niż 12 kratek"),
            java.util.Map.entry("Dalekie cząstki", "Nie tworzy cząsteczek dalej niż 16 kratek"),
            java.util.Map.entry("Dalekie pociski", "Nie rysuje strzał dalej niż 24 kratki"),
            java.util.Map.entry("Czas efektów", "Odliczanie czasu na ikonach mikstur"),
            java.util.Map.entry("Podgląd shulkera", "Najedź na shulkera, żeby zobaczyć zawartość"),
            java.util.Map.entry("Auto FPS", "Sam pilnuje, żeby gra nie zwalniała"),
            java.util.Map.entry("Układ ekranu", "Ustaw wszystkie elementy ekranu, gdzie chcesz"),
            java.util.Map.entry("Ultra FPS", "Najniższa grafika: zasięg 4, bez cząstek i animacji"),
            java.util.Map.entry("Inventory HUD", "Pokazuje ekwipunek na ekranie"),
            java.util.Map.entry("FPS w walce", "Gdy walczysz, chowa to, co zabiera FPS"),
            java.util.Map.entry("Płaskie tekstury", "Wyłącza mipmapy, chwilę przeładowuje grę"),
            java.util.Map.entry("Zoom", "Przybliżenie pod klawiszem C"),
            java.util.Map.entry("Pajęczyny", "Kolorowy obrys pajęczyn"),
            java.util.Map.entry("Mały Ogień", "Mniejszy ogień na ekranie, gdy się palisz"),
            java.util.Map.entry("Bez wybuchów", "Ukrywa cząsteczki wybuchów"),
            java.util.Map.entry("Bez pyłu bloków", "Bez okruchów przy kopaniu bloków"),
            java.util.Map.entry("Armor HUD", "Pokazuje zbroję i jej wytrzymałość"),
            java.util.Map.entry("Hitboxy", "Pokazuje ramki wokół graczy i mobów"),
            java.util.Map.entry("Auto Sprint", "Sam biegniesz, gdy idziesz do przodu"),
            java.util.Map.entry("Stałe FOV", "Widok nie rozszerza się przy biegu"),
            java.util.Map.entry("Bez przechyłu", "Kamera nie przechyla się po trafieniu"),
            java.util.Map.entry("Klawisze WASD", "Pokazuje wciśnięte klawisze"),
            java.util.Map.entry("Licznik FPS", "Pokazuje liczbę klatek"),
            java.util.Map.entry("Koordynaty", "Pokazuje Twoją pozycję XYZ"),
            java.util.Map.entry("Kierunek", "Pokazuje stronę świata"),
            java.util.Map.entry("Ping", "Pokazuje opóźnienie serwera"),
            java.util.Map.entry("FPS Boost", "Mocne obniżenie grafiki dla większych FPS"),
            java.util.Map.entry("Bez cząstek", "Wyłącza wszystkie cząsteczki"),
            java.util.Map.entry("Bez animacji", "Zatrzymuje animacje wody, lawy i ognia"),
            java.util.Map.entry("Bez chmur", "Wyłącza chmury"),
            java.util.Map.entry("Bez cieni", "Wyłącza cienie pod postaciami"),
            java.util.Map.entry("Bez VSync", "Nie ogranicza FPS do monitora"),
            java.util.Map.entry("Bez limitu FPS", "Zdejmuje limit klatek"));

    private boolean over(int bx, int by, int w, int h) { return mx >= bx && mx < bx + w && my >= by && my < by + h; }

    private static final Object[][] STYLES = {
            {"Nowoczesny", 0x121218, 0x20202A, 0x30303E, 5}, {"Szklany", 0x808090, 0x40FFFFFF, 0x60FFFFFF, 6},
            {"Grafit", 0x1E1F22, 0x2B2D31, 0x3A3D44, 3}, {"Kanciasty", 0x0C0C0E, 0x18181C, 0x26262E, 0},
            {"Granat", 0x0B1226, 0x17213F, 0x243259, 7}, {"Różany", 0x1F0B16, 0x351427, 0x4C1D37, 6},
            {"Miętowy", 0x07201A, 0x0F3329, 0x17483A, 5}, {"Bursztyn", 0x1F1405, 0x33240C, 0x493414, 4},
            {"OLED", 0x000000, 0x0D0D10, 0x1B1B20, 4}, {"Ametyst", 0x170F2E, 0x261B4A, 0x362868, 8},
            {"Śliwka", 0x22101F, 0x3A1C35, 0x52294B, 7}, {"Morski", 0x04202A, 0x0A3341, 0x10485B, 6}, {"Kakao", 0x1D140F, 0x30221A, 0x453126, 6},
            {"Indygo", 0x0E0C2B, 0x1B1848, 0x292566, 8}, {"Limonka", 0x111A05, 0x1F2E0B, 0x2E4312, 4}, {"Popiel", 0x26272B, 0x35373D, 0x474A52, 6},
            {"Retro", 0x191919, 0x2D2D2D, 0x444444, 1}, {"Cukierkowy", 0x2A0F2E, 0x47204C, 0x652F6B, 9}, {"Stalowy", 0x1C2530, 0x2A3644, 0x3A4A5C, 2}, {"Rubin", 0x1C0808, 0x301010, 0x461818, 5}};

    private static int skin(int color) {
        Object[] st = STYLES[Config.data.style % STYLES.length];
        boolean glass = Config.data.style == 1;
        int tile = glass ? (int) st[2] : 0xFF000000 | (int) st[2];
        int hover = glass ? (int) st[3] : 0xFF000000 | (int) st[3];
        return switch (color) {
            case 0xFF1E1E26, 0xFF22222C, 0xFF262630 -> tile;
            case 0xFF2A2A34, 0xFF2E2E3A, 0xFF383844 -> hover;
            default -> color;
        };
    }

    private void round(int bx, int by, int w, int h, int color) {
        if (by + h < y - 8 || by > y + H + 8) return;
        int surface = skin(color);
        if (surface != color && w >= 20 && h >= 13) {
            plain(bx, by, w, h, 0x2CFFFFFF);
            plain(bx + 1, by + 1, w - 2, h - 2, surface);
        } else plain(bx, by, w, h, surface);
    }

    private void plain(int bx, int by, int w, int h, int color) {
        int r = Config.data.rounded ? Math.min((int) STYLES[Config.data.style % STYLES.length][4], Math.min(w, h) / 2) : 0;
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            c.fill(bx + in, by + i, bx + w - in, by + i + 1, color);
            c.fill(bx + in, by + h - i - 1, bx + w - in, by + h - i, color);
        }
        c.fill(bx, by + r, bx + w, by + h - r, color);
    }

    private void drawBoltLogo(int cx, int cy, int size, int accent) {
        float s = size / 24f;
        int[][] pts = {
                {4, -10}, {-5, 1}, {1, 1}, {-3, 11}, {8, -1}, {2, -1}
        };
        int glow = 0x55000000 | (accent & 0xFFFFFF);
        int edge = 0xFFBAE6FD;

        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                for (int i = 0; i < pts.length; i++) {
                    int[] aPt = pts[i];
                    int[] bPt = pts[(i + 1) % pts.length];
                    int x1 = Math.round(cx + aPt[0] * s) + ox;
                    int y1 = Math.round(cy + aPt[1] * s) + oy;
                    int x2 = Math.round(cx + bPt[0] * s) + ox;
                    int y2 = Math.round(cy + bPt[1] * s) + oy;
                    c.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 2, Math.max(y1, y2) + 2, glow);
                }
            }
        }

        int minY = Math.round(cy - 10 * s);
        int maxY = Math.round(cy + 11 * s);
        for (int py = minY; py <= maxY; py++) {
            int left = Integer.MAX_VALUE;
            int right = Integer.MIN_VALUE;
            for (int i = 0; i < pts.length; i++) {
                int[] p1 = pts[i];
                int[] p2 = pts[(i + 1) % pts.length];
                float y1 = cy + p1[1] * s;
                float y2 = cy + p2[1] * s;
                if ((y1 <= py && y2 > py) || (y2 <= py && y1 > py)) {
                    float x1 = cx + p1[0] * s;
                    float x2 = cx + p2[0] * s;
                    int ix = Math.round(x1 + (py - y1) * (x2 - x1) / (y2 - y1));
                    left = Math.min(left, ix);
                    right = Math.max(right, ix);
                }
            }
            if (left <= right) {
                float t = (py - minY) / (float) Math.max(1, maxY - minY);
                int col = t < 0.5f ? 0xFF93C5FD : 0xFF2563EB;
                c.fill(left, py, right + 1, py + 1, col);
            }
        }

        for (int i = 0; i < pts.length; i++) {
            int[] aPt = pts[i];
            int[] bPt = pts[(i + 1) % pts.length];
            int x1 = Math.round(cx + aPt[0] * s);
            int y1 = Math.round(cy + aPt[1] * s);
            int x2 = Math.round(cx + bPt[0] * s);
            int y2 = Math.round(cy + bPt[1] * s);
            c.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 1, Math.max(y1, y2) + 1, edge);
        }
    }

    private void button(Text t, int bx, int by, int w, boolean active, Runnable click) {
        round(bx, by, w, 16, active ? Config.accent() : over(bx, by, w, 16) ? 0xFF2563EB : 0xFF262630);
        c.drawCenteredTextWithShadow(textRenderer, t, bx + w / 2, by + 4, 0xFFFFFFFF);
        if (tab == 12 && over(bx, by, w, 16) && SETTINGS.containsKey(t.getString())) tip = Lang.t(SETTINGS.get(t.getString()));
        hits.add(new Hit(bx, by, w, 16, click, null));
        bottom = Math.max(bottom, by + 16);
    }

    private void button(String t, int bx, int by, int w, boolean active, Runnable click) {
        button(Text.literal(Lang.t(t)), bx, by, w, active, click);
    }

    private void toggle(int i, int top, String name, boolean on, Runnable click) {
        button(name, x + 8 + i % 2
