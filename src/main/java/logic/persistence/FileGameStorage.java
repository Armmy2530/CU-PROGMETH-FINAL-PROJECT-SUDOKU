/*
 * Pure-JDK UTF-8 text persistence implementation for game saves and puzzle import/export.
 */
package logic.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.VariantType;

/**
 * Pure Java {@link GameStorage} implementation using a deterministic UTF-8 key-value
 * text format (zero external dependencies) alongside raw 81-character puzzle string support.
 */
public class FileGameStorage implements GameStorage {

    private static final int FORMAT_VERSION = 1;
    private static final String NOTE_KEY_PREFIX = "notes.";

    /**
     * Creates a new {@code FileGameStorage}.
     */
    public FileGameStorage() {
        // Stateless file storage service.
    }

    @Override
    public void saveGame(GameSnapshot snapshot, Path filePath) throws StorageException {
        if ((snapshot == null) || (filePath == null)) {
            throw new StorageException("Snapshot and filePath must not be null");
        }
        StringBuilder out = new StringBuilder();
        out.append("version=").append(FORMAT_VERSION).append(System.lineSeparator());
        out.append("variant=").append(snapshot.getVariantType().name()).append(System.lineSeparator());
        out.append("difficulty=").append(snapshot.getDifficulty().name())
            .append(System.lineSeparator());
        out.append("status=").append(snapshot.getStatusName()).append(System.lineSeparator());
        out.append("size=").append(snapshot.getSize()).append(System.lineSeparator());
        out.append("mistakes=").append(snapshot.getMistakes()).append(System.lineSeparator());
        out.append("maxMistakes=").append(snapshot.getMaxMistakes()).append(System.lineSeparator());
        out.append("hintsUsed=").append(snapshot.getHintsUsed()).append(System.lineSeparator());
        out.append("elapsedSeconds=").append(snapshot.getElapsedSeconds())
            .append(System.lineSeparator());
        out.append("values=").append(encodeIntMatrix(snapshot.getValues()))
            .append(System.lineSeparator());
        out.append("fixed=").append(encodeFixedMatrix(snapshot.getFixedFlags()))
            .append(System.lineSeparator());
        if (snapshot.getSolutionValues() != null) {
            out.append("solution=").append(encodeIntMatrix(snapshot.getSolutionValues()))
                .append(System.lineSeparator());
        }
        appendNotes(out, snapshot.getNotes());
        writeUtf8File(filePath, out.toString());
    }

    @Override
    public GameSnapshot loadGame(Path filePath) throws StorageException {
        Map<String, String> entries = parseKeyValueFile(filePath);
        VariantType variant = parseEnum(entries, "variant", VariantType.class);
        Difficulty difficulty = parseEnum(entries, "difficulty", Difficulty.class);
        String status = requireField(entries, "status");
        int size = parseIntField(entries, "size");
        int mistakes = parseIntField(entries, "mistakes");
        int maxMistakes = parseIntField(entries, "maxMistakes");
        int hintsUsed = parseIntField(entries, "hintsUsed");
        long elapsed = parseLongField(entries, "elapsedSeconds");
        int[][] values = decodeIntMatrix(requireField(entries, "values"), size);
        boolean[][] fixed = decodeFixedMatrix(requireField(entries, "fixed"), size);
        int[][] solution = entries.containsKey("solution")
            ? decodeIntMatrix(entries.get("solution"), size)
            : null;
        Map<BoardPosition, Set<Integer>> notes = decodeNotes(entries, size);
        return new GameSnapshot(
            variant,
            difficulty,
            status,
            values,
            fixed,
            notes,
            solution,
            mistakes,
            maxMistakes,
            hintsUsed,
            elapsed
        );
    }

    @Override
    public void exportPuzzle(AbstractSudokuBoard board, Path filePath) throws StorageException {
        if ((board == null) || (filePath == null)) {
            throw new StorageException("Board and filePath must not be null");
        }
        StringBuilder out = new StringBuilder();
        out.append("version=").append(FORMAT_VERSION).append(System.lineSeparator());
        out.append("variant=").append(board.getVariantType().name()).append(System.lineSeparator());
        out.append("size=").append(board.getSize()).append(System.lineSeparator());
        out.append("values=").append(encodeIntMatrix(board.toValueMatrix()))
            .append(System.lineSeparator());
        writeUtf8File(filePath, out.toString());
    }

    @Override
    public AbstractSudokuBoard importPuzzle(Path filePath) throws StorageException {
        String content = readUtf8File(filePath);
        if (looksLikeKeyValueFormat(content)) {
            Map<String, String> entries = parseKeyValueLines(content);
            VariantType variant = parseEnum(entries, "variant", VariantType.class);
            int size = parseIntField(entries, "size");
            int[][] matrix = decodeIntMatrix(requireField(entries, "values"), size);
            AbstractSudokuBoard board = variant.createEmptyBoard();
            if (board.getSize() != size) {
                throw new StorageException("Size mismatch for variant " + variant);
            }
            board.loadFromMatrix(matrix, true);
            return board;
        }
        return parsePuzzleString(VariantType.STANDARD, stripCommentLines(content));
    }

    @Override
    public AbstractSudokuBoard parsePuzzleString(
        VariantType variant,
        String puzzleText
    ) throws StorageException {
        if ((variant == null) || (puzzleText == null)) {
            throw new StorageException("Variant and puzzle text must not be null");
        }
        AbstractSudokuBoard board = variant.createEmptyBoard();
        int size = board.getSize();
        int expectedLength = size * size;
        StringBuilder digitsOnly = new StringBuilder();
        for (int index = 0; index < puzzleText.length(); index++) {
            char ch = puzzleText.charAt(index);
            if (Character.isWhitespace(ch)) {
                continue;
            }
            if (ch == '.') {
                digitsOnly.append('0');
            } else if ((ch >= '0') && (ch <= ('0' + size))) {
                digitsOnly.append(ch);
            } else {
                throw new StorageException("Invalid puzzle character '" + ch + "'");
            }
        }
        if (digitsOnly.length() != expectedLength) {
            throw new StorageException(
                "Expected " + expectedLength + " cells, found " + digitsOnly.length()
            );
        }
        int[][] matrix = decodeIntMatrix(digitsOnly.toString(), size);
        board.loadFromMatrix(matrix, true);
        return board;
    }

    @Override
    public boolean hasSavedGame(Path filePath) {
        return (filePath != null) && Files.isRegularFile(filePath);
    }

    @Override
    public void deleteSavedGame(Path filePath) throws StorageException {
        if (filePath == null) {
            return;
        }
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new StorageException("Failed to delete save file: " + filePath, ex);
        }
    }

    private void writeUtf8File(Path filePath, String content) throws StorageException {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new StorageException("Failed to write file: " + filePath, ex);
        }
    }

    private String readUtf8File(Path filePath) throws StorageException {
        if (filePath == null) {
            throw new StorageException("File path must not be null");
        }
        if (!Files.isRegularFile(filePath)) {
            throw new StorageException("File does not exist: " + filePath);
        }
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new StorageException("Failed to read file: " + filePath, ex);
        }
    }

    private Map<String, String> parseKeyValueFile(Path filePath) throws StorageException {
        return parseKeyValueLines(readUtf8File(filePath));
    }

    private Map<String, String> parseKeyValueLines(String content) throws StorageException {
        Map<String, String> entries = new LinkedHashMap<>();
        List<String> lines = content.lines().toList();
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int sep = line.indexOf('=');
            if (sep <= 0) {
                throw new StorageException("Malformed line in storage file: " + line);
            }
            entries.put(line.substring(0, sep).trim(), line.substring(sep + 1).trim());
        }
        return entries;
    }

    private boolean looksLikeKeyValueFormat(String content) {
        return content.contains("values=") && content.contains("variant=");
    }

    private String stripCommentLines(String content) {
        StringBuilder filtered = new StringBuilder();
        for (String line : content.lines().toList()) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("#")) {
                filtered.append(trimmed);
            }
        }
        return filtered.toString();
    }

    private String requireField(Map<String, String> entries, String key) throws StorageException {
        String value = entries.get(key);
        if ((value == null) || value.isEmpty()) {
            throw new StorageException("Missing required field: " + key);
        }
        return value;
    }

    private <E extends Enum<E>> E parseEnum(
        Map<String, String> entries,
        String key,
        Class<E> enumType
    ) throws StorageException {
        String raw = requireField(entries, key);
        try {
            return Enum.valueOf(enumType, raw);
        } catch (IllegalArgumentException ex) {
            throw new StorageException("Invalid " + key + " value: " + raw, ex);
        }
    }

    private int parseIntField(Map<String, String> entries, String key) throws StorageException {
        String raw = requireField(entries, key);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new StorageException("Invalid integer for " + key + ": " + raw, ex);
        }
    }

    private long parseLongField(Map<String, String> entries, String key) throws StorageException {
        String raw = requireField(entries, key);
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException ex) {
            throw new StorageException("Invalid long for " + key + ": " + raw, ex);
        }
    }

    private String encodeIntMatrix(int[][] matrix) {
        StringBuilder out = new StringBuilder();
        for (int[] row : matrix) {
            for (int cell : row) {
                out.append(cell);
            }
        }
        return out.toString();
    }

    private int[][] decodeIntMatrix(String encoded, int size) throws StorageException {
        int expected = size * size;
        if (encoded.length() != expected) {
            throw new StorageException(
                "Expected " + expected + " grid digits, got " + encoded.length()
            );
        }
        int[][] matrix = new int[size][size];
        for (int index = 0; index < expected; index++) {
            int digit = encoded.charAt(index) - '0';
            if ((digit < Cell.EMPTY_VALUE) || (digit > size)) {
                throw new StorageException("Invalid digit at index " + index + ": " + digit);
            }
            matrix[index / size][index % size] = digit;
        }
        return matrix;
    }

    private String encodeFixedMatrix(boolean[][] fixed) {
        StringBuilder out = new StringBuilder();
        for (boolean[] row : fixed) {
            for (boolean flag : row) {
                out.append(flag ? '1' : '0');
            }
        }
        return out.toString();
    }

    private boolean[][] decodeFixedMatrix(String encoded, int size) throws StorageException {
        int expected = size * size;
        if (encoded.length() != expected) {
            throw new StorageException("Expected " + expected + " fixed flags");
        }
        boolean[][] flags = new boolean[size][size];
        for (int index = 0; index < expected; index++) {
            char ch = encoded.charAt(index);
            if ((ch != '0') && (ch != '1')) {
                throw new StorageException("Invalid fixed flag character: " + ch);
            }
            flags[index / size][index % size] = (ch == '1');
        }
        return flags;
    }

    private void appendNotes(StringBuilder out, Map<BoardPosition, Set<Integer>> notes) {
        for (Map.Entry<BoardPosition, Set<Integer>> entry : notes.entrySet()) {
            BoardPosition pos = entry.getKey();
            out.append(NOTE_KEY_PREFIX)
                .append(pos.getRow())
                .append('.')
                .append(pos.getCol())
                .append('=');
            boolean first = true;
            for (Integer digit : entry.getValue()) {
                if (!first) {
                    out.append(',');
                }
                out.append(digit);
                first = false;
            }
            out.append(System.lineSeparator());
        }
    }

    private Map<BoardPosition, Set<Integer>> decodeNotes(
        Map<String, String> entries,
        int size
    ) throws StorageException {
        Map<BoardPosition, Set<Integer>> notes = new TreeMap<>();
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith(NOTE_KEY_PREFIX)) {
                continue;
            }
            BoardPosition pos = parseNotePosition(key.substring(NOTE_KEY_PREFIX.length()), size);
            Set<Integer> digits = parseNoteDigits(entry.getValue(), size);
            if (!digits.isEmpty()) {
                notes.put(pos, digits);
            }
        }
        return notes;
    }

    private BoardPosition parseNotePosition(String coord, int size) throws StorageException {
        String[] parts = coord.split("\\.");
        if (parts.length != 2) {
            throw new StorageException("Invalid note coordinate key: " + coord);
        }
        try {
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            if ((row < 0) || (row >= size) || (col < 0) || (col >= size)) {
                throw new StorageException("Note coordinate out of bounds: " + coord);
            }
            return new BoardPosition(row, col);
        } catch (NumberFormatException ex) {
            throw new StorageException("Invalid note coordinate numbers: " + coord, ex);
        }
    }

    private Set<Integer> parseNoteDigits(String raw, int size) throws StorageException {
        Set<Integer> digits = new TreeSet<>();
        if (raw.isEmpty()) {
            return digits;
        }
        for (String token : raw.split(",")) {
            try {
                int digit = Integer.parseInt(token.trim());
                if ((digit < 1) || (digit > size)) {
                    throw new StorageException("Note digit out of range: " + digit);
                }
                digits.add(digit);
            } catch (NumberFormatException ex) {
                throw new StorageException("Invalid note digit: " + token, ex);
            }
        }
        return digits;
    }
}
