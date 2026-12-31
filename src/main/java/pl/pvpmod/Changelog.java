package pl.pvpmod;

import java.util.List;

public class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{
                    "v1.5 - Niebieskie Menu & Animowane Tło",
                    "Kryjące niebieskie tło z animowanymi pasami i cząsteczkami",
                    "Poprawione logo błyskawicy w niebieskim kolorze (bez prostokątów)",
                    "Duży napis Konfiguracja nad przyciskami + normalne przyciski Jednoosobowy, Wieloosobowy, Ustawienia, Wyjście",
                    "Usunięto napis FaronBoost z lewego dolnego rogu oraz przełącznik języka z ekranu głównego"
            },
            new String[]{
                    "v1.4 - Niebieskie Menu & Logo",
                    "Nowe logo błyskawicy z niebieską poświatą i tytułem FARON BOOST",
                    "Przycisk Konfiguracja w pełnym niebieskim kolorze bez przezroczystości",
                    "Polskie nazwy Jednoosobowy i Multiplayer (zgodne z językiem gry)"
            },
            new String[]{
                    "v1.3 - Stabilizacja kompilacji",
                    "Przywrócono MenuScreen w src/main/java/pl/pvpmod/",
                    "Naprawiono błędy cannot find symbol w ekranach moda"
            }
    );
}
