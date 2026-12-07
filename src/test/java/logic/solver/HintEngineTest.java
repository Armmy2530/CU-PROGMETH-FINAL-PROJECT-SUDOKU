/*
 * Unit tests for HintEngine strategy ordering, elimination chaining, and traceSolutionHints.
 */
package logic.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import logic.board.AbstractSudokuBoard;
import logic.board.Cell;
import logic.board.StandardSudokuBoard;
import logic.board.VariantType;
import logic.persistence.FileGameStorage;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link HintEngine} hint selection, placement resolution, tracing, and immutability.
 */
class HintEngineTest {

    private static final String NAKED_PAIR_PUZZLE =
        "504608002602000308008002060809061020020800000000920800961000280287019605345286179";

    @Test
    void testFindPlacementHintChainsEliminationsAndDoesNotMutateBoard() throws Exception {
        AbstractSudokuBoard board = new FileGameStorage().parsePuzzleString(
            VariantType.STANDARD,
            NAKED_PAIR_PUZZLE
        );
        AbstractSudokuBoard snapshotBefore = board.copy();
        HintEngine engine = new HintEngine();

        Optional<HintStep> firstHint = engine.findHint(board);
        assertTrue(firstHint.isPresent());
        assertEquals(HintActionType.ELIMINATE_CANDIDATES, firstHint.get().getActionType());

        Optional<HintStep> placementHint = engine.findPlacementHint(board);
        assertTrue(placementHint.isPresent());
        assertEquals(HintActionType.SET_VALUE, placementHint.get().getActionType());
        assertEquals(snapshotBefore, board);
    }

    @Test
    void testTraceSolutionHintsAdvancesWithoutMutatingOriginal() throws Exception {
        AbstractSudokuBoard board = new FileGameStorage().parsePuzzleString(
            VariantType.STANDARD,
            NAKED_PAIR_PUZZLE
        );
        int initialEmpty = board.countEmptyCells();
        HintEngine engine = new HintEngine();

        List<HintStep> trace = engine.traceSolutionHints(board, 8);
        assertFalse(trace.isEmpty());
        assertTrue(trace.size() <= 8);
        assertEquals(initialEmpty, board.countEmptyCells());
        assertTrue(trace.get(0).toDetailedString().contains("Strategy"));
    }

    @Test
    void testEmptyResultsOnSolvedOrConflictingBoardsAndArgValidation() {
        HintEngine engine = new HintEngine();
        StandardSudokuBoard board = new StandardSudokuBoard();
        new BacktrackingSolver().solve(board);
        assertTrue(engine.findHint(board).isEmpty());

        StandardSudokuBoard conflict = new StandardSudokuBoard();
        conflict.setValue(0, 0, 1);
        conflict.setValue(0, 1, 1);
        assertTrue(engine.findHint(conflict).isEmpty());
        assertEquals(Cell.EMPTY_VALUE, conflict.getValue(0, 2));

        assertThrows(IllegalArgumentException.class, () -> engine.findHint(null));
        assertThrows(IllegalArgumentException.class, () -> engine.traceSolutionHints(board, 0));
    }
}
