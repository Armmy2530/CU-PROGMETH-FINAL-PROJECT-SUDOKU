# ADR-0005: Core Board Domain & Lazy Constraint Group Topology

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Armmy
- **Phase:** Phase 1

## Context
1. `StandardSudokuBoard` (27 row/col/box uniqueness groups) and `DiagonalSudokuBoard` (29 groups adding Main Diagonal and Anti-Diagonal) share grid storage, clue locking, candidate computation, and conflict reporting while differing in constraint topology.
2. Calling an abstract method such as `buildConstraintGroups()` from `AbstractSudokuBoard`'s constructor risks reading uninitialized subclass fields when future variants (e.g., Mini 6x6 or Jigsaw) store region definitions in subclass fields.
3. All instance fields must remain `private` per CU `L01_2_Coding_Style.pdf` and Checkstyle (`VisibilityModifier`).

## Decision
1. Model uniqueness units explicitly via immutable `ConstraintGroup` + `ConstraintGroupType` (`ROW`, `COLUMN`, `BOX`, `DIAGONAL`, `CUSTOM`) instead of hardcoding row/column/box/diagonal loops everywhere.
2. Keep all fields on `AbstractSudokuBoard` and `Cell` strictly `private`; expose shared template helpers (`buildStandardRowColBoxGroups()`, `copyCellsFrom()`) and abstract hooks (`getVariantType()`, `copy()`, `buildConstraintGroups()`, `getHighlightGroups()`) via `protected` or `public` methods.
3. Lazily initialize `constraintGroups`, `groupsByPosition`, and `peersByPosition` via `ensureConstraintsInitialized()` on first read instead of calling `buildConstraintGroups()` during construction.
4. Encapsulate `Cell` invariants (`EMPTY_VALUE = 0`, `isFixed` protection in `setValue`, sorted `TreeSet<Integer>` notes, copy constructor).

## Alternatives Considered
- **Boolean flag `diagonalEnabled` on a single concrete `Board` class:** Rejected per `ADR-0003` because it weakens Inheritance/Polymorphism justification and mixes variant-specific geometry checks (`isOnMainDiagonal`, `getHighlightGroups`) into Standard Sudoku.
- **Eagerly calling `buildConstraintGroups()` inside `AbstractSudokuBoard` constructor:** Rejected because subclass-owned state wouldn't yet be initialized at super-constructor time.

## Consequences
### Positive
- Solvers and hint strategies work automatically on **both** `StandardSudokuBoard` and `DiagonalSudokuBoard` (e.g., `HiddenSingleStrategy` automatically detects diagonal Hidden Singles without any `instanceof DiagonalSudokuBoard` branch!).
- UI and Board Creator can query `getHighlightGroups()` and `getAllConflictingPositions()` uniformly across variants.

### Trade-offs / Risks
- Constraint index maps occupy a small amount of heap per board instance; mitigated by keeping `ConstraintGroup` immutable and reusing `BoardPosition` keys.

## Scoring Rubric Impact
- **Inheritance (6 pts) & Polymorphism (6 pts):** Concrete subclass differences live cleanly in `buildConstraintGroups()`, `getHighlightGroups()`, `getVariantType()`, and `copy()`.
- **Access Modifiers (2 pts):** All fields `private`; `Cell#setValue` guards clue immutability.
- **JUnit (5 pts):** Dedicated suites verify `BoardPosition`, `Cell`, `StandardSudokuBoard`, `DiagonalSudokuBoard`, `ConstraintGroup`, `VariantType`, and `Difficulty`.
