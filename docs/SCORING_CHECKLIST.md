# Scoring Checklist — Sudoku Studio (70 Points Total)

Tracked directly against [`docs/references/ProjectScoringSheet_2025.pdf`](references/ProjectScoringSheet_2025.pdf) (20% of final course grade).

## Summary Scorecard

| # | Criterion | Max Pts | Primary Owner | Phase Target | Status |
| --- | --- | :---: | --- | --- | --- |
| 1 | Working Program Demonstration | 10 | Both | Phase 5–6 | [ ] Planned |
| 2 | JUnit Tests & Rationale | 5 | Armmy | Phase 1–3 | [x] All `logic.*` classes covered |
| 3 | Completeness & Polish (App/Game: >10 components, styling, graphics + sound) | 5 | Mai | Phase 4–5 | [ ] Planned |
| 4 | Development Complexity / Difficulty | 5 | Both | Phase 1–5 | [~] Core engine & CLI ready |
| 5 | Inheritance + Valid Justification | 6 | Armmy | Phase 1–3 | [x] 3 hierarchies (`ADR-0005`–`0007`) |
| 6 | Interface + Valid Justification | 3 | Armmy & Mai | Phase 1–4 | [~] 6 logic interfaces ready (`ThemeListener` UI pending) |
| 7 | Polymorphism + Full Explanation | 6 | Armmy & Mai | Phase 1–4 | [~] Logic dispatch verified; UI pending |
| 8 | Reasonable Access Modifiers + Explanation | 2 | Both | Phase 1–5 | [x] Enforced via Checkstyle |
| 9 | Overall Design & Architecture Explanation | 5 | Both | Phase 0–6 | [~] `ARCHITECTURE.md` + `ADR-0001`–`0007` |
| 10 | Coding Style (Naming, Conventions, Checklist) | 3 | Both | Phase 0–6 | [x] Checkstyle active & clean |
| 6b | Exported JAR Runs from Brand-New Folder | 5 | Both | Phase 0, 6 | [~] JAR task configured |
| 7b | Report (Manual + Javadoc Link + Full UML) | 10 | Both | Phase 0–6 | [~] Template + Javadoc task |
| 8b | GitHub Submission (Code, JAR, Report, UML on time) | 5 | Both | Phase 6 | [~] Git repo initialized |
| 9b | Video Presentation (<= 10 min) | Penalty | Both | Phase 6 | [ ] Planned |
| **Total** | | **70** | | | |

---

## Detailed Verification Items

### 1. Working Program Demonstration (10 pts — 10 if 0 bugs, 8 if <=3 bugs, 5 if >3 bugs)
- [ ] Start new Standard (9×9) and Diagonal (9×9) games at Easy / Medium / Hard difficulty.
- [ ] Pen (value entry), Pencil Marks (Notes), Erase, Undo, Redo all work seamlessly.
- [ ] Mistake counter, elapsed timer + pause, and remaining digit counts update accurately.
- [ ] Step-by-step Hint system highlights target cells and explains the technique used.
- [ ] Board Creator lets user build/validate/play/export/import custom puzzles.
- [ ] Save/Load and Autosave restore exact board, notes, timer, and mistakes.
- [ ] Theme switcher (Light / Dark / Presets / Custom colors) applies live without glitching.

### 2. JUnit Testing (5 pts — Must cover EVERY logic class & explain rationale)
- [x] Every concrete class in `logic.board` has unit tests.
- [x] Every solver, hint strategy, and generator class in `logic.solver` has unit tests.
- [x] Every command and `CommandHistory` in `logic.command` has unit tests.
- [x] `GameSession`, `GameTimer`, and statistics in `logic.game` have unit tests.
- [x] Persistence serialization/round-trip and invalid-input error tests in `logic.persistence`.
- [x] `ThemeManager` and palette validation tests in `logic.theme`.
- [ ] Both teammates can explain why each test suite and edge case exists.

### 3. Completeness & Polish (5 pts)
- [ ] Complete menus (New Game, Variant & Difficulty Selector, Continue/Load, Board Creator, Theme Settings, How to Play).
- [ ] More than 10 distinct styled JavaFX components (Grid, MenuBar/Sidebar, Buttons, ToggleButtons, ComboBox, ColorPicker, Slider, Dialog/Alert, Labels, Progress/Timer indicators, etc.).
- [ ] CSS styling for Light, Dark, and Custom themes.
- [ ] Sound effects (`javafx.scene.media`) for input, invalid move, hint, undo, and win (loaded via `ClassLoader`), plus visual animations (selection/highlight/win transitions).

### 4. Development Difficulty (5 pts)
- [ ] Multi-variant Sudoku engine (`StandardSudokuBoard`, `DiagonalSudokuBoard`, extensible architecture).
- [ ] Unique-solution backtracking solver & puzzle generator with difficulty grading.
- [ ] Multi-strategy human Hint Engine (`NakedSingle`, `HiddenSingle`, `NakedPair`, fallback).
- [ ] Full Undo/Redo Command stack, Autosave/Load, Board Creator (Import/Export), and Theme Customization.

### 5–8. OOP Criteria (17 pts — **0 pts if missing or poorly explained!**)
- [ ] **Inheritance (6 pts):** Can clearly explain why `AbstractSudokuBoard` (variant constraint/peer geometry), `AbstractHintStrategy` (shared candidate utilities), and `AbstractCellCommand` (shared cell snapshot undo state) use inheritance instead of booleans/duplication.
- [ ] **Interface (3 pts):** Can clearly explain `SudokuSolver`, `HintStrategy`, `GameCommand`, `GameStateListener`, `ThemeListener`, `GameStorage`.
- [ ] **Polymorphism (6 pts):** Can trace runtime dynamic dispatch across board variants, hint pipeline, command stack, and UI listeners.
- [ ] **Access Modifiers (2 pts):** All fields `private`, subclass hooks `protected`, public APIs minimal and documented.

### 9–10. Overall Design & Coding Style (8 pts)
- [ ] Clean package layering (`logic.*` completely decoupled from `gui.*`).
- [ ] Zero Checkstyle errors (`./gradlew check`).
- [ ] Short, single-purpose methods (`< 20` lines target), no magic numbers, meaningful identifiers.

### 6b. Exported JAR Verification (5 pts — Pass/Fail)
- [ ] Build `build/libs/sudoku-studio-1-with-sources.jar` via `./gradlew build`.
- [ ] Copy JAR into a **brand-new empty folder** outside the repo.
- [ ] Launch using `java --module-path <javafx-lib> --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media -jar sudoku-studio-1-with-sources.jar`.
- [ ] Verify all images, CSS, audio, and preset resources load properly from inside the JAR (`ClassLoader`).

### 7b. Report, UML & Javadoc (10 pts — Must submit BEFORE presentation!)
- [ ] Complete User Manual (with screenshots) covering every feature.
- [ ] **Javadoc link placed directly after the User Manual** in the report (hosted e.g. via GitHub Pages or repo docs + exported HTML).
- [ ] Complete UML class diagrams (split cleanly into readable diagrams under `docs/uml/`).
- [ ] Submitted as PDF before the presentation deadline.

### 8b. GitHub Deliverables (5 pts — Must push on time!)
- [ ] Source code (`src/`, Gradle build files, Checkstyle config)
- [ ] Exported runnable JAR (`*-with-sources.jar`)
- [ ] Report PDF
- [ ] UML Diagram image(s) / `.puml`

### 9b. Presentation Video (Penalty Check)
- [ ] Total duration **<= 10:00 minutes** (overtime deducts proportionally; missing caps score at 20/70).
- [ ] Covers live demo, OOP & architecture explanation, JUnit rationale, and standalone JAR execution.
