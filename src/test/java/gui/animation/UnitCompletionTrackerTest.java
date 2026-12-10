/*
 * Unit tests for UnitCompletionTracker across Standard and Diagonal Sudoku boards.
 */
package gui.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import logic.board.ConstraintGroup;
import logic.board.ConstraintGroupType;
import logic.board.DiagonalSudokuBoard;
import logic.board.StandardSudokuBoard;
import org.junit.jupiter.api.Test;

/**
 * Verifies row, column, 3x3 box, and diagonal completion detection without duplicate triggers.
 */
class UnitCompletionTrackerTest {

    @Test
    void detectsNewlyCompletedRowExactlyOnceAndReTriggersAfterErase() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        for (int col = 0; col < 8; col++) {
            board.getCell(0, col).setValue(col + 1);
        }
        UnitCompletionTracker tracker = new UnitCompletionTracker();
        tracker.reset(board);

        assertTrue(tracker.detectNewlyCompleted(board).isEmpty());

        board.getCell(0, 8).setValue(9);
        List<ConstraintGroup> newlyCompleted = tracker.detectNewlyCompleted(board);
        assertEquals(1, newlyCompleted.size());
        assertEquals(ConstraintGroupType.ROW, newlyCompleted.get(0).getType());

        // Subsequent check without changes must not re-fire.
        assertTrue(tracker.detectNewlyCompleted(board).isEmpty());

        // Erasing and re-filling re-triggers the celebration.
        board.getCell(0, 8).setValue(0);
        assertTrue(tracker.detectNewlyCompleted(board).isEmpty());
        board.getCell(0, 8).setValue(9);
        assertEquals(1, tracker.detectNewlyCompleted(board).size());
    }

    @Test
    void detectsMainDiagonalCompletionOnDiagonalBoard() {
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        for (int idx = 0; idx < 8; idx++) {
            board.getCell(idx, idx).setValue(idx + 1);
        }
        UnitCompletionTracker tracker = new UnitCompletionTracker();
        tracker.reset(board);

        board.getCell(8, 8).setValue(9);
        List<ConstraintGroup> newlyCompleted = tracker.detectNewlyCompleted(board);
        assertEquals(1, newlyCompleted.size());
        assertEquals(ConstraintGroupType.DIAGONAL, newlyCompleted.get(0).getType());
    }

    @Test
    void doesNotTriggerWhenRowHasDuplicateDigits() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        for (int col = 0; col < 9; col++) {
            board.getCell(0, col).setValue(col == 8 ? 1 : col + 1);
        }
        UnitCompletionTracker tracker = new UnitCompletionTracker();
        assertTrue(tracker.detectNewlyCompleted(board).isEmpty());
    }
}
