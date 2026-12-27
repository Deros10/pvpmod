package pl.pvpmod;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

// czyta tytuły okien Windows (Spotify, YouTube Music); nic nigdzie nie wysyła
public class Music {
    public static volatile String song = "";
    private static volatile boolean busy;
    private static long last;

    // klawisze multimedialne: 177 wstecz, 179 pauza, 176 dalej
    public static void key(int code) {
        if (!System.getProperty("os.name").startsWith("Windows")) return;
        try {
            new ProcessBuilder("powershell", "-NoProfile", "-Command",
                    "(New-Object -ComObject WScript.Shell).SendKeys([string][char]" + code + ")").start();
            last = 0;
        } catch (Exception ignored) { }
    }

    public static void poll() {
        if (busy || System.currentTimeMillis() - last < 4000 || !System.getProperty("os.name").startsWith("Windows")) return;
        busy = true;
        last = System.currentTimeMillis();
        Thread t = new Thread(() -> {
            try {
                Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command",
                        "[Console]::OutputEncoding=[Text.Encoding]::UTF8; Get-Process | ?{$_.MainWindowTitle} | %{ $_.ProcessName + '|' + $_.MainWindowTitle }")
                        .redirectErrorStream(true).start();
                String found = "";
                try (var r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    for (String line; (line = r.readLine()) != null; ) {
                        String[] a = line.split("\\|", 2);
                        if (a.length < 2) continue;
                        if (a[0].equalsIgnoreCase("Spotify") && a[1].contains(" - ")) found = a[1];
                        int yt = a[1].indexOf(" - YouTube Music");
                        if (yt > 0) found = a[1].substring(0, yt);
                    }
                }
                song = found.length() > 45 ? found.substring(0, 45) + "..." : found;
            } catch (Exception ignored) {
            } finally {
                busy = false;
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
