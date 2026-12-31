package pl.pvpmod;

import java.util.List;

public class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{
                    "v1.4 - Niebieskie Menu & Logo",
                    "Nowe logo błyskawicy z niebieską poświatą i tytułem FARON BOOST",
                    "Przycisk Konfiguracja w pełnym niebieskim kolorze bez przezroczystości",
                    "Polskie nazwy Jednoosobowy i Multiplayer (zgodne z językiem gry)",
                    "W lewym dolnym rogu widnieje FaronBoost, usunięto przełącznik języka z menu głównego",
                    "Poprawki krycia tła i stabilności ekranu startowego"
            },
            new String[]{
                    "v1.3 - Stabilizacja kompilacji",
                    "Przywrócono MenuScreen w src/main/java/pl/pvpmod/",
                    "Naprawiono błędy cannot find symbol w ekranach moda"
            }
    );
}
