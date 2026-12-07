/*
 * Mutable Sudoku cell entity holding digit value, clue lock state, and pencil notes.
 */
package logic.board;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Represents a single cell on a Sudoku board, encapsulating its coordinate,
 * placed digit (or {@link #EMPTY_VALUE}), fixed-clue lock status, and pencil-mark notes.
 */
public class Cell {

    /**
     * Sentinel integer value representing an empty cell.
     */
    public static final int EMPTY_VALUE = 0;

    private final int row;
    private final int col;
    private int value;
    private boolean isFixed;
    private final Set<Integer> notes;

    /**
     * Creates an empty, editable cell at the given coordinate.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     */
    public Cell(int row, int col) {
        this(row, col, EMPTY_VALUE, false);
    }

    /**
     * Creates a cell with an initial value and fixed-clue state.
     *
     * @param row     0-based row index
     * @param col     0-based column index
     * @param value   initial digit (or {@link #EMPTY_VALUE})
     * @param isFixed whether the cell is locked as a starting clue
     * @throws IllegalArgumentException if {@code row}, {@code col}, or {@code value} is negative
     */
    public Cell(int row, int col, int value, boolean isFixed) {
        if ((row < 0) || (col < 0)) {
            throw new IllegalArgumentException("Cell coordinates must be non-negative");
        }
        if (value < EMPTY_VALUE) {
            throw new IllegalArgumentException("Cell value must be non-negative, got " + value);
        }
        this.row = row;
        this.col = col;
        this.value = value;
        this.isFixed = isFixed;
        this.notes = new TreeSet<>();
    }

    /**
     * Creates a deep copy of another {@link Cell}.
     *
     * @param other cell to copy
     * @throws IllegalArgumentException if {@code other} is null
     */
    public Cell(Cell other) {
        if (other == null) {
            throw new IllegalArgumentException("Source cell must not be null");
        }
        this.row = other.row;
        this.col = other.col;
        this.value = other.value;
        this.isFixed = other.isFixed;
        this.notes = new TreeSet<>(other.notes);
    }

    /**
     * Returns the 0-based row index.
     *
     * @return row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the 0-based column index.
     *
     * @return column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the immutable {@link BoardPosition} for this cell.
     *
     * @return coordinate of this cell
     */
    public BoardPosition getPosition() {
        return new BoardPosition(row, col);
    }

    /**
     * Returns the current digit, or {@link #EMPTY_VALUE} if empty.
     *
     * @return cell value
     */
    public int getValue() {
        return value;
    }

    /**
     * Sets the cell's value during gameplay if the cell is not a fixed clue.
     *
     * @param value digit to assign, or {@link #EMPTY_VALUE} to clear
     * @throws IllegalStateException    if this cell is marked fixed
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public void setValue(int value) {
        if (isFixed) {
            throw new IllegalStateException("Cannot modify fixed cell at " + getPosition());
        }
        if (value < EMPTY_VALUE) {
            throw new IllegalArgumentException("Cell value must be non-negative, got " + value);
        }
        this.value = value;
    }

    /**
     * Unconditionally updates the value and fixed flag (used by puzzle loading and board creation).
     *
     * @param value   digit to assign, or {@link #EMPTY_VALUE}
     * @param isFixed whether this cell should be locked as a clue
     * @throws IllegalArgumentException if {@code value} is negative
     */
    public void forceSetValue(int value, boolean isFixed) {
        if (value < EMPTY_VALUE) {
            throw new IllegalArgumentException("Cell value must be non-negative, got " + value);
        }
        this.value = value;
        this.isFixed = isFixed;
        if (value != EMPTY_VALUE) {
            this.notes.clear();
        }
    }

    /**
     * Returns whether the cell currently holds {@link #EMPTY_VALUE}.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return value == EMPTY_VALUE;
    }

    /**
     * Returns whether this cell is locked as a starting puzzle clue.
     *
     * @return {@code true} if fixed
     */
    public boolean isFixed() {
        return isFixed;
    }

    /**
     * Updates the fixed-clue lock status of this cell.
     *
     * @param isFixed {@code true} to lock as a clue
     */
    public void setFixed(boolean isFixed) {
        this.isFixed = isFixed;
    }

    /**
     * Returns an unmodifiable sorted view of the pencil-mark digits in this cell.
     *
     * @return immutable set of pencil-mark notes
     */
    public Set<Integer> getNotes() {
        return Collections.unmodifiableSet(notes);
    }

    /**
     * Checks whether a specific candidate digit is noted in this cell.
     *
     * @param digit candidate digit
     * @return {@code true} if present in notes
     */
    public boolean hasNote(int digit) {
        return notes.contains(digit);
    }

    /**
     * Adds a pencil-mark candidate digit to this cell.
     *
     * @param digit candidate digit (must be positive)
     * @throws IllegalArgumentException if {@code digit} is not positive
     */
    public void addNote(int digit) {
        if (digit <= EMPTY_VALUE) {
            throw new IllegalArgumentException("Note digit must be positive, got " + digit);
        }
        notes.add(digit);
    }

    /**
     * Removes a pencil-mark candidate digit from this cell.
     *
     * @param digit candidate digit to remove
     * @return {@code true} if the digit was present
     */
    public boolean removeNote(int digit) {
        return notes.remove(digit);
    }

    /**
     * Toggles a pencil-mark candidate digit in this cell.
     *
     * @param digit candidate digit (must be positive)
     * @return {@code true} if the note is now present, {@code false} if removed
     * @throws IllegalArgumentException if {@code digit} is not positive
     */
    public boolean toggleNote(int digit) {
        if (digit <= EMPTY_VALUE) {
            throw new IllegalArgumentException("Note digit must be positive, got " + digit);
        }
        if (notes.contains(digit)) {
            notes.remove(digit);
            return false;
        }
        notes.add(digit);
        return true;
    }

    /**
     * Clears all pencil-mark notes from this cell.
     */
    public void clearNotes() {
        notes.clear();
    }

    /**
     * Replaces all pencil-mark notes with the provided set of positive digits.
     *
     * @param newNotes replacement notes (null clears notes)
     * @throws IllegalArgumentException if any digit in {@code newNotes} is not positive
     */
    public void setNotes(Set<Integer> newNotes) {
        notes.clear();
        if (newNotes == null) {
            return;
        }
        for (Integer digit : newNotes) {
            if ((digit == null) || (digit <= EMPTY_VALUE)) {
                throw new IllegalArgumentException("Note digits must be positive, got " + digit);
            }
            notes.add(digit);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cell other)) {
            return false;
        }
        return (row == other.row)
            && (col == other.col)
            && (value == other.value)
            && (isFixed == other.isFixed)
            && Objects.equals(notes, other.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, value, isFixed, notes);
    }

    @Override
    public String toString() {
        return "Cell[" + getPosition().toDisplayLabel()
            + ", value=" + value
            + ", fixed=" + isFixed
            + ", notes=" + notes + "]";
    }
}
