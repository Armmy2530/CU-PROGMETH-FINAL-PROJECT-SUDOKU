# Video Presentation Script — Armmy's Part (Behind the Engine)

- **Style:** Project-first storytelling (real engineering challenges in CP Sudoku Studio and how our engine solves them), naturally covering architecture, OOP, algorithms, and testing without sounding like a rubric checklist.
- **Target Duration:** **~2 min 30 sec – 2 min 45 sec**
- **Slidev Deck:** `docs/slides/slides.md`

---

## Slide 1 — Opening (`0:00 – 0:12` · 12s)
"Thanks Mai! After seeing the gameplay and UI, I'm Armmy, and I'll take you behind the scenes of **CP Sudoku Studio**—how our logic engine generates fair puzzles, handles two Sudoku variants, gives human-like hints, and keeps gameplay rock-solid."

## Slide 2 — One Pure-Java Engine (`0:12 – 0:36` · 24s)
"At the core of our project, the entire game engine lives in `logic` as 100% pure Java with zero JavaFX imports. Whenever the player starts a game, enters a digit, or requests a hint, the UI talks to a single `GameSession`. Because it's decoupled, heavy puzzle generation and our 1-second `GameTimer` run off the UI thread so the app never freezes, notifying the UI through `GameStateListener`—and the exact same engine also runs our terminal CLI and fast headless tests."

## Slide 3 — Standard & Diagonal on One Board (`0:36 – 1:06` · 30s)
"Our first big feature is supporting both **Standard 9×9** and **Diagonal (X-Sudoku)** without duplicating the engine. `AbstractSudokuBoard` handles the entire 9×9 grid, pencil marks, and conflict checks. `StandardSudokuBoard` defines 27 row-column-box groups, while `DiagonalSudokuBoard` simply overrides `buildConstraintGroups()` to add the two main diagonals. Thanks to polymorphism, our Solver, Hint Engine, Board Creator, and UI all support Diagonal mode automatically with zero `instanceof` checks."

## Slide 4 — Fair & Unique Puzzles (`1:06 – 1:34` · 28s)
"A classic Sudoku pitfall is generating puzzles with multiple valid answers. Our `BacktrackingSolver` uses Minimum Remaining Values (MRV) to pick the most constrained cell first and solve fast. When `PuzzleGenerator` carves Easy, Medium, or Hard puzzles, it calls `countSolutions(board, 2)`—stopping as soon as a second solution exists—to guarantee **exactly one unique solution**. Board Creator reuses the exact same check whenever players click **Validate** on custom puzzles."

## Slide 5 — Human-Like Hint Engine (`1:34 – 2:02` · 28s)
"Instead of just revealing a random answer, we built `HintEngine` to teach players *why* a move works. It runs five strategies from easiest to hardest—**Naked Single**, **Hidden Single** (including diagonals), **Naked Pair**, **Pointing Pair**, and finally **Solver Fallback**—highlighting target and supporting cells with a plain-English explanation and one-click **Apply Hint**. Each rule extends `AbstractHintStrategy` via `HintStrategy`, making it easy to add new techniques."

## Slide 6 — Undo/Redo, Autosave & Quality (`2:02 – 2:32` · 30s)
"To make everyday play effortless, every digit, pencil note, erase, and applied hint is a reversible `AbstractCellCommand` snapshot managed by `CommandHistory`, so Undo restores even your previous pencil marks. Every move also autosaves an immutable `GameSnapshot` via `FileGameStorage`, with `.sudoku` import/export. Everything is backed by **66 JUnit 5 tests** across 23 suites, zero Checkstyle errors, zero Javadoc warnings, and CI-verified standalone JARs for Linux, Windows, and macOS."

## Slide 7 — Closing (`2:32 – 2:36` · 4s)
"Thank you for watching!"
