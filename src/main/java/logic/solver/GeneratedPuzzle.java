/*
 * Immutable puzzle generation result pairing initial clues with the unique solution and metrics.
 */
package logic.solver;

import logic.board.AbstractSudokuBoard;
import logic.board.Difficulty;
import logic.board.VariantType;

/**
 * Immutable output produced by {@link PuzzleGenerator}.
 */
public final class GeneratedPuzzle {

    private final AbstractSudokuBoard puzzleBoard;
    private final AbstractSudokuBoard solutionBoard;
    private final VariantType variantType;
    private final Difficulty difficulty;
    private final int clueCount;
    private final int maxStrategyRankUsed;

    /**
     * Constructs a generated puzzle result using defensive copies of the boards.
     *
     * @param puzzleBoard         starting board with fixed clues
     * @param solutionBoard       unique solved board
     * @param variantType         board variant
     * @param difficulty          requested difficulty preset
     * @param clueCount           number of pre-filled clues
     * @param maxStrategyRankUsed highest {@link HintStrategy#getDifficultyRank()} observed
     */
    public GeneratedPuzzle(
        AbstractSudokuBoard puzzleBoard,
        AbstractSudokuBoard solutionBoard,
        VariantType variantType,
        Difficulty difficulty,
        int clueCount,
        int maxStrategyRankUsed
    ) {
        this.puzzleBoard = puzzleBoard.copy();
        this.solutionBoard = solutionBoard.copy();
        this.variantType = variantType;
        this.difficulty = difficulty;
        this.clueCount = clueCount;
        this.maxStrategyRankUsed = maxStrategyRankUsed;
    }

    /**
     * Returns a defensive copy of the generated starting puzzle board.
     *
     * @return starting puzzle board copy
     */
    public AbstractSudokuBoard getPuzzleBoard() {
        return puzzleBoard.copy();
    }

    /**
     * Returns a defensive copy of the unique solution board.
     *
     * @return solved board copy
     */
    public AbstractSudokuBoard getSolutionBoard() {
        return solutionBoard.copy();
    }

    /**
     * Returns the variant type of the generated puzzle.
     *
     * @return variant type
     */
    public VariantType getVariantType() {
        return variantType;
    }

    /**
     * Returns the requested difficulty preset.
     *
     * @return difficulty preset
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the number of starting clues on the puzzle board.
     *
     * @return clue count
     */
    public int getClueCount() {
        return clueCount;
    }

    /**
     * Returns the highest hint strategy difficulty rank observed when solving the puzzle.
     *
     * @return highest strategy rank used
     */
    public int getMaxStrategyRankUsed() {
        return maxStrategyRankUsed;
    }
}
