/*
 * Unit tests for unique-solution PuzzleGenerator across variants and difficulties.
 */
package logic.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import logic.board.AbstractSudokuBoard;
import logic.board.Difficulty;
import logic.board.VariantType;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link PuzzleGenerator} produces conflict-free, uniquely solvable puzzles
 * for both Standard and Diagonal Sudoku variants.
 */
class PuzzleGeneratorTest {

    @Test
    void testGeneratesUniquePuzzlesForStandardAndDiagonalVariants() {
        BacktrackingSolver solver = new BacktrackingSolver();
        PuzzleGenerator generator = new PuzzleGenerator(solver, new Random(2026L));

        for (VariantType variant : VariantType.values()) {
            for (Difficulty difficulty : new Difficulty[] {Difficulty.EASY, Difficulty.HARD}) {
                GeneratedPuzzle generated = generator.generate(variant, difficulty);
                AbstractSudokuBoard puzzle = generated.getPuzzleBoard();
                AbstractSudokuBoard solution = generated.getSolutionBoard();

                assertEquals(variant, generated.getVariantType());
                assertEquals(difficulty, generated.getDifficulty());
                assertFalse(puzzle.hasAnyConflict());
                assertTrue(solution.isSolved());
                assertTrue(solver.hasUniqueSolution(puzzle));
                assertEquals(puzzle.countFilledCells(), generated.getClueCount());
                assertTrue(generated.getMaxStrategyRankUsed() >= 1);
            }
        }
    }

    @Test
    void testRejectsNullArguments() {
        PuzzleGenerator generator = new PuzzleGenerator();
        assertThrows(IllegalArgumentException.class, () -> generator.generate(null, Difficulty.EASY));
        assertThrows(
            IllegalArgumentException.class,
            () -> generator.generate(VariantType.STANDARD, null)
        );
    }
}
