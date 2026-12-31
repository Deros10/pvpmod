package pl.pvpmod;

import java.util.List;

// historia aktualizacji: pierwszy element to tytuł, reszta to zmiany
public class Changelog {
    public static final List<String[]> entries = List.of(
            new String[]{"NOWE", "Winieta i mocniejsze podświetlenie w menu głównym FaronBoost", "Jaśniejszy opis modów zewnętrznych w zakładce Dodatki"},
            new String[]{"NOWE", "Menu pod prawym Shiftem: bez tła i ramki, samo logo i Konfiguracja"},
            new String[]{"NOWE", "Menu pod prawym Shiftem: tylko logo i Konfiguracja", "Bardziej dopracowane menu główne FaronBoost z zorzowym tłem"},
            new String[]{"NOWE", "Nowe menu pod prawym Shiftem z podglądem CPU, RAM i GPU", "Auto-optymalizacja przy starcie uwzględnia też kartę graficzną"},
            new String[]{"NOWE", "Wolniejsza animacja powitania z pauzą przy Alt+Tab", "Szybsze wejście menu głównego i podgląd CPU/RAM"},
            new String[]{"NOWE", "Animowany ekran powitalny FaronBoost po Mojang", "Nazwa artefaktu w Actions zmieniona na FaronBoost"},
            new String[]{"NOWE", "Menu główne w stylu szkła z paralaksą i nowymi przyciskami", "Usunięto przycisk Zwykłe menu"},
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
