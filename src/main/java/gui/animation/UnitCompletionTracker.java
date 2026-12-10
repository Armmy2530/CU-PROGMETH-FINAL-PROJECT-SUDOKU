/*
 * Pure-Java tracker detecting newly completed Sudoku rows, columns, boxes, and diagonals.
 */
package gui.animation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.ConstraintGroup;

/**
 * Tracks which {@link ConstraintGroup}s (rows, columns, 3x3 boxes, and variant diagonals)
 * are completely and validly filled so the UI can trigger celebration animations only
 * when a unit transitions from incomplete to complete.
 */
public class UnitCompletionTracker {

    private final Set<ConstraintGroup> completedGroups = new HashSet<>();

    /**
     * Creates a new empty completion tracker.
     */
    public UnitCompletionTracker() {
        // Explicit constructor for Javadoc completeness.
    }

    /**
     * Resets tracked completion state to match the currently solved units on {@code board}.
     *
     * @param board initial board state
     */
    public void reset(AbstractSudokuBoard board) {
        Objects.requireNonNull(board, "board must not be null");
        completedGroups.clear();
        for (ConstraintGroup group : board.getConstraintGroups()) {
            if (isGroupSolved(board, group)) {
                completedGroups.add(group);
            }
        }
    }

    /**
     * Inspects {@code board} after a move and returns all {@link ConstraintGroup}s that
     * became validly completed since the previous check.
     *
     * <p>If a previously completed group becomes incomplete (for example after Undo or Erase),
     * it is cleared from the tracked set so re-completing it triggers celebration again.
     *
     * @param board updated board state
     * @return list of newly completed constraint groups in board group order
     */
    public List<ConstraintGroup> detectNewlyCompleted(AbstractSudokuBoard board) {
        Objects.requireNonNull(board, "board must not be null");
        List<ConstraintGroup> newlyCompleted = new ArrayList<>();
        Set<ConstraintGroup> currentSolved = new HashSet<>();
        for (ConstraintGroup group : board.getConstraintGroups()) {
            if (isGroupSolved(board, group)) {
                currentSolved.add(group);
                if (!completedGroups.contains(group)) {
                    newlyCompleted.add(group);
                }
            }
        }
        completedGroups.clear();
        completedGroups.addAll(currentSolved);
        return List.copyOf(newlyCompleted);
    }

    /**
     * Returns whether {@code group} currently contains all digits {@code 1..size} without duplicates.
     *
     * @param board source board
     * @param group constraint group to test
     * @return {@code true} if every cell in {@code group} is filled with a distinct valid digit
     */
    public static boolean isGroupSolved(AbstractSudokuBoard board, ConstraintGroup group) {
        int size = board.getSize();
        if (group.getPositions().size() != size) {
            return false;
        }
        boolean[] seen = new boolean[size + 1];
        for (BoardPosition position : group.getPositions()) {
            int value = board.getCell(position).getValue();
            if ((value == Cell.EMPTY_VALUE) || (value < 1) || (value > size) || seen[value]) {
                return false;
            }
            seen[value] = true;
        }
        return true;
    }
}
