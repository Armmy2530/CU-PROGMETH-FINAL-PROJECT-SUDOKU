/*
 * Command placing a digit into a cell and cleaning matching notes in peer cells.
 */
package logic.command;

import java.util.ArrayList;
import java.util.List;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Reversible command that sets a cell's digit value and removes that digit from peer notes.
 */
public class SetValueCommand extends AbstractCellCommand {

    private final int newValue;
    private final List<BoardPosition> clearedNotePeers;

    /**
     * Creates a command to place {@code newValue} at {@code position}.
     *
     * @param board    target board
     * @param position target coordinate
     * @param newValue digit in {@code [1, board.getSize()]}
     * @throws IllegalArgumentException if {@code newValue} is not a valid digit
     */
    public SetValueCommand(AbstractSudokuBoard board, BoardPosition position, int newValue) {
        super(board, position);
        if (!board.isValidDigit(newValue)) {
            throw new IllegalArgumentException("Digit must be in [1, " + board.getSize() + "]");
        }
        this.newValue = newValue;
        this.clearedNotePeers = new ArrayList<>();
    }

    @Override
    protected boolean applyToCell(Cell cell) {
        clearedNotePeers.clear();
        if ((cell.getValue() == newValue) && cell.getNotes().isEmpty()) {
            return false;
        }
        cell.setValue(newValue);
        cell.clearNotes();
        for (BoardPosition peerPos : getBoard().getPeerPositions(getPosition())) {
            Cell peerCell = getBoard().getCell(peerPos);
            if (peerCell.removeNote(newValue)) {
                clearedNotePeers.add(peerPos);
            }
        }
        return true;
    }

    @Override
    protected void undoAdditionalEffects() {
        for (BoardPosition peerPos : clearedNotePeers) {
            getBoard().getCell(peerPos).addNote(newValue);
        }
        clearedNotePeers.clear();
    }

    @Override
    public String getDescription() {
        return "Set " + getPosition().toDisplayLabel() + " = " + newValue;
    }
}
