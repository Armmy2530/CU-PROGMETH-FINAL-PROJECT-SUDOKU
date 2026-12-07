/*
 * Interface for polymorphic Sudoku deduction and hint strategies.
 */
package logic.solver;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;

/**
 * Contract for individual human-style or algorithmic hint techniques.
 */
public interface HintStrategy {

    /**
     * Returns the display name of this solving technique.
     *
     * @return strategy name
     */
    String getStrategyName();

    /**
     * Returns the complexity rank used to order strategies from simplest to hardest.
     *
     * @return positive difficulty rank
     */
    int getDifficultyRank();

    /**
     * Searches {@code board} for an applicable hint using fresh board candidates.
     *
     * @param board puzzle board to inspect
     * @return an {@link Optional} hint step, or empty if this technique does not apply
     */
    Optional<HintStep> findHint(AbstractSudokuBoard board);

    /**
     * Searches {@code board} using a precomputed or refined candidate map.
     *
     * @param board      puzzle board to inspect
     * @param candidates map of empty cell positions to remaining candidate digits
     * @return an {@link Optional} hint step, or empty if this technique does not apply
     */
    Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    );
}
