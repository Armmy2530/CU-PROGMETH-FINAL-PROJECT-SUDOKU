# Sudoku Studio — Final Project Report Template

> **Rubric #7 Reminder:** The final PDF report MUST be submitted **before** the presentation (late submission = 0 pts for Report).
> Follow the exact section ordering below: **User Manual -> Javadoc Link -> UML & Architecture**.

---

## 1. Project Information
- **Project Name:** Sudoku Studio (`sudoku-studio`)
- **Course:** 2110215 Programming Methodology I
- **Team Members:**
  - **Armmy** (`<Student ID>`) — Domain Logic, Variants, Solvers/Hints, Commands, Persistence, JUnit Suite
  - **Mai** (`<Student ID>`) — JavaFX UI, Custom Components, CSS Themes, Audio, User Experience
- **Repository URL:** `<GitHub URL>`

---

## 2. User Manual (How to Use Sudoku Studio)
*(Include screenshots for every screen and feature — missing coverage deducts 1 pt per item)*

### 2.1 Launching the Application
- Running via standalone exported JAR from a clean folder (`java --module-path ... --add-modules ... -jar sudoku-studio-1-with-sources.jar`).

### 2.2 Main Menu & Variant / Difficulty Selection
- Selecting **Standard (9×9)** vs **Diagonal (9×9)**
- Selecting Difficulty (**Easy / Medium / Hard**)

### 2.3 Gameplay Controls
- Cell selection & highlight behavior (row, column, box, diagonal, matching digits)
- **Pen Mode** vs **Notes (Pencil Marks) Mode** vs **Erase**
- **Undo / Redo**
- **Hint System** (reading technique explanations and target highlights)
- **Mistake Counter** & **Timer / Pause**
- **Keyboard Shortcuts** reference table

### 2.4 Board Creator & Import / Export
- Creating custom puzzles, validating solvability/uniqueness, importing and exporting puzzle files

### 2.5 Themes & Audio
- Switching Light / Dark / Preset / Custom themes
- Toggling sound effects

### 2.6 Save / Load & Autosave
- Resuming interrupted games and managing saved sessions

---

## 3. Code Documentation (Javadoc Link)
*(Rubric requirement: place the Javadoc link right after the User Manual)*

- **Online Javadoc URL:** `<GitHub Pages / Hosted Javadoc URL>`
- **Local Generated Path:** `build/docs/javadoc/index.html` (generated via `./gradlew javadoc`)

---

## 4. Overall Architecture & OOP Design Rationale

### 4.1 Package Architecture
*(Include `docs/uml/architecture-overview.png` and explain strict `logic.*` vs `gui.*` separation)*

### 4.2 Inheritance (6 pts)
- `AbstractSudokuBoard` -> `StandardSudokuBoard`, `DiagonalSudokuBoard`
- `AbstractHintStrategy` -> `NakedSingleStrategy`, `HiddenSingleStrategy`, `NakedPairStrategy`
- `AbstractCellCommand` -> `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand`
- Explain *why* inheritance fits each hierarchy (shared invariant enforcement & peer geometry vs distinct constraint rules/algorithms).

### 4.3 Interfaces (3 pts)
- `SudokuSolver`, `HintStrategy`, `GameCommand`, `GameStateListener`, `ThemeListener`, `GameStorage`

### 4.4 Polymorphism (6 pts)
- Concrete code paths demonstrating runtime polymorphism across board variants, hint pipeline, command undo/redo stack, and observer callbacks.

### 4.5 Access Modifiers (2 pts)
- Encapsulation table (`private` fields + invariant-checked getters/setters, `protected` subclass template hooks, `public` service contracts).

---

## 5. UML Class Diagrams
*(Split cleanly by subsystem so every class and relationship is readable)*

- **5.1 Package Overview:** `docs/uml/architecture-overview.png`
- **5.2 Core Board & Variants (`logic.board`):** `docs/uml/logic-board.png`
- **5.3 Solvers, Hints & Generator (`logic.solver`):** `docs/uml/logic-solver.png`
- **5.4 Commands, Game Session, Persistence & Theme (`logic.*`):** `docs/uml/logic-game.png`
- **5.5 Presentation & Audio (`application`, `gui.*`):** `docs/uml/gui.png`

---

## 6. JUnit Testing Strategy & Rationale (5 pts)
*(Document test coverage for every logic class and explain why each test suite matters)*

- Table mapping every class in `logic.*` -> corresponding `*Test.java` class -> key edge cases verified.
