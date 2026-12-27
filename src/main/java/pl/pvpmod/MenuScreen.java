package pl.pvpmod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private record Mod(String name, int cat, Item icon, BooleanSupplier on, Runnable flip) {}
    private static final String[] TABS = {"Wszystko", "PvP", "Ekran", "Motywy", "Czcionki", "Kolor HUD", "Kolory", "ViewModel", "FPS"};
    private static final int W = 310, H = 254;
    private static int tab;
    private final List<Mod> mods = new ArrayList<>();
    private String search = "";
    private boolean fireView;
    private int x, y, scroll;

    public MenuScreen() {
        super(Text.literal("PvPMod"));
        var d = Config.data;
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        var o = mc.options;
        var er = mc.getEntityRenderDispatcher();
        mods.add(new Mod("Armor HUD", 1, Items.DIAMOND_CHESTPLATE, () -> d.armor, () -> d.armor = !d.armor));
        mods.add(new Mod("Hitboxy", 1, Items.ARMOR_STAND, er::shouldRenderHitboxes, () -> er.setRenderHitboxes(!er.shouldRenderHitboxes())));
        mods.add(new Mod("Auto Sprint", 1, Items.DIAMOND_BOOTS, () -> o.getSprintToggled().getValue(), () -> o.getSprintToggled().setValue(!o.getSprintToggled().getValue())));
        mods.add(new Mod("Stałe FOV", 1, Items.SPYGLASS, () -> o.getFovEffectScale().getValue() == 0, () -> o.getFovEffectScale().setValue(o.getFovEffectScale().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Bez przechyłu", 1, Items.SHIELD, () -> o.getDamageTiltStrength().getValue() == 0, () -> o.getDamageTiltStrength().setValue(o.getDamageTiltStrength().getValue() == 0 ? 1.0 : 0.0)));
        mods.add(new Mod("Bez cząstek", 8, Items.BLAZE_POWDER, () -> d.noAll, () -> d.noAll = !d.noAll));
        mods.add(new Mod("Bez animacji", 8, Items.MAGMA_BLOCK, () -> d.noAnim, () -> d.noAnim = !d.noAnim));
        mods.add(new Mod("Bez chmur", 8, Items.WHITE_WOOL, () -> o.getCloudRenderMode().getValue() == CloudRenderMode.OFF,
                () -> o.getCloudRenderMode().setValue(o.getCloudRenderMode().getValue() == CloudRenderMode.OFF ? CloudRenderMode.FANCY : CloudRenderMode.OFF)));
        mods.add(new Mod("Bez cieni", 8, Items.COAL, () -> !o.getEntityShadows().getValue(), () -> o.getEntityShadows().setValue(!o.getEntityShadows().getValue())));
        mods.add(new Mod("Bez VSync", 8, Items.REDSTONE, () -> !o.getEnableVsync().getValue(), () -> o.getEnableVsync().setValue(!o.getEnableVsync().getValue())));
        mods.add(new Mod("Bez limitu FPS", 8, Items.SUGAR, () -> o.getMaxFps().getValue() >= 260, () -> o.getMaxFps().setValue(o.getMaxFps().getValue() >= 260 ? 120 : 260)));
        mods.add(new Mod("FPS Boost", 8, Items.FIREWORK_ROCKET, () -> d.fpsBoost, () -> d.fpsBoost = !d.fpsBoost));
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
            java.util.Map.entry("Pajęczyny", "Kolorowy obrys pajęczyn"),
            java.util.Map.entry("Mały Ogień", "Mniejszy ogień na ekranie, gdy się palisz"),
            java.util.Map.entry("Bez wybuchów", "Ukrywa cząsteczki wybuchów"),
            java.util.Map.entry("Bez pyłu bloków", "Bez okruchów przy kopaniu bloków"),
            java.util.Map.entry("Armor HUD", "Pokazuje zbroję i jej wytrzymałość"),
            java.util.Map.entry("Hitboxy", "Pokazuje ramki wokół graczy i mobów"),
            java.util.Map.entry("Auto Sprint", "Klawisz sprintu działa jak przełącznik"),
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

    private boolean cards() { return tab < 3 || tab == 8; }

    private List<Mod> visible() {
        String q = search.toLowerCase(Locale.ROOT);
        return mods.stream().filter(m -> (tab == 0 || m.cat == tab)
                && m.name.toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    private static boolean in(double mx, double my, int bx, int by, int w, int h) {
        return mx >= bx && mx < bx + w && my >= by && my < by + h;
    }

    private static void round(DrawContext c, int bx, int by, int w, int h, int color) {
        c.fill(bx + 2, by, bx + w - 2, by + h, color);
        c.fill(bx, by + 2, bx + 2, by + h - 2, color);
        c.fill(bx + w - 2, by + 2, bx + w, by + h - 2, color);
    }

    private void button(DrawContext c, Text t, int bx, int by, int w, boolean active, int mx, int my) {
        round(c, bx, by, w, 16, active ? Config.accent() : in(mx, my, bx, by, w, 16) ? 0xFF383844 : 0xFF262630);
        c.drawCenteredTextWithShadow(textRenderer, t, bx + w / 2, by + 4, 0xFFFFFFFF);
    }

    private void slider(DrawContext c, String label, int by, int value, int min, int max, int color) {
        c.drawTextWithShadow(textRenderer, label + ": " + value, x + 20, by, 0xFFFFFFFF);
        round(c, x + 20, by + 12, 270, 8, 0xFF262630);
        round(c, x + 20, by + 12, Math.max(4, 270 * (value - min) / (max - min)), 8, color);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        var d = Config.data;
        int a = Config.accent();
        if (tab != 5) c.fill(0, 0, width, height, 0x90000000);
        round(c, x - 1, y - 1, W + 2, H + 2, a);
        round(c, x, y, W, H, 0xFF16161C);
        c.drawTextWithShadow(textRenderer, "PvP", x + 9, y + 9, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "Mod", x + 9 + textRenderer.getWidth("PvP"), y + 9, a);
        round(c, x + 72, y + 5, 160, 16, 0xFF262630);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Szukaj..." : search + "_", x + 79, y + 9,
                search.isEmpty() ? 0xFF808090 : 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, d.enabled ? "ON" : "OFF", x + 248, y + 9, d.enabled ? 0xFF40D070 : 0xFF909090);
        round(c, x + 272, y + 6, 30, 14, d.enabled ? 0xFF28A860 : 0xFF55555F);
        round(c, x + (d.enabled ? 290 : 274), y + 8, 10, 10, 0xFFFFFFFF);
        for (int i = 0; i < TABS.length; i++)
            button(c, Text.literal(TABS[i]), x + 5 + i % 5 * 61, y + 26 + i / 5 * 18, 57, tab == i, mx, my);

        c.enableScissor(x, y + 64, x + W, y + H - 4);
        if (fireView) {
            button(c, Text.literal("< Wróć"), x + 20, y + 70, 60, false, mx, my);
            c.drawCenteredTextWithShadow(textRenderer, "Mały Ogień", x + W / 2, y + 74, a);
            slider(c, "Rozmiar %", y + 102, d.fireSize, 20, 100, a);
            slider(c, "Obniżenie", y + 138, d.fireLow, 0, 60, a);
        } else if (tab == 3) {
            for (int i = 0; i < Config.THEMES.length; i++)
                button(c, Text.literal(Config.THEMES[i]), x + 8 + i % 3 * 99, y + 68 + i / 3 * 20, 95, d.theme == i, mx, my);
            if (d.theme == 5) {
                slider(c, "Czerwony", y + 152, d.r, 0, 255, 0xFFE05050);
                slider(c, "Zielony", y + 180, d.g, 0, 255, 0xFF50D060);
                slider(c, "Niebieski", y + 208, d.b, 0, 255, 0xFF5080F0);
            }
        } else if (tab == 4) {
            for (int i = 0; i < Fonts.NAMES.length; i++)
                button(c, Text.literal(Fonts.NAMES[i]).setStyle(Style.EMPTY.withFont(Fonts.id(i))),
                        x + 8 + i % 2 * 149, y + 68 + i / 2 * 20, 145, d.font == i, mx, my);
        } else if (tab == 5) {
            for (int row = 0; row < 2; row++) {
                c.drawTextWithShadow(textRenderer, row == 0 ? "Kolor nazw: fps, XYZ, facing, ping" : "Kolor liczb i kierunku", x + 17, y + 68 + row * 38, 0xFFFFFFFF);
                for (int i = 0; i < Config.PALETTE.length; i++) {
                    if ((row == 0 ? d.nameColor : d.valueColor) == i) round(c, x + 15 + i * 28, y + 78 + row * 38, 28, 20, a);
                    round(c, x + 17 + i * 28, y + 80 + row * 38, 24, 16, Config.PALETTE[i]);
                }
            }
            c.drawCenteredTextWithShadow(textRenderer, "Kolory napisów w lewym górnym rogu:", x + W / 2, y + 148, 0xFF9090A0);
            String[][] ex = {{"fps: ", "300"}, {"XYZ: ", "24 66 41"}, {"facing: ", "west"}, {"ping: ", "20"}};
            for (int i = 0; i < 4; i++) {
                c.drawTextWithShadow(textRenderer, ex[i][0], x + 110, y + 164 + i * 12, Config.PALETTE[d.nameColor]);
                c.drawTextWithShadow(textRenderer, ex[i][1], x + 110 + textRenderer.getWidth(ex[i][0]), y + 164 + i * 12, Config.PALETTE[d.valueColor]);
            }
        } else if (tab == 6) {
            button(c, Text.literal(d.colorOn ? "Kolory: WŁĄCZONE" : "Kolory: WYŁĄCZONE"), x + 80, y + 68, 150, d.colorOn, mx, my);
            slider(c, "Nasycenie %", y + 96, d.sat * 25, 0, 200, a);
            String[] tones = {"Normalny", "Ciepły", "Zimny", "Jasny"};
            for (int i = 0; i < 4; i++) button(c, Text.literal(tones[i]), x + 8 + i * 74, y + 136, 70, d.tone == i, mx, my);
        } else if (tab == 7) {
            slider(c, "Lewo / prawo", y + 68, d.vx, -100, 100, a);
            slider(c, "Góra / dół", y + 96, d.vy, -100, 100, a);
            slider(c, "Bliżej / dalej", y + 124, d.vz, -100, 100, a);
            slider(c, "Rozmiar %", y + 152, d.vsize, 30, 150, a);
            slider(c, "Obrót", y + 180, d.vrot, -180, 180, a);
            button(c, Text.literal("Resetuj"), x + 110, y + 218, 90, false, mx, my);
        } else {
            var list = visible();
            for (int i = 0; i < list.size(); i++) {
                Mod m = list.get(i);
                int cx = x + 6 + i % 3 * 101, cy = y + 66 + i / 3 * 76 - scroll;
                boolean on = m.on.getAsBoolean();
                round(c, cx, cy, 96, 72, on ? a : 0xFF44444F);
                round(c, cx + 1, cy + 1, 94, 70, in(mx, my, cx, cy, 96, 72) ? 0xFF2A2A34 : 0xFF1E1E26);
                c.drawItem(new ItemStack(m.icon), cx + 40, cy + 10);
                c.drawCenteredTextWithShadow(textRenderer, m.name, cx + 48, cy + 35, 0xFFFFFFFF);
                round(c, cx + 5, cy + 52, 86, 15, on ? a : 0xFF44444F);
                c.drawCenteredTextWithShadow(textRenderer, on ? "WŁĄCZONE" : "WYŁĄCZONE", cx + 48, cy + 56, 0xFFFFFFFF);
                if (m.name.equals("Mały Ogień") || m.name.equals("Klawisze WASD") || m.name.equals("Armor HUD")) {
                    round(c, cx + 78, cy + 4, 14, 14, 0xFF383844);
                    for (int l = 0; l < 3; l++) c.fill(cx + 81, cy + 7 + l * 3, cx + 89, cy + 8 + l * 3, 0xFFFFFFFF);
                }
            }
        }
        c.disableScissor();
        if (cards() && !fireView && my > y + 64) {
            var list = visible();
            for (int i = 0; i < list.size(); i++)
                if (in(mx, my, x + 6 + i % 3 * 101, y + 66 + i / 3 * 76 - scroll, 96, 72))
                    c.drawTooltip(textRenderer, Text.literal(HELP.getOrDefault(list.get(i).name, "")), mx, my);
        }
    }

    private boolean slide(double mx, double my) {
        var d = Config.data;
        int v = (int) Math.max(0, Math.min(270, mx - x - 20));
        if (fireView) {
            if (in(mx, my, x + 10, y + 112, 290, 14)) d.fireSize = 20 + v * 80 / 270;
            else if (in(mx, my, x + 10, y + 148, 290, 14)) d.fireLow = v * 60 / 270;
            else return false;
            return true;
        }
        if (tab == 6 && in(mx, my, x + 10, y + 106, 290, 14)) {
            d.sat = Math.round(v * 8 / 270f);
            return true;
        }
        if (tab == 7) {
            for (int i = 0; i < 5; i++) {
                if (!in(mx, my, x + 10, y + 78 + i * 28, 290, 14)) continue;
                if (i == 0) d.vx = -100 + v * 200 / 270;
                else if (i == 1) d.vy = -100 + v * 200 / 270;
                else if (i == 2) d.vz = -100 + v * 200 / 270;
                else if (i == 3) d.vsize = 30 + v * 120 / 270;
                else d.vrot = -180 + v * 360 / 270;
                return true;
            }
        }
        if (tab != 3 || d.theme != 5) return false;
        for (int i = 0; i < 3; i++) {
            if (!in(mx, my, x + 10, y + 162 + i * 28, 290, 14)) continue;
            int col = v * 255 / 270;
            if (i == 0) d.r = col; else if (i == 1) d.g = col; else d.b = col;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        var d = Config.data;
        if (btn != 0) return false;
        if (in(mx, my, x + 272, y + 6, 30, 14)) { d.enabled = !d.enabled; return true; }
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 5 + i % 5 * 61, y + 26 + i / 5 * 18, 57, 16)) { tab = i; scroll = 0; fireView = false; return true; }
        if (!in(mx, my, x, y + 64, W, H - 68)) return false;
        if (fireView) {
            if (in(mx, my, x + 20, y + 70, 60, 16)) fireView = false;
            else slide(mx, my);
        } else if (tab == 3) {
            for (int i = 0; i < Config.THEMES.length; i++)
                if (in(mx, my, x + 8 + i % 3 * 99, y + 68 + i / 3 * 20, 95, 16)) { d.theme = i; return true; }
            slide(mx, my);
        } else if (tab == 4) {
            for (int i = 0; i < Fonts.NAMES.length; i++)
                if (in(mx, my, x + 8 + i % 2 * 149, y + 68 + i / 2 * 20, 145, 16)) d.font = i;
        } else if (tab == 5) {
            for (int i = 0; i < Config.PALETTE.length; i++) {
                if (in(mx, my, x + 17 + i * 28, y + 80, 24, 16)) d.nameColor = i;
                if (in(mx, my, x + 17 + i * 28, y + 118, 24, 16)) d.valueColor = i;
            }
        } else if (tab == 6) {
            if (in(mx, my, x + 80, y + 68, 150, 16)) d.colorOn = !d.colorOn;
            for (int i = 0; i < 4; i++) if (in(mx, my, x + 8 + i * 74, y + 136, 70, 16)) d.tone = i;
            slide(mx, my);
        } else if (tab == 7) {
            if (in(mx, my, x + 110, y + 218, 90, 16)) { d.vx = d.vy = d.vz = d.vrot = 0; d.vsize = 100; }
            else slide(mx, my);
        } else {
            var list = visible();
            for (int i = 0; i < list.size(); i++) {
                Mod m = list.get(i);
                int cx = x + 6 + i % 3 * 101, cy = y + 66 + i / 3 * 76 - scroll;
                if (!in(mx, my, cx, cy, 96, 72)) continue;
                boolean onButton = my >= cy + 52;
                if (m.name.equals("Mały Ogień") && !onButton) fireView = true;
                else if (m.name.equals("Klawisze WASD") && !onButton) { d.keys = true; client.setScreen(new MoveScreen(false)); }
                else if (m.name.equals("Armor HUD") && !onButton) { d.armor = true; client.setScreen(new MoveScreen(true)); }
                else m.flip.run();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        return btn == 0 && slide(mx, my);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (cards() && !fireView) {
            int max = Math.max(0, (visible().size() + 2) / 3 * 76 - (H - 70));
            scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 20)));
        }
        return true;
    }

    @Override
    public boolean charTyped(char ch, int modifiers) {
        if (search.length() < 20 && cards()) { search += ch; scroll = 0; }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void removed() { Config.save(); client.options.write(); }

    @Override
    public boolean shouldPause() { return false; }
}
