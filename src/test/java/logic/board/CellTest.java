/*
 * Unit tests for Cell state invariants, fixed-clue protection, and pencil-mark notes.
 */
package logic.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link Cell} encapsulation, fixed-cell lock behavior, copy constructor, and notes.
 */
class CellTest {

    @Test
    void testEditableCellValueAndNotesLifecycle() {
        Cell cell = new Cell(1, 2);
        assertTrue(cell.isEmpty());
        assertFalse(cell.isFixed());

        cell.setValue(5);
        assertEquals(5, cell.getValue());
        assertFalse(cell.isEmpty());

        assertTrue(cell.toggleNote(3));
        assertTrue(cell.hasNote(3));
        assertFalse(cell.toggleNote(3));
        assertFalse(cell.hasNote(3));

        cell.addNote(7);
        cell.addNote(2);
        assertEquals(Set.of(2, 7), cell.getNotes());
        cell.clearNotes();
        assertTrue(cell.getNotes().isEmpty());
    }

    @Test
    void testFixedCellProtectsAgainstGameplayOverwrite() {
        Cell fixed = new Cell(0, 0, 9, true);
        assertTrue(fixed.isFixed());
        assertThrows(IllegalStateException.class, () -> fixed.setValue(4));

        fixed.forceSetValue(0, false);
        assertFalse(fixed.isFixed());
        assertTrue(fixed.isEmpty());
    }

    @Test
    void testCopyConstructorDeepCopiesNotesAndRejectsInvalidInputs() {
        Cell original = new Cell(3, 4);
        original.addNote(1);
        original.addNote(6);
        Cell clone = new Cell(original);
        original.removeNote(1);

        assertEquals(Set.of(1, 6), clone.getNotes());
        assertThrows(IllegalArgumentException.class, () -> new Cell(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> clone.addNote(0));
        assertThrows(IllegalArgumentException.class, () -> clone.setValue(-2));
        assertThrows(IllegalArgumentException.class, () -> new Cell(null));
    }
}
