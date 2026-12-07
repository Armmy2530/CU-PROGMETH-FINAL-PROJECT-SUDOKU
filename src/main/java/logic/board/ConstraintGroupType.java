/*
 * Classification of Sudoku constraint regions.
 */
package logic.board;

/**
 * Categorizes the geometric or rule-based role of a {@link ConstraintGroup}.
 */
public enum ConstraintGroupType {

    /**
     * Horizontal row constraint group.
     */
    ROW("Row"),

    /**
     * Vertical column constraint group.
     */
    COLUMN("Column"),

    /**
     * Rectangular sub-grid box constraint group.
     */
    BOX("Box"),

    /**
     * Main or anti-diagonal constraint group (X-Sudoku).
     */
    DIAGONAL("Diagonal"),

    /**
     * Custom or variant-defined constraint region.
     */
    CUSTOM("Custom");

    private final String displayName;

    ConstraintGroupType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the human-readable group type label.
     *
     * @return display label for this group type
     */
    public String getDisplayName() {
        return displayName;
    }
}
