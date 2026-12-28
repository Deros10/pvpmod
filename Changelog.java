package pl.pvpmod;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// historia aktualizacji z pliku changelog.txt na GitHubie (tylko odczyt)
public class Changelog {
    private static final String RAW = "https://raw.githubusercontent.com/Deros10/pvpmod/main/changelog.txt";
    public static final String EDIT = "https://github.com/Deros10/pvpmod/edit/main/changelog.txt";
    public static volatile List<String[]> entries = new ArrayList<>();
    public static volatile String status = "Pobieranie...";
    private static long last;

    public static void load(boolean force) {
        if (!force && System.currentTimeMillis() - last < 300_000) return;
        last = System.currentTimeMillis();
        var request = HttpRequest.newBuilder(URI.create(RAW)).timeout(Duration.ofSeconds(10)).build();
        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((r, error) -> {
            if (error != null || r.statusCode() != 200) {
                entries = new ArrayList<>();
                status = "Nie udało się pobrać historii";
                return;
            }
            String text = r.body().replace("\r", "").strip();
            if (text.length() > 8000) text = text.substring(0, 8000);
            List<String[]> list = new ArrayList<>();
            for (String block : text.split("\n\\s*\n")) {
                if (!block.isBlank()) list.add(Arrays.stream(block.strip().split("\n")).limit(10).toArray(String[]::new));
            }
            entries = list;
            status = "Brak historii aktualizacji";
        });
    }
}
