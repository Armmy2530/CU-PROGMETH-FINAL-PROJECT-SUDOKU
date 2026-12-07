/*
 * Unit tests for DiagonalSudokuBoard diagonal constraints, peers, and highlight groups.
 */
package logic.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link DiagonalSudokuBoard} diagonal peer topology, conflict checks, and
 * highlight metadata compared to Standard Sudoku.
 */
class DiagonalSudokuBoardTest {

    private static final int[][] SOLVED_DIAGONAL_GRID = {
        {1, 2, 3, 4, 5, 6, 7, 8, 9},
        {4, 5, 6, 7, 8, 9, 1, 2, 3},
        {7, 8, 9, 1, 2, 3, 4, 5, 6},
        {2, 1, 4, 3, 6, 5, 8, 9, 7},
        {3, 6, 8, 9, 7, 2, 5, 1, 4},
        {5, 9, 7, 8, 1, 4, 6, 3, 2},
        {9, 4, 1, 6, 3, 8, 2, 7, 5},
        {8, 3, 2, 5, 4, 7, 9, 6, 1},
        {6, 7, 5, 2, 9, 1, 3, 4, 8}
    };

    @Test
    void testDiagonalGroupsAndExpandedPeerCounts() {
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        assertEquals(VariantType.DIAGONAL, board.getVariantType());
        assertEquals(29, board.getConstraintGroups().size());
        assertEquals(2, board.getHighlightGroups().size());

        // Center cell (4,4) lies on BOTH main and anti-diagonals -> 20 + 12 = 32 peers.
        assertEquals(32, board.getPeerPositions(4, 4).size());
        // Corner (0,0) lies on main diagonal -> 20 + 6 non-box diagonal peers = 26 peers.
        assertEquals(26, board.getPeerPositions(0, 0).size());
        // Off-diagonal cell (0,1) keeps 20 peers.
        assertEquals(20, board.getPeerPositions(0, 1).size());

        assertTrue(board.isOnMainDiagonal(0, 0));
        assertTrue(board.isOnAntiDiagonal(0, 8));
        assertTrue(board.isOnAnyDiagonal(4, 4));
        assertFalse(board.isOnAnyDiagonal(0, 1));
    }

    @Test
    void testDiagonalConflictDetectionEvenAcrossDifferentBoxesAndRows() {
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        board.setValue(0, 0, 7);

        // (8,8) is in a different row, column, and box, yet shares Main Diagonal.
        assertFalse(board.isValidPlacement(8, 8, 7));
        board.setValue(8, 8, 7);
        assertTrue(board.hasAnyConflict());
        assertEquals(Set.of(new BoardPosition(8, 8)), board.getConflictingPositions(0, 0));

        // Anti-diagonal conflict between (0,8) and (8,0)
        board.setValue(0, 8, 4);
        assertFalse(board.isValidPlacement(8, 0, 4));
    }

    @Test
    void testSolvedDiagonalGridPassesValidationAndCopiesProperly() {
        DiagonalSudokuBoard board = new DiagonalSudokuBoard(SOLVED_DIAGONAL_GRID);
        assertTrue(board.isSolved());
        DiagonalSudokuBoard copy = board.copy();
        assertEquals(board, copy);
        assertEquals(VariantType.DIAGONAL, copy.getVariantType());
    }
}
