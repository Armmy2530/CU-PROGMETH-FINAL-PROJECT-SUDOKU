# ADR-0001: Toolchain, Dependencies, and Standalone JAR Packaging

- **Status:** Accepted
- **Date:** 2026-12-07
- **Owners:** Both (Armmy & Mai)
- **Phase:** Phase 0

## Context
1. All CU 2110215 in-class labs (`Lab01`–`Lab06`) standardize on **JDK 25**, **Gradle 9.6.0 (Kotlin DSL)**, **JavaFX 25.0.4**, **JUnit 5 (`5.10.0`)**, and **TestFX (`4.0.17`)**.
2. Rubric #6 (5 pts) requires exporting an executable `.jar` file and launching it inside a **brand-new empty folder** during evaluation (`Setup_Tutorial_v3_2026.pdf` and `L05_GUI_Gradle.pdf`).
3. Bundling external third-party runtime libraries (e.g., Gson, Jackson, Apache Commons) creates fat-JAR module conflicts or missing classpath dependencies when running outside Gradle.
4. `L05_GUI_Gradle.pdf` demonstrates that loading assets via `file:res/...` fails once packaged inside a JAR; resources must resolve through `ClassLoader`.

## Decision
1. Adopt the exact course-standard toolchain in `build.gradle.kts`:
   - **Java 25** toolchain (`JavaLanguageVersion.of(25)`), **Gradle 9.6.0** wrapper (`gradlew` / `gradlew.bat`), **JavaFX 25.0.4** (`org.openjfx.javafxplugin` `0.1.0`), **JUnit 5** + **TestFX 4.0.17** (test-only).
2. Permit **zero third-party `implementation` dependencies** — use pure JDK 25 + JavaFX 25.0.4 only (including standard-library serialization/text formats for saves and themes).
3. Configure `tasks.jar` to package compiled `.class` files, `src/main/resources/**`, `src/main/java/**` sources, and `Main-Class: application.Main` into `sudoku-studio-1-with-sources.jar` (matching `Lab06`).
4. Enforce `ClassLoader`-based resource loading (`ClassLoader.getSystemResource(...)` / `Class#getResourceAsStream(...)`) for all files in `src/main/resources/`.
5. Document and verify standalone JAR execution with `--module-path` and `--add-modules` placed **before** `-jar`:
   ```bash
   java --module-path "/path/to/javafx-sdk-25.0.4/lib" \
        --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
        -jar sudoku-studio-1-with-sources.jar
   ```

## Alternatives Considered
- **Fat/Shadow JAR bundling JavaFX natives + third-party JSON libs:** Rejected because `Setup_Tutorial_v3_2026.pdf` explicitly uses `--module-path` external JavaFX SDK and warns against non-standard JAR packaging; fat JARs also add OS-specific native binary bloat.
- **Maven instead of Gradle:** Rejected because every CU 2110215 lab and grading environment uses Gradle Kotlin DSL.

## Consequences
### Positive
- Seamless compatibility with grader machines and IntelliJ IDEA imports.
- Guaranteed zero missing-dependency crashes when running the exported JAR from an empty directory.
- Sources are bundled inside `*-with-sources.jar` automatically per course expectation.

### Trade-offs / Risks
- Persistence and theme serialization must be written cleanly using pure Java (documented in `ADR-0007` when implemented).
- Everyone running the JAR outside Gradle must pass `--module-path` and `--add-modules` before `-jar`.

## Scoring Rubric Impact
- **Runnable Exported JAR (5 pts):** Directly prevents empty-folder JAR failures and broken resource paths.
- **GitHub Deliverables (5 pts):** Standard Gradle wrapper ensures anyone cloning the repo can build and run immediately.
