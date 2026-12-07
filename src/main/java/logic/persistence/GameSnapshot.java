/*
 * Immutable game-state snapshot DTO used for persistence and session restoration.
 */
package logic.persistence;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.VariantType;

/**
 * Immutable serializable snapshot of an active or paused Sudoku game session.
 */
public final class GameSnapshot {

    private final VariantType variantType;
    private final Difficulty difficulty;
    private final String statusName;
    private final int size;
    private final int[][] values;
    private final boolean[][] fixedFlags;
    private final Map<BoardPosition, Set<Integer>> notes;
    private final int[][] solutionValues;
    private final int mistakes;
    private final int maxMistakes;
    private final int hintsUsed;
    private final long elapsedSeconds;

    /**
     * Creates an immutable game snapshot using defensive copies of all matrices and maps.
     *
     * @param variantType    board variant
     * @param difficulty     difficulty preset
     * @param statusName     serialized session status name
     * @param values         current grid values
     * @param fixedFlags     clue-lock matrix
     * @param notes          pencil notes keyed by coordinate
     * @param solutionValues optional solved grid values (may be {@code null})
     * @param mistakes       mistake count
     * @param maxMistakes    mistake limit
     * @param hintsUsed      hints requested so far
     * @param elapsedSeconds elapsed play time in seconds
     * @throws IllegalArgumentException if required fields or matrix dimensions are invalid
     */
    public GameSnapshot(
        VariantType variantType,
        Difficulty difficulty,
        String statusName,
        int[][] values,
        boolean[][] fixedFlags,
        Map<BoardPosition, Set<Integer>> notes,
        int[][] solutionValues,
        int mistakes,
        int maxMistakes,
        int hintsUsed,
        long elapsedSeconds
    ) {
        if ((variantType == null) || (difficulty == null) || (statusName == null)) {
            throw new IllegalArgumentException("Variant, difficulty, and status must not be null");
        }
        if ((values == null) || (fixedFlags == null) || (values.length == 0)) {
            throw new IllegalArgumentException("Snapshot matrices must be non-empty");
        }
        this.variantType = variantType;
        this.difficulty = difficulty;
        this.statusName = statusName;
        this.size = values.length;
        this.values = copyIntMatrix(values, size);
        this.fixedFlags = copyBooleanMatrix(fixedFlags, size);
        this.notes = freezeNotes(notes);
        this.solutionValues = solutionValues == null ? null : copyIntMatrix(solutionValues, size);
        this.mistakes = Math.max(0, mistakes);
        this.maxMistakes = Math.max(1, maxMistakes);
        this.hintsUsed = Math.max(0, hintsUsed);
        this.elapsedSeconds = Math.max(0L, elapsedSeconds);
    }

    /**
     * Builds a {@link GameSnapshot} directly from a live board and session counters.
     *
     * @param board          current board state
     * @param solutionBoard  optional solved reference board (may be {@code null})
     * @param difficulty     difficulty preset
     * @param statusName     session status name
     * @param mistakes       mistake count
     * @param maxMistakes    mistake limit
     * @param hintsUsed      hints used
     * @param elapsedSeconds elapsed seconds
     * @return immutable {@link GameSnapshot}
     */
    public static GameSnapshot fromBoard(
        AbstractSudokuBoard board,
        AbstractSudokuBoard solutionBoard,
        Difficulty difficulty,
        String statusName,
        int mistakes,
        int maxMistakes,
        int hintsUsed,
        long elapsedSeconds
    ) {
        int size = board.getSize();
        int[][] vals = new int[size][size];
        boolean[][] fixed = new boolean[size][size];
        Map<BoardPosition, Set<Integer>> noteMap = new TreeMap<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Cell cell = board.getCell(row, col);
                vals[row][col] = cell.getValue();
                fixed[row][col] = cell.isFixed();
                if (!cell.getNotes().isEmpty()) {
                    noteMap.put(cell.getPosition(), cell.getNotes());
                }
            }
        }
        int[][] solMatrix = solutionBoard == null ? null : solutionBoard.toValueMatrix();
        return new GameSnapshot(
            board.getVariantType(),
            difficulty,
            statusName,
            vals,
            fixed,
            noteMap,
            solMatrix,
            mistakes,
            maxMistakes,
            hintsUsed,
            elapsedSeconds
        );
    }

    /**
     * Reconstructs a live {@link AbstractSudokuBoard} from this snapshot's cells and notes.
     *
     * @return reconstructed board
     */
    public AbstractSudokuBoard toBoard() {
        AbstractSudokuBoard board = variantType.createEmptyBoard();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                board.getCell(row, col).forceSetValue(values[row][col], fixedFlags[row][col]);
            }
        }
        for (Map.Entry<BoardPosition, Set<Integer>> entry : notes.entrySet()) {
            board.getCell(entry.getKey()).setNotes(entry.getValue());
        }
        return board;
    }

    /**
     * Reconstructs the solved board if solution values were stored, or {@code null} otherwise.
     *
     * @return solved board copy or {@code null}
     */
    public AbstractSudokuBoard toSolutionBoard() {
        if (solutionValues == null) {
            return null;
        }
        AbstractSudokuBoard board = variantType.createEmptyBoard();
        board.loadFromMatrix(solutionValues, true);
        return board;
    }

    /**
     * Returns the snapshot board variant.
     *
     * @return {@link VariantType}
     */
    public VariantType getVariantType() {
        return variantType;
    }

    /**
     * Returns the snapshot difficulty level.
     *
     * @return {@link Difficulty}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the serialized session status name.
     *
     * @return status string
     */
    public String getStatusName() {
        return statusName;
    }

    /**
     * Returns the board dimension.
     *
     * @return grid size
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns a defensive copy of the grid value matrix.
     *
     * @return cell values matrix
     */
    public int[][] getValues() {
        return copyIntMatrix(values, size);
    }

    /**
     * Returns a defensive copy of the fixed-clue matrix.
     *
     * @return fixed-clue boolean matrix
     */
    public boolean[][] getFixedFlags() {
        return copyBooleanMatrix(fixedFlags, size);
    }

    /**
     * Returns an unmodifiable map of pencil notes per position.
     *
     * @return notes map
     */
    public Map<BoardPosition, Set<Integer>> getNotes() {
        return notes;
    }

    /**
     * Returns a defensive copy of the solution matrix, or {@code null} if absent.
     *
     * @return solution matrix or {@code null}
     */
    public int[][] getSolutionValues() {
        return solutionValues == null ? null : copyIntMatrix(solutionValues, size);
    }

    /**
     * Returns recorded mistakes.
     *
     * @return mistake count
     */
    public int getMistakes() {
        return mistakes;
    }

    /**
     * Returns configured mistake limit.
     *
     * @return max mistakes
     */
    public int getMaxMistakes() {
        return maxMistakes;
    }

    /**
     * Returns hints used so far.
     *
     * @return hints used count
     */
    public int getHintsUsed() {
        return hintsUsed;
    }

    /**
     * Returns elapsed timer seconds.
     *
     * @return elapsed seconds
     */
    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    private static int[][] copyIntMatrix(int[][] source, int expectedSize) {
        if (source.length != expectedSize) {
            throw new IllegalArgumentException("Expected matrix size " + expectedSize);
        }
        int[][] copy = new int[expectedSize][expectedSize];
        for (int row = 0; row < expectedSize; row++) {
            if ((source[row] == null) || (source[row].length != expectedSize)) {
                throw new IllegalArgumentException("Invalid row length at row " + row);
            }
            System.arraycopy(source[row], 0, copy[row], 0, expectedSize);
        }
        return copy;
    }

    private static boolean[][] copyBooleanMatrix(boolean[][] source, int expectedSize) {
        if (source.length != expectedSize) {
            throw new IllegalArgumentException("Expected matrix size " + expectedSize);
        }
        boolean[][] copy = new boolean[expectedSize][expectedSize];
        for (int row = 0; row < expectedSize; row++) {
            if ((source[row] == null) || (source[row].length != expectedSize)) {
                throw new IllegalArgumentException("Invalid row length at row " + row);
            }
            System.arraycopy(source[row], 0, copy[row], 0, expectedSize);
        }
        return copy;
    }

    private static Map<BoardPosition, Set<Integer>> freezeNotes(
        Map<BoardPosition, Set<Integer>> source
    ) {
        if ((source == null) || source.isEmpty()) {
            return Map.of();
        }
        Map<BoardPosition, Set<Integer>> frozen = new TreeMap<>();
        for (Map.Entry<BoardPosition, Set<Integer>> entry : source.entrySet()) {
            if ((entry.getValue() != null) && !entry.getValue().isEmpty()) {
                frozen.put(
                    entry.getKey(),
                    Collections.unmodifiableSet(new TreeSet<>(entry.getValue()))
                );
            }
        }
        return Collections.unmodifiableMap(frozen);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof GameSnapshot other)) {
            return false;
        }
        return (variantType == other.variantType)
            && (difficulty == other.difficulty)
            && Objects.equals(statusName, other.statusName)
            && (size == other.size)
            && (mistakes == other.mistakes)
            && (maxMistakes == other.maxMistakes)
            && (hintsUsed == other.hintsUsed)
            && (elapsedSeconds == other.elapsedSeconds)
            && java.util.Arrays.deepEquals(values, other.values)
            && java.util.Arrays.deepEquals(fixedFlags, other.fixedFlags)
            && Objects.equals(notes, other.notes)
            && java.util.Arrays.deepEquals(solutionValues, other.solutionValues);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            variantType,
            difficulty,
            statusName,
            size,
            mistakes,
            maxMistakes,
            hintsUsed,
            elapsedSeconds,
            java.util.Arrays.deepHashCode(values),
            java.util.Arrays.deepHashCode(fixedFlags),
            notes,
            java.util.Arrays.deepHashCode(solutionValues)
        );
    }
}
