/*
 * Supported Sudoku board variants and factory methods.
 */
package logic.board;

/**
 * Enumerates supported Sudoku board variants and constructs empty boards for each variant.
 */
public enum VariantType {

    /**
     * Classic 9x9 Sudoku with row, column, and 3x3 box constraints.
     */
    STANDARD(
        "Standard 9x9",
        "Classic 9x9 Sudoku with row, column, and 3x3 box rules."
    ),

    /**
     * Diagonal 9x9 (X-Sudoku) adding uniqueness constraints to both main diagonals.
     */
    DIAGONAL(
        "Diagonal 9x9 (X-Sudoku)",
        "Classic 9x9 Sudoku plus both main diagonals must contain digits 1-9."
    );

    private final String displayName;
    private final String description;

    VariantType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Returns the display name of this Sudoku variant.
     *
     * @return variant display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns a concise rules summary for this variant.
     *
     * @return variant rules description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Creates a new empty board instance matching this variant.
     *
     * @return an empty {@link AbstractSudokuBoard} implementation for this variant
     */
    public AbstractSudokuBoard createEmptyBoard() {
        if (this == STANDARD) {
            return new StandardSudokuBoard();
        }
        return new DiagonalSudokuBoard();
    }
}
