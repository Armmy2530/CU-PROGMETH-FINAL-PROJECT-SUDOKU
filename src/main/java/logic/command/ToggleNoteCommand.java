/*
 * Command toggling a pencil-mark candidate note on an empty cell.
 */
package logic.command;

import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Reversible command that toggles a pencil-mark candidate digit in an empty cell.
 */
public class ToggleNoteCommand extends AbstractCellCommand {

    private final int digit;

    /**
     * Creates a command to toggle {@code digit} in the pencil notes at {@code position}.
     *
     * @param board    target board
     * @param position target coordinate
     * @param digit    candidate digit in {@code [1, board.getSize()]}
     * @throws IllegalArgumentException if {@code digit} is out of range
     */
    public ToggleNoteCommand(AbstractSudokuBoard board, BoardPosition position, int digit) {
        super(board, position);
        if (!board.isValidDigit(digit)) {
            throw new IllegalArgumentException("Note digit must be in [1, " + board.getSize() + "]");
        }
        this.digit = digit;
    }

    @Override
    protected boolean applyToCell(Cell cell) {
        if (!cell.isEmpty()) {
            return false;
        }
        cell.toggleNote(digit);
        return true;
    }

    @Override
    public String getDescription() {
        return "Toggle note " + digit + " at " + getPosition().toDisplayLabel();
    }
}
