/*
 * Enumerates bundled UI sound effects loaded from classpath resources.
 */
package gui.audio;

/**
 * Sound effect cues played during Sudoku gameplay and milestone animations.
 */
public enum SoundEffect {
    /** Soft wooden marimba tap when placing a digit or clicking a control. */
    CLICK("audio/click.wav"),
    /** Light tick when toggling a pencil candidate note. */
    PENCIL("audio/pencil.wav"),
    /** Gentle brush tone when erasing a cell or undoing. */
    ERASE("audio/erase.wav"),
    /** Warm low double-tone when a move increments the mistake counter. */
    MISTAKE("audio/mistake.wav"),
    /** Ascending two-note chime when displaying a hint. */
    HINT("audio/hint.wav"),
    /** Sparkling arpeggio when completing a row, column, 3x3 box, or diagonal. */
    UNIT_COMPLETE("audio/unit_complete.wav"),
    /** Celebratory fanfare when solving the entire puzzle. */
    WIN("audio/win.wav"),
    /** Gentle descending motif when reaching maximum mistakes in Normal themes. */
    LOSE("audio/lose.wav"),
    /** Encouraging Thai voice clip played when losing in the CP Chula theme. */
    LOSE_CP("audio/lose_cp.wav");

    private final String resourcePath;

    SoundEffect(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    /**
     * Returns the classpath-relative resource path under {@code src/main/resources/}.
     *
     * @return resource path suitable for {@link ClassLoader#getResource(String)}
     */
    public String getResourcePath() {
        return resourcePath;
    }
}
