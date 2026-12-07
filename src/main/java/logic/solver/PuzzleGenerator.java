/*
 * Unique-solution Sudoku puzzle generator supporting both Standard and Diagonal variants.
 */
package logic.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.VariantType;

/**
 * Generates uniquely solvable Sudoku puzzles across supported {@link VariantType}s and
 * {@link Difficulty} levels.
 */
public class PuzzleGenerator {

    private static final int MAX_TRACE_MULTIPLIER = 2;

    private final BacktrackingSolver solver;
    private final HintEngine hintEngine;
    private final Random random;

    /**
     * Creates a puzzle generator with default solver, hint engine, and random source.
     */
    public PuzzleGenerator() {
        this(new BacktrackingSolver(), new HintEngine(), new Random());
    }

    /**
     * Creates a puzzle generator with injected solver and seeded random source for
     * deterministic test reproducibility.
     *
     * @param solver backtracking solver used for grid filling and uniqueness checks
     * @param random random generator controlling grid &amp; clue-removal order
     */
    public PuzzleGenerator(BacktrackingSolver solver, Random random) {
        this(solver, new HintEngine(), random);
    }

    /**
     * Creates a puzzle generator with all dependencies explicitly supplied.
     *
     * @param solver     backtracking solver
     * @param hintEngine hint engine used to evaluate strategy complexity
     * @param random     random source
     * @throws IllegalArgumentException if any argument is null
     */
    public PuzzleGenerator(BacktrackingSolver solver, HintEngine hintEngine, Random random) {
        if ((solver == null) || (hintEngine == null) || (random == null)) {
            throw new IllegalArgumentException("Solver, HintEngine, and Random must not be null");
        }
        this.solver = solver;
        this.hintEngine = hintEngine;
        this.random = random;
    }

    /**
     * Generates a complete uniquely solvable puzzle for the specified variant and difficulty.
     *
     * @param variant    target board variant
     * @param difficulty target difficulty preset
     * @return immutable {@link GeneratedPuzzle}
     * @throws IllegalArgumentException if {@code variant} or {@code difficulty} is null
     */
    public GeneratedPuzzle generate(VariantType variant, Difficulty difficulty) {
        if ((variant == null) || (difficulty == null)) {
            throw new IllegalArgumentException("VariantType and Difficulty must not be null");
        }

        AbstractSudokuBoard solutionBoard = variant.createEmptyBoard();
        if (!solver.solveRandomized(solutionBoard, random)) {
            throw new IllegalStateException("Failed to generate solved grid for " + variant);
        }

        AbstractSudokuBoard puzzleBoard = solutionBoard.copy();
        digUniqueHoles(puzzleBoard, difficulty.getTargetClues());
        lockClues(puzzleBoard);

        int maxRank = evaluateMaxStrategyRank(puzzleBoard);
        return new GeneratedPuzzle(
            puzzleBoard,
            solutionBoard,
            variant,
            difficulty,
            puzzleBoard.countFilledCells(),
            maxRank
        );
    }

    private void digUniqueHoles(AbstractSudokuBoard board, int targetClues) {
        int size = board.getSize();
        List<BoardPosition> positions = collectAllPositions(size);
        Collections.shuffle(positions, random);

        int remainingClues = size * size;
        for (BoardPosition pos : positions) {
            if (remainingClues <= targetClues) {
                break;
            }
            int backup = board.getValue(pos.getRow(), pos.getCol());
            board.getCell(pos).forceSetValue(Cell.EMPTY_VALUE, false);
            if (solver.hasUniqueSolution(board)) {
                remainingClues--;
            } else {
                board.getCell(pos).forceSetValue(backup, false);
            }
        }
    }

    private List<BoardPosition> collectAllPositions(int size) {
        List<BoardPosition> positions = new ArrayList<>(size * size);
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                positions.add(new BoardPosition(row, col));
            }
        }
        return positions;
    }

    private void lockClues(AbstractSudokuBoard board) {
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int val = board.getValue(row, col);
                board.setFixedClue(row, col, val);
            }
        }
    }

    private int evaluateMaxStrategyRank(AbstractSudokuBoard puzzleBoard) {
        int maxSteps = puzzleBoard.getSize() * puzzleBoard.getSize() * MAX_TRACE_MULTIPLIER;
        List<HintStep> trace = hintEngine.traceSolutionHints(puzzleBoard, maxSteps);
        int maxRank = 1;
        for (HintStep step : trace) {
            for (HintStrategy strategy : hintEngine.getStrategies()) {
                if (strategy.getStrategyName().equals(step.getStrategyName())) {
                    maxRank = Math.max(maxRank, strategy.getDifficultyRank());
                    break;
                }
            }
        }
        return maxRank;
    }
}
