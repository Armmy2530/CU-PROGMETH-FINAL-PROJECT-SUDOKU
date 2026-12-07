/*
 * Immutable 0-based board coordinate value object.
 */
package logic.board;

import java.util.Objects;

/**
 * Represents an immutable 0-based {@code (row, col)} coordinate on a Sudoku board.
 */
public final class BoardPosition implements Comparable<BoardPosition> {

    private final int row;
    private final int col;

    /**
     * Creates a board position from 0-based row and column indices.
     *
     * @param row 0-based row index (must be non-negative)
     * @param col 0-based column index (must be non-negative)
     * @throws IllegalArgumentException if either index is negative
     */
    public BoardPosition(int row, int col) {
        if ((row < 0) || (col < 0)) {
            throw new IllegalArgumentException(
                "BoardPosition indices must be non-negative, got (" + row + ", " + col + ")"
            );
        }
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the 0-based row index.
     *
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the 0-based column index.
     *
     * @return the column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns a 1-based human-readable label such as {@code R1C5}.
     *
     * @return formatted 1-based coordinate label
     */
    public String toDisplayLabel() {
        return "R" + (row + 1) + "C" + (col + 1);
    }

    @Override
    public int compareTo(BoardPosition other) {
        int rowComparison = Integer.compare(this.row, other.row);
        if (rowComparison != 0) {
            return rowComparison;
        }
        return Integer.compare(this.col, other.col);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BoardPosition other)) {
            return false;
        }
        return (this.row == other.row) && (this.col == other.col);
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toDisplayLabel();
    }
}
