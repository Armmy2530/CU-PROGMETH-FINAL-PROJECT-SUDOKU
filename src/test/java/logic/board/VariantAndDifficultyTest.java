/*
 * Unit tests for VariantType factory, Difficulty presets, and ConstraintGroup.
 */
package logic.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link VariantType}, {@link Difficulty}, and {@link ConstraintGroup}.
 */
class VariantAndDifficultyTest {

    @Test
    void testVariantTypeFactoryCreatesExpectedSubclasses() {
        AbstractSudokuBoard std = VariantType.STANDARD.createEmptyBoard();
        AbstractSudokuBoard diag = VariantType.DIAGONAL.createEmptyBoard();

        assertInstanceOf(StandardSudokuBoard.class, std);
        assertInstanceOf(DiagonalSudokuBoard.class, diag);
        assertFalse(VariantType.STANDARD.getDisplayName().isBlank());
        assertFalse(VariantType.DIAGONAL.getDescription().isBlank());
    }

    @Test
    void testDifficultyPresetsOrdering() {
        assertTrue(Difficulty.EASY.getTargetClues() > Difficulty.MEDIUM.getTargetClues());
        assertTrue(Difficulty.MEDIUM.getTargetClues() > Difficulty.HARD.getTargetClues());
        assertTrue(Difficulty.HARD.getTargetClues() > Difficulty.EVIL.getTargetClues());
        assertEquals(3, Difficulty.MEDIUM.getDefaultMistakeLimit());
    }

    @Test
    void testConstraintGroupValidationAndContains() {
        BoardPosition p1 = new BoardPosition(0, 0);
        BoardPosition p2 = new BoardPosition(1, 1);
        ConstraintGroup group = new ConstraintGroup(
            "Test Diagonal",
            ConstraintGroupType.DIAGONAL,
            List.of(p1, p2)
        );
        assertTrue(group.contains(p1));
        assertFalse(group.contains(new BoardPosition(0, 1)));
        assertEquals(ConstraintGroupType.DIAGONAL, group.getType());

        assertThrows(
            IllegalArgumentException.class,
            () -> new ConstraintGroup("", ConstraintGroupType.ROW, List.of(p1))
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> new ConstraintGroup("Row", ConstraintGroupType.ROW, List.of())
        );
    }
}
