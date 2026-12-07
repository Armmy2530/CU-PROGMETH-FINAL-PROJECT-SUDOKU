/*
 * UI-agnostic color token identifiers for Sudoku Studio themes.
 */
package logic.theme;

/**
 * Enumerates every customizable color token within a {@link ThemePalette}.
 */
public enum ThemeColorRole {

    /**
     * Primary application background color.
     */
    BACKGROUND("Background"),

    /**
     * Elevated card, toolbar, or sidebar background color.
     */
    SURFACE("Surface"),

    /**
     * Primary foreground text color.
     */
    TEXT_PRIMARY("Primary Text"),

    /**
     * Secondary/muted foreground text color.
     */
    TEXT_SECONDARY("Secondary Text"),

    /**
     * Thin cell separator border color.
     */
    GRID_LINE("Grid Line"),

    /**
     * Thick 3x3 sub-box boundary color.
     */
    BOX_BORDER("Box Border"),

    /**
     * Subtle tint applied to constrained diagonal cells in Diagonal Sudoku.
     */
    DIAGONAL_TINT("Diagonal Tint"),

    /**
     * Default empty/unselected cell fill color.
     */
    CELL_BACKGROUND("Cell Background"),

    /**
     * Highlight fill for the currently selected cell.
     */
    CELL_SELECTED("Selected Cell"),

    /**
     * Subtle highlight fill for peer cells sharing row/column/box/diagonal.
     */
    CELL_PEER_HIGHLIGHT("Peer Highlight"),

    /**
     * Highlight fill for cells containing the same digit as the selected cell.
     */
    CELL_SAME_DIGIT("Matching Digit Highlight"),

    /**
     * Highlight fill for hint target and supporting cells.
     */
    CELL_HINT_HIGHLIGHT("Hint Highlight"),

    /**
     * Digit color for locked starting clues.
     */
    FIXED_NUMBER("Fixed Clue Text"),

    /**
     * Digit color for player-entered values.
     */
    USER_NUMBER("User Input Text"),

    /**
     * Color for pencil-mark candidate notes inside cells.
     */
    NOTE_TEXT("Pencil Notes Text"),

    /**
     * Foreground text color for conflicting or mistaken entries.
     */
    ERROR_TEXT("Error Text"),

    /**
     * Background highlight fill for conflicting cells.
     */
    ERROR_BACKGROUND("Error Background"),

    /**
     * Primary accent color for buttons and active tool indicators.
     */
    ACCENT("Accent");

    private final String displayName;

    ThemeColorRole(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable token name for theme-editor controls.
     *
     * @return color role display label
     */
    public String getDisplayName() {
        return displayName;
    }
}
