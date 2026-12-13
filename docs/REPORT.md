# CP Sudoku Studio — Final Project Report

**Course:** 2110215 Programming Methodology I (Chulalongkorn University)  
**Project Name:** CP Sudoku Studio (`sudoku-studio`)  
**Tech Stack:** Java 25 (Temurin) · JavaFX 25.0.4 · Gradle 9.6.0 · JUnit 5 · Checkstyle 10.21.4  
**Repository:** [https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU](https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU)  
**Runnable JAR Releases:** [https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU/releases](https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU/releases)

| Team Member | Student ID | Role Summary |
| --- | --- | --- |
| Sutthikan Panla (Armmy) | `6730546121` | Domain engine, Sudoku variants, solver/hint pipeline, commands, persistence, CI/CD, JUnit suite |
| Wanthana Wongsricha (Mai) | `6832198921` | Figma UI/UX design, JavaFX views & custom components, themes, animations, audio |

---

## 1. Project Overview

**CP Sudoku Studio** is a desktop multi-variant Sudoku platform designed with strict separation between a headless pure-Java logic engine (`logic.*`) and a polished JavaFX 25 presentation layer (`gui.*`). The application supports **Standard 9x9** and **Diagonal 9x9 (X-Sudoku)** puzzles across **Easy**, **Medium**, and **Hard** difficulties, an explainable 5-strategy human **Hint Engine**, full **Undo/Redo** history, automatic **Save/Resume**, an interactive **Board Creator** with `.sudoku` file import/export, **4 visual theme modes** (`Light`, `Dark`, `CP Chula`, and `Custom!`), unit-completion and end-game **animations**, and bundled **ClassLoader audio cues**.

---

## 2. User Manual

### 2.1 System Requirements & Launching the Exported JAR

- **Requirement:** JDK 25+ installed on Linux (x64), Windows (x64), or macOS (Apple Silicon).
- Download the platform-specific runnable JAR from the [GitHub Releases](https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU/releases) page (or build locally with `./gradlew fatJar`), copy it into **any brand-new empty folder**, and run:

```bash
# Launch the standard CP Sudoku desktop application
java -jar sudoku-studio-1-<platform>.jar

# Launch the 2-window Presenter Demo mode (clean game window + separate control window)
java -jar sudoku-studio-1-<platform>.jar --demo

# Launch the terminal Hint & Logic CLI without JavaFX
java -jar sudoku-studio-1-<platform>.jar --cli
```

All bundled fonts (`Cormorant Garamond`, `Manrope`, `Inter`), PNG illustrations, and WAV sound effects are loaded via `ClassLoader`, so the JAR runs cleanly from an empty directory with zero external asset files or `--module-path` flags.

---

### 2.2 Home Screen — Variant, Difficulty & Utility Actions

When the application starts, the **Home Screen** displays the CP Sudoku emblem on the left, the **Theme Mode** salad-bowl selector in the top-left corner, and the **Choose your puzzle** card on the right:

1. **Board Variant Toggle:** Choose between **Standard 9x9** (row, column, 3x3 box constraints) and **Diagonal 9x9** (adds both main diagonals as 1-9 uniqueness constraints).
2. **Difficulty Selection:** Click **Easy**, **Medium**, or **Hard**. Puzzle generation runs asynchronously on a background worker thread so the UI never freezes; each generated puzzle is guaranteed to have a **unique solution**.
3. **Continue Saved:** Appears automatically whenever an unfinished autosaved session exists, resuming the exact board, pencil notes, elapsed timer, and mistake count.
4. **Board Creator:** Opens the custom puzzle authoring workspace.
5. **? Help:** Opens the **How to Play & Shortcuts** modal dialog.

![Home Screen in Light Theme](report/screenshots/01_home_light.png)

![Home Screen in CP Chula Theme](report/screenshots/02_home_cp.png)

![How to Play and Keyboard Shortcuts Dialog](report/screenshots/04_how_to_play.png)

---

### 2.3 Gameplay Workspace & Controls

The gameplay screen scales cleanly across any window size or aspect ratio (full-bleed edge-to-edge background, header divider, and centered square 9x9 board):

- **Top Status Bar:**
  - **Mode:** Displays the active difficulty (`Easy`, `Medium`, `Hard`).
  - **Time & Pause Button:** Live `MM:SS` elapsed timer with fixed-width alignment so the adjacent **Pause** icon never shifts as digits tick.
  - **Diagonal 9x9 Badge:** Shown automatically when playing Diagonal Sudoku.
  - **Mute Button:** Toggles all sound effects on or off (`M` shortcut).
  - **Theme Mode Bowl:** Opens the live Theme Studio popover mid-game without losing progress.
  - **Mistake Counter (`0/3`):** Increments whenever a digit violates the puzzle solution; reaching `3/3` triggers the Lose screen.
- **Interactive 9x9 Board:**
  - Clicking any cell highlights its **selected outline**, **peer cells** (row, column, 3x3 box, and diagonals in Diagonal mode), **matching digits**, **conflicts** (red tint), and **hint cells** (sage highlight).
  - Fixed starting clues are locked in bold; player entries are styled in the theme accent color; pencil marks render in a 3x3 mini-grid inside empty cells.
- **Action Toolbar (2x2):**
  - **Undo (`Ctrl+Z`):** Reverts the previous placement, note toggle, erase, or applied hint.
  - **Hint (`H`):** Requests the next logical deduction from the `HintEngine`.
  - **Pencil (`N`):** Toggles between **Pen Mode** (`OFF`, enters final digits) and **Notes Mode** (`ON`, toggles candidate pencil marks).
  - **Erase (`Backspace`/`Delete`):** Immediately clears the selected non-fixed cell without changing your active Pen/Pencil mode.
- **Number Pad (1-9):**
  - Displays circular digit buttons (or lettuce-leaf tiles in **CP Chula** theme).
  - Each digit shows a live **remaining-count badge** (`0`-`9`) and dims automatically once all 9 copies of that digit are placed.

![Play Screen with Hint Banner and Remaining Digit Badges](report/screenshots/05_play_normal_hint.png)

![Diagonal 9x9 Play Screen in Dark Theme](report/screenshots/06_play_dark_diagonal.png)

#### Keyboard Shortcuts Reference

| Key(s) | Action |
| --- | --- |
| `1` - `9` | Enter digit (Pen mode) or toggle pencil note (Notes mode) |
| `Arrow Keys` / `W A S D` | Move selected cell across the 9x9 grid |
| `N` | Toggle Pencil Notes mode (`ON` / `OFF`) |
| `Backspace` / `Delete` / `0` | Immediately erase the selected editable cell |
| `Ctrl+Z` / `Ctrl+Y` (or `Ctrl+Shift+Z`) | Undo / Redo move |
| `H` / `Shift+H` | Show next logical Hint / Apply displayed Hint |
| `Space` / `Esc` | Pause or Resume the game |
| `M` | Mute or Unmute sound effects |

---

### 2.4 Step-by-Step Hint System & Apply Hint

Pressing **Hint** (`H`) runs the ordered `HintEngine` strategy chain:

1. **Naked Single** — A cell has only one legal candidate left.
2. **Hidden Single** — A digit can legally appear in only one cell of a row, column, 3x3 box, or diagonal.
3. **Naked Pair** — Two cells in the same constraint group share the exact same two candidates, eliminating those digits from peers.
4. **Pointing Pair / Box-Line Reduction** — A candidate restricted to one row or column inside a 3x3 box eliminates that candidate along the rest of that line.
5. **Solver Fallback** — Guarantees a valid next step using `BacktrackingSolver` if no lower-tier human pattern applies.

The **Hint Banner** names the strategy, states the exact action (e.g., `Place 5 at R5C5`), explains *why* it holds, highlights target and supporting cells on the grid, and provides a one-click **Apply Hint** button (`Shift+H`) recorded onto the Undo/Redo stack.

---

### 2.5 Pause, Win, Lose Overlays & Animations

- **Pause Menu (`Space` / `Esc`):** Masks all board digits behind a cached blurred backdrop so the player cannot inspect the grid while paused, displays elapsed time and mode (e.g., `Medium(Diagonal)`), and offers **Resume**, **Restart**, and **Home**.
- **Unit Completion Wave:** Completing any row, column, 3x3 box, or diagonal triggers a sequential pop-and-lift wave animation across those 9 cells (plus perimeter sparkles and, in CP Chula theme, animated professor & salad bowl artwork) alongside a chime cue.
- **Victory (`Finish!`) Overlay:** Displays completion time, mode, sparkles (plus falling lettuce confetti and laptop celebration artwork in CP Chula), and **New Game** / **Home** buttons.
- **Game Over (`Lose`) Overlay:** Triggered at `3/3` mistakes, featuring rain streaks (Normal theme) or the CP Chula sunset ocean wave backdrop, waving professor artwork, encouraging message, and **Retry** / **Home** buttons.

![Paused Overlay Showing Blurred Backdrop and Diagonal Mode](report/screenshots/07_pause_menu.png)

![CP Chula Row Completion Wave and Celebration Artwork](report/screenshots/12_cp_row_complete_wave.png)

![Normal Theme Victory Overlay](report/screenshots/10_normal_finish_win.png)

![CP Chula Theme Victory Overlay](report/screenshots/13_cp_finish_win.png)

![CP Chula Theme Lose Overlay](report/screenshots/14_cp_lose_overlay.png)

---

### 2.6 Theme Mode Studio & Audio Controls

Clicking the **Theme Mode** salad bowl icon (on either the Home screen or Play screen) opens the floating Theme Studio with four modes, persisted automatically across restarts to `~/.sudoku-studio/theme.properties`:

- **Light:** Warm cream canvas (`#F5F0E7`), oat cards, and terracotta accents.
- **Dark:** Warm espresso canvas (`#231C17`), dark cacao surfaces, and high-contrast light digits.
- **CP Chula:** Chulalongkorn Engineering building backdrop, CP hero emblem, monkey difficulty badges, lettuce-leaf number pad, tomato pause button, and dedicated CP lose voice clip (`lose_cp.wav`).
- **Custom!:** Lets the player independently customize:
  - **Theme color** — themes outer cards, pills, number pad circles, and highlights.
  - **Background** — sets outer window color (with automatic light/dark text contrast) or uploads a custom background image.
  - **Board 9x9** — sets the 9x9 grid color or uploads a custom board image without disrupting outer controls.

Audio cues (`click`, `pencil`, `erase`, `mistake`, `hint`, `unit_complete`, `win`, `lose`, `lose_cp`) play via `javafx.scene.media.AudioClip` and can be muted/unmuted anytime; long clips stop cleanly on Mute, Retry, Home, or New Game.

![Custom Theme Studio Popover on Home Screen](report/screenshots/03_theme_custom_studio.png)

![Play Screen with Dark Custom Outer Theme and Independent Clean Board](report/screenshots/15_play_custom_outer.png)

---

### 2.7 Board Creator & Import / Export

Accessible from the Home screen via **Board Creator**, this screen reuses `BoardGridPane` and `NumberPadPane` to let users design and share puzzles:

1. Switch between **Standard 9x9** and **Diagonal 9x9** in the top header.
2. Place or erase clues using either mouse clicks or keyboard shortcuts (`1`-`9`, arrows/WASD, `Backspace`).
3. Click **Validate** to verify zero rule conflicts, solvability, and solution uniqueness (via `BacktrackingSolver.countSolutions(board, 2)`).
4. Choose a target difficulty tag (`Easy`, `Medium`, `Hard`) and click **Play This Board** to launch immediately into gameplay.
5. Use **Export** / **Import** to save or load `.sudoku` files anywhere on disk.

![Board Creator Workspace with Validated Unique Puzzle](report/screenshots/08_board_creator.png)

---

### 2.8 Autosave & Resume

Every move during active gameplay automatically persists a structured text snapshot (`GameSnapshot`) via `FileGameStorage` to `~/.sudoku-studio/autosave.sudoku`. Closing the app or returning to Home preserves the exact puzzle clues, player values, pencil marks, mistake count, elapsed seconds, variant, and difficulty. Clicking **Continue Saved** on the Home screen restores the game seamlessly; finishing (Win/Lose) clears the autosave automatically.

---

## 3. Code Documentation (Javadoc)

> **Online Javadoc URL:** [https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/](https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/)

The complete HTML5 API documentation is generated automatically from source via `./gradlew javadoc` (zero `Xdoclint:all` warnings, 114 HTML pages) and deployed to GitHub Pages via `.github/workflows/deploy-javadoc.yml`.

| Package | Summary |
| --- | --- |
| `application` | Entry points (`Main`, `Launcher`, `DemoShowcase`, `SudokuCli`) |
| `logic.board` | Core board abstraction, Standard & Diagonal 9x9 variants, `Cell`, `BoardPosition`, `ConstraintGroup`, `Difficulty`, `VariantType` |
| `logic.solver` | `SudokuSolver`, `BacktrackingSolver`, `HintStrategy` pipeline, `HintEngine`, `PuzzleGenerator` |
| `logic.command` | Reversible Command pattern (`GameCommand`, `AbstractCellCommand`, cell/hint commands, `CommandHistory`) |
| `logic.game` | `GameSession`, `GameTimer`, `GameStateListener`, `GameStatus`, `InputMode`, `BoardValidationResult` |
| `logic.persistence` | `GameStorage`, `FileGameStorage`, `GameSnapshot`, `StorageException` |
| `logic.theme` | Pure-Java `ThemePalette`, `ThemePreset`, `ThemeColorRole`, `ThemeListener`, `ThemeManager` |
| `gui.view` | Scaled full-bleed screens (`AppShell`, `HomeView`, `SudokuPlayView`, `BoardCreatorView`) |
| `gui.component` | Custom JavaFX controls (`BoardGridPane`, `CellPane`, `NumberPadPane`, `ToolbarPane`, `StatusBarPane`, `HintBannerPane`, `ThemePopupPane`, `GameOverlayPane`, `HowToPlayOverlay`, `BoardCelebrationOverlay`, `BoardPresentationPane`, `CpArtwork`) |
| `gui.controller` | Keyboard shortcut mapping (`KeyboardShortcutHandler`) |
| `gui.theme` | `ThemeAppearanceState`, `ThemeModeOption`, `ThemePreferencesStore`, `UiStyles`, `UiTheme` |
| `gui.animation` | `UnitCompletionTracker` detecting newly completed rows, columns, boxes, and diagonals |
| `gui.audio` | `SoundEffect` and `SoundManager` loading bundled WAV clips via `ClassLoader` |

---

## 4. Overall Architecture & OOP Design Rationale

### 4.1 Layered Package Architecture

CP Sudoku Studio enforces a strict one-way dependency boundary documented in `docs/adr/0002-package-layout-and-logic-ui-boundary.md`:

```text
application  (Main, Launcher, DemoShowcase, SudokuCli)
     |
     +---> gui.*   (Views, Components, Themes, Animations, Audio)
     |       |
     |       v
     +---> logic.* (Board, Solver/Hints, Commands, Session, Storage, Theme)
```

- **`logic.*` contains zero `javafx.*` imports.** This invariant is automatically enforced on every build by `ProjectSetupSmokeTest.testLogicPackageHasNoJavaFxDependencies()`.
- Background updates (such as `GameTimer` 1-second ticks) communicate back to the UI exclusively through pure-Java observer interfaces (`GameStateListener`, `ThemeListener`), and `AppShell` marshals updates onto the JavaFX Application Thread via `Platform.runLater(...)`.

---

### 4.2 Inheritance Rationale (3 Hierarchies)

1. **Board Variant Hierarchy (`logic.board`):**
   - **Base class:** `AbstractSudokuBoard` owns the 9x9 `Cell[][]` grid, value/note validation, conflict checking, remaining-digit counts, and template hooks (`buildConstraintGroups()`, `getHighlightGroups()`, `getVariantType()`, `copy()`).
   - **Subclasses:** `StandardSudokuBoard` builds the 27 standard groups (9 rows, 9 columns, 9 boxes); `DiagonalSudokuBoard` extends the exact same grid engine by adding the 2 main diagonal `ConstraintGroup`s and exposing them via `getHighlightGroups()`.
   - **Why inheritance fits:** All Sudoku variants share identical grid storage, candidate computation, and conflict-checking mechanics while differing strictly in their constraint topology.
2. **Hint Strategy Hierarchy (`logic.solver`):**
   - **Base class:** `AbstractHintStrategy` implements `HintStrategy` and provides shared candidate-set computation and cell-elimination helpers used by human deduction rules.
   - **Subclasses:** `NakedSingleStrategy`, `HiddenSingleStrategy`, `NakedPairStrategy`, `PointingPairStrategy`, and `SolverFallbackStrategy` each implement a single focused deduction algorithm in `findHint(AbstractSudokuBoard)`.
   - **Why inheritance fits:** Eliminates duplicated candidate-filtering logic across strategies while letting `HintEngine` compose strategies in priority order.
3. **Command Hierarchy (`logic.command`):**
   - **Base class:** `AbstractCellCommand` implements `GameCommand` and captures the target cell's prior value and pencil-note snapshot for deterministic `undo()`.
   - **Subclasses:** `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand`, and `ApplyHintCommand` specialize `execute(AbstractSudokuBoard)` while inheriting uniform undo restoration.
   - **Why inheritance fits:** Every cell mutation requires snapshot-based rollback; centralizing snapshot capture in the base class prevents undo inconsistencies.

---

### 4.3 Interface Rationale (6 Interfaces)

| Interface | Package | Implementing Classes | Design Purpose |
| --- | --- | --- | --- |
| `SudokuSolver` | `logic.solver` | `BacktrackingSolver` | Decouples puzzle solving & uniqueness counting from specific search algorithms |
| `HintStrategy` | `logic.solver` | `AbstractHintStrategy` & 5 concrete strategies | Strategy pattern allowing ordered, extensible hint deduction |
| `GameCommand` | `logic.command` | `AbstractCellCommand` & 4 concrete commands | Command pattern enabling uniform `execute()` / `undo()` in `CommandHistory` |
| `GameStateListener` | `logic.game` | `AppShell` | Observer decoupling between headless `GameSession`/`GameTimer` and JavaFX views |
| `ThemeListener` | `logic.theme` | `SudokuPlayView`, `BoardGridPane`, `CellPane`, `NumberPadPane`, `ToolbarPane`, `StatusBarPane`, `HintBannerPane` | Broadcasts palette changes live across all UI controls without tight coupling |
| `GameStorage` | `logic.persistence` | `FileGameStorage` | Abstracts save/load serialization so `GameSession` does not depend on filesystem details |

---

### 4.4 Polymorphism in Action

1. **Variant-Agnostic Solving, Hints, and UI:** `BacktrackingSolver`, `HintEngine`, `PuzzleGenerator`, `GameSession`, `UnitCompletionTracker`, and `BoardGridPane` all accept `AbstractSudokuBoard`. Calling `board.getConstraintGroups()`, `board.getPeerPositions(pos)`, or `board.getHighlightGroups()` dynamically dispatches to `StandardSudokuBoard` (27 groups, 20 peers) or `DiagonalSudokuBoard` (29 groups, up to 32 peers) with zero `instanceof` checks.
2. **Ordered Hint Pipeline:** `HintEngine` iterates a `List<HintStrategy>` and invokes `strategy.findHint(board)` polymorphically, returning the simplest human deduction found before falling back to `SolverFallbackStrategy`.
3. **Uniform Undo/Redo Stack:** `CommandHistory` pushes `GameCommand` instances onto undo/redo deques and calls `command.execute(board)` / `command.undo(board)` regardless of whether the move was a digit placement, pencil toggle, erase, or applied hint.
4. **Live Theme Broadcast:** `ThemeManager.applyPalette(palette)` iterates registered `ThemeListener` components and invokes `listener.onThemeChanged(palette)`, updating every cell, border, button, and banner in one pass.
5. **Session Lifecycle Observer:** `GameSession` broadcasts board edits, mistake updates, timer ticks, and Win/Lose transitions to registered `GameStateListener` objects without knowing whether the observer is the JavaFX `AppShell` or a headless JUnit test spy.

---

### 4.5 Access Modifiers & Coding Style Governance

- **`private` fields everywhere:** Enforced automatically by Checkstyle's `VisibilityModifier` rule (`config/checkstyle/checkstyle.xml`). Domain objects validate invariants on construction and mutation (`Cell`, `BoardPosition`, `ThemePalette`).
- **`protected` subclass hooks:** Exposed strictly for template-method overrides in `AbstractSudokuBoard`, `AbstractHintStrategy`, and `AbstractCellCommand`.
- **`public` minimal APIs + immutability:** Value objects (`BoardPosition`, `ConstraintGroup`, `HintStep`, `ThemePalette`, `ThemeAppearanceState`, `BoardValidationResult`) are immutable so views cannot corrupt game state.
- **Automated Verification:** `./gradlew check javadoc` enforces Checkstyle 10.21.4 and strict `Xdoclint:all` Javadoc cleanliness locally and in GitHub Actions CI.

---

## 5. UML Class Diagrams

All class diagrams below were generated directly from the compiled Java source using IntelliJ IDEA's PlantUML Parser extension and split by subsystem for full readability on A4 pages.

### 5.1 Core Board Domain & Variants (`logic.board`)

![UML Class Diagram for logic.board](uml/logic-board.png)

### 5.2 Solver, Hint Pipeline & Puzzle Generator (`logic.solver`)

![UML Class Diagram for logic.solver](uml/logic-solver.png)

### 5.3 Commands, Game Session, Persistence & Theme Model (`logic.command`, `logic.game`, `logic.persistence`, `logic.theme`)

![UML Class Diagram for logic.command, logic.game, logic.persistence, and logic.theme](uml/logic-game.png)

### 5.4 Application Entry Points & JavaFX Presentation Layer (`application`, `gui.*`)

![UML Class Diagram for application and gui packages](uml/gui.png)

---

## 6. JUnit Testing Strategy & Rationale

Every concrete logic class, persistence format, controller mapping, audio loader, and architectural boundary is covered by **23 JUnit 5 test classes** executed on every `./gradlew test` and GitHub Actions CI run:

| Test Class | Target Class(es) | Key Edge Cases Verified & Rationale |
| --- | --- | --- |
| `BoardPositionTest` | `BoardPosition` | Coordinate bounds (`0`-`8`), equality/hashing, and `R1C1` display labels prevent index bugs across maps and sets |
| `CellTest` | `Cell` | Value bounds (`0`-`9`), fixed-clue immutability, note toggling, and auto-clearing notes on placement protect core cell invariants |
| `StandardSudokuBoardTest` | `StandardSudokuBoard` | 27 constraint groups, 20 peers per cell, row/col/box conflict detection, deep copy independence, and candidate calculation |
| `DiagonalSudokuBoardTest` | `DiagonalSudokuBoard` | 29 constraint groups (main + anti-diagonal), expanded peers (`26`-`32`), diagonal-only conflict detection across boxes, and highlight groups |
| `VariantAndDifficultyTest` | `VariantType`, `Difficulty` | Factory instantiation of Standard vs Diagonal boards and monotonic difficulty ordering (`Easy > Medium > Hard` clues) |
| `BacktrackingSolverTest` | `BacktrackingSolver` | Solves Standard & Diagonal puzzles, proves uniqueness with `countSolutions(board, 2)`, rejects unsolvable/conflicting boards |
| `HintStrategiesTest` | All 5 `HintStrategy` classes | Deterministic fixture boards triggering `NakedSingle`, `HiddenSingle` (including Main Diagonal), `NakedPair`, `PointingPair`, and `SolverFallback` |
| `HintEngineTest` | `HintEngine` | Verifies priority ordering (simplest human technique returned before fallback) and empty result on solved boards |
| `PuzzleGeneratorTest` | `PuzzleGenerator` | Generated Standard & Diagonal puzzles match target difficulty ranges and always pass `countSolutions == 1` |
| `CellCommandsTest` | `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand`, `ApplyHintCommand` | Execute + exact undo restoration of values & pencil notes, plus protection of fixed clues |
| `CommandHistoryTest` | `CommandHistory` | Multi-step undo/redo stacks, clearing redo history after a new edit, and empty-stack safety |
| `GameSessionTest` | `GameSession` | Mistake counting, `3/3` game-over transition, victory detection, pause/resume gating, creator validation, and listener notifications |
| `GameTimerTest` | `GameTimer` | Non-negative duration formatting (`MM:SS`, `HH:MM:SS`), pause/resume accumulation, and clean daemon shutdown |
| `FileGameStorageTest` | `FileGameStorage`, `GameSnapshot` | Round-trip save/load for Standard & Diagonal boards preserving notes, timer, mistakes, and throwing `StorageException` on corrupt input |
| `ThemePaletteAndManagerTest` | `ThemePalette`, `ThemePreset`, `ThemeManager` | Hex normalization, custom theme creation, immutable updates, and `ThemeListener` broadcast notifications |
| `ThemeAppearanceStateTest` | `ThemeAppearanceState`, `UiStyles` | Light/Dark/CP/Custom contrast derivation and verifying Custom outer controls stay decoupled from `Board 9x9` color |
| `ThemePreferencesStoreTest` | `ThemePreferencesStore` | Persistence of active theme mode & custom colors across restarts, with safe fallback to Light on corrupt/missing files |
| `UnitCompletionTrackerTest` | `UnitCompletionTracker` | Detects newly solved rows, columns, boxes, and diagonals exactly once without re-triggering already solved units |
| `SoundManagerTest` | `SoundEffect`, `SoundManager` | Verifies every bundled audio cue (including `LOSE_CP`) resolves via `ClassLoader` to a valid `RIFF/WAVE` header and tests mute/volume/stop safety |
| `KeyboardShortcutHandlerTest` | `KeyboardShortcutHandler` | Maps digits, arrows/WASD, `N`, `Backspace`/`Delete`, `Ctrl+Z`/`Ctrl+Y`, `H`/`Shift+H`, `Space`/`Esc`, and `M` deterministically |
| `AutosaveWorkflowTest` | `GameSession` + `FileGameStorage` | End-to-end autosave on moves, reload mid-game state, and clean resume across sessions |
| `SudokuCliTest` | `SudokuCli` | Exercises one-shot `--preset` and `--demo` terminal flows for Standard & Diagonal hint verification |
| `ProjectSetupSmokeTest` | Architecture & Contracts | Enforces ADR-0002 (zero `import javafx.` inside `logic.*`), verifies `Main` entry point and `AppShell`/`SudokuPlayView` observer contracts |
