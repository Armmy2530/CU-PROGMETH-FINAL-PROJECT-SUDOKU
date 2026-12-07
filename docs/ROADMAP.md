# Development Roadmap — Sudoku Studio

Every phase below pairs working code + unit/UI verification with a corresponding **ADR** (`docs/adr/`) and **UML/Doc update** (`docs/uml/`, `docs/ARCHITECTURE.md`).

## Phase Overview

| Phase | Owner(s) | Scope & Technical Deliverables | Required Docs & ADR Deliverable | Status |
| --- | --- | --- | --- | --- |
| **Phase 0** | Both | Git init, Gradle 9.6 + JavaFX 25.0.4 + JDK 25 build, Checkstyle, empty package skeleton (`application`, `logic.*`, `gui.*`), bootable `Main` shell, smoke test | `README.md`, `ARCHITECTURE.md`, `SCORING_CHECKLIST.md`, `CODING_STYLE.md`, `ROADMAP.md`, `ADR-0001`–`0004`, `architecture-overview.puml`, `REPORT_TEMPLATE.md` | Done |
| **Phase 1** | Armmy | **Board Domain & Variants:** `Cell`, `BoardPosition`, `ConstraintGroup`, `ConstraintGroupType`, `Difficulty`, `VariantType`, `AbstractSudokuBoard`, `StandardSudokuBoard` (9×9), `DiagonalSudokuBoard` (9×9) + full JUnit 5 suite | `ADR-0005`, `docs/uml/logic-board.puml` | Done |
| **Phase 2** | Armmy | **Solvers, Hints & Generator:** `SudokuSolver`, `BacktrackingSolver`, `HintStrategy`, `AbstractHintStrategy` (`NakedSingle`, `HiddenSingle`, `NakedPair`, `PointingPair`, `SolverFallback`), `HintEngine`, `PuzzleGenerator`, `SudokuCli` + full JUnit 5 suite | `ADR-0006`, `docs/uml/logic-solver.puml` | Done |
| **Phase 3** | Armmy | **Session, Commands, Persistence & Theme Model:** `GameCommand`, `AbstractCellCommand` + cell/hint commands, `CommandHistory`, `GameSession`, `GameTimer`, `GameStateListener`, `GameStorage` (`FileGameStorage`, `GameSnapshot`), `ThemeManager`, `ThemePalette`, `ThemeListener` + full JUnit 5 suite | `ADR-0007`, `docs/uml/logic-game.puml` | Done |
| **Phase 4** | Mai | **JavaFX UI, Theme Engine & Audio:** Main menu, game workspace (>10 styled components), board/cell custom panes, number pad, CSS Light/Dark/Preset/Custom theme switching, `SoundManager` (`ClassLoader` audio), animations | `ADR-0008` (JavaFX programmatic layout/CSS architecture & audio resource loading), `docs/uml/gui.puml` | Planned |
| **Phase 5** | Both | **Full Integration & Optional Variant Decision:** Wire UI to `GameSession` & `ThemeManager`, keyboard shortcuts, Board Creator screen, Hint visual highlighting, How-To dialog, TestFX suite. *Optional checkpoint:* decide whether to add a 3rd board variant (e.g., Mini 6×6 or Jigsaw) on top of `AbstractSudokuBoard`. | `ADR-0009` (Keyboard shortcut dispatch, Board Creator UX & TestFX coverage; + variant expansion ADR if added), update User Manual | Planned |
| **Phase 6** | Both | **Release & Grading Readiness:** Empty-folder standalone JAR verification, final Javadoc export & link, exported UML PNGs, completed Report PDF, GitHub deliverable verification, <= 10-min presentation video | Final `SCORING_CHECKLIST.md` audit, completed PDF report | Planned |

## Parallel Collaboration Rule (Armmy & Mai)
- **Phases 1–3 (`logic.*`)** and early **Phase 4 (`gui.*` mockups/styles)** can run in parallel because `gui.*` and `logic.*` communicate exclusively through documented interfaces (`GameSession` API, `GameStateListener`, `ThemeListener`, `AbstractSudokuBoard` read methods).
- Neither teammate edits the other's package directory without reviewing interface changes first.
