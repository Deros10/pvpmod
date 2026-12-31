package pl.pvpmod;

import java.util.List;

public final class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{
                    "v1.4 — Stabilizacja i UI",
                    "Naprawiono kompilację i pełny plik MenuScreen.java",
                    "Poprawiono obsługę zakładek, podpowiedzi oraz suwaków",
                    "Ujednolicono wygląd kart, motywów i ustawień HUD"
            },
            new String[]{
                    "v1.3 — Walka i optymalizacja",
                    "Rozszerzono tryb walki (cząsteczki, animacje, czystość pola)",
                    "Dodano podgląd shulkera, ustawienia Zoom oraz Motion Blur",
                    "Poprawiono preset sprzętu i monitoring FPS / RAM"
            },
            new String[]{
                    "v1.2 — Personalizacja",
                    "Dodano własne kolory, czcionki oraz tła zakładek",
                    "Ulepszono makra / bindy i konfigurację celownika",
                    "Dodano obsługę języka polskiego i angielskiego"
            },
            new String[]{
                    "v1.1 — Pierwsze wydanie",
                    "Podstawowe menu FaronBoost dla Fabric",
                    "Karty modów, HUD oraz szybkie przełączniki FPS"
            }
    );

    private Changelog() {}
}
