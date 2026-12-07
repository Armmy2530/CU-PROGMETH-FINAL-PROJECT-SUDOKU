/*
 * Command clearing both placed value and pencil notes from an editable cell.
 */
package logic.command;

import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Reversible command that erases a cell's value and pencil-mark notes.
 */
public class EraseCellCommand extends AbstractCellCommand {

    /**
     * Creates a command to clear {@code position} on {@code board}.
     *
     * @param board    target board
     * @param position target coordinate
     */
    public EraseCellCommand(AbstractSudokuBoard board, BoardPosition position) {
        super(board, position);
    }

    @Override
    protected boolean applyToCell(Cell cell) {
        if (cell.isEmpty() && cell.getNotes().isEmpty()) {
            return false;
        }
        cell.setValue(Cell.EMPTY_VALUE);
        cell.clearNotes();
        return true;
    }

    @Override
    public String getDescription() {
        return "Erase " + getPosition().toDisplayLabel();
    }
}
