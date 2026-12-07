/*
 * Classic 9x9 Standard Sudoku board implementation.
 */
package logic.board;

import java.util.List;

/**
 * Represents a classic 9x9 Sudoku board enforcing row, column, and 3x3 box uniqueness.
 */
public class StandardSudokuBoard extends AbstractSudokuBoard {

    /**
     * Creates an empty 9x9 Standard Sudoku board.
     */
    public StandardSudokuBoard() {
        super(DEFAULT_SIZE, DEFAULT_BOX_ROWS, DEFAULT_BOX_COLS);
    }

    /**
     * Creates a 9x9 Standard Sudoku board populated from an initial grid matrix.
     *
     * @param initialGrid 9x9 matrix where non-zero digits become fixed clues
     * @throws IllegalArgumentException if dimensions or values are invalid
     */
    public StandardSudokuBoard(int[][] initialGrid) {
        this();
        loadFromMatrix(initialGrid, true);
    }

    @Override
    public VariantType getVariantType() {
        return VariantType.STANDARD;
    }

    @Override
    protected List<ConstraintGroup> buildConstraintGroups() {
        return buildStandardRowColBoxGroups();
    }

    @Override
    public StandardSudokuBoard copy() {
        StandardSudokuBoard clone = new StandardSudokuBoard();
        clone.copyCellsFrom(this);
        return clone;
    }
}
