Run gradle build
Starting a Gradle Daemon (subsequent builds will be faster)

> Configure project :
Fabric Loom: 1.9.2
:remapping 50 mods from modImplementation (java-api)

> Task :compileJava FAILED
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:530: error: unclosed string literal
                sw("Pokazuj też
                   ^
/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:530: error: reached end of file while parsing
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798719198336.json

[Incubating] Problems report is available at: file:///home/runner/work/pvpmod/pvpmod/build/reports/problems/problems-report.html

Deprecated Gradle features were used in this build, making it incompatible with Gradle 9.0.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

For more on this, please refer to https://docs.gradle.org/8.12/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.
1 actionable task: 1 executed
                sw("Pokazuj też
                               ^
2 errors

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':compileJava'.
> Compilation failed; see the compiler output below.
  /home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:530: error: unclosed string literal
                  sw("Pokazuj też
                     ^/home/runner/work/pvpmod/pvpmod/src/main/java/pl/pvpmod/MenuScreen.java:530: error: reached end of file while parsing
                  sw("Pokazuj też
                                 ^
  2 errors

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights.

BUILD FAILED in 9s
Error: Process completed with exit code 1.
