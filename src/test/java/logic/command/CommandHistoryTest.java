/*
 * Unit tests for CommandHistory undo/redo stack invariants.
 */
package logic.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.StandardSudokuBoard;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link CommandHistory} stack ordering, redo clearing on new edits, and clear().
 */
class CommandHistoryTest {

    @Test
    void testUndoRedoLifecycleAndRedoStackInvalidation() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        CommandHistory history = new CommandHistory();

        BoardPosition p1 = new BoardPosition(0, 0);
        BoardPosition p2 = new BoardPosition(0, 1);

        assertTrue(history.executeCommand(new SetValueCommand(board, p1, 3)));
        assertTrue(history.executeCommand(new SetValueCommand(board, p2, 5)));
        assertEquals(2, history.getUndoCount());
        assertFalse(history.canRedo());

        assertTrue(history.undo());
        assertEquals(Cell.EMPTY_VALUE, board.getValue(0, 1));
        assertTrue(history.canRedo());
        assertEquals(1, history.getRedoCount());

        // Redoing restores the value
        assertTrue(history.redo());
        assertEquals(5, board.getValue(0, 1));
        assertFalse(history.canRedo());

        // Undoing then executing a brand-new command clears redo stack
        assertTrue(history.undo());
        assertTrue(history.executeCommand(new SetValueCommand(board, p2, 9)));
        assertFalse(history.canRedo());
        assertEquals(9, board.getValue(0, 1));

        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void testNoOpCommandIsNotPushedAndNullThrows() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        CommandHistory history = new CommandHistory();

        assertFalse(history.executeCommand(new EraseCellCommand(board, new BoardPosition(0, 0))));
        assertFalse(history.canUndo());
        assertFalse(history.undo());
        assertFalse(history.redo());
        assertThrows(IllegalArgumentException.class, () -> history.executeCommand(null));
    }
}
