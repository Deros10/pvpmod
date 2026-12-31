package pl.pvpmod;

import java.util.List;

// historia aktualizacji: pierwszy element to tytuł, reszta to zmiany
public class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{"NOWE", "Usunięto przycisk Zwykłe menu", "Nowy, bardziej dopracowany wygląd menu FaronClient"},
            new String[]{"NOWE", "Menu tylko pod prawym Shiftem", "Motion Blur wrócił, delikatniejszy"},
            new String[]{"Aktualizacja 14", "Menu FARON CLIENT pod prawym Shiftem", "ID moda: faronboost", "Motion Blur usunięty, psuł obraz"},
            new String[]{"Aktualizacja 13", "Menu główne FaronClient", "Włączanie i wyłączanie modów w Dodatkach"},
            new String[]{"Aktualizacja 12", "Aktualizacje widać od razu", "Usunięty napis o trybie walki", "Usunięty panel Voice Chat"},
            new String[]{"Aktualizacja 11", "Motywy na jednym ekranie", "Płynniejsze czcionki i nowe ikony"},
            new String[]{"Aktualizacja 10", "Zoom i nowe mody w Dodatkach"},
            new String[]{"Aktualizacja 9", "Inventory HUD i animacje menu"},
            new String[]{"Aktualizacja 8", "Nowa nazwa FaronBoost i logo"},
            new String[]{"Aktualizacja 7", "Układ ekranu: wszystko w jednym edytorze"});
}
```[cite: 1]

---

### Jak to wrzucić na GitHuba
1. Wejdź na `[https://github.com/Deros10/pvpmod/upload/main](https://github.com/Deros10/pvpmod/upload/main)` (albo edytuj bezpośrednio w przeglądarce oba pliki).
2. Podmień `src/main/java/pl/pvpmod/FaronTitleScreen.java` i `src/main/java/pl/pvpmod/Changelog.java`.
3. Poczekaj na zielony build w zakładce **Actions** i pobierz nowy `.jar`.

Chcesz jeszcze dodać np. przycisk **„Konfiguracja moda”** bezpośrednio w tym menu głównym albo zostawiamy menu moda wyłącznie pod prawym Shiftem?
