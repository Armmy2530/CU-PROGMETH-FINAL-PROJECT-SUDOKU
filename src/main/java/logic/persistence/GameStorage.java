/*
 * Interface abstracting game-state and puzzle file persistence.
 */
package logic.persistence;

import java.nio.file.Path;
import logic.board.AbstractSudokuBoard;
import logic.board.VariantType;

/**
 * Persistence contract for saving/loading game snapshots and importing/exporting puzzles.
 */
public interface GameStorage {

    /**
     * Persists a game snapshot to {@code filePath}.
     *
     * @param snapshot snapshot to save
     * @param filePath destination file path
     * @throws StorageException if writing fails
     */
    void saveGame(GameSnapshot snapshot, Path filePath) throws StorageException;

    /**
     * Loads a previously saved game snapshot from {@code filePath}.
     *
     * @param filePath source file path
     * @return parsed {@link GameSnapshot}
     * @throws StorageException if the file is missing, unreadable, or malformed
     */
    GameSnapshot loadGame(Path filePath) throws StorageException;

    /**
     * Exports a puzzle board definition to {@code filePath}.
     *
     * @param board    puzzle board to export
     * @param filePath destination file path
     * @throws StorageException if writing fails
     */
    void exportPuzzle(AbstractSudokuBoard board, Path filePath) throws StorageException;

    /**
     * Imports a puzzle board from {@code filePath}.
     *
     * @param filePath source file path
     * @return imported board with fixed clues locked
     * @throws StorageException if reading or parsing fails
     */
    AbstractSudokuBoard importPuzzle(Path filePath) throws StorageException;

    /**
     * Parses a raw 81-character puzzle string (digits {@code 1-9}, {@code 0} or {@code .} for empty)
     * into a board of the specified {@code variant}.
     *
     * @param variant    target board variant
     * @param puzzleText raw puzzle string (whitespace ignored)
     * @return populated board with non-zero digits locked as clues
     * @throws StorageException if length or characters are invalid
     */
    AbstractSudokuBoard parsePuzzleString(
        VariantType variant,
        String puzzleText
    ) throws StorageException;

    /**
     * Checks whether a saved game file exists at {@code filePath}.
     *
     * @param filePath path to check
     * @return {@code true} if a regular file exists
     */
    boolean hasSavedGame(Path filePath);

    /**
     * Deletes a saved game file if it exists.
     *
     * @param filePath file to remove
     * @throws StorageException if deletion fails
     */
    void deleteSavedGame(Path filePath) throws StorageException;
}
