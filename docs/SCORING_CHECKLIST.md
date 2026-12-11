# Scoring Checklist — Sudoku Studio (70 Points Total)

Tracked directly against [`docs/references/ProjectScoringSheet_2025.pdf`](references/ProjectScoringSheet_2025.pdf) (20% of final course grade).

## Summary Scorecard

| # | Criterion | Max Pts | Primary Owner | Phase Target | Status |
| --- | --- | :---: | --- | --- | --- |
| 1 | Working Program Demonstration | 10 | Both | Phase 5–6 | [x] Interactive Home/Play/Creator/Overlays verified |
| 2 | JUnit Tests & Rationale | 5 | Armmy | Phase 1–5 | [x] All `logic.*` + GUI/controller tests passing |
| 3 | Completeness & Polish (App/Game: >10 components, styling, graphics + sound) | 5 | Mai & Armmy | Phase 4–5 | [x] Light/Dark/CP/Custom + animations + ClassLoader audio |
| 4 | Development Complexity / Difficulty | 5 | Both | Phase 1–5 | [x] Multi-variant, solver, hints, creator, themes, autosave |
| 5 | Inheritance + Valid Justification | 6 | Armmy | Phase 1–3 | [x] 3 hierarchies (`ADR-0005`–`0007`) |
| 6 | Interface + Valid Justification | 3 | Armmy & Mai | Phase 1–5 | [x] 6 interfaces implemented across `logic.*` & `gui.*` |
| 7 | Polymorphism + Full Explanation | 6 | Armmy & Mai | Phase 1–5 | [x] Dynamic dispatch across board, hints, commands, UI |
| 8 | Reasonable Access Modifiers + Explanation | 2 | Both | Phase 1–5 | [x] Enforced via Checkstyle |
| 9 | Overall Design & Architecture Explanation | 5 | Both | Phase 0–6 | [x] `ARCHITECTURE.md` + `ADR-0001`–`0009` + 5 UML `.puml` |
| 10 | Coding Style (Naming, Conventions, Checklist) | 3 | Both | Phase 0–6 | [x] Checkstyle & Javadoc 0 errors/warnings |
| 6b | Exported JAR Runs from Brand-New Folder | 5 | Both | Phase 0, 6 | [x] Verified `sudoku-studio-1-with-sources.jar` in empty folder |
| 7b | Report (Manual + Javadoc Link + Full UML) | 10 | Both | Phase 6 | [x] `docs/REPORT.md` + `docs/report/CP_Sudoku_Studio_Report.pdf` + GitHub Pages Javadoc + UML PNGs |
| 8b | GitHub Submission (Code, JAR, Report, UML on time) | 5 | Both | Phase 6 | [x] Code, CI/CD Releases JARs, Report PDF & IntelliJ UML PNGs |
| 9b | Video Presentation (<= 10 min) | Penalty | Both | Phase 6 | [ ] Record <= 10-minute presentation |
| **Total** | | **70** | | | |

---

## Detailed Verification Items

### 1. Working Program Demonstration (10 pts — 10 if 0 bugs, 8 if <=3 bugs, 5 if >3 bugs)
- [x] Start new Standard (9×9) and Diagonal (9×9) games at Easy / Medium / Hard difficulty (async background generation).
- [x] Pen (value entry), Pencil Marks (Notes), Immediate Erase, Undo, Redo all work seamlessly.
- [x] Mistake counter, elapsed timer + Pause menu (Resume / Restart / Home), and visible remaining digit counts update accurately.
- [x] Step-by-step Hint system highlights target cells, explains the technique used, and provides one-click **Apply Hint**.
- [x] Board Creator lets user build (mouse or keyboard), pick difficulty, validate, play, export, and import custom puzzles.
- [x] Save/Load and Autosave restore exact board, notes, timer, and mistakes via **Continue Saved**.
- [x] Theme switcher (Light / Dark / CP Chula / Custom colors & images) applies live and persists across restarts.

### 2. JUnit Testing (5 pts — Must cover EVERY logic class & explain rationale)
- [x] Every concrete class in `logic.board` has unit tests.
- [x] Every solver, hint strategy, and generator class in `logic.solver` has unit tests.
- [x] Every command and `CommandHistory` in `logic.command` has unit tests.
- [x] `GameSession`, `GameTimer`, and statistics in `logic.game` have unit tests.
- [x] Persistence serialization/round-trip and invalid-input error tests in `logic.persistence`.
- [x] `ThemeManager`, `ThemePalette`, `ThemeAppearanceState`, and `ThemePreferencesStore` tests.
- [x] `UnitCompletionTracker`, `SoundManager`, `KeyboardShortcutHandler`, and `AutosaveWorkflow` tests.
- [ ] Both teammates rehearse explaining why each test suite and edge case exists.

### 3. Completeness & Polish (5 pts)
- [x] Complete menus (Home, Variant & Difficulty Selector, Continue Saved, Board Creator, Theme Mode Studio, How to Play & Shortcuts, Paused / Finish! / Lose overlays).
- [x] More than 10 distinct styled JavaFX components (`BoardGridPane`, `CellPane`, `BoardPresentationPane`, `NumberPadPane`, `ToolbarPane`, `StatusBarPane`, `HintBannerPane`, `ThemePopupPane`, `GameOverlayPane`, `BoardCelebrationOverlay`, `HowToPlayOverlay`, `ColorPicker`, `FileChooser`).
- [x] Full styling for Light, Dark, CP Chula, and Custom themes.
- [x] Sound effects (`javafx.scene.media.AudioClip`) for click, pencil, erase, mistake, hint, unit complete, win, and lose (loaded via `ClassLoader`), plus visual wave/sparkle/overlay animations.

### 4. Development Difficulty (5 pts)
- [x] Multi-variant Sudoku engine (`StandardSudokuBoard`, `DiagonalSudokuBoard`, extensible architecture).
- [x] Unique-solution backtracking solver & puzzle generator with difficulty grading.
- [x] Multi-strategy human Hint Engine (`NakedSingle`, `HiddenSingle`, `NakedPair`, `PointingPair`, `SolverFallback`).
- [x] Full Undo/Redo Command stack, Autosave/Load, Board Creator (Import/Export), and Theme Studio.

### 5–8. OOP Criteria (17 pts — **0 pts if missing or poorly explained!**)
- [x] **Inheritance (6 pts):** `AbstractSudokuBoard` (variant constraint/peer geometry), `AbstractHintStrategy` (shared candidate utilities), `AbstractCellCommand` (shared cell snapshot undo state).
- [x] **Interface (3 pts):** `SudokuSolver`, `HintStrategy`, `GameCommand`, `GameStateListener`, `ThemeListener`, `GameStorage`.
- [x] **Polymorphism (6 pts):** Runtime dynamic dispatch across board variants, hint pipeline, command stack, unit completion tracker, and UI listeners.
- [x] **Access Modifiers (2 pts):** All fields `private`, subclass hooks `protected`, public APIs minimal and documented.

### 9–10. Overall Design & Coding Style (8 pts)
- [x] Clean package layering (`logic.*` completely decoupled from `gui.*`, enforced by `ProjectSetupSmokeTest`).
- [x] Zero Checkstyle errors (`./gradlew check`) and zero Javadoc warnings (`./gradlew javadoc`).
- [x] Clean single-purpose methods, meaningful identifiers, and complete Javadoc comments.

### 6b. Exported JAR Verification (5 pts — Pass/Fail)
- [x] Built `build/libs/sudoku-studio-1-with-sources.jar` via `./gradlew build`.
- [x] Copied JAR into a **brand-new empty folder** outside the repo and verified launch with JavaFX 25.0.4 (`--module-path` before `-jar`).
- [x] Verified all bundled fonts, PNG images, and WAV audio load cleanly via `ClassLoader`.

### 7b. Report, UML & Javadoc (10 pts — Must submit BEFORE presentation!)
- [x] Complete User Manual (with screenshots) covering every feature (`docs/REPORT.md`).
- [x] **Javadoc link placed directly after the User Manual** in the report (`https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/`).
- [x] Exported IntelliJ UML diagrams (`docs/uml/*.png`) embedded in report.
- [x] Compiled A4 Report PDF (`docs/report/CP_Sudoku_Studio_Report.pdf`) via `md-typ-pdf` (fill in Student IDs before final submission).

### 8b. GitHub Deliverables (5 pts — Must push on time!)
- [x] Merged feature PRs into `main` and published runnable OS JARs + `with-sources.jar` on GitHub Releases (`v1.0.0`).
- [x] Committed Report Markdown/PDF and rendered IntelliJ UML PNGs.

### 9b. Presentation Video (Penalty Check)
- [ ] Total duration **<= 10:00 minutes** (overtime deducts proportionally; missing caps score at 20/70).
- [ ] Covers live demo, OOP & architecture explanation, JUnit rationale, and standalone JAR execution.
