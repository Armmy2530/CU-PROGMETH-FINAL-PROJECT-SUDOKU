/*
 * Strategy interface for Sudoku grid solvers and uniqueness counters.
 */
package logic.solver;

import java.util.Optional;
import logic.board.AbstractSudokuBoard;

/**
 * Defines a solver contract capable of solving Sudoku boards and counting solutions.
 */
public interface SudokuSolver {

    /**
     * Attempts to solve {@code board} in place without violating fixed clues.
     *
     * <p>If no solution exists, implementations must leave {@code board} unchanged.
     *
     * @param board target board to solve
     * @return {@code true} if solved completely, {@code false} if unsolvable or conflicting
     */
    boolean solve(AbstractSudokuBoard board);

    /**
     * Returns a solved copy of {@code board} without mutating the original instance.
     *
     * @param board puzzle board to solve
     * @return an {@link Optional} containing the solved board copy, or empty if unsolvable
     */
    Optional<AbstractSudokuBoard> findSolution(AbstractSudokuBoard board);

    /**
     * Counts valid solutions for {@code board}, stopping early once {@code limit} is reached.
     *
     * @param board puzzle board to analyze (not mutated)
     * @param limit maximum number of solutions to search for (must be at least 1)
     * @return number of solutions found up to {@code limit}
     */
    int countSolutions(AbstractSudokuBoard board, int limit);

    /**
     * Checks whether at least one valid solution exists for {@code board}.
     *
     * @param board puzzle board to analyze
     * @return {@code true} if solvable
     */
    boolean isSolvable(AbstractSudokuBoard board);

    /**
     * Checks whether {@code board} admits exactly one valid solution.
     *
     * @param board puzzle board to analyze
     * @return {@code true} if uniquely solvable
     */
    boolean hasUniqueSolution(AbstractSudokuBoard board);
}
