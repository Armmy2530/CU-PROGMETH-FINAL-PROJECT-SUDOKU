/*
 * Unit tests for StandardSudokuBoard geometry, constraints, peers, conflicts, and solve state.
 */
package logic.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link StandardSudokuBoard} constraint groups, peer calculation, candidates,
 * conflict detection, remaining digit counts, and defensive copying.
 */
class StandardSudokuBoardTest {

    private static final int[][] SOLVED_GRID = {
        {5, 3, 4, 6, 7, 8, 9, 1, 2},
        {6, 7, 2, 1, 9, 5, 3, 4, 8},
        {1, 9, 8, 3, 4, 2, 5, 6, 7},
        {8, 5, 9, 7, 6, 1, 4, 2, 3},
        {4, 2, 6, 8, 5, 3, 7, 9, 1},
        {7, 1, 3, 9, 2, 4, 8, 5, 6},
        {9, 6, 1, 5, 3, 7, 2, 8, 4},
        {2, 8, 7, 4, 1, 9, 6, 3, 5},
        {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    @Test
    void testConstraintGroupsAndPeerCount() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        assertEquals(VariantType.STANDARD, board.getVariantType());
        assertEquals(27, board.getConstraintGroups().size());
        assertTrue(board.getHighlightGroups().isEmpty());
        assertEquals(20, board.getPeerPositions(0, 0).size());
        assertEquals(20, board.getPeerPositions(4, 4).size());
    }

    @Test
    void testSolvedBoardConflictsCandidatesAndRemainingCounts() {
        StandardSudokuBoard board = new StandardSudokuBoard(SOLVED_GRID);
        assertTrue(board.isFull());
        assertFalse(board.hasAnyConflict());
        assertTrue(board.isSolved());
        assertEquals(0, board.countEmptyCells());
        assertEquals(0, board.countRemainingForDigit(5));

        board.setFixedClue(0, 0, Cell.EMPTY_VALUE);
        assertFalse(board.isSolved());
        assertEquals(Set.of(5), board.getCandidates(0, 0));
        assertEquals(1, board.countRemainingForDigit(5));

        board.setValue(0, 0, 3);
        assertTrue(board.hasAnyConflict());
        assertFalse(board.getConflictingPositions(0, 0).isEmpty());
        assertFalse(board.isSolved());
    }

    @Test
    void testCopyIndependenceAndBoundsChecks() {
        StandardSudokuBoard board = new StandardSudokuBoard(SOLVED_GRID);
        board.setFixedClue(0, 0, Cell.EMPTY_VALUE);
        StandardSudokuBoard copy = board.copy();

        assertEquals(board, copy);
        copy.setValue(0, 0, 5);
        assertEquals(Cell.EMPTY_VALUE, board.getValue(0, 0));
        assertNotEquals(board, copy);

        assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(9, 0));
        assertThrows(IllegalArgumentException.class, () -> board.setValue(0, 0, 10));
    }
}
