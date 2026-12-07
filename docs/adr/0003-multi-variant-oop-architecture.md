# ADR-0003: Multi-Variant Sudoku & Secondary OOP Hierarchies

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Armmy
- **Phase:** Phase 0

## Context
1. Rubric OOP criteria total **17 points** (`Inheritance` 6, `Interface` 3, `Polymorphism` 6, `Access Modifiers` 2), and any rubric item receives **0 points** if its design justification is weak or looks forced.
2. As identified in `docs/references/ProgMeth.tldr`, a naive Sudoku app using a single `int[][]` board makes inheritance look artificial ("why not use a boolean flag?").
3. At the same time, the team prefers starting with **Standard (9×9)** and **Diagonal (9×9)** for the MVP while keeping the door open to add extra variants (such as Mini 6×6, Jigsaw, or Killer) later without breaking the architecture.

## Decision
1. **MVP Board Variants (`logic.board`):**
   - Implement `AbstractSudokuBoard` as the core abstract base class paired with `StandardSudokuBoard` (9×9) and `DiagonalSudokuBoard` (9×9) for the initial release.
   - Design `AbstractSudokuBoard` with **extensible geometry and constraint-topology hooks** (`getSize()`, `getBoxRows()`, `getBoxCols()`, `getPeerPositions(row, col)`, `isValidPlacement(row, col, value)`, `getVariantHighlightGroups()`) rather than hardcoding 9×9 assumptions into the solver or UI.
   - Revisit adding a 3rd structurally distinct variant (e.g., Mini 6×6 or Jigsaw) at the Phase 5 checkpoint once core gameplay, hints, and UI are complete.
2. **Reinforce OOP Naturally Across Subsystems (Not Just Board):**
   - **Inheritance Hierarchy #1 (`logic.board`):** `AbstractSudokuBoard` -> `StandardSudokuBoard`, `DiagonalSudokuBoard` (shared grid/clue state & invariant template vs variant-specific peer/constraint topology).
   - **Inheritance Hierarchy #2 (`logic.solver`):** `AbstractHintStrategy` -> `NakedSingleStrategy`, `HiddenSingleStrategy`, `NakedPairStrategy` (shared candidate calculation & peer-scanning helpers vs distinct deduction algorithms).
   - **Inheritance Hierarchy #3 (`logic.command`):** `AbstractCellCommand` -> `SetValueCommand`, `ToggleNoteCommand`, `EraseCellCommand` (shared cell coordinate + undo snapshot restoration vs distinct mutations).
   - **Interfaces:** `SudokuSolver`, `HintStrategy`, `GameCommand`, `GameStateListener`, `ThemeListener`, `GameStorage`.
   - **Polymorphism:** `GameSession`, `HintEngine`, `CommandHistory`, `ThemeManager`, and `BoardGridPane` operate on base/interface abstractions so variant rules, hint strategies, reversible commands, and UI observers dispatch dynamically.
   - **Access Modifiers:** `private` fields everywhere (enforced by Checkstyle `VisibilityModifier`), `protected` template helpers in abstract bases, minimal `public` APIs.
3. **Complexity Target (5/5 Difficulty):** Achieve high technical depth through the unique-solution puzzle generator, multi-strategy human-technique hint engine (explaining *why* a move is deduced), undo/redo command stack, custom board creator with import/export, autosave/save-load, and live custom theme studio.

## Alternatives Considered
- **Build 4 variants (Standard, Diagonal, Killer, Samurai) up front:** Higher risk of incomplete polish or buggy generators within the semester timeline.
- **Single concrete `SudokuBoard` with `boolean isDiagonal`:** Rejected because it forfeits natural Inheritance/Polymorphism justification on the domain model (0-pt rubric risk).

## Consequences
### Positive
- Focused, realistic MVP scope (**Standard + Diagonal**) that guarantees polished UX and bug-free execution.
- Clean extensibility: adding Mini 6×6 or Jigsaw later only requires adding a new `AbstractSudokuBoard` subclass without rewriting solver, command, or UI layers.
- Multiple cohesive inheritance and interface hierarchies make the 17-pt OOP defense airtight.

### Trade-offs / Risks
- Having only 2 variants at MVP (`Standard` + `Diagonal`) requires disciplined OOP defense during Q&A — explicitly showing how `AbstractSudokuBoard`'s peer topology (`getPeerPositions`), `AbstractHintStrategy`, and `AbstractCellCommand` all eliminate real duplication and support open extension.

## Scoring Rubric Impact
- **Inheritance (6 pts), Interface (3 pts), Polymorphism (6 pts), Access Modifiers (2 pts):** Full 17/17 coverage backed by three cohesive hierarchies and six domain/observer interfaces.
- **Difficulty (5 pts) & Demo (10 pts):** Balances ambitious features (hint engine, generator, board creator, themes, undo/redo) with achievable bug-free completion.
