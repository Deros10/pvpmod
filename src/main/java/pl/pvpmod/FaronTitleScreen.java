package pl.pvpmod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Map;

public class FaronTitleScreen extends Screen {
    public static boolean vanilla = false;

    private static final String[] LANGS = {"pl", "en", "de", "es"};
    private static final Map<String, Map<String, String>> I18N = Map.of(
            "pl", Map.of(
                    "singleplayer", "GRA SOLO",
                    "multiplayer", "MULTIPLAYER",
                    "config", "KONFIGURACJA",
                    "options", "USTAWIENIA",
                    "mods", "MODYFIKACJE",
                    "quit", "WYJŚCIE",
                    "lang_label", "Język: PL"
            ),
            "en", Map.of(
                    "singleplayer", "SINGLEPLAYER",
                    "multiplayer", "MULTIPLAYER",
                    "config", "CONFIGURATION",
                    "options", "OPTIONS",
                    "mods", "MODS",
                    "quit", "QUIT GAME",
                    "lang_label", "Language: EN"
            ),
            "de", Map.of(
                    "singleplayer", "EINZELSPIELER",
                    "multiplayer", "MEHRSPIELER",
                    "config", "KONFIGURATION",
                    "options", "OPTIONEN",
                    "mods", "MODS",
                    "quit", "BEENDEN",
                    "lang_label", "Sprache: DE"
            ),
            "es", Map.of(
                    "singleplayer", "UN JUGADOR",
                    "multiplayer", "MULTIJUGADOR",
                    "config", "CONFIGURACIÓN",
                    "options", "OPCIONES",
                    "mods", "MODS",
                    "quit", "SALIR",
                    "lang_label", "Idioma: ES"
            )
    );

    private record NavButton(String key, int y, boolean accent, Runnable action) {}

    private static final int BTN_W = 236;
    private static final int BTN_H = 26;
    private static final int GAP = 6;

    private int langIndex = 0;
    private List<NavButton> buttons = List.of();

    public FaronTitleScreen() {
        super(Text.literal("FaronBoost"));
    }

    private String currentLang() {
        try {
            if (Config.data != null && Config.data.english) {
                return "en";
            }
        } catch (Throwable ignored) {
        }
        return LANGS[Math.floorMod(langIndex, LANGS.length)];
    }

    private String tr(String key) {
        String lang = currentLang();
        Map<String, String> dict = I18N.getOrDefault(lang, I18N.get("pl"));
        String fallback = dict.getOrDefault(key, key);
        try {
            String fromLang = Lang.t(fallback);
            return (fromLang == null || fromLang.isBlank()) ? fallback : fromLang;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private void cycleLanguage() {
        langIndex = (langIndex + 1) % LANGS.length;
        try {
            if (Config.data != null) {
                Config.data.english = "en".equals(LANGS[langIndex]);
                Config.save();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void init() {
        vanilla = false;
        langIndex = "en".equals(currentLang()) ? 1 : 0;

        int startY = height / 2 - 42;
        buttons = List.of(
                new NavButton("singleplayer", startY, false, () -> client.setScreen(new SelectWorldScreen(this))),
                new NavButton("multiplayer", startY + (BTN_H + GAP), false, () -> client.setScreen(new MultiplayerScreen(this))),
                new NavButton("config", startY + (BTN_H + GAP) * 2, true, () -> client.setScreen(new MenuScreen())),
                new NavButton("options", startY + (BTN_H + GAP) * 3, false, () -> client.setScreen(new OptionsScreen(this, client.options))),
                new NavButton("quit", startY + (BTN_H + GAP) * 4, false, () -> client.scheduleStop())
        );
    }

    private int btnX() {
        return (width - BTN_W) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        // Niebieski nagłówek FaronBoost (bez loga i układu Dawn Clienta)
        int titleY = Math.max(24, height / 2 - 96);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("FARONBOOST"), width / 2, titleY, 0xFF60A5FA);
        context.fill(width / 2 - 54, titleY + 13, width / 2 + 54, titleY + 15, 0xFF2563EB);

        int bx = btnX();
        for (NavButton btn : buttons) {
            boolean hover = mouseX >= bx && mouseX < bx + BTN_W && mouseY >= btn.y && mouseY < btn.y + BTN_H;
            int border = btn.accent ? 0xFF93C5FD : (hover ? 0xFF60A5FA : 0xFF1E3A8A);
            int bg = btn.accent
                    ? (hover ? 0xFF1D4ED8 : 0xFF2563EB)
                    : (hover ? 0xFF172554 : 0xFF0B1220);

            // Pełne, nieprzezroczyste tło przycisku
            context.fill(bx - 1, btn.y - 1, bx + BTN_W + 1, btn.y + BTN_H + 1, border);
            context.fill(bx, btn.y, bx + BTN_W, btn.y + BTN_H, bg);

            // Akcentowy pasek po lewej stronie
            context.fill(bx, btn.y, bx + 4, btn.y + BTN_H, btn.accent ? 0xFFDBEAFE : 0xFF3B82F6);

            String label = tr(btn.key);
            int textColor = btn.accent ? 0xFFFFFFFF : (hover ? 0xFFE0F2FE : 0xFFCBD5E1);
            context.drawCenteredTextWithShadow(textRenderer, label, bx + BTN_W / 2, btn.y + 9, textColor);
        }

        // Przełącznik języka w prawym dolnym rogu
        int langW = 96;
        int langH = 18;
        int lx = width - langW - 10;
        int ly = height - langH - 8;
        boolean langHover = mouseX >= lx && mouseX < lx + langW && mouseY >= ly && mouseY < ly + langH;
        context.fill(lx - 1, ly - 1, lx + langW + 1, ly + langH + 1, 0xFF3B82F6);
        context.fill(lx, ly, lx + langW, ly + langH, langHover ? 0xFF1D4ED8 : 0xFF0F172A);
        context.drawCenteredTextWithShadow(textRenderer, tr("lang_label"), lx + langW / 2, ly + 5, 0xFFFFFFFF);

        // Minimalny podpis w lewym dolnym rogu
        context.drawTextWithShadow(textRenderer, "FaronBoost Client", 10, height - 13, 0xFF93C5FD);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Kryjące niebiesko-granatowe tło bez przebijania świata w tle
        context.fillGradient(0, 0, width, height, 0xFF071124, 0xFF030712);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int bx = btnX();
            for (NavButton btn : buttons) {
                if (mouseX >= bx && mouseX < bx + BTN_W && mouseY >= btn.y && mouseY < btn.y + BTN_H) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc != null && client == null) {
                        client = mc;
                    }
                    btn.action.run();
                    return true;
                }
            }

            int langW = 96;
            int langH = 18;
            int lx = width - langW - 10;
            int ly = height - langH - 8;
            if (mouseX >= lx && mouseX < lx + langW && mouseY >= ly && mouseY < ly + langH) {
                cycleLanguage();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
