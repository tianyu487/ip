# littleDaisy — JUnit test coverage

## Summary

- **52 JUnit 5 tests in 6 test classes — all passing.**
- **71.6 % of lines** are covered across the whole application.
- **All of the logic that can be unit-tested is covered: 100 % of lines** in the parsing, task, storage and
  exception packages. The remaining gap is the JavaFX window classes and the console loop, which no test
  launches.

| Scope | Classes | Lines | Branches | Methods | Instructions |
|---|---:|---:|---:|---:|---:|
| **Whole application** | 16 | **71.6 %** (283 / 395) | 81.5 % (110 / 135) | 74.3 % (84 / 113) | 78.0 % (1475 / 1891) |
| Without the JavaFX shell ¹ | 12 | 84.7 % (283 / 334) | 85.3 % (110 / 129) | 83.2 % (84 / 101) | 88.4 % (1475 / 1668) |
| Core logic only ² | 10 | **100 %** (206 / 206) | 94.9 % (93 / 98) | 100 % (57 / 57) | 99.5 % (1012 / 1017) |

¹ Excludes `Main`, `Launcher`, `MainWindow` and `DialogBox`, which only run inside a JavaFX window.
² The `command`, `task`, `storage` and `exception` packages.

### Before and after the test-completion round

| | Tests | Whole-app lines | Core lines | Core branches |
|---|---:|---:|---:|---:|
| `v0.2` | 23 | 64.1 % | 90.8 % | 74.5 % |
| Now | 52 | 71.6 % | 100 % | 94.9 % |

## The tests

| Test class | Tests | What it checks |
|---|---:|---|
| `ParserTest` | 13 | Command word and argument splitting; unknown and blank input; `deadline` and `event` parsing including extra spaces, missing options and invalid dates; task-number validation including a number too large for an `int`; `todo` with and without a description; `find` keyword |
| `LittleDaisyTest` | 11 | End-to-end command handling through `getResponse`: add / list / find / error, mark / unmark / delete, `event`, `bye`, `help`, an invalid deadline date, duplicate todos and events, reloading saved tasks, and starting up on a corrupted data file |
| `StorageTest` | 13 | Save-then-load round trip; descriptions containing tabs, newlines and backslashes; blank lines; the error naming the bad line; unknown task type, bad done flag, bad escape sequences and invalid dates; missing file; and both I/O failures (unreadable data file, folder that cannot be created) |
| `DeadlineTest` | 6 | Display format; rejecting a date that does not exist; duplicate rules (date must match, case and done status ignored, a todo is never a duplicate) |
| `EventTest` | 5 | Display format; duplicate rules for description, start and end |
| `TaskListTest` | 4 | Case-insensitive search (hit and miss); duplicate detection; out-of-range index assertion |

## Coverage by package

| Package | Lines | Branches | Notes |
|---|---:|---:|---|
| `littledaisy.command` | 100 % (55 / 55) | 92.9 % (26 / 28) | |
| `littledaisy.task` | 100 % (65 / 65) | 92.3 % (24 / 26) | |
| `littledaisy.storage` | 100 % (84 / 84) | 97.7 % (43 / 44) | |
| `littledaisy.exception` | 100 % (2 / 2) | — | |
| `littledaisy` | 61.6 % (53 / 86) | 60.0 % (15 / 25) | `LittleDaisy` itself is 75 %; `Main` and `Launcher` are 0 % |
| `littledaisy.ui` | 23.3 % (24 / 103) | 16.7 % (2 / 12) | Only the message-building half of `Ui` is exercised |

## Coverage by class

| Class | Lines | Branches | Methods |
|---|---:|---:|---:|
| `command.Command` | 100 % (19 / 19) | 100 % (6 / 6) | 3 / 3 |
| `command.ParsedCommand` | 100 % (1 / 1) | — | 1 / 1 |
| `command.Parser` | 100 % (35 / 35) | 91 % (20 / 22) | 9 / 9 |
| `task.Task` | 100 % (15 / 15) | 100 % (8 / 8) | 8 / 8 |
| `task.Todo` | 100 % (3 / 3) | — | 2 / 2 |
| `task.Deadline` | 100 % (12 / 12) | 100 % (4 / 4) | 6 / 6 |
| `task.Event` | 100 % (11 / 11) | 100 % (6 / 6) | 5 / 5 |
| `task.TaskList` | 100 % (24 / 24) | 75 % (6 / 8) | 13 / 13 |
| `storage.Storage` | 100 % (84 / 84) | 98 % (43 / 44) | 9 / 9 |
| `exception.LittleDaisyException` | 100 % (2 / 2) | — | 1 / 1 |
| `LittleDaisy` | 75 % (53 / 71) | 60 % (15 / 25) | 11 / 14 |
| `ui.Ui` | 42 % (24 / 57) | 33 % (2 / 6) | 16 / 30 |
| `ui.MainWindow` | 0 % (0 / 19) | 0 % (0 / 6) | 0 / 4 |
| `ui.DialogBox` | 0 % (0 / 27) | — | 0 / 5 |
| `Main` | 0 % (0 / 13) | — | 0 / 2 |
| `Launcher` | 0 % (0 / 2) | — | 0 / 1 |

## What is not covered, and why

1. **The text-UI loop.** `LittleDaisy.run()` / `main()` and the printing half of `Ui` (`showWelcome`,
   `readCommand`, …) read `System.in` and write `System.out`. Testing them means redirecting both streams
   in the test, which is possible but adds little: every command they handle goes through
   `getResponse`, which is fully tested.
2. **The JavaFX window.** `Main`, `Launcher`, `MainWindow` and `DialogBox` (61 lines) would need a UI-test
   library such as TestFX and a display. They are deliberately thin and contain no task logic.
3. **Five branches in the core** that are not worth a test of their own: the failing side of the two
   `assert` statements in `TaskList` (one is already tested through `get`), one combination of
   conditions in `Parser.splitRequired`, and the case in `Storage.save` where the data file has no parent
   folder.

## How these numbers were produced

- **Tool:** JaCoCo 0.8.11 (agent + report API), JUnit Jupiter 5.10.1 on the JUnit Platform console launcher.
- **Build:** compiled with OpenJDK 25 using `javac --release 21 -g` (JaCoCo 0.8.11 cannot read Java 25
  class files), then run on the same JDK.
- **Assertions enabled (`-ea`)**, as Gradle's `test` task does.
  `TaskListTest.get_indexOutsideList_assertionErrorThrown` depends on this: without `-ea` it fails,
  because `TaskList.get` then throws `IndexOutOfBoundsException` instead of `AssertionError`.
- Line and method figures do not depend on the toolchain. Instruction and branch counts can differ by a
  few units when the classes are compiled for Java 25 by Gradle.

To reproduce with Gradle (JDK 25):

```sh
./gradlew test jacocoTestReport
```

The HTML report is written to `build/reports/jacoco/test/html/index.html` and the XML report to
`build/reports/jacoco/test/jacocoTestReport.xml`.
