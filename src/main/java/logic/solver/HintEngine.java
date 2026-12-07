/*
 * Ordered hint pipeline dispatching across HintStrategy implementations polymorphically.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;

/**
 * Coordinates an ordered chain of {@link HintStrategy} implementations to explain next moves,
 * resolve placement hints after eliminations, or trace step-by-step solutions.
 */
public class HintEngine {

    private final List<HintStrategy> strategies;

    /**
     * Creates a default {@code HintEngine} ordered from Naked Single to Solver Deduction.
     */
    public HintEngine() {
        this(List.of(
            new NakedSingleStrategy(),
            new HiddenSingleStrategy(),
            new NakedPairStrategy(),
            new PointingPairStrategy(),
            new SolverFallbackStrategy(new BacktrackingSolver())
        ));
    }

    /**
     * Creates a {@code HintEngine} using a custom list of strategies (sorted by rank).
     *
     * @param strategies non-empty list of hint strategies
     * @throws IllegalArgumentException if {@code strategies} is null or empty
     */
    public HintEngine(List<HintStrategy> strategies) {
        if ((strategies == null) || strategies.isEmpty()) {
            throw new IllegalArgumentException("HintEngine requires at least one HintStrategy");
        }
        List<HintStrategy> sorted = new ArrayList<>(strategies);
        sorted.sort(Comparator.comparingInt(HintStrategy::getDifficultyRank));
        this.strategies = List.copyOf(sorted);
    }

    /**
     * Returns an unmodifiable view of the registered hint strategies in execution order.
     *
     * @return immutable list of {@link HintStrategy} instances
     */
    public List<HintStrategy> getStrategies() {
        return strategies;
    }

    /**
     * Finds the simplest applicable next {@link HintStep} for {@code board}.
     *
     * @param board current puzzle board (not mutated)
     * @return next hint step, or empty if solved or conflicting
     * @throws IllegalArgumentException if {@code board} is null
     */
    public Optional<HintStep> findHint(AbstractSudokuBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (board.hasAnyConflict() || board.isSolved()) {
            return Optional.empty();
        }
        Map<BoardPosition, Set<Integer>> candidates = buildCandidateMap(board);
        return findFirstHint(board, candidates);
    }

    /**
     * Finds a concrete digit placement hint, chaining candidate-elimination steps internally
     * when needed before falling back to the highest-rank strategy.
     *
     * @param board current puzzle board (not mutated)
     * @return placement {@link HintStep}, or empty if solved or unsolvable
     * @throws IllegalArgumentException if {@code board} is null
     */
    public Optional<HintStep> findPlacementHint(AbstractSudokuBoard board) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (board.hasAnyConflict() || board.isSolved()) {
            return Optional.empty();
        }
        Map<BoardPosition, Set<Integer>> workingCandidates = buildCandidateMap(board);
        int maxRounds = (board.getSize() * board.getSize()) + 1;

        for (int round = 0; round < maxRounds; round++) {
            Optional<HintStep> stepOpt = findFirstHint(board, workingCandidates);
            if (stepOpt.isEmpty()) {
                return Optional.empty();
            }
            HintStep step = stepOpt.get();
            if (step.getActionType() == HintActionType.SET_VALUE) {
                return Optional.of(step);
            }
            if (!applyEliminations(workingCandidates, step.getEliminations())) {
                break;
            }
        }
        return findFallbackPlacement(board, workingCandidates);
    }

    /**
     * Produces a sequential list of human-readable hint steps from {@code board} up to
     * {@code maxSteps} without modifying the caller's board.
     *
     * @param board    starting board state
     * @param maxSteps maximum number of hint steps to trace (must be at least 1)
     * @return immutable list of sequential {@link HintStep} deductions
     * @throws IllegalArgumentException if {@code board} is null or {@code maxSteps < 1}
     */
    public List<HintStep> traceSolutionHints(AbstractSudokuBoard board, int maxSteps) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null");
        }
        if (maxSteps < 1) {
            throw new IllegalArgumentException("maxSteps must be >= 1, got " + maxSteps);
        }
        AbstractSudokuBoard workingBoard = board.copy();
        Map<BoardPosition, Set<Integer>> workingCandidates = buildCandidateMap(workingBoard);
        List<HintStep> steps = new ArrayList<>();

        while ((steps.size() < maxSteps)
            && !workingBoard.isSolved()
            && !workingBoard.hasAnyConflict()) {
            Optional<HintStep> nextOpt = findFirstHint(workingBoard, workingCandidates);
            if (nextOpt.isEmpty()) {
                break;
            }
            HintStep step = nextOpt.get();
            steps.add(step);
            if (!advanceWorkingState(workingBoard, workingCandidates, step)) {
                break;
            }
        }
        return List.copyOf(steps);
    }

    private Optional<HintStep> findFirstHint(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        for (HintStrategy strategy : strategies) {
            Optional<HintStep> hint = strategy.findHint(board, candidates);
            if (hint.isPresent()) {
                return hint;
            }
        }
        return Optional.empty();
    }

    private Optional<HintStep> findFallbackPlacement(
        AbstractSudokuBoard board,
        Map<BoardPosition, Set<Integer>> candidates
    ) {
        HintStrategy last = strategies.get(strategies.size() - 1);
        Optional<HintStep> fallback = last.findHint(board, candidates);
        if (fallback.isPresent()
            && (fallback.get().getActionType() == HintActionType.SET_VALUE)) {
            return fallback;
        }
        return Optional.empty();
    }

    private boolean advanceWorkingState(
        AbstractSudokuBoard workingBoard,
        Map<BoardPosition, Set<Integer>> workingCandidates,
        HintStep step
    ) {
        if (step.getActionType() == HintActionType.SET_VALUE) {
            BoardPosition pos = step.getTargetPosition();
            int digit = step.getSuggestedValue();
            workingBoard.getCell(pos).forceSetValue(digit, false);
            workingCandidates.remove(pos);
            for (BoardPosition peer : workingBoard.getPeerPositions(pos)) {
                Set<Integer> peerCandidates = workingCandidates.get(peer);
                if (peerCandidates != null) {
                    peerCandidates.remove(digit);
                }
            }
            return true;
        }
        return applyEliminations(workingCandidates, step.getEliminations());
    }

    private boolean applyEliminations(
        Map<BoardPosition, Set<Integer>> candidates,
        Map<BoardPosition, Set<Integer>> eliminations
    ) {
        boolean changed = false;
        for (Map.Entry<BoardPosition, Set<Integer>> entry : eliminations.entrySet()) {
            Set<Integer> targetCandidates = candidates.get(entry.getKey());
            if ((targetCandidates != null) && targetCandidates.removeAll(entry.getValue())) {
                changed = true;
            }
        }
        return changed;
    }

    private Map<BoardPosition, Set<Integer>> buildCandidateMap(AbstractSudokuBoard board) {
        int size = board.getSize();
        Map<BoardPosition, Set<Integer>> map = new LinkedHashMap<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (board.getCell(row, col).isEmpty()) {
                    map.put(
                        new BoardPosition(row, col),
                        new TreeSet<>(board.getCandidates(row, col))
                    );
                }
            }
        }
        return map;
    }
}
