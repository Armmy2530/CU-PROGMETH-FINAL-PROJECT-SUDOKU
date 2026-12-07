/*
 * Unit tests for BoardPosition value semantics and coordinate validation.
 */
package logic.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Verifies {@link BoardPosition} bounds validation, 1-based labels, ordering, and equality.
 */
class BoardPositionTest {

    @Test
    void testValidPositionAndDisplayLabel() {
        BoardPosition pos = new BoardPosition(0, 8);
        assertEquals(0, pos.getRow());
        assertEquals(8, pos.getCol());
        assertEquals("R1C9", pos.toDisplayLabel());
        assertEquals("R1C9", pos.toString());
    }

    @Test
    void testRejectsNegativeIndices() {
        assertThrows(IllegalArgumentException.class, () -> new BoardPosition(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new BoardPosition(0, -1));
    }

    @Test
    void testEqualityHashCodeAndComparison() {
        BoardPosition a = new BoardPosition(2, 4);
        BoardPosition b = new BoardPosition(2, 4);
        BoardPosition c = new BoardPosition(2, 5);
        BoardPosition d = new BoardPosition(3, 1);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertTrue(a.compareTo(c) < 0);
        assertTrue(c.compareTo(d) < 0);
    }
}
