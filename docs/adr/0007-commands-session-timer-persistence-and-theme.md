# ADR-0007: Commands, Session Lifecycle, Timer Threading, Persistence & Theme Model

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Armmy
- **Phase:** Phase 3

## Context
1. Phase 3 integrates gameplay moves, undo/redo, mistake tracking, pause/resume timing, autosave/save/load, Board Creator validation, and theme palettes — while keeping `logic.*` 100% pure Java (`ADR-0002`) and free of third-party runtime dependencies (`ADR-0001`).
2. `logic.game` and `logic.persistence` must avoid circular package dependencies so PlantUML subsystem diagrams (`docs/uml/`) remain strictly layered.
3. `GameTimer` must run safely off the UI thread and still remain 100% deterministic in fast unit tests (no `Thread.sleep` flakiness).

## Decision
1. **Command Pattern (`logic.command`):**
   - Introduce `GameCommand` interface and `AbstractCellCommand` (capturing prior cell value & notes for lossless undo) with `SetValueCommand` (also recording cleared peer notes), `ToggleNoteCommand`, `EraseCellCommand`, and `ApplyHintCommand`, managed by `CommandHistory`.
2. **Acyclic Persistence Layer (`logic.persistence`):**
   - Place immutable `GameSnapshot` inside `logic.persistence` (storing `statusName` as `String`) so dependency flow is strictly acyclic: `logic.game -> logic.persistence -> logic.board` and `logic.theme -> logic.persistence`.
   - Implement `GameStorage` via `FileGameStorage` using a deterministic UTF-8 key-value text format plus raw 81-char Sudoku string parsing, raising checked `StorageException` on malformed or unreadable inputs.
3. **Session & Thread-Safe Timer (`logic.game`):**
   - Implement `GameTimer` using a lazy daemon `ScheduledExecutorService` (`AtomicLong` + `AtomicBoolean` + `CopyOnWriteArrayList`) and expose `tickOnce()` for deterministic testing.
   - Coordinate play, Board Creator mode (`BoardValidationResult`), autosave, and observer callbacks (`GameStateListener`) inside `GameSession`.
4. **UI-Agnostic Theme Model (`logic.theme`):**
   - Represent palettes via `ThemeColorRole` (18 tokens), immutable `ThemePalette` (`#RRGGBB` normalized), `ThemePreset` (`LIGHT`, `DARK`, `OCEAN`, `FOREST`), `ThemeListener`, and `ThemeManager` with file save/load.

## Alternatives Considered
- **Java `Serializable` binary format:** Rejected because binary serialization breaks easily across class changes and cannot be inspected or edited cleanly as plain text.
- **Using `javafx.animation.Timeline` inside `GameTimer`:** Rejected because it would pull `javafx.*` into `logic.*` and break headless JUnit testing.

## Consequences
### Positive
- Complete backend ready for Mai's Phase 4 JavaFX UI and tested end-to-end headlessly via JUnit 5 and `SudokuCli`.
- `gui.controller` only needs to wrap `GameStateListener` / `ThemeListener` callbacks in `Platform.runLater(...)` when updating JavaFX nodes.

### Trade-offs / Risks
- Callers (`Main.java` / `SudokuCli`) must call `session.shutdown()` on application exit (though daemon timer threads already prevent JVM hangs).

## Scoring Rubric Impact
- **Demo Reliability (10 pts):** Reversible commands, autosave, mistake limits, and Board Creator validation eliminate common gameplay bugs.
- **OOP (17 pts) & JUnit (5 pts):** `GameCommand`, `AbstractCellCommand`, `GameStateListener`, `ThemeListener`, `GameStorage` + complete headless unit tests.
