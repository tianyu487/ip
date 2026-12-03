# littleDaisy — JUnit test coverage

Snapshot of the automated tests at tag `v0.2` (commit `f853b7d`).

## Summary

- **23 JUnit 5 tests in 4 test classes — all passing.**
- **64.1 % of lines** are covered across the whole application.
- The logic that can be unit-tested (parsing, tasks, storage) sits at **90.8 % line coverage**;
  the overall figure is pulled down by the JavaFX window classes and the text-UI loop, which no test launches.

| Scope | Classes | Lines | Branches | Methods | Instructions |
|---|---:|---:|---:|---:|---:|
| **Whole application** | 16 | **64.1 %** (253 / 395) | 63.7 % (86 / 135) | 69.0 % (78 / 113) | 70.1 % (1326 / 1891) |
| Without the JavaFX shell ¹ | 12 | 75.7 % (253 / 334) | 66.7 % (86 / 129) | 77.2 % (78 / 101) | 79.5 % (1326 / 1668) |
| Core logic only ² | 10 | **90.8 %** (187 / 206) | 74.5 % (73 / 98) | 94.7 % (54 / 57) | — |

¹ Excludes `Main`, `Launcher`, `MainWindow` and `DialogBox`, which only run inside a JavaFX window.
² The `command`, `task`, `storage` and `exception` packages.

## The tests

| Test class | Tests | What it checks |
|---|---:|---|
| `ParserTest` | 10 | Command word and argument splitting; unknown and blank input; `deadline` and `event` parsing including extra spaces, missing options and invalid dates; task-number validation; `find` keyword |
| `LittleDaisyTest` | 5 | End-to-end command handling through `getResponse`: add / list / find / error, mark / unmark / delete, `help`, duplicate rejection, and reloading saved tasks in a new instance |
| `StorageTest` | 4 | Save-then-load round trip of a mixed list; missing data file; malformed record; blank required field |
| `TaskListTest` | 4 | Case-insensitive search (hit and miss); duplicate detection; out-of-range index assertion |

## Coverage by package

| Package | Lines | Branches | Notes |
|---|---:|---:|---|
| `littledaisy.command` | 94.5 % (52 / 55) | 89.3 % (25 / 28) | `Command` and `ParsedCommand` are fully covered |
| `littledaisy.task` | 90.8 % (59 / 65) | 46.2 % (12 / 26) | Low branch figure comes from the untested duplicate checks in `Deadline` and `Event` |
| `littledaisy.storage` | 88.1 % (74 / 84) | 81.8 % (36 / 44) | Misses are I/O failures and escape-sequence edge cases |
| `littledaisy.exception` | 100 % (2 / 2) | — | |
| `littledaisy` | 51.2 % (44 / 86) | 44.0 % (11 / 25) | `LittleDaisy` itself is 62 %; `Main` and `Launcher` are 0 % |
| `littledaisy.ui` | 21.4 % (22 / 103) | 16.7 % (2 / 12) | Only the message-building half of `Ui` is exercised |

## Coverage by class

| Class | Lines | Branches | Methods |
|---|---:|---:|---:|
| `command.Command` | 100 % (19 / 19) | 100 % (6 / 6) | 3 / 3 |
| `command.ParsedCommand` | 100 % (1 / 1) | — | 1 / 1 |
| `command.Parser` | 91 % (32 / 35) | 86 % (19 / 22) | 9 / 9 |
| `task.TaskList` | 100 % (24 / 24) | 75 % (6 / 8) | 13 / 13 |
| `task.Task` | 100 % (15 / 15) | 75 % (6 / 8) | 8 / 8 |
| `task.Todo` | 100 % (3 / 3) | — | 2 / 2 |
| `task.Deadline` | 92 % (11 / 12) | 0 % (0 / 4) | 5 / 6 |
| `task.Event` | 55 % (6 / 11) | 0 % (0 / 6) | 3 / 5 |
| `storage.Storage` | 88 % (74 / 84) | 82 % (36 / 44) | 9 / 9 |
| `exception.LittleDaisyException` | 100 % (2 / 2) | — | 1 / 1 |
| `LittleDaisy` | 62 % (44 / 71) | 44 % (11 / 25) | 10 / 14 |
| `ui.Ui` | 39 % (22 / 57) | 33 % (2 / 6) | 14 / 30 |
| `ui.MainWindow` | 0 % (0 / 19) | 0 % (0 / 6) | 0 / 4 |
| `ui.DialogBox` | 0 % (0 / 27) | — | 0 / 5 |
| `Main` | 0 % (0 / 13) | — | 0 / 2 |
| `Launcher` | 0 % (0 / 2) | — | 0 / 1 |

## What is not covered

Listed from most to least worth fixing.

1. **Duplicate detection for deadlines and events.** `Deadline.hasSameDetails` and `Event.hasSameDetails`
   never run: the duplicate tests only add todos. A deadline with the same description but a different date,
   or an event whose times differ only by letter case, is untested behaviour.
2. **`Event` display text.** `Event.toString` is never called, so the `(from: … to: …)` format shown by
   `list` has no test.
3. **Storage edge cases.** Not exercised: descriptions containing a tab, newline or backslash
   (the escape / unescape branches), an unknown task-type code, a done flag other than `0` or `1`,
   and both I/O failure paths (`I couldn't read the saved tasks.` / `I couldn't save the task list.`).
4. **Start-up with a corrupted data file.** `LittleDaisy` catches the load failure and
   `getWelcomeMessage` appends it to the greeting, but no test starts the application on a bad file.
5. **Two commands through `getResponse`.** `event …` and `bye` are parsed in `ParserTest` but never
   executed end to end.
6. **Two `Parser` guards.** An empty description (`todo` with nothing after it) and a task number too
   large for an `int` (`mark 99999999999`).
7. **The text-UI loop.** `LittleDaisy.run()` / `main()` and the printing half of `Ui`
   (`showWelcome`, `readCommand`, …) need `System.in` / `System.out` to be redirected in a test.
8. **The JavaFX window.** `Main`, `Launcher`, `MainWindow` and `DialogBox` (61 lines) would need a
   UI-test library such as TestFX. They are thin: all command handling lives in `LittleDaisy.getResponse`,
   which is tested.

Items 1–6 are plain unit tests; together they cover 28 more lines, which would take whole-application
line coverage from 64 % to about 71 %.

## How these numbers were produced

- **Tool:** JaCoCo 0.8.11 (agent + report API), JUnit Jupiter 5.10.1 on the JUnit Platform console launcher.
- **Build:** sources of commit `f853b7d` compiled with OpenJDK 25 using `javac --release 21 -g`
  (JaCoCo 0.8.11 cannot read Java 25 class files), then run on the same JDK.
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
