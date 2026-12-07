/*
 * Unit tests for reversible cell and hint commands in logic.command.
 */
package logic.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.StandardSudokuBoard;
import logic.solver.HintStep;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link SetValueCommand}, {@link ToggleNoteCommand}, {@link EraseCellCommand},
 * and {@link ApplyHintCommand} execution and lossless undo.
 */
class CellCommandsTest {

    @Test
    void testSetValueCommandClearsPeerNotesAndRestoresOnUndo() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        BoardPosition target = new BoardPosition(0, 0);
        BoardPosition peer = new BoardPosition(0, 5);
        board.getCell(target).addNote(3);
        board.getCell(target).addNote(7);
        board.getCell(peer).addNote(7);
        board.getCell(peer).addNote(9);

        SetValueCommand cmd = new SetValueCommand(board, target, 7);
        assertTrue(cmd.execute());
        assertEquals(7, board.getValue(0, 0));
        assertTrue(board.getCell(target).getNotes().isEmpty());
        assertFalse(board.getCell(peer).hasNote(7));
        assertTrue(board.getCell(peer).hasNote(9));

        cmd.undo();
        assertEquals(Cell.EMPTY_VALUE, board.getValue(0, 0));
        assertEquals(Set.of(3, 7), board.getCell(target).getNotes());
        assertEquals(Set.of(7, 9), board.getCell(peer).getNotes());
    }

    @Test
    void testFixedCellRejectsModificationAndNoOpReturnsFalse() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        board.setFixedClue(1, 1, 4);

        assertFalse(new SetValueCommand(board, new BoardPosition(1, 1), 5).execute());
        assertFalse(new EraseCellCommand(board, new BoardPosition(1, 1)).execute());
        assertFalse(new ToggleNoteCommand(board, new BoardPosition(1, 1), 2).execute());
        assertFalse(new EraseCellCommand(board, new BoardPosition(2, 2)).execute());
    }

    @Test
    void testToggleNoteAndEraseCommands() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        BoardPosition pos = new BoardPosition(3, 3);

        ToggleNoteCommand addNote = new ToggleNoteCommand(board, pos, 5);
        assertTrue(addNote.execute());
        assertTrue(board.getCell(pos).hasNote(5));
        addNote.undo();
        assertFalse(board.getCell(pos).hasNote(5));

        board.setValue(3, 3, 8);
        assertFalse(new ToggleNoteCommand(board, pos, 2).execute());

        EraseCellCommand erase = new EraseCellCommand(board, pos);
        assertTrue(erase.execute());
        assertTrue(board.getCell(pos).isEmpty());
        erase.undo();
        assertEquals(8, board.getValue(3, 3));
    }

    @Test
    void testApplyHintCommandForPlacementAndElimination() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        BoardPosition p1 = new BoardPosition(0, 0);
        HintStep placement = HintStep.placement("Naked Single", p1, 6, Set.of(), "Only 6 fits");
        ApplyHintCommand placeCmd = new ApplyHintCommand(board, placement);

        assertTrue(placeCmd.execute());
        assertEquals(6, board.getValue(0, 0));
        placeCmd.undo();
        assertTrue(board.getCell(p1).isEmpty());

        BoardPosition p2 = new BoardPosition(0, 1);
        board.getCell(p2).setNotes(Set.of(2, 4, 8));
        HintStep elim = HintStep.elimination(
            "Naked Pair",
            Map.of(p2, Set.of(4, 8)),
            Set.of(),
            "Remove 4 and 8"
        );
        ApplyHintCommand elimCmd = new ApplyHintCommand(board, elim);
        assertTrue(elimCmd.execute());
        assertEquals(Set.of(2), board.getCell(p2).getNotes());
        elimCmd.undo();
        assertEquals(Set.of(2, 4, 8), board.getCell(p2).getNotes());
    }
}
