# littleDaisy — what I built

littleDaisy is my individual project (iP) for CS2103T, AY2026/27 Semester 1: a desktop task manager with a
chat-style JavaFX window and a text interface, built up over about a month from an empty `Duke` template.
Everything described here — design, code, tests, documentation and build setup — is my own work
(about 1,400 lines of Java in 16 classes, plus about 600 lines of tests).

- User guide: [README.md](README.md)
- Test coverage: [TestCoverage.md](TestCoverage.md)

## Features

| Feature | Command | Where it lives | Increment |
|---|---|---|---|
| Three kinds of task: todo, deadline, event | `todo`, `deadline … /by`, `event … /from … /to` | `task.Task` and its subclasses `Todo`, `Deadline`, `Event` | `Level-4` |
| List, complete, un-complete and delete tasks | `list`, `mark`, `unmark`, `delete` | `task.TaskList`, `LittleDaisy` | `Level-2`, `Level-3`, `Level-6` |
| Automatic saving after every change, reload on start | — | `storage.Storage` | `Level-7` |
| Real calendar dates for deadlines (`yyyy-MM-dd` in, `Sep 25 2026` out) | `deadline … /by 2026-09-25` | `task.Deadline` (`java.time.LocalDate`) | `Level-8` |
| Case-insensitive keyword search | `find <keyword>` | `TaskList.find` | `Level-9` |
| Chat-style graphical interface | — | `Main`, `ui.MainWindow`, `ui.DialogBox`, FXML + CSS | `Level-10` |
| In-app command reference | `help` | `Ui.getHelpMessage` | `BCD-Extension` (C-Help) |
| Friendly, specific error messages | every command | `command.Parser`, `exception.LittleDaisyException` | `Level-5`, `A-MoreErrorHandling` |
| Duplicate tasks are rejected | add commands | `TaskList.containsDuplicate`, `Task.hasSameDetails` | `A-MoreErrorHandling` |
| Errors are visually distinct in the chat | — | `DialogBox.getErrorDialog`, `main.css` | `A-BetterGui` |

### Details worth pointing out

**Input validation.** Every command validates its arguments before anything changes, and each failure has
its own message: empty description, missing `/by` / `/from` / `/to`, an option given twice, a date that is
not a real calendar date, a task number that is missing, not numeric, or not in the list. Unknown input is
mapped to `Command.UNKNOWN` so that good and bad input flow through the same `switch`.

**Robust storage.** Tasks are stored one per line as tab-separated fields in `data/littleDaisy.txt`.
Tabs, newlines and backslashes inside a description are escaped, so user text cannot corrupt the file.
On load, every record is checked (type code, field count, done flag, non-blank fields, valid date) and a bad
record is reported with its line number. A corrupted file does not crash the application: littleDaisy starts
with an empty list and shows the problem in its greeting.

**One brain, two interfaces.** All command handling is in `LittleDaisy.getResponse(String)`, which returns
the reply as text. The JavaFX window and the original console loop both call it, so the GUI classes contain
no task logic — and the application logic can be tested without opening a window.

## Design

```mermaid
flowchart LR
  subgraph GUI["JavaFX interface"]
    Launcher --> Main --> MainWindow --> DialogBox
  end
  Console["Console loop<br/>LittleDaisy.run()"]

  MainWindow -->|"getResponse(input)"| App["LittleDaisy"]
  Console --> App

  App --> Parser["command.Parser<br/>Command · ParsedCommand"]
  App --> TaskList["task.TaskList<br/>Todo · Deadline · Event"]
  App --> Storage["storage.Storage"]
  App --> Ui["ui.Ui<br/>builds reply text"]
  Storage <--> File[("data/littleDaisy.txt")]
```

| Package | Responsibility |
|---|---|
| `littledaisy` | `LittleDaisy` wires the parts together and executes commands; `Main` / `Launcher` start JavaFX |
| `littledaisy.command` | Turns a line of input into a `ParsedCommand` and validates arguments |
| `littledaisy.task` | The task model and the list operations (find, duplicate check) |
| `littledaisy.storage` | Reads and writes the data file |
| `littledaisy.ui` | Reply wording (`Ui`) and the JavaFX controllers (`MainWindow`, `DialogBox`) |
| `littledaisy.exception` | `LittleDaisyException`, the one checked exception for user-facing errors |

## Engineering practices

| Practice | What I did | Increment |
|---|---|---|
| Object-oriented design | Split the original single class into `Parser`, `TaskList`, `Storage`, `Ui` and a task hierarchy; grouped them into packages | `A-MoreOOP`, `A-Packages` |
| Enum for command words | `Command` enum with an `UNKNOWN` constant instead of string comparisons | `A-Enums` |
| Automated tests | 52 JUnit 5 tests covering parsing, storage, the task model and end-to-end commands — 100 % of lines in the core packages, measured with JaCoCo (23 tests at `v0.2`, completed afterwards) | `A-JUnit`, `A-MoreTesting` |
| Assertions | `TaskList.get` / `delete` assert that the index is valid | `A-Assertions` |
| Streams | `find` and the duplicate check are stream pipelines | `A-Streams` |
| Varargs | `Ui.joinLines(String...)` and `Ui.showMessage(String...)` | `A-Varargs` |
| Code quality | Extracted the task-changing operations of `LittleDaisy` into small named methods | `A-CodeQuality` |
| Coding standard | Checkstyle runs as part of `./gradlew check` | `A-CodingStandard`, `A-CheckStyle` |
| Documentation | Javadoc on classes and non-trivial methods; package descriptions; a user guide with a screenshot | `A-JavaDoc`, `A-UserGuide` |
| Build automation | Gradle build; `./gradlew shadowJar` produces a single runnable `littleDaisy.jar` | `A-Gradle`, `A-Jar` |
| Continuous integration | GitHub Actions runs `./gradlew check` on Ubuntu, macOS and Windows for every push and pull request | `A-CI` |
| Git workflow | One branch and one tag per increment; the later ones (code quality, assertions, streams, CI, `help`) merged through pull requests; descriptive commit messages | `A-FullCommitMessage` |

## Timeline

| Dates (2026) | Work |
|---|---|
| 20–21 Aug | Greeting, echo, task list, mark / unmark, three task types, error handling, delete, `Command` enum (`Level-0` to `Level-6`) |
| 26–27 Aug | Saving to disk, calendar dates, OOP restructuring, packages, Gradle, first JUnit tests, runnable JAR, Javadoc, coding standard, search (`Level-7` to `Level-9`) |
| 4 Sep | Checkstyle, JavaFX interface (`Level-10`), varargs |
| 11 Sep | Assertions, code-quality refactoring, streams, CI, `help` command |
| 18 Sep | Stricter validation and duplicate detection with more tests, error highlighting in the GUI, user guide — released as `v0.2` |
