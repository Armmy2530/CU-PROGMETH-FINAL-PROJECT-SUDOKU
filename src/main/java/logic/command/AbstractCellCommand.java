/*
 * Base command handling fixed-cell validation and cell snapshot capture for lossless undo.
 */
package logic.command;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Abstract base class for single-cell reversible commands.
 *
 * <p>Captures the cell's prior digit and pencil-mark notes before delegating mutation to
 * {@link #applyToCell(Cell)}, restoring them on {@link #undo()}.
 */
public abstract class AbstractCellCommand implements GameCommand {

    private final AbstractSudokuBoard board;
    private final BoardPosition position;
    private int previousValue;
    private Set<Integer> previousNotes;
    private boolean executed;

    /**
     * Creates a command targeting {@code position} on {@code board}.
     *
     * @param board    target Sudoku board
     * @param position 0-based coordinate of the target cell
     * @throws IllegalArgumentException if {@code board} or {@code position} is null or out of bounds
     */
    protected AbstractCellCommand(AbstractSudokuBoard board, BoardPosition position) {
        if ((board == null) || (position == null)) {
            throw new IllegalArgumentException("Board and BoardPosition must not be null");
        }
        if (!board.isInBounds(position.getRow(), position.getCol())) {
            throw new IllegalArgumentException("Position out of bounds: " + position);
        }
        this.board = board;
        this.position = position;
        this.previousNotes = Set.of();
        this.executed = false;
    }

    @Override
    public final boolean execute() {
        Cell cell = board.getCell(position);
        if (cell.isFixed()) {
            return false;
        }
        this.previousValue = cell.getValue();
        this.previousNotes = new TreeSet<>(cell.getNotes());
        boolean changed = applyToCell(cell);
        this.executed = changed;
        return changed;
    }

    @Override
    public final void undo() {
        if (!executed) {
            return;
        }
        Cell cell = board.getCell(position);
        cell.setValue(previousValue);
        cell.setNotes(previousNotes);
        undoAdditionalEffects();
        this.executed = false;
    }

    /**
     * Applies the subclass-specific mutation to {@code cell}.
     *
     * @param cell mutable non-fixed target cell
     * @return {@code true} if cell state changed
     */
    protected abstract boolean applyToCell(Cell cell);

    /**
     * Optional hook for subclasses to reverse secondary side effects (such as peer note cleanup).
     */
    protected void undoAdditionalEffects() {
        // Default implementation has no secondary effects to reverse.
    }

    /**
     * Returns the target board associated with this command.
     *
     * @return target board
     */
    protected AbstractSudokuBoard getBoard() {
        return board;
    }

    /**
     * Returns the target coordinate associated with this command.
     *
     * @return target {@link BoardPosition}
     */
    protected BoardPosition getPosition() {
        return position;
    }

    /**
     * Returns the cell value recorded prior to execution.
     *
     * @return prior digit or {@link Cell#EMPTY_VALUE}
     */
    protected int getPreviousValue() {
        return previousValue;
    }

    /**
     * Returns an immutable snapshot of the pencil notes recorded prior to execution.
     *
     * @return prior pencil-mark notes
     */
    protected Set<Integer> getPreviousNotes() {
        return Objects.requireNonNullElse(previousNotes, Set.of());
    }
}
