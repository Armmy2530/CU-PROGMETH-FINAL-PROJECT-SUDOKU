/*
 * Integration tests verifying FileGameStorage autosave and Board Creator end-to-end flows.
 */
package gui.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.BoardValidationResult;
import logic.game.GameSession;
import logic.game.GameStatus;
import logic.persistence.FileGameStorage;
import logic.persistence.StorageException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies autosave/resume persistence and Board Creator validation-to-play workflow.
 */
class AutosaveWorkflowTest {

    @Test
    void autosavePersistsAndRestoresInProgressSession(@TempDir Path tempDir) throws StorageException {
        Path saveFile = tempDir.resolve("autosave.sudoku");
        FileGameStorage storage = new FileGameStorage();

        GameSession writer = new GameSession();
        writer.configureAutosave(storage, saveFile);
        writer.startNewGame(VariantType.DIAGONAL, Difficulty.EASY);
        writer.pause();
        writer.shutdown();

        assertTrue(Files.isRegularFile(saveFile));

        GameSession reader = new GameSession();
        reader.loadFrom(storage, saveFile);
        assertEquals(VariantType.DIAGONAL, reader.getBoard().getVariantType());
        assertEquals(Difficulty.EASY, reader.getDifficulty());
        assertEquals(GameStatus.PAUSED, reader.getStatus());
        reader.shutdown();
    }

    @Test
    void boardCreatorValidatesAndTransitionsIntoPlayingSession() {
        GameSession session = new GameSession();
        session.enterBoardCreator(VariantType.STANDARD);
        int[][] validPuzzle = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (validPuzzle[r][c] != 0) {
                    session.setCreatorCell(r, c, validPuzzle[r][c]);
                }
            }
        }
        BoardValidationResult result = session.validateCreatorBoard();
        assertTrue(result.isValid());
        assertTrue(result.hasUniqueSolution());

        session.playCreatorBoard(Difficulty.MEDIUM);
        assertEquals(GameStatus.PLAYING, session.getStatus());
        assertEquals(Difficulty.MEDIUM, session.getDifficulty());
        session.shutdown();
    }
}
