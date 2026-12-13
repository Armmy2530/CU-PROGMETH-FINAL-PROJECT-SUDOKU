# Sudoku Studio

**2110215 Programming Methodology I — Final Project (Chulalongkorn University)**

Sudoku Studio is a desktop Multi-Variant Sudoku Platform built with Java 25 and JavaFX 25.0.4, featuring Standard 9×9 and Diagonal 9×9 variants, a multi-strategy step-by-step Hint Engine, Undo/Redo, Autosave, Board Creator, Light/Dark/CP Chula/Custom themes, animations, and bundled audio.

## Project Links & Deliverables

- **Final Project Report (PDF):** [CP_Sudoku_Studio_Report.pdf](docs/report/CP_Sudoku_Studio_Report.pdf)
- **Final Project Report (Markdown):** [docs/REPORT.md](docs/REPORT.md)
- **Online Javadoc (GitHub Pages):** [https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/](https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/)
- **Runnable JAR Releases (Linux / Windows / macOS):** [GitHub Releases](https://github.com/Armmy2530/CU-PROGMETH-FINAL-PROJECT-SUDOKU/releases)
- **UML Class Diagrams:** [docs/uml/](docs/uml/)

## Tech Stack

- **JDK:** 25 (OpenJDK / Eclipse Temurin 25)
- **Build Tool:** Gradle `9.6.0` (Kotlin DSL + included wrapper `./gradlew`)
- **UI Framework:** JavaFX `25.0.4` (`controls`, `fxml`, `graphics`, `media`, `web`, `swing`)
- **Testing:** JUnit 5 (`5.10.0`), TestFX (`4.0.17`), Hamcrest (`2.2`)
- **Style Verification:** Checkstyle (`10.21.4`) configured to CU ProgMeth coding standards
- **Runtime Dependencies:** Pure JDK 25 + JavaFX 25.0.4 only (zero third-party runtime JARs)

## Common Commands

```bash
# Run the JavaFX application via Gradle
./gradlew run

# Run Checkstyle + JUnit tests
./gradlew check

# Run JUnit tests only
./gradlew test

# Full build + export JAR (with compiled classes, resources, and Java sources)
./gradlew build

# Generate HTML Javadoc into build/docs/javadoc/
./gradlew javadoc
```

## Testing the Hint System via Terminal (`runCli`)

You can exercise the board variants, puzzle generator, `HintEngine` explanations, undo/redo, and save/load directly from your terminal using `application.SudokuCli` without opening JavaFX:

### One-Shot Commands
```bash
# Test curated puzzles that trigger each specific hint strategy
./gradlew runCli -q --console=plain --args="--preset naked-single"
./gradlew runCli -q --console=plain --args="--preset hidden-single"
./gradlew runCli -q --console=plain --args="--preset naked-pair"
./gradlew runCli -q --console=plain --args="--preset pointing-pair"
./gradlew runCli -q --console=plain --args="--preset diagonal-hidden"

# Generate a fresh Standard or Diagonal puzzle and trace N sequential hints
./gradlew runCli -q --console=plain --args="--demo standard easy 5"
./gradlew runCli -q --console=plain --args="--demo diagonal medium 5"

# Inspect hints on any custom 81-character puzzle string (0 or . for empty cells)
./gradlew runCli -q --console=plain --args="--puzzle 530070000600195000098000060800060003400803001700020006060000280000419005000080079 --variant standard --steps 5"
```

### Interactive REPL Mode
```bash
./gradlew runCli -q --console=plain
```
Inside the `sudoku>` prompt you can run:
- `new <standard|diagonal> <easy|medium|hard>` — generate a new puzzle
- `preset <naked-single|hidden-single|naked-pair|pointing-pair|diagonal-hidden>` — load a strategy showcase board
- `loadstr <standard|diagonal> <81-char-string>` — load a custom 81-char puzzle
- `show` — print the coordinate-labeled board and session counters
- `candidates <row> <col>` — inspect legal candidates and pencil notes (1-based `1-9`)
- `hint` — compute and explain the next hint without modifying the board
- `apply` — apply the next hint reversibly (undoable via `undo`)
- `trace [steps]` — trace sequential deductions without modifying the live board
- `set <row> <col> <digit>` / `note <row> <col> <digit>` / `erase <row> <col>`
- `undo` / `redo` / `solve` / `save <path>` / `load <path>` / `help` / `quit`

## Standalone Executable JAR Test (Required by Rubric #6)

To verify that the exported JAR works from a brand-new empty directory without Gradle or an IDE:

1. Build the JAR: `./gradlew build`
2. Copy `build/libs/sudoku-studio-1-with-sources.jar` into a new empty folder.
3. Run with `--module-path` and `--add-modules` placed **before** `-jar`:

```bash
java --module-path "/path/to/javafx-sdk-25.0.4/lib" \
     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.media \
     -jar sudoku-studio-1-with-sources.jar
```

> **Resource rule:** Every CSS, audio, image, puzzle, and theme file inside `src/main/resources/` must be loaded via `ClassLoader` (`getResource` / `getResourceAsStream`), never via relative filesystem paths (`file:res/...`), so assets resolve inside the packaged JAR.

## Repository Structure

```text
CU-PROGMETH-FINAL-PROJECT/
├── build.gradle.kts              # Gradle build, JavaFX 25, JUnit 5, Checkstyle, Javadoc, JAR
├── settings.gradle.kts           # Project name: sudoku-studio
├── config/checkstyle/            # CU ProgMeth Checkstyle rules
├── docs/
│   ├── ARCHITECTURE.md           # Layering, Logic<->GUI contract, OOP rubric mapping
│   ├── SCORING_CHECKLIST.md      # 70-point rubric tracker
│   ├── CODING_STYLE.md           # Code review & Checkstyle checklist
│   ├── ROADMAP.md                # Phased plan with per-step docs & ADRs
│   ├── REPORT.md                 # Final project report (Markdown source)
│   ├── adr/                      # Architecture Decision Records
│   ├── uml/                      # IntelliJ PlantUML sources & rendered PNG class diagrams
│   ├── report/                   # Compiled A4 final report PDF & captured screenshots
│   ├── slides/                   # Slidev presentation deck & speaking scripts
│   └── references/               # Meeting brainstorm (.tldr) & scoring sheet (.pdf)
└── src/
    ├── main/java/
    │   ├── application/          # JavaFX Application bootstrap (Main.java)
    │   ├── logic/                # Headless domain, solver, command, session, persistence, theme
    │   └── gui/                  # JavaFX views, components, controllers, audio
    ├── main/resources/           # Bundled assets (css, audio, images, puzzles, themes)
    └── test/java/                # Mirrored JUnit 5 & TestFX suites + boundary smoke tests
```

## Documentation Index

- [Final Project Report (PDF)](docs/report/CP_Sudoku_Studio_Report.pdf)
- [Final Project Report (Markdown)](docs/REPORT.md)
- [Online HTML5 Javadoc](https://armmy2530.github.io/CU-PROGMETH-FINAL-PROJECT-SUDOKU/)
- [Architecture & OOP Design](docs/ARCHITECTURE.md)
- [70-Point Scoring Checklist](docs/SCORING_CHECKLIST.md)
- [Coding Style Guide](docs/CODING_STYLE.md)
- [Development Roadmap](docs/ROADMAP.md)
- [Architecture Decision Records (ADRs)](docs/adr/README.md)
- [UML Diagrams & Workflow](docs/uml/README.md)
