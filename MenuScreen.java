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
        int[][] pts = {{4, -10}, {-5, 1}, {1, 1}, {-3, 11}, {8, -1}, {2, -1}};
        int glow = 0x55000000 | (accent & 0xFFFFFF);
        int edge = 0xFFBAE6FD;

        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                for (int i = 0; i < pts.length; i++) {
                    int[] aPt = pts[i], bPt = pts[(i + 1) % pts.length];
                    int x1 = Math.round(cx + aPt[0] * s) + ox, y1 = Math.round(cy + aPt[1] * s) + oy;
                    int x2 = Math.round(cx + bPt[0] * s) + ox, y2 = Math.round(cy + bPt[1] * s) + oy;
                    c.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 2, Math.max(y1, y2) + 2, glow);
                }
            }
        }

        int minY = Math.round(cy - 10 * s), maxY = Math.round(cy + 11 * s);
        for (int py = minY; py <= maxY; py++) {
            int left = Integer.MAX_VALUE, right = Integer.MIN_VALUE;
            for (int i = 0; i < pts.length; i++) {
                int[] p1 = pts[i], p2 = pts[(i + 1) % pts.length];
                float y1 = cy + p1[1] * s, y2 = cy + p2[1] * s;
                if ((y1 <= py && y2 > py) || (y2 <= py && y1 > py)) {
                    float x1 = cx + p1[0] * s, x2 = cx + p2[0] * s;
                    int ix = Math.round(x1 + (py - y1) * (x2 - x1) / (y2 - y1));
                    left = Math.min(left, ix);
                    right = Math.max(right, ix);
                }
            }
            if (left <= right) {
                float t = (py - minY) / (float) Math.max(1, maxY - minY);
                c.fill(left, py, right + 1, py + 1, t < 0.5f ? 0xFF93C5FD : 0xFF2563EB);
            }
        }

        for (int i = 0; i < pts.length; i++) {
            int[] aPt = pts[i], bPt = pts[(i + 1) % pts.length];
            int x1 = Math.round(cx + aPt[0] * s), y1 = Math.round(cy + aPt[1] * s);
            int x2 = Math.round(cx + bPt[0] * s), y2 = Math.round(cy + bPt[1] * s);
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

    private void button(String t, int bx, int by, int w, boolean active, Runnable click) { button(Text.literal(Lang.t(t)), bx, by, w, active, click); }
    private void toggle(int i, int top, String name, boolean on, Runnable click) { button(name, x + 8 + i % 2 * 149, top + i / 2 * 20, 145, on, click); }

    private void opt(String name, String help, int by, boolean on, Runnable click) {
        round(x + 8, by, 294, 26, over(x + 8, by, 294, 26) ? 0xFF2E2E3A : 0xFF22222C);
        c.drawTextWithShadow(textRenderer, Lang.t(name), x + 16, by + 4, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(Lang.t(help), 245), x + 16, by + 15, 0xFF9090A0);
        round(x + 268, by + 7, 26, 12, on ? Config.accent() : 0xFF55555F);
        round(x + (on ? 283 : 269), by + 8, 10, 10, 0xFFFFFFFF);
        hits.add(new Hit(x + 8, by, 294, 26, click, null));
        bottom = Math.max(bottom, by + 26);
    }

    private void allBoosts(boolean on) {
        var d = Config.data;
        d.fpsBoost = on; d.noAll = on; d.noAnim = on; d.autoFps = on;
        d.srvPlayers = false; d.srvStands = on; d.srvFrames = on; d.srvItems = on; d.srvPaintings = on;
    }

    private static final int[] TINT = {0x8B5CF6, 0xEF4444, 0x06B6D4, 0x22C55E, 0xEC4899, 0xF59E0B, 0x3B82F6, 0xF472B6,
            0x14B8A6, 0xF43F5E, 0x6366F1, 0x0EA5E9, 0x94A3B8, 0x84CC16, 0xA855F7, 0xEAB308, 0xFF3B3B};

    private static final Object[][] BACKGROUNDS = {
            {"Zakładkowe", 0, 0, 0}, {"Kosmos", 0x1B1145, 0x05030F, 5}, {"Zorza", 0x0F766E, 0x1E1B4B, 3}, {"Zachód", 0xF97316, 0x581C87, 0},
            {"Ocean", 0x0369A1, 0x04121F, 4}, {"Zima", 0x64748B, 0x0F172A, 1}, {"Lawa", 0x991B1B, 0x1A0505, 0}, {"Las", 0x166534, 0x03130A, 0},
            {"Neon", 0x701A75, 0x0B0620, 2}, {"Sakura", 0xDB2777, 0x3B0A24, 1}, {"Matrix", 0x052E16, 0x000000, 2}, {"Złoto", 0xA16207, 0x1C1302, 5},
            {"Noc", 0x1E293B, 0x020617, 5}, {"Fiolet", 0x6D28D9, 0x17092E, 4}, {"Lód", 0x22D3EE, 0x083344, 1}, {"Czerń", 0x18181B, 0x000000, 9},
            {"Galaktyka", 0x4C1D95, 0x0C0A2A, 5}, {"Arktyka", 0xBAE6FD, 0x1E3A8A, 1}, {"Wulkan", 0xEA580C, 0x200703, 4}, {"Dżungla", 0x4D7C0F, 0x0A1F05, 3},
            {"Cyber", 0x0891B2, 0x1E0536, 2}, {"Róża", 0x9F1239, 0x14040A, 5}, {"Głębia", 0x1E40AF, 0x020412, 4}, {"Toksyk", 0x65A30D, 0x0B0F02, 0}};

    private void background() {
        Object[] bg = BACKGROUNDS[Config.data.bg % BACKGROUNDS.length];
        int tint = TINT[tab % TINT.length];
        if (Config.data.bg == 0) paint(x + 110, y + 24, W - 112, H - 26, 0xFF000000 | tint, 0xFF000000 | tint, tint, 0);
        else paint(x, y + 24, W, H - 24, 0xE0000000 | (int) bg[1], 0xE0000000 | (int) bg[2], 0xFFFFFF, (int) bg[3]);
    }

    private void paint(int px, int py, int w, int h, int from, int to, int color, int effect) {
        c.fillGradient(px, py, px + w, py + h, from, to);
        long t = System.currentTimeMillis() / 40;
        int soft = 0x50000000 | color;
        if (effect == 2) {
            for (int i = (int) (t / 4 % 16); i < h; i += 16) c.fill(px, py + i, px + w, py + i + 1, 0x18FFFFFF);
            for (int i = 8; i < w; i += 16) c.fill(px + i, py, px + i + 1, py + h, 0x18FFFFFF);
        } else if (effect == 3) {
            for (int i = 0; i < w; i += 4)
                for (int k = 0; k < 3; k++) {
                    int wy = h / 4 + k * h / 5 + (int) (Math.sin((i + t * (k + 1)) / 30.0) * h / 10);
                    c.fillGradient(px + i, py + wy, px + i + 4, py + wy + h / 8, 0x4034D399, 0x0034D399);
                }
        } else if (effect != 9) {
            for (int i = 0; i < Math.max(8, w * h / 3000); i++) {
                int sx = px + i * 97 % Math.max(1, w - 4), fall = (int) ((t / (1 + i % 3) + i * 53) % Math.max(1, h - 5));
                int sy = effect == 1 ? py + fall : effect == 5 ? py + i * 61 % Math.max(1, h - 4) : py + h - 4 - fall;
                int size = effect == 4 ? 3 : 1 + i % 2;
                if (effect == 4) c.drawBorder(sx, sy, size, size, soft);
                else c.fill(sx, sy, sx + size, sy + size, effect == 5 && (t / 10 + i) % 5 == 0 ? 0xFFFFFFFF : soft);
            }
        }
    }

    private void ultra(boolean on) {
        var d = Config.data;
        var o = client.options;
        if (on) {
            d.uView = o.getViewDistance().getValue(); d.uSim = o.getSimulationDistance().getValue();
            d.uBlend = o.getBiomeBlendRadius().getValue(); d.uDist = o.getEntityDistanceScaling().getValue();
            d.uAo = o.getAo().getValue(); d.uShadows = o.getEntityShadows().getValue();
            d.uFancy = o.getGraphicsMode().getValue() != net.minecraft.client.option.GraphicsMode.FAST;
        }
        d.ultra = on;
        o.getViewDistance().setValue(on ? 4 : d.uView); o.getSimulationDistance().setValue(on ? 5 : d.uSim);
        o.getBiomeBlendRadius().setValue(on ? 0 : d.uBlend); o.getEntityDistanceScaling().setValue(on ? 0.5 : d.uDist);
        o.getAo().setValue(!on && d.uAo); o.getEntityShadows().setValue(!on && d.uShadows);
        o.getGraphicsMode().setValue(on || !d.uFancy ? net.minecraft.client.option.GraphicsMode.FAST : net.minecraft.client.option.GraphicsMode.FANCY);
        client.worldRenderer.reload(); o.write(); Config.save();
    }

    private void field(int bx, int by, int w, String text, boolean focus, Runnable click) {
        plain(bx, by, w, 18, focus ? Config.accent() : over(bx, by, w, 18) ? 0x60FFFFFF : 0x30FFFFFF);
        plain(bx + 1, by + 1, w - 2, 16, 0xFF0E0E13);
        c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(text, w - 12), bx + 6, by + 5, 0xFFE8E8F0);
        hits.add(new Hit(bx, by, w, 18, click, null));
    }

    private void dot(int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int w = (int) Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(cx - w, cy + dy, cx + w, cy + dy + 1, color);
        }
    }

    private static int colorOf(int theme) {
        int old = Config.data.theme; Config.data.theme = theme; int color = Config.accent(); Config.data.theme = old;
        return color;
    }

    private static List<Integer> order;
    private static List<Integer> themeOrder() {
        if (order != null) return order;
        order = new ArrayList<>();
        for (int i = 0; i < Config.THEMES.length; i++) if (i != 5) order.add(i);
        order.sort(java.util.Comparator.comparingDouble((Integer i) -> {
            if (Config.THEMES[i].equals("Tęcza")) return 3.0;
            int rgb = colorOf(i);
            float[] hsb = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
            return hsb[1] < 0.3f ? 2.0 + hsb[2] / 2 : (hsb[0] + 0.04f) % 1.0;
        }));
        return order;
    }

    private void header(String name, int by) {
        round(x + 8, by, 294, 14, Config.accent() & 0xFFFFFF | 0xFF000000);
        c.drawCenteredTextWithShadow(textRenderer, Lang.t(name), x + 155, by + 3, 0xFFFFFFFF);
    }

    private void sw(String name, int by, boolean on, Runnable click) {
        round(x + 8, by, 294, 18, over(x + 8, by, 294, 18) ? 0xFF2E2E3A : 0xFF22222C);
        c.drawTextWithShadow(textRenderer, Lang.t(name), x + 16, by + 5, 0xFFFFFFFF);
        round(x + 268, by + 3, 26, 12, on ? Config.accent() : 0xFF55555F);
        round(x + (on ? 283 : 269), by + 4, 10, 10, 0xFFFFFFFF);
        hits.add(new Hit(x + 8, by, 294, 18, click, null));
        bottom = Math.max(bottom, by + 18);
    }

    private void slider(String label, int by, int value, int min, int max, IntConsumer set) {
        round(x + 8, by - 1, 294, 24, 0xFF22222C);
        c.drawTextWithShadow(textRenderer, Lang.t(label) + ": " + value, x + 20, by, 0xFFFFFFFF);
        round(x + 20, by + 12, 270, 6, 0xFF262630);
        int px = 270 * (value - min) / (max - min);
        round(x + 20, by + 12, Math.max(4, px), 6, Config.accent());
        round(x + 16 + px, by + 9, 8, 12, 0xFFFFFFFF);
        int left = x + 20;
        hits.add(new Hit(x + 8, by, 294, 24, null, mouse -> set.accept(min + Math.round(Math.max(0, Math.min(270, mouse - left)) * (max - min) / 270f))));
        bottom = Math.max(bottom, by + 24);
    }

    private void swatches(String label, int by, int chosen, IntConsumer set) {
        c.drawTextWithShadow(textRenderer, Lang.t(label), x + 17, by, 0xFFFFFFFF);
        for (int i = 0; i < Config.PALETTE.length; i++) {
            int bx = x + 17 + i * 28, color = i;
            if (chosen == i) round(bx - 2, by + 10, 28, 18, Config.accent());
            round(bx, by + 12, 24, 14, Config.PALETTE[i]);
            hits.add(new Hit(bx, by + 12, 24, 14, () -> set.accept(color), null));
        }
        bottom = Math.max(bottom, by + 30);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        c = context; mx = mouseX; my = mouseY; tip = null; gain = null; tipName = null;
        var d = Config.data; int a = Config.accent(); hits.clear();
        float left = d.anim ? Math.max(0, 1 - (System.currentTimeMillis() - opened) / 250f) : 0, ease = left * left;
        x = (width - W) / 2; y = (height - H) / 2;
        switch (d.animType) {
            case 0 -> y += (int) (ease * 60); case 1 -> y -= (int) (ease * 60);
            case 2 -> x -= (int) (ease * 120); case 3 -> x += (int) (ease * 120);
            default -> y += (int) (Math.sin(left * Math.PI * 3) * left * 24);
        }
        if (d.dim) c.fill(0, 0, width, height, 0x90000000);
        for (int i = 6; i > 0; i--) round(x - i, y - i + 3, W + i * 2, H + i * 2, 0x14000000);
        round(x - 1, y - 1, W + 2, H + 2, 0xFF000000 | a);
        int alpha = (Config.data.style == 1 ? d.menuAlpha * 55 / 100 : d.menuAlpha) * 255 / 100;
        round(x, y, W, H, alpha << 24 | (int) STYLES[d.style % STYLES.length][1]);
        drawBoltLogo(x + 15, y + 13, 18, a);
        c.drawTextWithShadow(textRenderer, Lang.t("Faron"), x + 28, y + 9, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, Lang.t("Boost"), x + 28 + textRenderer.getWidth("Faron"), y + 9, a);
        round(x + W / 2 - 130, y + 5, 260, 16, 0xFF262630);
        c.drawCenteredTextWithShadow(textRenderer, search.isEmpty() ? Lang.t("Szukaj...") : search + "_", x + W / 2, y + 9, search.isEmpty() ? 0xFF808090 : 0xFFFFFFFF);
        button(d.enabled ? "ON" : "OFF", x + W - 48, y + 5, 40, d.enabled, () -> d.enabled = !d.enabled);
        if (d.fancy) background();
        c.fill(x + 3, y + 25, x + 108, y + H - 3, 0x30000000);
        int[][] groups = {{0, 1, 2, 10, 18}, {3, 11, 14}, {17, 4, 5, 6, 7, 8, 9}, {12, 15}};
        String[] titles = {"OPCJE MODÓW", "OPTYMALIZACJA", "STYL GRY", "POZOSTAŁE"};
        int row = y + 27;
        for (int g = 0; g < groups.length; g++) {
            c.drawTextWithShadow(textRenderer, Lang.t(titles[g]), x + 7, row + 2, a);
            row += 12;
            for (int t : groups[g]) {
                int ry = row; boolean sel = tab == t;
                if (sel || over(x + 6, ry, 100, 13)) round(x + 6, ry, 100, 13, sel ? a & 0xFFFFFF | 0xFF000000 : 0xFF2563EB);
                if (sel) c.fill(x + 6, ry + 2, x + 8, ry + 11, a);
                float fit = Math.min(1f, 90f / textRenderer.getWidth(Lang.t(TABS[t])));
                c.getMatrices().push(); c.getMatrices().translate(x + 13, ry + 3, 0); c.getMatrices().scale(fit, fit, 1);
                c.drawTextWithShadow(textRenderer, Lang.t(TABS[t]), 0, 0, sel ? 0xFFFFFFFF : 0xFFB8B8C8);
                c.getMatrices().pop();
                hits.add(new Hit(x + 6, ry, 100, 13, () -> { if (t == 8) { client.setScreen(new ViewModelScreen()); return; } tab = t; page = ""; scroll = 0; }, null));
                row += 14;
            }
            row += 4;
        }
        int fixed = hits.size(), top = y + 30 - scroll; bottom = top;
        c.enableScissor(x + 110, y + 26, x + W, y + H - 4);
        int real = x; x += 110;
        if (!(cardTab() && page.isEmpty())) x += 70;
        if (cardTab() && page.isEmpty()) cards(top - 2);
        else if (cardTab()) renderPage(top, a);
        else renderTab(top, a);
        x = real;
        c.disableScissor();
        for (int i = hits.size() - 1; i >= fixed; i--) {
            Hit h = hits.get(i);
            if (h.y + h.h <= y + 26 || h.y >= y + H - 4) hits.remove(i);
        }
        if (tip != null) {
            List<Text> lines = new ArrayList<>();
            lines.add(Text.literal(Config.data.english && tipName != null ? Lang.t(tipName) : tip));
            if (gain != null) lines.add(Text.literal((Config.data.english ? "FPS gain: " + gain.replace("DUŻY", "BIG").replace("ŚREDNI", "MEDIUM").replace("MAŁY", "SMALL").replace("BRAK", "NONE") : "Zysk FPS: " + gain)).formatted(net.minecraft.util.Formatting.GREEN));
            c.drawTooltip(textRenderer, lines, mx, my);
        }
    }

    private void renderPage(int top, int a) {
        var d = Config.data;
        button("< Wróć", x + 8, top, 60, false, () -> { page = ""; scroll = 0; });
        c.drawCenteredTextWithShadow(textRenderer, Lang.t(page), x + 155, top + 4, a);
        if (page.equals("Mały Ogień")) {
            slider("Rozmiar %", top + 24, d.fireSize, 20, 100, v -> d.fireSize = v);
            slider("Obniżenie", top + 52, d.fireLow, 0, 60, v -> d.fireLow = v);
        } else if (page.equals("Armor HUD")) {
            slider("Wielkość %", top + 22, d.armorScale, 50, 200, v -> d.armorScale = v);
            int t = top + 52;
            toggle(0, t, d.armorVertical ? "Układ: pionowy" : "Układ: poziomy", false, () -> d.armorVertical = !d.armorVertical);
            toggle(1, t, new String[]{"Bez wytrzymałości", "Procenty", "Liczby"}[d.armorDur], false, () -> d.armorDur = (d.armorDur + 1) % 3);
            toggle(2, t, "Ramki jak hotbar", d.armorSlots, () -> d.armorSlots = !d.armorSlots);
            toggle(3, t, "Przedmiot w ręce", d.armorHand, () -> d.armorHand = !d.armorHand);
            toggle(4, t, "Czerwone ostrzeżenie", d.armorWarn, () -> d.armorWarn = !d.armorWarn);
            toggle(5, t, "Przesuń myszką", false, () -> client.setScreen(new MoveScreen(true)));
        } else if (page.equals("Mniejszy Totem")) {
            button(d.totem ? "WŁĄCZONE" : "WYŁĄCZONE", x + 80, top + 20, 150, d.totem, () -> d.totem = !d.totem);
            slider("Totem w ręce %", top + 42, d.tHand, 20, 100, v -> d.tHand = v);
            slider("Ręka: góra / dół", top + 68, d.tHandY, -60, 60, v -> d.tHandY = v);
            slider("Animacja użycia %", top + 94, d.tPop, 10, 100, v -> d.tPop = v);
            slider("Animacja: lewo / prawo", top + 120, d.tX, -80, 80, v -> d.tX = v);
            slider("Animacja: góra / dół", top + 146, d.tY, -80, 80, v -> d.tY = v);
            toggle(0, top + 176, "Ukryj animację", d.totemHide, () -> d.totemHide = !d.totemHide);
            toggle(1, top + 176, "Bez cząsteczek", d.totemNoParticles, () -> d.totemNoParticles = !d.totemNoParticles);
            button("Resetuj", x + 105, top + 198, 100, false, () -> { d.tHand = 70; d.tHandY = 0; d.tPop = 50; d.tX = 0; d.tY = 0; d.totemHide = false; d.totemNoParticles = false; });
        } else if (page.equals("Obrys bloku")) {
            button(d.overlay ? "WŁĄCZONE" : "WYŁĄCZONE", x + 80, top + 20, 150, d.overlay, () -> d.overlay = !d.overlay);
            swatches("Kolor", top + 42, d.ovColor, v -> d.ovColor = v);
            toggle(0, top + 76, "Wypełnienie", d.ovFill, () -> d.ovFill = !d.ovFill);
            toggle(1, top + 76, "Tęcza", d.ovRainbow, () -> d.ovRainbow = !d.ovRainbow);
            slider("Widoczność wypełnienia %", top + 100, d.ovAlpha, 5, 80, v -> d.ovAlpha = v);
        } else if (page.equals("Muzyka")) {
            int[] box = Elements.box(c, client, 2); var ms = c.getMatrices(); boolean was = d.music; d.music = true;
            ms.push(); ms.translate(x + 155 - box[2] / 2f - box[0], top + 20 - box[1], 0); Elements.draw(c, client, 2); ms.pop(); d.music = was;
            slider("Wielkość %", top + 188, d.esize[2], 40, 250, v -> d.esize[2] = v);
            sw("Tło widżetu", top + 216, !d.noBg[2], () -> d.noBg[2] = !d.noBg[2]);
            sw("Cień tekstu", top + 236, !d.noShadow[2], () -> d.noShadow[2] = !d.noShadow[2]);
            button("<< Wstecz", x + 8, top + 58, 95, false, () -> Music.key(177));
            button("Play / Pauza", x + 107, top + 58, 95, false, () -> Music.key(179));
            button("Dalej >>", x + 206, top + 58, 95, false, () -> Music.key(176));
            sw("Widżet na ekranie", top + 80, d.music, () -> d.music = !d.music);
            sw("Pokaż wykonawcę", top + 100, d.musicArtist, () -> d.musicArtist = !d.musicArtist);
            sw("Animowane słupki", top + 120, d.musicBars, () -> d.musicBars = !d.musicBars);
            String[] looks = {"Ciemny", "Kolor motywu", "Szklany"};
            for (int i = 0; i < 3; i++) { int n = i; button(looks[i], x + 8 + i * 99, top + 142, 95, d.musicStyle == i, () -> d.musicStyle = n); }
            button("Przesuń i zmień rozmiar", x + 60, top + 164, 190, false, () -> { d.music = true; client.setScreen(new HudEditScreen(2)); });
        } else if (page.equals("Auto FPS")) {
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Gdy FPS spada, mod zmniejsza zasięg widzenia,"), x + 155, top + 22, 0xFF9090A0);
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("a gdy FPS wraca, przywraca go z powrotem"), x + 155, top + 34, 0xFF9090A0);
            sw("Auto FPS", top + 50, d.autoFps, () -> d.autoFps = !d.autoFps);
            slider("Chcę mieć co najmniej FPS", top + 74, d.autoTarget, 30, 240, v -> d.autoTarget = v);
            c.drawCenteredTextWithShadow(textRenderer, "Teraz: " + client.getCurrentFps() + " FPS, zasięg " + client.options.getViewDistance().getValue(), x + 155, top + 106, a);
        } else if (page.equals("Podgląd shulkera")) {
            header("Podgląd", top + 20);
            var items = net.minecraft.util.collection.DefaultedList.ofSize(27, ItemStack.EMPTY);
            items.set(0, new ItemStack(Items.TOTEM_OF_UNDYING)); items.set(1, new ItemStack(Items.GOLDEN_APPLE, 32));
            items.set(2, new ItemStack(Items.ENDER_PEARL, 16)); items.set(9, new ItemStack(Items.OBSIDIAN, 64)); items.set(10, new ItemStack(Items.END_CRYSTAL, 64));
            ShulkerPreview.draw(c, x + 155 - ShulkerPreview.width() / 2, top + 40, items, "Shulker");
            int t = top + 48 + ShulkerPreview.height(items);
            header("Ustawienia", t);
            opt("Podgląd shulkera", "Zawartość po najechaniu myszką", t + 18, d.shulker, () -> d.shulker = !d.shulker);
            opt("Nazwy przedmiotów", "Lista z ilością pod okienkiem", t + 48, d.shNames, () -> d.shNames = !d.shNames);
            slider("Wielkość %", t + 80, d.shScale, 60, 180, v -> d.shScale = v);
            sw("Tylko z klawiszem Shift", t + 106, d.shShift, () -> d.shShift = !d.shShift);
            sw("Pokazuj też puste", t + 126, d.shEmpty, () -> d.shEmpty = !d.shEmpty);
            sw("Licznik zajętych miejsc", t + 146, d.shCount, () -> d.shCount = !d.shCount);
            slider("Przesunięcie w bok", t + 172, d.shX, -100, 100, v -> d.shX = v);
            slider("Przesunięcie góra / dół", t + 198, d.shY, -100, 100, v -> d.shY = v);
            button("Przywróć domyślne", x + 80, t + 228, 150, false, () -> { d.shShift = false; d.shEmpty = false; d.shCount = false; d.shX = 0; d.shY = 0; d.shNames = false; d.shBorder = true; d.shScale = 100; d.shAlpha = 90; d.shPos = 0; });
        } else if (page.equals("Inventory HUD")) {
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Zawartość głównej części ekwipunku"), x + 155, top + 22, 0xFF9090A0);
            sw("Włącz modyfikację", top + 36, d.invHud, () -> d.invHud = !d.invHud);
            slider("Skala %", top + 62, d.esize[6], 50, 200, v -> d.esize[6] = v);
            header("Wygląd", top + 92);
            button("Układ: " + new String[]{"poziomy 9×3", "pionowy 3×9", "długi pasek"}[d.invLayout], x + 8, top + 168, 294, false, () -> d.invLayout = (d.invLayout + 1) % 3);
            button("Kolor tła: " + new String[]{"ciemny", "jak w grze", "motyw"}[d.invStyle], x + 8, top + 188, 294, false, () -> d.invStyle = (d.invStyle + 1) % 3);
            sw("Ukryj puste pola", top + 208, d.invHide, () -> d.invHide = !d.invHide);
            sw("Tło", top + 110, !d.noBg[6], () -> d.noBg[6] = !d.noBg[6]);
            button("Zmień położenie i rozmiar", x + 8, top + 136, 145, false, () -> { d.invHud = true; client.setScreen(new HudEditScreen(6)); });
            button("Przywróć domyślne", x + 157, top + 136, 145, false, () -> { d.ex[6] = -1; d.ey[6] = -1; d.esize[6] = 100; d.noBg[6] = false; });
        } else if (page.equals("Zoom")) {
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Przytrzymaj: ") + "C", x + 155, top + 20, 0xFF9090A0);
            sw("Włącz Zoom", top + 34, d.zoom, () -> d.zoom = !d.zoom);
            slider("Przybliżenie x", top + 58, d.zoomPower, 2, 10, v -> d.zoomPower = v);
            sw("Płynne przybliżanie", top + 86, d.zoomSmooth, () -> d.zoomSmooth = !d.zoomSmooth);
            slider("Szybkość", top + 110, d.zoomSpeed, 4, 30, v -> d.zoomSpeed = v);
            sw("Kółko myszy zmienia zoom", top + 138, d.zoomScroll, () -> d.zoomScroll = !d.zoomScroll);
            sw("Spokojna (filmowa) kamera", top + 158, d.zoomCinema, () -> d.zoomCinema = !d.zoomCinema);
            sw("Ukryj rękę", top + 178, d.zoomHand, () -> d.zoomHand = !d.zoomHand);
            sw("Pokaż, ile przybliżasz", top + 198, d.zoomText, () -> d.zoomText = !d.zoomText);
            sw("Ciemna ramka", top + 218, d.zoomFrame, () -> d.zoomFrame = !d.zoomFrame);
            sw("Klik zamiast trzymania", top + 238, d.zoomToggle, () -> d.zoomToggle = !d.zoomToggle);
            button("Przywróć najlepsze ustawienia", x + 55, top + 262, 200, true, () -> { d.zoom = true; d.zoomPower = 4; d.zoomSpeed = 14; d.zoomSmooth = true; d.zoomScroll = true; d.zoomStep = 1; d.zoomCinema = false; d.zoomHand = true; d.zoomText = true; d.zoomFrame = false; d.zoomToggle = false; });
        } else if (page.equals("Motion Blur")) {
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Smuga za obrazem przy ruchu"), x + 155, top + 22, 0xFF9090A0);
            button(d.blur ? "WŁĄCZONE" : "WYŁĄCZONE", x + 80, top + 36, 150, d.blur, () -> d.blur = !d.blur);
            slider("Siła %", top + 58, d.blurPower, 10, 60, v -> d.blurPower = v);
            button("Delikatny", x + 8, top + 88, 95, d.blurPower == 20, () -> d.blurPower = 20);
            button("Średni", x + 107, top + 88, 95, d.blurPower == 35, () -> d.blurPower = 35);
            button("Mocny", x + 206, top + 88, 95, d.blurPower == 50, () -> d.blurPower = 50);
            button("Tylko przy obracaniu kamery", x + 60, top + 110, 190, d.blurMove, () -> d.blurMove = !d.blurMove);
        } else {
            int t = top + 22;
            toggle(0, t, "Gracze", d.hbPlayers, () -> d.hbPlayers = !d.hbPlayers); toggle(1, t, "Moby", d.hbMobs, () -> d.hbMobs = !d.hbMobs);
            toggle(2, t, "Przedmioty", d.hbItems, () -> d.hbItems = !d.hbItems); toggle(3, t, "Pociski", d.hbArrows, () -> d.hbArrows = !d.hbArrows);
            toggle(4, t, "Mój hitbox (F5)", d.hbSelf, () -> d.hbSelf = !d.hbSelf); toggle(5, t, "Linia oczu", d.hbEye, () -> d.hbEye = !d.hbEye);
            toggle(6, t, "Kierunek patrzenia", d.hbLook, () -> d.hbLook = !d.hbLook);
            swatches("Zwykły kolor", t + 82, d.hbColor, v -> d.hbColor = v); swatches("Gdy celujesz", t + 114, d.hbTarget, v -> d.hbTarget = v);
            swatches("Gdy dostaje obrażenia", t + 146, d.hbHurt, v -> d.hbHurt = v); slider("Zasięg (kratki)", t + 180, d.hbRange, 8, 64, v -> d.hbRange = v);
        }
    }

    private void renderTab(int top, int a) {
        var d = Config.data;
        if (tab == 4) {
            header("Wybierz kolor", top);
            var ord = themeOrder(); String hovered = null;
            for (int k = 0; k < ord.size(); k++) {
                int n = ord.get(k), cx = x + 25 + k % 8 * 37, cy = top + 31 + k / 8 * 27;
                if (d.theme == n) dot(cx, cy, 13, 0xFFFFFFFF);
                dot(cx, cy, over(cx - 13, cy - 13, 26, 26) ? 12 : 11, colorOf(n));
                if (over(cx - 13, cy - 13, 26, 26)) hovered = Config.THEMES[n];
                hits.add(new Hit(cx - 13, cy - 13, 26, 26, () -> d.theme = n, null));
            }
            int t = top + 34 + (ord.size() + 7) / 8 * 27;
            c.drawCenteredTextWithShadow(textRenderer, hovered != null ? hovered : Config.THEMES[Math.min(d.theme, Config.THEMES.length - 1)], x + 155, t - 12, 0xFFFFFFFF);
            round(x + 8, t, 294, 18, 0xFF000000 | d.r << 16 | d.g << 8 | d.b);
            c.drawCenteredTextWithShadow(textRenderer, Lang.t(d.theme == 5 ? "Używasz własnego koloru" : "Kliknij, by użyć własnego"), x + 155, t + 5, 0xFFFFFFFF);
            hits.add(new Hit(x + 8, t, 294, 18, () -> d.theme = 5, null));
            slider("Czerwony", t + 23, d.r, 0, 255, v -> { d.r = v; d.theme = 5; });
            slider("Zielony", t + 48, d.g, 0, 255, v -> { d.g = v; d.theme = 5; });
            slider("Niebieski", t + 73, d.b, 0, 255, v -> { d.b = v; d.theme = 5; });
        } else if (tab == 5) {
            for (int i = 0; i < Fonts.NAMES.length; i++) {
                int n = i; button(Text.literal(Fonts.NAMES[i]).setStyle(Style.EMPTY.withFont(Fonts.id(i))), x + 8 + i % 3 * 99, top + i / 3 * 20, 96, d.font == i, () -> d.font = n);
            }
        } else if (tab == 6) {
            swatches("Kolor nazw: FPS, XYZ, facing, ping", top, d.nameColor, v -> d.nameColor = v);
            swatches("Kolor liczb i kierunku", top + 36, d.valueColor, v -> d.valueColor = v);
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Zmienia napisy w lewym górnym rogu"), x + 155, top + 80, 0xFF9090A0);
        } else if (tab == 7) {
            button(d.colorOn ? "Kolory: WŁĄCZONE" : "Kolory: WYŁĄCZONE", x + 80, top, 150, d.colorOn, () -> d.colorOn = !d.colorOn);
            slider("Nasycenie (0-8)", top + 20, d.sat, 0, 8, v -> d.sat = v); slider("Jasność (0-4)", top + 46, d.bright, 0, 4, v -> d.bright = v);
            String[] tones = {"Normalny", "Ciepły", "Zimny", "Różowy", "Zielony", "Fiolet", "Złoty", "Noc"};
            for (int i = 0; i < tones.length; i++) { int n = i; button(tones[i], x + 8 + i % 4 * 74, top + 76 + i / 4 * 20, 70, d.tone == i, () -> d.tone = n); }
            button("Żywe PvP", x + 8, top + 122, 95, false, () -> { d.colorOn = true; d.sat = 6; d.bright = 3; d.tone = 0; });
            button("Czarno-białe", x + 107, top + 122, 95, false, () -> { d.colorOn = true; d.sat = 0; d.bright = 2; d.tone = 0; });
            button("Resetuj", x + 206, top + 122, 95, false, () -> { d.colorOn = false; d.sat = 4; d.bright = 2; d.tone = 0; });
        } else if (tab == 8) {
            button("Domyślne", x + 8, top, 95, false, () -> view(0, 0, 0, 100)); button("Małe ręce", x + 107, top, 95, false, () -> view(0, 0, 0, 65)); button("Nisko", x + 206, top, 95, false, () -> view(0, -25, 0, 85));
            button("Ukryj drugą rękę", x + 80, top + 20, 150, d.hideOff, () -> d.hideOff = !d.hideOff);
            slider("Lewo / prawo", top + 42, d.vx, -100, 100, v -> d.vx = v); slider("Góra / dół", top + 68, d.vy, -100, 100, v -> d.vy = v); slider("Bliżej / dalej", top + 94, d.vz, -100, 100, v -> d.vz = v);
            slider("Rozmiar %", top + 120, d.vsize, 30, 150, v -> d.vsize = v); slider("Obrót w bok", top + 146, d.vrot, -180, 180, v -> d.vrot = v); slider("Pochylenie", top + 172, d.vrx, -180, 180, v -> d.vrx = v); slider("Przechył", top + 198, d.vrz, -180, 180, v -> d.vrz = v);
        } else if (tab == 11) {
            var o = client.options; var rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) >> 20, max = Math.max(1, rt.maxMemory() >> 20);
            int cores = rt.availableProcessors(), fps = client.getCurrentFps(), pct = (int) (used * 100 / max);
            fpsHistory[(int) (System.currentTimeMillis() / 250 % fpsHistory.length)] = fps;
            header("Na żywo", top);
            String[][] tiles = {{"FPS", String.valueOf(fps)}, {"RAM", pct + "%"}, {"Wątki CPU", String.valueOf(cores)}};
            for (int i = 0; i < 3; i++) { round(x + 8 + i * 99, top + 18, 95, 34, 0xFF22222C); c.drawCenteredTextWithShadow(textRenderer, tiles[i][1], x + 55 + i * 99, top + 24, i == 1 && pct > 85 ? 0xFFFF5555 : a); c.drawCenteredTextWithShadow(textRenderer, tiles[i][0], x + 55 + i * 99, top + 38, 0xFF9090A0); }
            round(x + 8, top + 56, 294, 40, 0xFF22222C); int peak = 60;
            for (int v : fpsHistory) peak = Math.max(peak, v);
            for (int i = 0; i < fpsHistory.length; i++) c.fill(x + 11 + i * 6, top + 93 - fpsHistory[i] * 34 / peak, x + 15 + i * 6, top + 93, a);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(String.valueOf(org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER)), 290), x + 10, top + 100, 0xFFD0D0DC);
            c.drawTextWithShadow(textRenderer, "RAM: " + used + " / " + max + " MB", x + 10, top + 112, 0xFFD0D0DC);
            header("Gotowe ustawienia", top + 126);
            int rank = cores >= 12 && max >= 3500 ? 2 : cores >= 6 && max >= 2000 ? 1 : 0;
            button("Dobierz za mnie: " + new String[]{"Słaby", "Średni", "Mocny"}[rank], x + 8, top + 144, 294, true, () -> preset(new int[]{6, 10, 16}[rank], new int[]{5, 8, 12}[rank], new int[]{60, 144, 260}[rank], rank == 0));
            button("Słaby", x + 8, top + 164, 95, false, () -> preset(6, 5, 60, true)); button("Średni", x + 107, top + 164, 95, false, () -> preset(10, 8, 144, false)); button("Mocny", x + 206, top + 164, 95, false, () -> preset(16, 12, 260, false));
            slider("Zasięg widzenia", top + 186, o.getViewDistance().getValue(), 2, 16, v -> o.getViewDistance().setValue(v)); slider("Symulacja", top + 212, o.getSimulationDistance().getValue(), 5, 12, v -> o.getSimulationDistance().setValue(v)); slider("Limit FPS", top + 238, o.getMaxFps().getValue(), 30, 260, v -> o.getMaxFps().setValue(v / 10 * 10));
            header("Obraz i płynność", top + 268);
            opt("VSync", "Bez rozrywania obrazu, ale może obniżyć FPS", top + 286, o.getEnableVsync().getValue(), () -> o.getEnableVsync().setValue(!o.getEnableVsync().getValue()));
            opt("Chmury", "Wyłącz, żeby zyskać trochę FPS", top + 314, o.getCloudRenderMode().getValue() != CloudRenderMode.OFF, () -> o.getCloudRenderMode().setValue(o.getCloudRenderMode().getValue() == CloudRenderMode.OFF ? CloudRenderMode.FANCY : CloudRenderMode.OFF));
            opt("Cienie postaci", "Małe kółka pod graczami i mobami", top + 342, o.getEntityShadows().getValue(), () -> o.getEntityShadows().setValue(!o.getEntityShadows().getValue()));
            opt("Bujanie kamery", "Ruch kamery przy chodzeniu", top + 370, o.getBobView().getValue(), () -> o.getBobView().setValue(!o.getBobView().getValue()));
            opt("Auto FPS", "Zmniejsza zasięg, gdy gra zwalnia", top + 398, d.autoFps, () -> d.autoFps = !d.autoFps);
            slider("Przejścia biomów (mniej = więcej FPS)", top + 428, o.getBiomeBlendRadius().getValue(), 0, 7, v -> o.getBiomeBlendRadius().setValue(v));
            slider("Zasięg mobów % (mniej = więcej FPS)", top + 454, (int) Math.round(o.getEntityDistanceScaling().getValue() * 100), 50, 200, v -> o.getEntityDistanceScaling().setValue(v / 25 * 0.25));
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Więcej RAM ustawisz w launcherze (-Xmx4G)"), x + 155, top + 484, 0xFF9090A0);
            opt("Pełny ekran", "Zwykle daje trochę więcej FPS", top + 498, o.getFullscreen().getValue(), () -> o.getFullscreen().setValue(!o.getFullscreen().getValue()));
            opt("Połysk zaklęć", "Fioletowy blask na przedmiotach", top + 526, o.getGlintStrength().getValue() > 0, () -> o.getGlintStrength().setValue(o.getGlintStrength().getValue() > 0 ? 0.0 : 0.75));
            opt("Błyski piorunów", "Niebo błyska w czasie burzy", top + 554, !o.getHideLightningFlashes().getValue(), () -> o.getHideLightningFlashes().setValue(!o.getHideLightningFlashes().getValue()));
            opt("Rozmycie w menu", "Wyłącz, żeby menu nie zacinało", top + 582, o.getMenuBackgroundBlurriness().getValue() > 0, () -> o.getMenuBackgroundBlurriness().setValue(o.getMenuBackgroundBlurriness().getValue() > 0 ? 0 : 5));
        } else if (tab == 12) {
            header("Menu", top);
            sw("Zaokrąglone rogi", top + 18, d.rounded, () -> d.rounded = !d.rounded); sw("Dźwięk kliknięcia", top + 38, d.sound, () -> d.sound = !d.sound);
            sw("Animacja otwierania", top + 58, d.anim, () -> d.anim = !d.anim); sw("Przyciemniaj tło", top + 78, d.dim, () -> d.dim = !d.dim);
            button("Animacja: " + new String[]{"z dołu", "z góry", "z lewej", "z prawej", "sprężyna"}[d.animType], x + 8, top + 98, 294, false, () -> { d.animType = (d.animType + 1) % 5; client.setScreen(new MenuScreen()); });
            slider("Widoczność menu %", top + 118, d.menuAlpha, 40, 100, v -> d.menuAlpha = v);
            header("Napisy na ekranie", top + 148);
            sw("Cień napisów", top + 166, d.hudShadow, () -> d.hudShadow = !d.hudShadow); sw("Tło pod napisami", top + 186, d.hudBg, () -> d.hudBg = !d.hudBg);
            sw("Napisy po prawej stronie", top + 206, d.hudRight, () -> d.hudRight = !d.hudRight); slider("Wielkość napisów %", top + 226, d.hudScale, 50, 200, v -> d.hudScale = v);
            header("Godzina i dzień", top + 256);
            sw("Pokaż godzinę", top + 274, d.clock, () -> d.clock = !d.clock); button("Ustaw miejsce godziny", x + 8, top + 294, 294, false, () -> { d.clock = true; client.setScreen(new HudEditScreen(0)); });
            sw("Pokaż dzień w grze", top + 316, d.day, () -> d.day = !d.day); button("Ustaw miejsce dnia", x + 8, top + 336, 294, false, () -> { d.day = true; client.setScreen(new HudEditScreen(1)); });
            header("Język / Language", top + 362);
            button("Polski", x + 8, top + 380, 145, !d.english, () -> d.english = false); button("English", x + 157, top + 380, 145, d.english, () -> d.english = true);
            sw("Kolorowe tła zakładek", top + 426, d.fancy, () -> d.fancy = !d.fancy);
            sw("Menu główne FaronClient", top + 428, d.faronTitle, () -> { d.faronTitle = !d.faronTitle; FaronTitleScreen.vanilla = false; });
            sw("Optymalizacja przy następnym starcie", top + 448, !d.optDone, () -> d.optDone = !d.optDone);
            button("Domyślne ustawienia", x + 80, top + 404, 150, false, () -> { d.rounded = true; d.sound = true; d.anim = true; d.dim = false; d.menuAlpha = 100; d.hudShadow = true; d.hudBg = false; d.hudRight = false; d.hudScale = 100; });
        } else if (tab == 18) {
            header("Bindy", top);
            c.drawCenteredTextWithShadow(textRenderer, Lang.t("Jeden klawisz wysyła komendę lub wiadomość"), x + 155, top + 40, 0xFFB0B0C0);
            int by = top + 54;
            for (int i = 0; i < d.macros.size(); i++) {
                int n = i; var m = d.macros.get(i);
                round(x + 8, by, 294, 48, 0xFF22222C); c.drawTextWithShadow(textRenderer, "Bind #" + (i + 1), x + 16, by + 7, 0xFFFFFFFF);
                button("✕", x + 280, by + 4, 17, false, () -> { d.macros.remove(n); edit = capture = -1; });
                field(x + 15, by + 25, 196, edit == i ? m.text + "_" : m.text.isEmpty() ? "Wpisz komendę, np. /spawn" : m.text, edit == i, () -> { edit = n; capture = -1; });
                String key = capture == i ? "Naciśnij..." : m.key < 0 ? "Klawisz" : net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString();
                field(x + 218, by + 25, 77
