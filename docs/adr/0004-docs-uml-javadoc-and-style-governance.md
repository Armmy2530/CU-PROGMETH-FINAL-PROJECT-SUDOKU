# ADR-0004: Documentation, Per-Step ADR, UML, Javadoc & Style Governance

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Both (Armmy & Mai)
- **Phase:** Phase 0

## Context
1. Rubric items #7 (10 pts), #8 (5 pts), #9 (5 pts), and #10 (3 pts) allocate **23 out of 70 points** to Report quality, Javadoc, UML diagrams, overall design explanation, and coding style.
2. Late submission of the Report or missing GitHub deliverables results in **0 points** for those items.
3. Leaving UML diagrams, Javadoc, and coding style fixes until the night before submission causes broken doclint builds, unreadable giant monolithic UML diagrams, and painful style cleanups.

## Decision
1. **Per-Step ADR & Docs Discipline:** Every implementation phase (`ROADMAP.md`) updates `docs/SCORING_CHECKLIST.md`, adds/updates its subsystem `.puml` diagram under `docs/uml/`, and records an ADR in `docs/adr/`.
2. **Modular PlantUML Diagrams (`docs/uml/`):** Split UML diagrams by subsystem (`architecture-overview`, `logic-board`, `logic-solver`, `logic-game`, `gui`) so all class members and relationships stay crisp and readable in the final PDF report (permitted by Rubric #7).
3. **Javadoc Baked Into Build (`./gradlew javadoc`):** Configure UTF-8 + `-Xdoclint:all` in `build.gradle.kts` from Phase 0 so missing `@param`/`@return`/malformed HTML is caught incrementally, ensuring the Javadoc HTML link placed right after the User Manual in the final report is always ready.
4. **Automated Checkstyle (`config/checkstyle/checkstyle.xml`):** Enforce core rules from `L01_2_Coding_Style.pdf` (Naming Conventions, Modifiers, Blocks, Whitespace, Coding Problems, `VisibilityModifier`) during `./gradlew check` while keeping remaining semantic checks (method length `< 20` lines, no magic numbers) in `docs/CODING_STYLE.md`.
5. **Pre-Structured Report Template (`docs/report/REPORT_TEMPLATE.md`):** Lock the exact rubric-compliant ordering (**User Manual -> Javadoc Link -> Architecture/OOP -> Split UML -> JUnit Rationale**) from Day 1.

## Alternatives Considered
- **Ad-hoc docs/UML written only at the end of the project:** Rejected because it increases late-submission risk and degrades UML/Javadoc quality.
- **Full Google Checkstyle ruleset:** Rejected because `L01_2_Coding_Style.pdf` slide 24 explicitly warns that default Google/Sun rulesets are overly noisy and recommends configuring a focused CU ProgMeth ruleset instead.

## Consequences
### Positive
- Zero end-of-semester scramble for Javadoc, UML, or style compliance.
- Continuous rubric tracking prevents accidental missed points (such as Javadoc placement or missing JAR tests).

### Trade-offs / Risks
- Slightly more discipline per PR (must pass `./gradlew check` and `./gradlew javadoc` before merging).

## Scoring Rubric Impact
- **Coding Style (3 pts):** Automated Checkstyle + documented review rules.
- **Report, UML & Javadoc (10 pts) & GitHub Deliverables (5 pts):** Continuous readiness eliminates deadline panic and missing-artifact deductions.
