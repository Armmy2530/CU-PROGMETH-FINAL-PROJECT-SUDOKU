/*
 * Unit tests for BacktrackingSolver solving, solution counting, and immutability guarantees.
 */
package logic.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import logic.board.AbstractSudokuBoard;
import logic.board.Cell;
import logic.board.DiagonalSudokuBoard;
import logic.board.StandardSudokuBoard;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link BacktrackingSolver} on Standard and Diagonal boards, multi-solution cases,
 * and unsolvable/conflicting edge cases.
 */
class BacktrackingSolverTest {

    private static final int[][] STANDARD_PUZZLE = {
        {5, 3, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] DIAGONAL_PUZZLE = {
        {0, 0, 0, 0, 0, 0, 0, 8, 9},
        {0, 0, 6, 0, 0, 0, 0, 2, 0},
        {7, 8, 0, 0, 0, 0, 0, 5, 0},
        {2, 0, 0, 0, 0, 0, 0, 0, 0},
        {3, 0, 8, 0, 7, 0, 0, 0, 4},
        {0, 9, 7, 0, 0, 0, 0, 0, 2},
        {0, 0, 1, 6, 0, 8, 2, 0, 0},
        {8, 3, 0, 5, 0, 7, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 4, 0}
    };

    @Test
    void testSolvesUniqueStandardAndDiagonalPuzzles() {
        BacktrackingSolver solver = new BacktrackingSolver();

        StandardSudokuBoard std = new StandardSudokuBoard(STANDARD_PUZZLE);
        assertTrue(solver.hasUniqueSolution(std));
        Optional<AbstractSudokuBoard> solvedStd = solver.findSolution(std);
        assertTrue(solvedStd.isPresent());
        assertTrue(solvedStd.get().isSolved());
        assertEquals(Cell.EMPTY_VALUE, std.getValue(0, 2));

        assertTrue(solver.solve(std));
        assertTrue(std.isSolved());

        DiagonalSudokuBoard diag = new DiagonalSudokuBoard(DIAGONAL_PUZZLE);
        assertTrue(solver.hasUniqueSolution(diag));
        assertTrue(solver.solve(diag));
        assertTrue(diag.isSolved());
    }

    @Test
    void testDetectsMultipleSolutionsAndUnsolvableBoardsWithoutMutating() {
        BacktrackingSolver solver = new BacktrackingSolver();

        StandardSudokuBoard emptyBoard = new StandardSudokuBoard();
        assertEquals(2, solver.countSolutions(emptyBoard, 2));
        assertFalse(solver.hasUniqueSolution(emptyBoard));

        // Conflicting board returns 0 solutions and leaves board unchanged
        StandardSudokuBoard conflicting = new StandardSudokuBoard();
        conflicting.setValue(0, 0, 5);
        conflicting.setValue(0, 1, 5);
        assertEquals(0, solver.countSolutions(conflicting, 2));
        assertFalse(solver.isSolvable(conflicting));
        assertFalse(solver.solve(conflicting));

        // Unsolvable non-conflicting setup: block all values for (0,0)
        StandardSudokuBoard deadEnd = new StandardSudokuBoard();
        deadEnd.setFixedClue(0, 1, 1);
        deadEnd.setFixedClue(0, 2, 2);
        deadEnd.setFixedClue(0, 3, 3);
        deadEnd.setFixedClue(1, 0, 4);
        deadEnd.setFixedClue(2, 0, 5);
        deadEnd.setFixedClue(1, 1, 6);
        deadEnd.setFixedClue(1, 2, 7);
        deadEnd.setFixedClue(2, 1, 8);
        deadEnd.setFixedClue(2, 2, 9);
        assertFalse(solver.solve(deadEnd));
        assertEquals(Cell.EMPTY_VALUE, deadEnd.getValue(0, 0));

        assertThrows(IllegalArgumentException.class, () -> solver.countSolutions(emptyBoard, 0));
    }
}
