/*
 * Diagonal 9x9 (X-Sudoku) board implementation adding both main diagonal uniqueness constraints.
 */
package logic.board;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a 9x9 Diagonal Sudoku (X-Sudoku) board that extends standard row,
 * column, and 3x3 box uniqueness to both the main diagonal and the anti-diagonal.
 */
public class DiagonalSudokuBoard extends AbstractSudokuBoard {

    /**
     * Creates an empty 9x9 Diagonal Sudoku board.
     */
    public DiagonalSudokuBoard() {
        super(DEFAULT_SIZE, DEFAULT_BOX_ROWS, DEFAULT_BOX_COLS);
    }

    /**
     * Creates a 9x9 Diagonal Sudoku board populated from an initial grid matrix.
     *
     * @param initialGrid 9x9 matrix where non-zero digits become fixed clues
     * @throws IllegalArgumentException if dimensions or values are invalid
     */
    public DiagonalSudokuBoard(int[][] initialGrid) {
        this();
        loadFromMatrix(initialGrid, true);
    }

    @Override
    public VariantType getVariantType() {
        return VariantType.DIAGONAL;
    }

    @Override
    protected List<ConstraintGroup> buildConstraintGroups() {
        List<ConstraintGroup> groups = new ArrayList<>(buildStandardRowColBoxGroups());
        groups.add(buildMainDiagonalGroup());
        groups.add(buildAntiDiagonalGroup());
        return groups;
    }

    @Override
    public List<ConstraintGroup> getHighlightGroups() {
        List<ConstraintGroup> highlights = new ArrayList<>();
        for (ConstraintGroup group : getConstraintGroups()) {
            if (group.getType() == ConstraintGroupType.DIAGONAL) {
                highlights.add(group);
            }
        }
        return List.copyOf(highlights);
    }

    /**
     * Checks whether {@code (row, col)} lies on the primary top-left to bottom-right diagonal.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return {@code true} if {@code row == col} within bounds
     */
    public boolean isOnMainDiagonal(int row, int col) {
        return isInBounds(row, col) && (row == col);
    }

    /**
     * Checks whether {@code (row, col)} lies on the secondary top-right to bottom-left diagonal.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return {@code true} if {@code row + col == getSize() - 1} within bounds
     */
    public boolean isOnAntiDiagonal(int row, int col) {
        return isInBounds(row, col) && ((row + col) == (getSize() - 1));
    }

    /**
     * Checks whether {@code (row, col)} lies on either constrained diagonal.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return {@code true} if on either main or anti-diagonal
     */
    public boolean isOnAnyDiagonal(int row, int col) {
        return isOnMainDiagonal(row, col) || isOnAntiDiagonal(row, col);
    }

    @Override
    public DiagonalSudokuBoard copy() {
        DiagonalSudokuBoard clone = new DiagonalSudokuBoard();
        clone.copyCellsFrom(this);
        return clone;
    }

    private ConstraintGroup buildMainDiagonalGroup() {
        int size = getSize();
        List<BoardPosition> positions = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            positions.add(new BoardPosition(index, index));
        }
        return new ConstraintGroup("Main Diagonal", ConstraintGroupType.DIAGONAL, positions);
    }

    private ConstraintGroup buildAntiDiagonalGroup() {
        int size = getSize();
        List<BoardPosition> positions = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            positions.add(new BoardPosition(index, (size - 1) - index));
        }
        return new ConstraintGroup("Anti-Diagonal", ConstraintGroupType.DIAGONAL, positions);
    }
}
