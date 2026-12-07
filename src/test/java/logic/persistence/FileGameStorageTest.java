/*
 * Unit tests for FileGameStorage save/load round-trips and puzzle import/export.
 */
package logic.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.DiagonalSudokuBoard;
import logic.board.Difficulty;
import logic.board.VariantType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies {@link FileGameStorage} round-trips and malformed-input error handling.
 */
class FileGameStorageTest {

    @TempDir
    private Path tempDir;

    @Test
    void testSaveAndLoadGameSnapshotRoundTrip() throws Exception {
        FileGameStorage storage = new FileGameStorage();
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        board.setFixedClue(0, 0, 1);
        board.setValue(0, 1, 2);
        board.getCell(0, 2).setNotes(Set.of(3, 6));

        int[][] solution = {
            {1, 2, 3, 4, 5, 6, 7, 8, 9},
            {4, 5, 6, 7, 8, 9, 1, 2, 3},
            {7, 8, 9, 1, 2, 3, 4, 5, 6},
            {2, 1, 4, 3, 6, 5, 8, 9, 7},
            {3, 6, 8, 9, 7, 2, 5, 1, 4},
            {5, 9, 7, 8, 1, 4, 6, 3, 2},
            {9, 4, 1, 6, 3, 8, 2, 7, 5},
            {8, 3, 2, 5, 4, 7, 9, 6, 1},
            {6, 7, 5, 2, 9, 1, 3, 4, 8}
        };
        DiagonalSudokuBoard solBoard = new DiagonalSudokuBoard(solution);

        GameSnapshot original = GameSnapshot.fromBoard(
            board,
            solBoard,
            Difficulty.HARD,
            "PLAYING",
            1,
            3,
            2,
            145L
        );

        Path saveFile = tempDir.resolve("saves").resolve("autosave.sudoku");
        storage.saveGame(original, saveFile);
        assertTrue(storage.hasSavedGame(saveFile));

        GameSnapshot loaded = storage.loadGame(saveFile);
        assertEquals(original, loaded);
        assertEquals(Map.of(new BoardPosition(0, 2), Set.of(3, 6)), loaded.getNotes());

        storage.deleteSavedGame(saveFile);
        assertFalse(storage.hasSavedGame(saveFile));
    }

    @Test
    void testExportImportAndRawPuzzleStringParsing() throws Exception {
        FileGameStorage storage = new FileGameStorage();
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        board.setFixedClue(0, 0, 1);
        board.setFixedClue(4, 4, 7);

        Path exportPath = tempDir.resolve("puzzle.txt");
        storage.exportPuzzle(board, exportPath);
        AbstractSudokuBoard imported = storage.importPuzzle(exportPath);

        assertEquals(VariantType.DIAGONAL, imported.getVariantType());
        assertEquals(1, imported.getValue(0, 0));
        assertTrue(imported.getCell(0, 0).isFixed());
        assertEquals(7, imported.getValue(4, 4));

        String raw81 = "53..7...."
            + "6..195..."
            + ".98....6."
            + "8...6...3"
            + "4..8.3..1"
            + "7...2...6"
            + ".6....28."
            + "...419..5"
            + "....8..79";
        AbstractSudokuBoard parsed = storage.parsePuzzleString(VariantType.STANDARD, raw81);
        assertEquals(5, parsed.getValue(0, 0));
        assertTrue(parsed.getCell(0, 0).isFixed());
        assertEquals(0, parsed.getValue(0, 2));

        Path rawFile = tempDir.resolve("raw.txt");
        Files.writeString(rawFile, "# sample comment\n" + raw81);
        AbstractSudokuBoard importedRaw = storage.importPuzzle(rawFile);
        assertEquals(5, importedRaw.getValue(0, 0));
    }

    @Test
    void testMalformedInputRaisesStorageException() throws Exception {
        FileGameStorage storage = new FileGameStorage();
        assertThrows(
            StorageException.class,
            () -> storage.parsePuzzleString(VariantType.STANDARD, "123")
        );
        assertThrows(
            StorageException.class,
            () -> storage.loadGame(tempDir.resolve("missing.sudoku"))
        );

        Path corrupt = tempDir.resolve("corrupt.sudoku");
        Files.writeString(corrupt, "bad_line_without_equals\n");
        assertThrows(StorageException.class, () -> storage.loadGame(corrupt));
    }
}
