package pl.pvpmod;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// włączanie i wyłączanie modów: nazwa pliku zmienia się po zamknięciu gry
public class ModToggle {
    // plik -> nowa nazwa
    public static final Map<Path, Path> pending = new LinkedHashMap<>();
    private static final Map<String, Path> cache = new java.util.HashMap<>();
    private static long scanned;

    private static String clean(String s) { return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""); }

    public static Path file(String key) {
        if (System.currentTimeMillis() - scanned > 3000) { cache.clear(); scanned = System.currentTimeMillis(); }
        return cache.computeIfAbsent(key, k -> {
            try (var files = Files.list(FabricLoader.getInstance().getGameDir().resolve("mods"))) {
                return files.filter(f -> {
                    String n = f.getFileName().toString();
                    return (n.endsWith(".jar") || n.endsWith(".jar.disabled")) && clean(n).contains(k);
                }).findFirst().orElse(null);
            } catch (Exception e) {
                return null;
            }
        });
    }

    public static boolean disabled(Path f) { return f.toString().endsWith(".disabled"); }

    public static void toggle(Path f) {
        if (pending.remove(f) != null) return;
        String n = f.getFileName().toString();
        pending.put(f, f.resolveSibling(disabled(f) ? n.substring(0, n.length() - ".disabled".length()) : n + ".disabled"));
    }

    private static String quote(Path p) { return "'" + p.toAbsolutePath().toString().replace("'", "''") + "'"; }

    public static void apply() {
        if (pending.isEmpty() || !System.getProperty("os.name").startsWith("Windows")) return;
        var cmd = new StringBuilder("Wait-Process -Id " + ProcessHandle.current().pid() + " -ErrorAction SilentlyContinue; Start-Sleep 1");
        pending.forEach((from, to) -> cmd.append("; Rename-Item -LiteralPath ").append(quote(from))
                .append(" -NewName '").append(to.getFileName().toString().replace("'", "''")).append("'"));
        try {
            new ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden", "-Command", cmd.toString()).start();
        } catch (Exception ignored) { }
    }
}
