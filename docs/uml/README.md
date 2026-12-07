# UML Diagram Guide — Sudoku Studio

Rubric #7 & #8 require complete UML class diagrams in both the GitHub repository and the final PDF report, allowing large diagrams to be split cleanly across subsystems so all classes, fields, methods, and relationships remain legible.

## Diagram Splitting Strategy

| File | Scope | Phase Target |
| --- | --- | --- |
| `architecture-overview.puml` | High-level package architecture & layer dependencies | Phase 0 (Done) |
| `logic-board.puml` | `logic.board` (`AbstractSudokuBoard`, variants, `Cell`, enums) | Phase 1 (Done) |
| `logic-solver.puml` | `logic.solver` (`SudokuSolver`, `HintStrategy`, generator) | Phase 2 (Done) |
| `logic-game.puml` | `logic.command`, `logic.game`, `logic.persistence`, `logic.theme` | Phase 3 (Done) |
| `gui.puml` | `application` + `gui.*` (`view`, `component`, `controller`, `audio`) | Phase 4–5 |

## Generating Diagrams (CU ProgMeth Course Workflow)

Per the course setup tutorial (`Setup_Tutorial_v3_2026.pdf`), [`ProjectScoringSheet_2025.pdf`](../references/ProjectScoringSheet_2025.pdf), and in-class labs:

1. **In IntelliJ IDEA (Course Standard):**
   - Install **plantuml4idea** and **PlantUML Parser** plugins (plus `graphviz` on macOS/Linux).
   - Select the target package(s) -> Right-click -> **PlantUML Parser** -> check **constructors** and set **Java 17+** -> Generate `.puml`.
   - Clean up layout/grouping if needed, then right-click diagram -> **Save Diagram** as `.png` (or `.svg` for lossless report zooming).
2. **From CLI (Linux/macOS with PlantUML + Graphviz):**
   ```bash
   plantuml -tpng docs/uml/*.puml
   ```

> Remember to commit both the `.puml` sources and exported `.png` images before the final GitHub submission!
