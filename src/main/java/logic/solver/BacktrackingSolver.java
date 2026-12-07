/*
 * MRV-guided backtracking Sudoku solver supporting deterministic solving, randomized grid
 * generation, and early-exit solution uniqueness counting.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;

/**
 * Implements {@link SudokuSolver} using backtracking enhanced with Minimum Remaining Values
 * (MRV) cell selection and peer-degree tie-breaking.
 */
public class BacktrackingSolver implements SudokuSolver {

    private static final int UNIQUE_CHECK_LIMIT = 2;

    /**
     * Creates a new {@code BacktrackingSolver}.
     */
    public BacktrackingSolver() {
        // Stateless solver instance.
    }

    @Override
    public boolean solve(AbstractSudokuBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (board.hasAnyConflict()) {
            return false;
        }
        AbstractSudokuBoard working = board.copy();
        if (!solveRecursive(working, null)) {
            return false;
        }
        applySolvedValues(board, working);
        return true;
    }

    /**
     * Attempts to solve {@code board} in place using randomized candidate branching order.
     *
     * @param board  board to fill
     * @param random random generator controlling candidate order
     * @return {@code true} if solved
     * @throws IllegalArgumentException if {@code board} or {@code random} is null
     */
    public boolean solveRandomized(AbstractSudokuBoard board, Random random) {
        if ((board == null) || (random == null)) {
            throw new IllegalArgumentException("Board and Random must not be null");
        }
        if (board.hasAnyConflict()) {
            return false;
        }
        AbstractSudokuBoard working = board.copy();
        if (!solveRecursive(working, random)) {
            return false;
        }
        applySolvedValues(board, working);
        return true;
    }

    @Override
    public Optional<AbstractSudokuBoard> findSolution(AbstractSudokuBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        AbstractSudokuBoard candidate = board.copy();
        if (solve(candidate)) {
            return Optional.of(candidate);
        }
        return Optional.empty();
    }

    @Override
    public int countSolutions(AbstractSudokuBoard board, int limit) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (limit < 1) {
            throw new IllegalArgumentException("Solution count limit must be >= 1, got " + limit);
        }
        if (board.hasAnyConflict()) {
            return 0;
        }
        AbstractSudokuBoard working = board.copy();
        return countRecursive(working, limit, 0);
    }

    @Override
    public boolean isSolvable(AbstractSudokuBoard board) {
        return countSolutions(board, 1) >= 1;
    }

    @Override
    public boolean hasUniqueSolution(AbstractSudokuBoard board) {
        return countSolutions(board, UNIQUE_CHECK_LIMIT) == 1;
    }

    private boolean solveRecursive(AbstractSudokuBoard board, Random random) {
        CellCandidateSelection selection = selectBestEmptyCell(board);
        if (selection == null) {
            return !board.hasAnyConflict();
        }
        if (selection.candidates.isEmpty()) {
            return false;
        }

        List<Integer> digits = new ArrayList<>(selection.candidates);
        if (random != null) {
            Collections.shuffle(digits, random);
        }

        BoardPosition pos = selection.position;
        for (int digit : digits) {
            board.getCell(pos).forceSetValue(digit, false);
            if (solveRecursive(board, random)) {
                return true;
            }
        }
        board.getCell(pos).forceSetValue(Cell.EMPTY_VALUE, false);
        return false;
    }

    private int countRecursive(AbstractSudokuBoard board, int limit, int currentCount) {
        if (currentCount >= limit) {
            return currentCount;
        }
        CellCandidateSelection selection = selectBestEmptyCell(board);
        if (selection == null) {
            return currentCount + 1;
        }
        if (selection.candidates.isEmpty()) {
            return currentCount;
        }

        int total = currentCount;
        BoardPosition pos = selection.position;
        for (int digit : selection.candidates) {
            board.getCell(pos).forceSetValue(digit, false);
            total = countRecursive(board, limit, total);
            if (total >= limit) {
                break;
            }
        }
        board.getCell(pos).forceSetValue(Cell.EMPTY_VALUE, false);
        return total;
    }

    private CellCandidateSelection selectBestEmptyCell(AbstractSudokuBoard board) {
        int size = board.getSize();
        BoardPosition bestPos = null;
        Set<Integer> bestCandidates = null;
        int bestDegree = -1;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (!board.getCell(row, col).isEmpty()) {
                    continue;
                }
                Set<Integer> candidates = board.getCandidates(row, col);
                if (candidates.isEmpty()) {
                    return new CellCandidateSelection(new BoardPosition(row, col), candidates);
                }
                int degree = board.getPeerPositions(row, col).size();
                if (isBetterSelection(candidates.size(), degree, bestCandidates, bestDegree)) {
                    bestPos = new BoardPosition(row, col);
                    bestCandidates = candidates;
                    bestDegree = degree;
                    if (candidates.size() == 1) {
                        return new CellCandidateSelection(bestPos, bestCandidates);
                    }
                }
            }
        }
        if (bestPos == null) {
            return null;
        }
        return new CellCandidateSelection(bestPos, bestCandidates);
    }

    private boolean isBetterSelection(
        int candidateCount,
        int degree,
        Set<Integer> bestCandidates,
        int bestDegree
    ) {
        if (bestCandidates == null) {
            return true;
        }
        if (candidateCount < bestCandidates.size()) {
            return true;
        }
        return (candidateCount == bestCandidates.size()) && (degree > bestDegree);
    }

    private void applySolvedValues(AbstractSudokuBoard target, AbstractSudokuBoard solved) {
        int size = target.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Cell targetCell = target.getCell(row, col);
                if (targetCell.isEmpty()) {
                    targetCell.setValue(solved.getValue(row, col));
                    targetCell.clearNotes();
                }
            }
        }
    }

    private static final class CellCandidateSelection {

        private final BoardPosition position;
        private final Set<Integer> candidates;

        private CellCandidateSelection(BoardPosition position, Set<Integer> candidates) {
            this.position = position;
            this.candidates = candidates;
        }
    }
}
