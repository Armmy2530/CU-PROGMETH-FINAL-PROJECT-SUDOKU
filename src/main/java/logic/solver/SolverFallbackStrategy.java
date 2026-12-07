/*
 * Backtracking fallback hint strategy when elementary human patterns are exhausted.
 */
package logic.solver;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;

/**
 * Fallback {@link HintStrategy} delegating to a {@link SudokuSolver} to pick the most
 * constrained empty cell and reveal its solved digit.
 */
public class SolverFallbackStrategy extends AbstractHintStrategy {

    private static final int RANK = 5;

    private final SudokuSolver solver;

    /**
     * Creates a fallback hint strategy backed by the supplied solver.
     *
     * @param solver underlying solver used to compute the solved grid
     * @throws IllegalArgumentException if {@code solver} is null
     */
    public SolverFallbackStrategy(SudokuSolver solver) {
        super("Solver Deduction", RANK);
        if (solver == null) {
            throw new IllegalArgumentException("Solver must not be null");
        }
        this.solver = solver;
    }

    @Override
    public Optional<HintStep> findHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        Optional<AbstractSudokuBoard> solvedOpt = solver.findSolution(board);
        if (solvedOpt.isEmpty()) {
            return Optional.empty();
        }
        BoardPosition target = selectMostConstrainedCell(board, candidates);
        if (target == null) {
            return Optional.empty();
        }
        int digit = solvedOpt.get().getValue(target.getRow(), target.getCol());
        String reason = "No elementary human rule applied directly; solver deduction determines "
            + target.toDisplayLabel() + " must be " + digit + ".";
        return Optional.of(
            HintStep.placement(getStrategyName(), target, digit, Set.of(target), reason)
        );
    }

    private BoardPosition selectMostConstrainedCell(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        BoardPosition best = null;
        int bestCount = Integer.MAX_VALUE;
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (!board.getCell(row, col).isEmpty()) {
                    continue;
                }
                BoardPosition pos = new BoardPosition(row, col);
                int count = Objects.requireNonNullElse(candidates.get(pos), Set.of()).size();
                if ((best == null) || (count < bestCount)) {
                    best = pos;
                    bestCount = count;
                }
            }
        }
        return best;
    }
}
