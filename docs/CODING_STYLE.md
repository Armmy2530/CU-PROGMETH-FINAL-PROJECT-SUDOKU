# Coding Style Guide — Sudoku Studio

Derived directly from CU 2110215 **L01_2_Coding_Style.pdf** and enforced across the repository via [`config/checkstyle/checkstyle.xml`](../config/checkstyle/checkstyle.xml).

## 1. Automated Checks (`./gradlew check`)

The Gradle `checkstyleMain` and `checkstyleTest` tasks automatically fail the build on:

- **Tab Characters:** Spaces only (4 spaces for Java, 2 spaces for Markdown/YAML — see `.editorconfig`).
- **Naming Conventions:**
  - `PackageName`: lowercase (e.g., `logic.board`, `gui.component`).
  - `TypeName`: singular `UpperCamelCase` noun (e.g., `DiagonalSudokuBoard`, `CellPane`).
  - `MethodName`: `lowerCamelCase` verb (e.g., `isValidPlacement`, `applyTheme`).
  - `MemberName` / `ParameterName` / `LocalVariableName`: meaningful `lowerCamelCase` nouns (`isXXX`/`hasXXX` for booleans); never embed type/scope metadata (`_value`, `mValue`, `userMap`).
  - `ConstantName`: `UPPER_SNAKE_CASE` for `static final` constants (e.g., `GRID_SIZE`, `MAX_MISTAKES`).
- **Modifiers:** Standard Java order (`public static final`, not `final static private`), no redundant modifiers on interface methods.
- **Blocks & Braces:** K&R brace placement (`LeftCurly` / `RightCurly`), `NeedBraces` on all `if`/`else`/`for`/`while`, no silent empty blocks.
- **Whitespace & Statements:** Spaces around operators (`x + y`, not `x+y`), one statement per line.
- **Imports:** Zero unused or redundant imports; no wildcard imports (`*`) in production code.
- **Coding Hygiene:** Simplified boolean expressions (`if (isValid)` instead of `if (isValid == true)`), `equals()` + `hashCode()` paired whenever overridden.
- **Encapsulation:** `VisibilityModifier` forbids `public` or `protected` instance fields — use `private` fields with getters/setters.

## 2. Manual Code Review Checklist (Checked Before Merging)

Checkstyle cannot judge semantics or method length as cleanly as human review. Verify these on every pull request:

1. **Method Length & Single Responsibility:** Keep methods concise (aim for **< 20 lines**). Extract helper methods rather than nesting deeply.
2. **No Magic Numbers:** Replace bare literals like `9`, `3`, `81`, `640` with named constants (`DEFAULT_GRID_SIZE`, `SUB_BOX_SIZE`).
3. **Explicit Operator Precedence:** Use parentheses in compound boolean or bitwise expressions so readers never have to guess precedence.
4. **Value Equality:** Use `.equals()` for `String` and object comparison, never `==`.
5. **Meaningful `toString()` / `equals()` / `hashCode()`:** Implement cleanly on domain models (`Cell`, `BoardPosition`, `HintStep`, `ThemePalette`).
6. **Complete Javadoc:**
   - Every `package-info.java` and every `public` / `protected` class, interface, constructor, and method must have clear Javadoc (`@param`, `@return`, `@throws`).
   - Verified with `./gradlew javadoc` (`-Xdoclint:all` enabled).
7. **Zero JavaFX in `logic.*`:** Never import `javafx.*` anywhere inside `src/main/java/logic/`.
8. **Resource Loading via `ClassLoader`:** Never use `file:...` paths for bundled assets under `src/main/resources/`.
