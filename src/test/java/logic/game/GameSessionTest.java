/*
 * Unit tests for GameSession lifecycle, mistake limits, undo/redo, hints, board creator,
 * and snapshot persistence integration.
 */
package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.StandardSudokuBoard;
import logic.board.VariantType;
import logic.persistence.FileGameStorage;
import logic.solver.BacktrackingSolver;
import logic.solver.HintEngine;
import logic.solver.HintStep;
import logic.solver.PuzzleGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies {@link GameSession} state transitions, mistake limits, Board Creator, hints,
 * autosave, and pause/resume.
 */
class GameSessionTest {

    private static final int[][] ALMOST_SOLVED = {
        {0, 3, 4, 6, 7, 8, 9, 1, 2},
        {6, 7, 2, 1, 9, 5, 3, 4, 8},
        {1, 9, 8, 3, 4, 2, 5, 6, 7},
        {8, 5, 9, 7, 6, 1, 4, 2, 3},
        {4, 2, 6, 8, 5, 3, 7, 9, 1},
        {7, 1, 3, 9, 2, 4, 8, 5, 6},
        {9, 6, 1, 5, 3, 7, 2, 8, 4},
        {2, 8, 7, 4, 1, 9, 6, 3, 5},
        {3, 4, 5, 2, 8, 6, 1, 7, 9}
    };

    @TempDir
    private Path tempDir;

    @Test
    void testPlacementMistakesUndoRedoPauseAndVictory() {
        GameSession session = new GameSession(
            new BacktrackingSolver(),
            new HintEngine(),
            new PuzzleGenerator(new BacktrackingSolver(), new java.util.Random(7L)),
            new GameTimer()
        );
        List<GameStatus> statuses = new ArrayList<>();
        List<Boolean> completions = new ArrayList<>();
        session.addListener(new GameStateListener() {
            @Override
            public void onStatusChanged(GameStatus newStatus) {
                statuses.add(newStatus);
            }

            @Override
            public void onGameCompleted(boolean isVictory, long elapsedSeconds, int mistakes) {
                completions.add(isVictory);
            }
        });

        session.startGameFromPuzzle(new StandardSudokuBoard(ALMOST_SOLVED), Difficulty.EASY);
        assertEquals(GameStatus.PLAYING, session.getStatus());

        // Toggle note, then undo
        session.setInputMode(InputMode.NOTE);
        assertTrue(session.applyInput(0, 0, 5));
        assertTrue(session.getBoard().getCell(0, 0).hasNote(5));
        assertTrue(session.undo());
        assertFalse(session.getBoard().getCell(0, 0).hasNote(5));

        // Pause & resume guard gameplay edits
        session.pause();
        assertEquals(GameStatus.PAUSED, session.getStatus());
        assertFalse(session.placeDigit(0, 0, 5));
        session.resume();
        assertEquals(GameStatus.PLAYING, session.getStatus());

        // Wrong digit increments mistakes, undo removes digit, right digit wins
        session.setInputMode(InputMode.PEN);
        assertTrue(session.applyInput(0, 0, 9));
        assertEquals(1, session.getMistakes());
        assertTrue(session.undo());
        assertTrue(session.placeDigit(0, 0, 5));
        assertEquals(GameStatus.WON, session.getStatus());
        assertEquals(List.of(true), completions);
        assertTrue(statuses.contains(GameStatus.PAUSED));
        session.shutdown();
    }

    @Test
    void testMistakeLimitCausesLossAndAutosaveRestoresSession() throws Exception {
        GameSession session = new GameSession();
        Path autosave = tempDir.resolve("autosave.sudoku");
        FileGameStorage storage = new FileGameStorage();
        session.configureAutosave(storage, autosave);

        session.startGameFromPuzzle(new StandardSudokuBoard(ALMOST_SOLVED), Difficulty.MEDIUM);
        assertTrue(storage.hasSavedGame(autosave));

        Optional<HintStep> hint = session.requestHint();
        assertTrue(hint.isPresent());
        assertEquals(1, session.getHintsUsed());
        assertEquals(Cell.EMPTY_VALUE, session.getBoard().getValue(0, 0));

        // Exhaust mistake limit (3)
        session.placeDigit(0, 0, 9);
        session.placeDigit(0, 0, 8);
        session.placeDigit(0, 0, 7);
        assertEquals(GameStatus.LOST, session.getStatus());

        GameSession restored = new GameSession();
        restored.loadFrom(storage, autosave);
        assertEquals(GameStatus.LOST, restored.getStatus());
        assertEquals(3, restored.getMistakes());

        session.shutdown();
        restored.shutdown();
    }

    @Test
    void testBoardCreatorValidationAndTransitionToPlay() {
        GameSession session = new GameSession();
        session.enterBoardCreator(VariantType.STANDARD);
        assertEquals(GameStatus.CREATING_BOARD, session.getStatus());

        // Conflicting creator board fails validation
        session.setCreatorCell(0, 0, 5);
        session.setCreatorCell(0, 1, 5);
        BoardValidationResult invalid = session.validateCreatorBoard();
        assertFalse(invalid.isValid());
        assertFalse(invalid.getConflictingPositions().isEmpty());
        assertThrows(IllegalStateException.class, () -> session.playCreatorBoard(Difficulty.EASY));

        // Load almost-solved grid into creator mode -> valid & playable
        session.getBoard().loadFromMatrix(ALMOST_SOLVED, false);
        BoardValidationResult valid = session.validateCreatorBoard();
        assertTrue(valid.isValid());
        assertTrue(valid.hasUniqueSolution());
        assertEquals(80, valid.getClueCount());

        session.playCreatorBoard(Difficulty.HARD);
        assertEquals(GameStatus.PLAYING, session.getStatus());
        assertNotNull(session.getSolutionBoard());
        assertTrue(session.requestAndApplyHint().isPresent());
        assertEquals(GameStatus.WON, session.getStatus());
        session.shutdown();
    }
}
