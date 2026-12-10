# ADR-0009: AppShell Controller, Keyboard Shortcuts, Autosave & Board Creator

- **Status:** Accepted
- **Date:** 2026-12-10
- **Authors:** Armmy & Mai

## Context
Phase 5 integrates all JavaFX screens with `GameSession`, `GameStateListener`, `FileGameStorage`, keyboard-first play, and custom Board Creator authoring while keeping every pure-logic mapping unit-testable in headless Gradle runs.

## Decision
1. **Centralized Navigation & Thread Marshaling (`gui.view.AppShell`):**
   - `AppShell` owns `GameSession`, `ThemeManager`, `SoundManager`, `FileGameStorage`, and routes between `HomeView`, `SudokuPlayView`, and `BoardCreatorView`.
   - `AppShell` implements `GameStateListener` and wraps UI callbacks in `Platform.runLater(...)` so background timer ticks never touch JavaFX nodes off the FX Application Thread.
2. **Testable Keyboard Dispatch (`gui.controller.KeyboardShortcutHandler`):**
   - Key mappings (`1–9`, Arrows/`WASD`, `N`, `Backspace`/`Delete`/`0`, `Ctrl+Z`, `Ctrl+Y`/`Ctrl+Shift+Z`, `H`/`Shift+H`, `Space`/`Esc`, `M`) are resolved by pure static `resolve(KeyCode, boolean, boolean)` into immutable `ShortcutAction` records, verified by JUnit 5 without requiring a live display.
3. **Automatic Persistence (`FileGameStorage`):**
   - `AppShell` configures autosave at `~/.sudoku-studio/autosave.sudoku`, automatically deleting the file on `WON`/`LOST` and revealing a **Continue Saved** button on `HomeView` whenever an in-progress snapshot exists.
4. **Board Creator & Help Guide (`BoardCreatorView`, `HowToPlayOverlay`):**
   - `BoardCreatorView` exposes `Standard 9×9` / `Diagonal 9×9` authoring, live `validateCreatorBoard()` feedback, `.sudoku` Import/Export, and one-click `playCreatorBoard(...)`.
   - `HowToPlayOverlay` documents variant rules and all keyboard shortcuts directly inside the app.

## Consequences
- Every Phase 4 and Phase 5 gameplay requirement from the project brainstorm, Miro board, Figma file, and scoring rubric is wired end-to-end and covered by automated JUnit tests.
