# ADR-0006: Solver Pipeline, Hint Strategy Hierarchy & Unique Puzzle Generator

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Armmy
- **Phase:** Phase 2

## Context
1. A raw backtracking solver alone cannot explain *why* a move is valid to a player, whereas pure human heuristics cannot guarantee solving every valid custom puzzle or proving uniqueness in `PuzzleGenerator`.
2. Hint techniques differ between direct digit placements (`SET_VALUE`) and candidate eliminations (`ELIMINATE_CANDIDATES`), yet share candidate-map construction and constraint-group scanning boilerplate.
3. `PuzzleGenerator` must produce uniquely solvable puzzles quickly for both `StandardSudokuBoard` and `DiagonalSudokuBoard` across `EASY`–`EVIL` difficulties.

## Decision
1. Separate exact solving from human hints via two interfaces:
   - `SudokuSolver` -> `BacktrackingSolver` using **Minimum Remaining Values (MRV)** with peer-degree tie-breaking (`solve`, `solveRandomized`, `findSolution`, `countSolutions` with early exit, `isSolvable`, `hasUniqueSolution`). Failed `solve()` calls never corrupt the caller's board.
   - `HintStrategy` -> `AbstractHintStrategy` -> ordered concrete strategies:
     1. `NakedSingleStrategy` (Rank 1, placement)
     2. `HiddenSingleStrategy` (Rank 2, placement — scans every `ConstraintGroup` including diagonals)
     3. `NakedPairStrategy` (Rank 3, elimination)
     4. `PointingPairStrategy` (Rank 4, elimination across box-to-line/diagonal intersections)
     5. `SolverFallbackStrategy` (Rank 5, placement via `SudokuSolver`)
2. Coordinate strategies through `HintEngine` (`findHint`, `findPlacementHint` chaining eliminations internally on a working candidate map, and `traceSolutionHints` for step-by-step inspection).
3. Implement `PuzzleGenerator` using randomized MRV grid generation followed by shuffled clue removal guarded by `BacktrackingSolver#hasUniqueSolution`, returning an immutable `GeneratedPuzzle` with defensive board copies and `maxStrategyRankUsed`.
4. Add a pure-terminal `application.SudokuCli` runner (`./gradlew runCli`) supporting `--preset`, `--demo`, `--puzzle`, and an interactive REPL so hints and strategies can be tested directly without JavaFX.

## Alternatives Considered
- **Single monolithic `HintSolver` with `if/else` flags:** Rejected because it duplicates group scanning and misses Interface/Polymorphism marks.
- **Uniqueness checking without MRV:** Rejected because naive row-major backtracking is noticeably slower on sparse `HARD`/`EVIL` grids.

## Consequences
### Positive
- Every hint returns rich `HintStep` metadata (`targetPosition`, `relatedPositions`, `eliminations`, `explanation`, `toDetailedString()`) ready for both terminal CLI testing and Phase 4 UI highlights.
- Zero `javafx.*` dependencies allow fast, deterministic JUnit 5 verification of every strategy and seeded puzzle generation.

### Trade-offs / Risks
- Very sparse `EVIL` puzzles may require Rank 5 fallback hints if intermediate techniques (e.g., X-Wing) are not yet added; `HintEngine` accepts additional `HintStrategy` subclasses seamlessly without code edits.

## Scoring Rubric Impact
- **Development Difficulty (5 pts):** Unique-solution multi-variant generator + multi-strategy explanatory hint engine.
- **OOP (17 pts):** `SudokuSolver`, `HintStrategy`, `AbstractHintStrategy`, and polymorphic `HintEngine` dispatch.
- **JUnit (5 pts):** Dedicated unit tests for `BacktrackingSolver`, every `HintStrategy`, `HintEngine`, and `PuzzleGenerator`.
