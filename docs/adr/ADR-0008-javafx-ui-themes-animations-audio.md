# ADR-0008: JavaFX UI Scaling, Theme Studio, Motion Animations & ClassLoader Audio

- **Status:** Accepted
- **Date:** 2026-12-10
- **Authors:** Mai & Armmy

## Context
The Figma design (`CP Sudoku`) specifies a 1440×1024 desktop layout across Normal (`Light` / `Dark` / `Custom!`) and `CP Chula` artwork themes, interactive motion feedback (button press springs, row/column/box/diagonal completion waves, Win/Lose celebration modals), and sound effects that must still load when running the standalone JAR from an empty folder.

## Decision
1. **Scaled 1440×1024 Composition (`HomeView`, `SudokuPlayView`, `BoardCreatorView`):**
   - Each primary screen composes on a fixed 1440×1024 canvas wrapped in a `Group` whose `scaleX`/`scaleY` tracks `Math.min(width / 1440, height / 1024)`, preserving Figma typography and spacing ratios across any window size.
2. **Pure-Java `ThemePalette` + JavaFX `ThemeAppearanceState` Separation:**
   - `logic.theme.ThemeManager` and `ThemePalette` remain 100% JavaFX-free.
   - `gui.theme.ThemeAppearanceState` pairs `ThemePalette` with UI-only metadata (`ThemeModeOption`, `UiTheme`, optional user-selected custom background and 9×9 board images), driven live by `ThemePopupPane`.
   - `UiStyles.customPalette(...)` computes luminance-aware contrasting colors so custom Light or Dark picks stay readable.
3. **Polymorphic Unit-Completion Animations & Unified Modals:**
   - `gui.animation.UnitCompletionTracker` inspects `AbstractSudokuBoard.getConstraintGroups()` generically (covering Standard rows/cols/boxes and Diagonal X-constraints) and triggers staggered cell waves (`CellPane.playCompletionPulse`) plus `BoardCelebrationOverlay`.
   - `GameOverlayPane` unifies **Paused** (`Resume` / `Restart` / `Home` + masked board), **Won (`Finish!`)**, and **Lost (`Lose`)** modals with Normal and CP Chula decorations.
4. **ClassLoader-Based Audio (`gui.audio.SoundManager`):**
   - Bundled WAV cues in `src/main/resources/audio/*.wav` load strictly via `ClassLoader.getResource(...)` into `javafx.scene.media.AudioClip`, with mute toggle and graceful degradation in headless environments.

## Consequences
- All `logic.*` packages keep zero `javafx.*` imports.
- Additional exported CP PNGs can be dropped into `src/main/resources/images/ui/` and automatically replace vector fallbacks in `CpArtwork`.
- Standalone JAR packaging embeds all fonts, PNGs, and WAV cues cleanly for empty-folder grading runs.
