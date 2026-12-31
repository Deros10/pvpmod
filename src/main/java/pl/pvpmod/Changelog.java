package pl.pvpmod;

import java.util.List;

public class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{
                    "v1.7 - Pojedynczy napis Konfiguracja",
                    "Usunięto górny napis Konfiguracja w RightShiftConfigMenu, zostawiając samo logo",
                    "Zostawiono jeden napis Konfiguracja na niebieskim przycisku"
            },
            new String[]{
                    "v1.6 - Odznaka FaronBoost & Czysty Shift",
                    "Dodano zaokrągloną odznakę z błyskawicą (drawBadgeLogo) w FaronTitleScreen i MenuScreen",
                    "Usunięto przycisk 'Zwykłe menu' z prawego dolnego rogu ekranu głównego",
                    "W RightShiftConfigMenu usunięto tło oraz napis 'ESC lub prawy Shift, aby wrócić do gry'"
            },
            new String[]{
                    "v1.5 - Niebieskie Menu & Animowane Tło",
                    "Kryjące niebieskie tło z animowanymi pasami i cząsteczkami",
                    "Poprawione logo błyskawicy w niebieskim kolorze"
            }
    );
}
