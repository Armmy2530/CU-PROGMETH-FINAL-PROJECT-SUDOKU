# ADR-0002: Package Layout and Strict Logic/UI Boundary

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Both (Armmy & Mai)
- **Phase:** Phase 0

## Context
1. Project responsibilities are split cleanly between **Armmy (Logic)** and **Mai (UX/UI)** (`docs/references/ProgMeth.tldr`).
2. Rubric #2 (5 pts) requires **JUnit tests covering every logic class** plus a clear explanation of testing rationale. If `logic.*` classes instantiate JavaFX nodes or call `Platform.runLater`, headless unit testing becomes fragile or requires TestFX for pure game logic.
3. In-class labs (`Lab01`–`Lab06`) use shallow, readable package names (`application`, `logic.*`, `gui.*`) rather than deep reverse-DNS prefixes, keeping PlantUML diagrams clean.

## Decision
1. Organize source code into three shallow top-level packages matching CU ProgMeth conventions:
   - `application` — entry point `Main.java`
   - `logic.{board,solver,command,game,persistence,theme}` — owned by **Armmy**
   - `gui.{view,component,controller,audio}` — owned by **Mai**
2. Enforce a **strict zero-JavaFX boundary** inside `logic.*`:
   - No file under `src/main/java/logic/` may import `javafx.*` (including `javafx.scene.paint.Color` or `javafx.application.Platform`).
   - `logic.theme` represents theme palettes using pure Java color strings/tokens; `gui.*` converts them to JavaFX `Color`/CSS.
   - `logic.game` communicates state changes through pure Java listener interfaces (`GameStateListener`, `ThemeListener`); `gui.controller` handles `Platform.runLater` when needed.
3. Enforce this boundary automatically in CI/local checks via `architecture.ProjectSetupSmokeTest#testLogicPackageHasNoJavaFxDependencies`.

## Alternatives Considered
- **Deep package prefix (`th.ac.chula.cp.progmeth.sudokustudio.*`):** Rejected because long names clutter PlantUML diagrams and differ from `Lab01`–`Lab06`.
- **Single flat `logic` package without subpackages:** Rejected because Sudoku Studio spans boards, solvers, commands, session/timer, persistence, and themes — subpackages keep UML diagrams cleanly splittable and avoid giant mixed packages.

## Consequences
### Positive
- Armmy and Mai can work in parallel across `logic.*` and `gui.*` with minimal Git merge conflicts.
- 100% of domain, solver, command, persistence, and theme logic runs fast and headlessly under JUnit 5.
- Clean 1-to-1 mapping from subpackages to modular PlantUML diagrams (`docs/uml/`).

### Trade-offs / Risks
- Requires small adapter conversions at the `gui` boundary (e.g., hex color string -> `javafx.scene.paint.Color`, wrapping timer callbacks in `Platform.runLater`).

## Scoring Rubric Impact
- **JUnit Coverage (5 pts):** Guarantees every logic class can be cleanly unit-tested without GUI startup overhead.
- **Overall Design (5 pts) & UML (part of 10 pts):** Clean layering and modular package boundaries translate directly into clear architecture explanations and legible UML diagrams.
