/*
 * Reversible command applying either a placement or candidate-elimination HintStep.
 */
package logic.command;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.solver.HintActionType;
import logic.solver.HintStep;

/**
 * Reversible {@link GameCommand} that applies a {@link HintStep} to a board.
 */
public class ApplyHintCommand implements GameCommand {

    private final AbstractSudokuBoard board;
    private final HintStep hintStep;
    private final SetValueCommand delegateSetCommand;
    private final Map<BoardPosition, Set<Integer>> previousNotesByCell;
    private boolean executed;

    /**
     * Creates a command that applies {@code hintStep} to {@code board}.
     *
     * @param board    target board
     * @param hintStep hint step produced by a {@link logic.solver.HintEngine}
     * @throws IllegalArgumentException if {@code board} or {@code hintStep} is null
     */
    public ApplyHintCommand(AbstractSudokuBoard board, HintStep hintStep) {
        if ((board == null) || (hintStep == null)) {
            throw new IllegalArgumentException("Board and HintStep must not be null");
        }
        this.board = board;
        this.hintStep = hintStep;
        this.previousNotesByCell = new LinkedHashMap<>();
        if (hintStep.getActionType() == HintActionType.SET_VALUE) {
            this.delegateSetCommand = new SetValueCommand(
                board,
                hintStep.getTargetPosition(),
                hintStep.getSuggestedValue()
            );
        } else {
            this.delegateSetCommand = null;
        }
        this.executed = false;
    }

    @Override
    public boolean execute() {
        if (delegateSetCommand != null) {
            this.executed = delegateSetCommand.execute();
            return executed;
        }
        return executeEliminations();
    }

    @Override
    public void undo() {
        if (!executed) {
            return;
        }
        if (delegateSetCommand != null) {
            delegateSetCommand.undo();
            executed = false;
            return;
        }
        for (Map.Entry<BoardPosition, Set<Integer>> entry : previousNotesByCell.entrySet()) {
            board.getCell(entry.getKey()).setNotes(entry.getValue());
        }
        previousNotesByCell.clear();
        executed = false;
    }

    @Override
    public String getDescription() {
        return "Apply hint: " + hintStep.toString();
    }

    private boolean executeEliminations() {
        previousNotesByCell.clear();
        boolean anyChanged = false;
        for (Map.Entry<BoardPosition, Set<Integer>> entry : hintStep.getEliminations().entrySet()) {
            BoardPosition pos = entry.getKey();
            Cell cell = board.getCell(pos);
            if (!cell.isEmpty()) {
                continue;
            }
            if (applyEliminationToCell(pos, cell, entry.getValue())) {
                anyChanged = true;
            }
        }
        this.executed = anyChanged;
        return anyChanged;
    }

    private boolean applyEliminationToCell(
        BoardPosition pos,
        Cell cell,
        Set<Integer> digitsToRemove
    ) {
        Set<Integer> prior = new TreeSet<>(cell.getNotes());
        if (prior.isEmpty()) {
            Set<Integer> candidates = new TreeSet<>(board.getCandidates(pos.getRow(), pos.getCol()));
            if (!candidates.removeAll(digitsToRemove)) {
                return false;
            }
            previousNotesByCell.put(pos, prior);
            cell.setNotes(candidates);
            return true;
        }
        Set<Integer> updated = new TreeSet<>(prior);
        if (!updated.removeAll(digitsToRemove)) {
            return false;
        }
        previousNotesByCell.put(pos, prior);
        cell.setNotes(updated);
        return true;
    }
}
