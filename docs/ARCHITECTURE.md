# Architecture & OOP Design — Sudoku Studio

## 1. Architectural Principles

Sudoku Studio follows a strict **three-layer architecture** modeled on CU 2110215 (`application`, `logic.*`, `gui.*`) with unidirectional dependencies:

```text
+-------------------------------------------------------+
|                   application                         |
|          Main.java (Bootstrap & Wiring)               |
+---------------------------+---------------------------+
                            |
            +---------------+---------------+
            v                               v
+-----------------------+       +-----------------------+
|        gui.*          | ----> |        logic.*        |
|  (JavaFX + Audio)     |       |  (100% Pure Java)     |
|  view / component /   | < - - |  board / solver /     |
|  controller / audio   |obsrvr |  command / game /     |
+-----------------------+       |  persistence / theme  |
                                +-----------------------+
```

### Hard Dependency Rules
1. **`logic.*` must contain ZERO `javafx.*` imports.**
   - Checked automatically by `architecture.ProjectSetupSmokeTest#testLogicPackageHasNoJavaFxDependencies`.
   - Guarantees all logic classes can be exhaustively unit-tested headlessly in JUnit 5 (Rubric #2: 5 pts).
2. **`gui.*` contains ZERO domain rules or solver algorithms.**
   - UI reads immutable snapshots/getters and sends user intents (`setValue`, `toggleNote`, `undo`, `redo`, `requestHint`, `newGame`) to `logic.game`.
3. **Observer decoupling (`logic` -> `gui`):**
   - `logic.game` notifies UI via `GameStateListener` (Java interface).
   - `logic.theme` notifies UI via `ThemeListener` (Java interface).
   - Any background thread (e.g., game timer) triggers pure Java callbacks; `gui.controller` marshals UI updates onto the JavaFX Application Thread via `Platform.runLater(...)`.

---

## 2. Package Responsibilities

| Package | Responsibility | Allowed Imports |
| --- | --- | --- |
| `application` | Entry points (`Main.java`, `Launcher.java`, `DemoShowcase.java`, `SudokuCli.java`) & startup wiring | `javafx.*`, `logic.*`, `gui.*` |
| `logic.board` | Board hierarchy (`AbstractSudokuBoard`, `StandardSudokuBoard`, `DiagonalSudokuBoard`), `Cell`, `BoardPosition`, `Difficulty`, `VariantType` | `java.*` only |
| `logic.solver` | `SudokuSolver`, `HintStrategy`, `AbstractHintStrategy`, concrete hint strategies, `BacktrackingSolver`, `HintEngine`, `PuzzleGenerator` | `java.*`, `logic.board` |
| `logic.command` | `GameCommand`, `AbstractCellCommand`, `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand`, `CommandHistory` | `java.*`, `logic.board` |
| `logic.game` | `GameSession`, `GameTimer`, `GameStateListener`, `GameStatus`, `GameStatistics` | `java.*`, `logic.board`, `logic.solver`, `logic.command`, `logic.persistence` |
| `logic.persistence` | `GameStorage`, text/properties-based autosave, save/load, custom board import/export | `java.*`, `logic.board`, `logic.game` |
| `logic.theme` | `ThemePalette`, `ThemePreset`, `ThemeListener`, `ThemeManager` (pure hex/font token model) | `java.*` only |
| `gui.view` | Top-level screens (`AppShell`, `HomeView`, `SudokuPlayView`, `BoardCreatorView`) | `javafx.*`, `logic.*`, `gui.*` |
| `gui.component` | Custom controls (`BoardGridPane`, `CellPane`, `NumberPadPane`, `ToolbarPane`, `StatusBarPane`, `HintBannerPane`, `ThemePopupPane`, `GameOverlayPane`, `HowToPlayOverlay`, `BoardCelebrationOverlay`) | `javafx.*`, `logic.*`, `gui.theme` |
| `gui.controller` | Keyboard shortcut dispatcher (`KeyboardShortcutHandler`) | `javafx.*`, `logic.*`, `gui.*` |
| `gui.theme` | Theme appearance state, Light/Dark/CP/Custom palettes, bundled fonts/artwork loaders, theme persistence | `javafx.*`, `logic.theme` |
| `gui.animation` | Unit-completion tracker (`UnitCompletionTracker`) for row/col/box/diagonal celebration waves | `logic.board` |
| `gui.audio` | `SoundManager` & `SoundEffect` loading bundled WAV audio via `ClassLoader` | `javafx.scene.media.*`, `java.*` |

---

## 3. OOP Rubric Alignment (17/17 OOP Points + 5/5 Difficulty)

Every OOP construct in Sudoku Studio must solve a real design requirement and be easy to justify during grading Q&A (see `docs/adr/0003-multi-variant-oop-architecture.md` for full rationale).

### A. Inheritance (6 pts)
1. **Board Variant Hierarchy (`logic.board`)**
   - `AbstractSudokuBoard` (abstract base): owns the cell grid, fixed-clue tracking, move history snapshots, common validation template, and geometry hooks (`getSize()`, `getBoxRows()`, `getBoxCols()`, `getPeerPositions(row, col)`, `getConstraintDescription()`).
   - `StandardSudokuBoard`: classic 9×9 row/column/3×3-box peer topology.
   - `DiagonalSudokuBoard`: extends the shared board engine with primary/secondary diagonal constraint regions, distinct peer topology, and diagonal highlight metadata.
   - *Future-ready:* Keeping grid dimensions and peer regions virtualized in `AbstractSudokuBoard` allows future variants (e.g., Mini 6×6, Jigsaw, Killer) to plug in without changing UI or solver interfaces.
2. **Hint Strategy Hierarchy (`logic.solver`)**
   - `AbstractHintStrategy` (abstract base): provides shared candidate-set scanning and peer-inspection helper methods so subclasses never duplicate constraint logic.
   - `NakedSingleStrategy`, `HiddenSingleStrategy`, `NakedPairStrategy` extend `AbstractHintStrategy` to detect human solving steps and generate user-facing explanations.
3. **Command Hierarchy (`logic.command`)**
   - `AbstractCellCommand` (abstract base): encapsulates cell coordinates plus previous value and pencil notes snapshot for lossless `undo()`/`redo()`.
   - `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand` extend `AbstractCellCommand`.

### B. Interfaces (3 pts)
- `SudokuSolver` (`solve`, `countSolutions`, `isSolvable`): decouples puzzle generation and validation from specific solver implementations.
- `HintStrategy` (`getStrategyName`, `findHint(AbstractSudokuBoard)`): allows extensible ordered hint pipelines.
- `GameCommand` (`execute`, `undo`, `getDescription`): uniform contract for reversible gameplay actions.
- `GameStateListener` (`onBoardUpdated`, `onMistakeCountChanged`, `onTimerTick`, `onGameWon`, `onGameLost`): decouples game loop from JavaFX rendering.
- `ThemeListener` (`onThemeChanged(ThemePalette)`): decouples theme state from UI components.
- `GameStorage` (`save`, `load`, `exportPuzzle`, `importPuzzle`): isolates persistence format from game session logic.

### C. Polymorphism (6 pts)
- `GameSession` and `gui.component.BoardGridPane` interact solely with `AbstractSudokuBoard` references — calling `isValidMove()`, `getPeerPositions()`, `isSolved()`, and `getVariantDisplayName()` dynamically dispatches to whichever board variant is active.
- `HintEngine` iterates over a `List<HintStrategy>` and calls `strategy.findHint(board)` polymorphically from simplest human technique to advanced technique, falling back cleanly to `SudokuSolver`.
- `CommandHistory` manages `Stack<GameCommand>` and invokes `command.execute()` / `command.undo()` polymorphically without switching on action type.
- `ThemeManager` and `GameSession` broadcast updates to `List<ThemeListener>` and `List<GameStateListener>` polymorphically.

### D. Access Modifiers (2 pts)
- **Strict `private` fields** across all domain and UI classes (enforced by Checkstyle `VisibilityModifier`), exposed via controlled getters/setters or domain methods (`Cell` enforces invariant validation when setting values/notes; `isFixed` prevents overwriting initial clues).
- **`protected` constructors and template helper methods** in abstract base classes (`AbstractSudokuBoard`, `AbstractHintStrategy`, `AbstractCellCommand`) so subclasses can cooperate safely without exposing internal mutable structures publicly.
- **`public` service APIs** kept minimal and well-documented with Javadoc.
