un gradle build
Starting a Gradle Daemon (subsequent builds will be faster)

> Configure project :
Fabric Loom: 1.9.2
:remapping 50 mods from modImplementation (java-api)

/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:1: error: class, interface, enum, or record expected
> Task :compileJava
Run gradle build
^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:10: error: unclosed string literal
                sw("Pokazuj też
                   ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:19: error: unclosed character literal
You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.
            ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:19: error: unclosed character literal
You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.
                               ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:23: error: unclosed string literal
                sw("Pokazuj też
                   ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:30: error: unclosed character literal
Execution failed for task ':compileJava'.
                          ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:30: error: unclosed character literal
Execution failed for task ':compileJava'.
                                       ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:31: error: class, interface, enum, or record expected
> Compilation failed; see the compiler output below.
                      ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:33: error: unclosed string literal
                  sw("Pokazuj też
                     ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:35: error: unclosed string literal
                  sw("Pokazuj też
                     ^
10 errors


FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':compileJava'.
> Compilation failed; see the compiler output below.
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:10: error: unclosed string literal
                  sw("Pokazuj też
                     ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:23: error: unclosed string literal
                  sw("Pokazuj też
                     ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:33: error: unclosed string literal
                    sw("Pokazuj też
                       ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:35: error: unclosed string literal
                    sw("Pokazuj też
                       ^/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:1: error: class, interface, enum, or record expected
  Run gradle build
  ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:31: error: class, interface, enum, or record expected
  > Compilation failed; see the compiler output below.
                        ^/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:19: error: unclosed character literal
  You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.
              ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:19: error: unclosed character literal
  You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.
                                 ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:30: error: unclosed character literal
  Execution failed for task ':compileJava'.
                            ^
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:30: error: unclosed character literal
  Execution failed for task ':compileJava'.
                                         ^
> Task :compileJava FAILED
  10 errors

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights.

BUILD FAILED in 21s
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798719348498.json

[Incubating] Problems report is available at: file:///home/runner/work/pvpmod/pvpmod/build/reports/problems/problems-report.html

Deprecated Gradle features were used in this build, making it incompatible with Gradle 9.0.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

For more on this, please refer to https://docs.gradle.org/8.12/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.
1 actionable task: 1 executed
Error: Process completed with exit code 1.
