/*
 * Unit tests for each concrete HintStrategy implementation across Standard and Diagonal boards.
 */
package logic.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.DiagonalSudokuBoard;
import logic.board.VariantType;
import logic.persistence.FileGameStorage;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link NakedSingleStrategy}, {@link HiddenSingleStrategy},
 * {@link NakedPairStrategy}, {@link PointingPairStrategy}, and {@link SolverFallbackStrategy}.
 */
class HintStrategiesTest {

    private static final String NAKED_SINGLE_PUZZLE =
        "534078902672190348198300567850760420426853790013920850061537284280419635305286079";
    private static final String HIDDEN_SINGLE_PUZZLE =
        "030070900602005040008002007800700020000053700710920050000530080207410600040000000";
    private static final String NAKED_PAIR_PUZZLE =
        "504608002602000308008002060809061020020800000000920800961000280287019605345286179";
    private static final String POINTING_PAIR_PUZZLE =
        "504078900070195048098042507850761400400853700000924856900507084080409605045286079";
    private static final String DIAGONAL_HIDDEN_PUZZLE =
        "100006780000009000080020450210005807008000500500000000000000205030500901000000348";

    private final FileGameStorage storage = new FileGameStorage();

    @Test
    void testNakedSingleStrategy() throws Exception {
        AbstractSudokuBoard board = storage.parsePuzzleString(
            VariantType.STANDARD,
            NAKED_SINGLE_PUZZLE
        );
        Optional<HintStep> hint = new NakedSingleStrategy().findHint(board);

        assertTrue(hint.isPresent());
        assertEquals("Naked Single", hint.get().getStrategyName());
        assertEquals(HintActionType.SET_VALUE, hint.get().getActionType());
        assertEquals(new BoardPosition(0, 3), hint.get().getTargetPosition());
        assertEquals(6, hint.get().getSuggestedValue());
    }

    @Test
    void testHiddenSingleOnStandardAndDiagonalBoard() throws Exception {
        AbstractSudokuBoard standard = storage.parsePuzzleString(
            VariantType.STANDARD,
            HIDDEN_SINGLE_PUZZLE
        );
        HintEngine engine = new HintEngine();
        Optional<HintStep> stdHint = engine.findHint(standard);

        assertTrue(stdHint.isPresent());
        assertEquals("Hidden Single", stdHint.get().getStrategyName());
        assertEquals(new BoardPosition(0, 8), stdHint.get().getTargetPosition());
        assertEquals(2, stdHint.get().getSuggestedValue());

        AbstractSudokuBoard diagonal = storage.parsePuzzleString(
            VariantType.DIAGONAL,
            DIAGONAL_HIDDEN_PUZZLE
        );
        Optional<HintStep> diagHint = engine.findHint(diagonal);

        assertTrue(diagHint.isPresent());
        assertEquals("Hidden Single", diagHint.get().getStrategyName());
        assertEquals(new BoardPosition(1, 1), diagHint.get().getTargetPosition());
        assertEquals(5, diagHint.get().getSuggestedValue());
        assertTrue(diagHint.get().getExplanation().contains("Main Diagonal"));
    }

    @Test
    void testNakedPairAndPointingPairEliminationStrategies() throws Exception {
        HintEngine engine = new HintEngine();

        AbstractSudokuBoard nakedPairBoard = storage.parsePuzzleString(
            VariantType.STANDARD,
            NAKED_PAIR_PUZZLE
        );
        Optional<HintStep> npHint = engine.findHint(nakedPairBoard);
        assertTrue(npHint.isPresent());
        assertEquals("Naked Pair", npHint.get().getStrategyName());
        assertEquals(HintActionType.ELIMINATE_CANDIDATES, npHint.get().getActionType());
        assertFalse(npHint.get().getEliminations().isEmpty());

        AbstractSudokuBoard pointingPairBoard = storage.parsePuzzleString(
            VariantType.STANDARD,
            POINTING_PAIR_PUZZLE
        );
        Optional<HintStep> ppHint = engine.findHint(pointingPairBoard);
        assertTrue(ppHint.isPresent());
        assertEquals("Pointing Pair", ppHint.get().getStrategyName());
        assertEquals(HintActionType.ELIMINATE_CANDIDATES, ppHint.get().getActionType());
        assertFalse(ppHint.get().getEliminations().isEmpty());
    }

    @Test
    void testSolverFallbackStrategyWorksOnSparseDiagonalBoard() {
        DiagonalSudokuBoard sparse = new DiagonalSudokuBoard();
        sparse.setFixedClue(0, 0, 1);
        Optional<HintStep> hint = new SolverFallbackStrategy(new BacktrackingSolver())
            .findHint(sparse);

        assertTrue(hint.isPresent());
        assertEquals("Solver Deduction", hint.get().getStrategyName());
        assertEquals(HintActionType.SET_VALUE, hint.get().getActionType());
        assertTrue(sparse.isValidDigit(hint.get().getSuggestedValue()));
    }
}
