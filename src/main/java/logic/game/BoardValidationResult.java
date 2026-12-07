/*
 * Validation report for custom boards in Board Creator mode.
 */
package logic.game;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import logic.board.BoardPosition;

/**
 * Immutable summary produced when validating a user-created Sudoku puzzle.
 */
public final class BoardValidationResult {

    private final boolean valid;
    private final boolean solvable;
    private final boolean uniqueSolution;
    private final int clueCount;
    private final Set<BoardPosition> conflictingPositions;
    private final String message;

    /**
     * Creates a board validation result.
     *
     * @param valid                {@code true} if no conflicts exist and puzzle is uniquely solvable
     * @param solvable             {@code true} if at least one solution exists
     * @param uniqueSolution       {@code true} if exactly one solution exists
     * @param clueCount            number of filled clues on the board
     * @param conflictingPositions positions currently violating constraints
     * @param message              human-readable summary
     */
    public BoardValidationResult(
        boolean valid,
        boolean solvable,
        boolean uniqueSolution,
        int clueCount,
        Set<BoardPosition> conflictingPositions,
        String message
    ) {
        this.valid = valid;
        this.solvable = solvable;
        this.uniqueSolution = uniqueSolution;
        this.clueCount = clueCount;
        this.conflictingPositions = conflictingPositions == null
            ? Set.of()
            : Collections.unmodifiableSet(new TreeSet<>(conflictingPositions));
        this.message = message == null ? "" : message;
    }

    /**
     * Returns whether the custom puzzle is conflict-free and uniquely solvable.
     *
     * @return {@code true} if ready to play
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Returns whether at least one valid solution exists.
     *
     * @return {@code true} if solvable
     */
    public boolean isSolvable() {
        return solvable;
    }

    /**
     * Returns whether the puzzle admits exactly one unique solution.
     *
     * @return {@code true} if uniquely solvable
     */
    public boolean hasUniqueSolution() {
        return uniqueSolution;
    }

    /**
     * Returns the number of clues placed in the creator board.
     *
     * @return clue count
     */
    public int getClueCount() {
        return clueCount;
    }

    /**
     * Returns any positions violating row, column, box, or variant constraints.
     *
     * @return immutable set of conflicting coordinates
     */
    public Set<BoardPosition> getConflictingPositions() {
        return conflictingPositions;
    }

    /**
     * Returns a concise human-readable diagnostic message.
     *
     * @return summary message
     */
    public String getMessage() {
        return message;
    }
}
