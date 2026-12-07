# Architecture Decision Records (ADRs)

Every major architectural step in **Sudoku Studio** is documented with an ADR recording context, decision, alternatives, consequences, and alignment with [`ProjectScoringSheet_2025.pdf`](../references/ProjectScoringSheet_2025.pdf).

## ADR Index

| ID | Title | Status | Phase | Owners |
| --- | --- | --- | --- | --- |
| [0000](0000-template.md) | ADR Template | Reference | Phase 0 | Both |
| [0001](0001-toolchain-and-standalone-jar.md) | Toolchain, Dependencies, and Standalone JAR Packaging | Accepted | Phase 0 | Both |
| [0002](0002-package-layout-and-logic-ui-boundary.md) | Package Layout and Strict Logic/UI Boundary | Accepted | Phase 0 | Both |
| [0003](0003-multi-variant-oop-architecture.md) | Multi-Variant Sudoku & Secondary OOP Hierarchies | Accepted | Phase 0 | Armmy |
| [0004](0004-docs-uml-javadoc-and-style-governance.md) | Documentation, Per-Step ADR, UML, Javadoc & Style Governance | Accepted | Phase 0 | Both |
| [0005](0005-board-domain-and-constraint-groups.md) | Core Board Domain & Lazy Constraint Group Topology | Accepted | Phase 1 | Armmy |
| [0006](0006-solver-hint-pipeline-and-puzzle-generator.md) | Solver Pipeline, Hint Strategy Hierarchy & Unique Puzzle Generator | Accepted | Phase 2 | Armmy |
| [0007](0007-commands-session-timer-persistence-and-theme.md) | Commands, Session Lifecycle, Timer Threading, Persistence & Theme Model | Accepted | Phase 3 | Armmy |
| `0008` | JavaFX Presentation, Theme Engine & Audio Architecture | Planned | Phase 4 | Mai |
| `0009` | Input Shortcuts, Board Creator UX & UI Integration Testing | Planned | Phase 5 | Both |

## Authoring Rules
1. Create or update the phase's ADR **alongside** implementing each phase.
2. Never delete or rewrite historical decisions silently — supersede an earlier ADR and link to the replacement.
3. Always record **Scoring Rubric Impact** so grading justification is ready before the final report and presentation video.
