un gradle build
Starting a Gradle Daemon (subsequent builds will be faster)

> Configure project :
Fabric Loom: 1.9.2
:remapping 50 mods from modImplementation (java-api)

/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/ScaleScreen.java:134: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
> Task :compileJava
                                               ^
  symbol:   class MenuScreen
  location: class ScaleScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/HudEditScreen.java:77: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
                                               ^
  symbol:   class MenuScreen
  location: class HudEditScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MoveScreen.java:53: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
                                               ^
  symbol:   class MenuScreen
  location: class MoveScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/FaronTitleScreen.java:40: error: cannot find symbol
        drawNavButton(context, mouseX, mouseY, "Konfiguracja", y + 60, () -> client.setScreen(new MenuScreen()));
                                                                                                  ^
  symbol:   class MenuScreen
  location: class FaronTitleScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/FaronTitleScreen.java:68: error: cannot find symbol
        if (hit(mx, my, y + 60)) { client.setScreen(new MenuScreen()); return true; }
                                                        ^
  symbol:   class MenuScreen
  location: class FaronTitleScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/Scale.java:13: error: cannot find symbol
        boolean menu = screen instanceof MenuScreen;
                                         ^
  symbol:   class MenuScreen
  location: class Scale
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/HudScreen.java:144: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
                                               ^
  symbol:   class MenuScreen
  location: class HudScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/KeysScreen.java:37: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
                                               ^
  symbol:   class MenuScreen
  location: class KeysScreen
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/RightShiftConfigMenu.java:68: error: cannot find symbol
            client.setScreen(new MenuScreen());
                                 ^
  symbol:   class MenuScreen
  location: class RightShiftConfigMenu
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/ViewModelScreen.java:47: error: cannot find symbol
    public void close() { client.setScreen(new MenuScreen()); }
                                               ^
  symbol:   class MenuScreen
  location: class ViewModelScreen
Note: /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/PvPMod.java uses or overrides a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
10 errors


> Task :compileJava FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798724656379.json

[Incubating] Problems report is available at: file:///home/runner/work/pvpmod/pvpmod/build/reports/problems/problems-report.html
FAILURE: Build failed with an exception.


Deprecated Gradle features were used in this build, making it incompatible with Gradle 9.0.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

For more on this, please refer to https://docs.gradle.org/8.12/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.
1 actionable task: 1 executed
* What went wrong:
Execution failed for task ':compileJava'.
> Compilation failed; see the compiler output below.
  Note: Recompile with -Xlint:deprecation for details./home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/ScaleScreen.java:134: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class ScaleScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/HudEditScreen.java:77: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class HudEditScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MoveScreen.java:53: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class MoveScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/FaronTitleScreen.java:40: error: cannot find symbol
          drawNavButton(context, mouseX, mouseY, "Konfiguracja", y + 60, () -> client.setScreen(new MenuScreen()));
                                                                                                    ^
    symbol:   class MenuScreen
    location: class FaronTitleScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/FaronTitleScreen.java:68: error: cannot find symbol
          if (hit(mx, my, y + 60)) { client.setScreen(new MenuScreen()); return true; }
                                                          ^
    symbol:   class MenuScreen
    location: class FaronTitleScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/Scale.java:13: error: cannot find symbol
          boolean menu = screen instanceof MenuScreen;
                                           ^
    symbol:   class MenuScreen
    location: class Scale
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/HudScreen.java:144: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class HudScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/KeysScreen.java:37: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class KeysScreen
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/RightShiftConfigMenu.java:68: error: cannot find symbol
              client.setScreen(new MenuScreen());
                                   ^
    symbol:   class MenuScreen
    location: class RightShiftConfigMenu
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/ViewModelScreen.java:47: error: cannot find symbol
      public void close() { client.setScreen(new MenuScreen()); }
                                                 ^
    symbol:   class MenuScreen
    location: class ViewModelScreenNote: /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/PvPMod.java uses or overrides a deprecated API.
  10 errors

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights.

BUILD FAILED in 28s
Error: Process completed with exit code 1.
