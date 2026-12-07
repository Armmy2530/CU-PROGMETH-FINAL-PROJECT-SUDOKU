/*
 * Abstract Sudoku board providing shared grid state, constraint topology, and validation.
 */
package logic.board;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Abstract base class for all Sudoku board variants.
 *
 * <p>Encapsulates the 2D {@link Cell} grid, constraint-group indexing, peer lookup,
 * move validation, candidate calculation, and defensive cloning while delegating
 * variant-specific constraint regions to concrete subclasses via
 * {@link #buildConstraintGroups()}.
 */
public abstract class AbstractSudokuBoard {

    /**
     * Standard 9x9 grid dimension.
     */
    public static final int DEFAULT_SIZE = 9;

    /**
     * Standard 3-row sub-grid box height.
     */
    public static final int DEFAULT_BOX_ROWS = 3;

    /**
     * Standard 3-column sub-grid box width.
     */
    public static final int DEFAULT_BOX_COLS = 3;

    private final int size;
    private final int boxRows;
    private final int boxCols;
    private final Cell[][] grid;
    private List<ConstraintGroup> constraintGroups;
    private Map<BoardPosition, Set<BoardPosition>> peersByPosition;
    private Map<BoardPosition, List<ConstraintGroup>> groupsByPosition;

    /**
     * Initializes an empty board with the specified grid and sub-box dimensions.
     *
     * @param size    number of rows/columns (also maximum valid digit)
     * @param boxRows number of rows per sub-box
     * @param boxCols number of columns per sub-box
     * @throws IllegalArgumentException if dimensions are invalid or {@code boxRows * boxCols != size}
     */
    protected AbstractSudokuBoard(int size, int boxRows, int boxCols) {
        if ((size <= 0) || (boxRows <= 0) || (boxCols <= 0) || ((boxRows * boxCols) != size)) {
            throw new IllegalArgumentException(
                "Invalid board geometry: size=" + size + ", box=" + boxRows + "x" + boxCols
            );
        }
        this.size = size;
        this.boxRows = boxRows;
        this.boxCols = boxCols;
        this.grid = new Cell[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                this.grid[row][col] = new Cell(row, col);
            }
        }
    }

    /**
     * Returns the variant type implemented by this board.
     *
     * @return board {@link VariantType}
     */
    public abstract VariantType getVariantType();

    /**
     * Creates a deep copy of this board including cell values, fixed flags, and notes.
     *
     * @return deep copy of this board
     */
    public abstract AbstractSudokuBoard copy();

    /**
     * Builds the ordered list of uniqueness constraint groups defining this variant's rules.
     *
     * @return list of {@link ConstraintGroup} instances for this board
     */
    protected abstract List<ConstraintGroup> buildConstraintGroups();

    /**
     * Returns optional variant-specific constraint groups that the UI may highlight visually.
     *
     * @return list of highlighted constraint groups (empty by default)
     */
    public List<ConstraintGroup> getHighlightGroups() {
        return List.of();
    }

    /**
     * Returns the grid dimension (rows and columns).
     *
     * @return board size
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the height of each rectangular sub-box.
     *
     * @return rows per box
     */
    public int getBoxRows() {
        return boxRows;
    }

    /**
     * Returns the width of each rectangular sub-box.
     *
     * @return columns per box
     */
    public int getBoxCols() {
        return boxCols;
    }

    /**
     * Returns the largest valid digit for this board (equal to {@link #getSize()}).
     *
     * @return maximum valid digit
     */
    public int getMaxValue() {
        return size;
    }

    /**
     * Checks whether the given 0-based coordinates fall inside the grid.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return {@code true} if inside bounds
     */
    public boolean isInBounds(int row, int col) {
        return (row >= 0) && (row < size) && (col >= 0) && (col < size);
    }

    /**
     * Checks whether the given digit is in {@code [1, size]}.
     *
     * @param value candidate digit
     * @return {@code true} if valid non-empty digit
     */
    public boolean isValidDigit(int value) {
        return (value >= 1) && (value <= size);
    }

    /**
     * Returns the {@link Cell} at the specified 0-based coordinate.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return cell at {@code (row, col)}
     * @throws IndexOutOfBoundsException if out of bounds
     */
    public Cell getCell(int row, int col) {
        validateBounds(row, col);
        return grid[row][col];
    }

    /**
     * Returns the {@link Cell} at the specified {@link BoardPosition}.
     *
     * @param position board coordinate
     * @return cell at {@code position}
     * @throws IllegalArgumentException  if {@code position} is null
     * @throws IndexOutOfBoundsException if out of bounds
     */
    public Cell getCell(BoardPosition position) {
        if (position == null) {
            throw new IllegalArgumentException("BoardPosition must not be null");
        }
        return getCell(position.getRow(), position.getCol());
    }

    /**
     * Returns the current digit value at {@code (row, col)}.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return cell digit or {@link Cell#EMPTY_VALUE}
     */
    public int getValue(int row, int col) {
        return getCell(row, col).getValue();
    }

    /**
     * Sets a user-editable cell value (or {@link Cell#EMPTY_VALUE} to clear).
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param value digit in {@code [0, size]}
     * @throws IndexOutOfBoundsException if out of bounds
     * @throws IllegalArgumentException  if {@code value} is outside {@code [0, size]}
     * @throws IllegalStateException     if the target cell is fixed
     */
    public void setValue(int row, int col, int value) {
        validateBounds(row, col);
        validateValueRange(value);
        grid[row][col].setValue(value);
    }

    /**
     * Sets a cell directly and marks non-zero values as fixed starting clues.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param value digit in {@code [0, size]}
     * @throws IndexOutOfBoundsException if out of bounds
     * @throws IllegalArgumentException  if {@code value} is outside {@code [0, size]}
     */
    public void setFixedClue(int row, int col, int value) {
        validateBounds(row, col);
        validateValueRange(value);
        grid[row][col].forceSetValue(value, value != Cell.EMPTY_VALUE);
    }

    /**
     * Resets all cells on this board to empty, unlocked, and note-free.
     */
    public void clearAll() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                grid[row][col].forceSetValue(Cell.EMPTY_VALUE, false);
                grid[row][col].clearNotes();
            }
        }
    }

    /**
     * Loads digits from a {@code size x size} integer matrix into this board.
     *
     * @param values              2D array of digits in {@code [0, size]}
     * @param markNonZeroAsFixed  whether non-zero entries become locked clues
     * @throws IllegalArgumentException if matrix dimensions or digit values are invalid
     */
    public void loadFromMatrix(int[][] values, boolean markNonZeroAsFixed) {
        if ((values == null) || (values.length != size)) {
            throw new IllegalArgumentException("Expected " + size + " rows in puzzle matrix");
        }
        for (int row = 0; row < size; row++) {
            if ((values[row] == null) || (values[row].length != size)) {
                throw new IllegalArgumentException("Expected " + size + " columns at row " + row);
            }
            for (int col = 0; col < size; col++) {
                int digit = values[row][col];
                validateValueRange(digit);
            }
        }
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int digit = values[row][col];
                boolean fixed = markNonZeroAsFixed && (digit != Cell.EMPTY_VALUE);
                grid[row][col].forceSetValue(digit, fixed);
            }
        }
    }

    /**
     * Exports the current board digits as a newly allocated 2D integer matrix.
     *
     * @return {@code size x size} matrix of current values
     */
    public int[][] toValueMatrix() {
        int[][] matrix = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                matrix[row][col] = grid[row][col].getValue();
            }
        }
        return matrix;
    }

    /**
     * Returns all uniqueness constraint groups enforced by this board variant.
     *
     * @return immutable list of {@link ConstraintGroup}s
     */
    public List<ConstraintGroup> getConstraintGroups() {
        ensureConstraintsInitialized();
        return constraintGroups;
    }

    /**
     * Returns all constraint groups that include the specified position.
     *
     * @param position target board coordinate
     * @return immutable list of containing {@link ConstraintGroup}s
     * @throws IllegalArgumentException if {@code position} is null or out of bounds
     */
    public List<ConstraintGroup> getGroupsContaining(BoardPosition position) {
        if ((position == null) || !isInBounds(position.getRow(), position.getCol())) {
            throw new IllegalArgumentException("Invalid BoardPosition: " + position);
        }
        ensureConstraintsInitialized();
        return groupsByPosition.getOrDefault(position, List.of());
    }

    /**
     * Returns all peer coordinates that share at least one constraint group with {@code (row, col)}.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return immutable set of peer positions (excluding {@code (row, col)} itself)
     */
    public Set<BoardPosition> getPeerPositions(int row, int col) {
        return getPeerPositions(new BoardPosition(row, col));
    }

    /**
     * Returns all peer coordinates that share at least one constraint group with {@code position}.
     *
     * @param position target board coordinate
     * @return immutable set of peer positions
     * @throws IllegalArgumentException if {@code position} is null or out of bounds
     */
    public Set<BoardPosition> getPeerPositions(BoardPosition position) {
        if ((position == null) || !isInBounds(position.getRow(), position.getCol())) {
            throw new IllegalArgumentException("Invalid BoardPosition: " + position);
        }
        ensureConstraintsInitialized();
        return peersByPosition.getOrDefault(position, Set.of());
    }

    /**
     * Checks whether placing {@code value} at {@code (row, col)} satisfies every peer constraint.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param value candidate digit in {@code [1, size]}
     * @return {@code true} if {@code value} is valid and conflicts with no peer
     */
    public boolean isValidPlacement(int row, int col, int value) {
        validateBounds(row, col);
        if (!isValidDigit(value)) {
            return false;
        }
        for (BoardPosition peer : getPeerPositions(row, col)) {
            if (grid[peer.getRow()][peer.getCol()].getValue() == value) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns peer positions that currently hold the same non-empty digit as {@code (row, col)}.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return set of conflicting peer positions (empty if cell is empty or has no conflicts)
     */
    public Set<BoardPosition> getConflictingPositions(int row, int col) {
        validateBounds(row, col);
        int currentValue = grid[row][col].getValue();
        if (currentValue == Cell.EMPTY_VALUE) {
            return Set.of();
        }
        Set<BoardPosition> conflicts = new LinkedHashSet<>();
        for (BoardPosition peer : getPeerPositions(row, col)) {
            if (grid[peer.getRow()][peer.getCol()].getValue() == currentValue) {
                conflicts.add(peer);
            }
        }
        return Collections.unmodifiableSet(conflicts);
    }

    /**
     * Returns every non-empty position on the board that violates at least one peer constraint.
     *
     * @return immutable set of conflicting positions
     */
    public Set<BoardPosition> getAllConflictingPositions() {
        Set<BoardPosition> allConflicts = new TreeSet<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (!getConflictingPositions(row, col).isEmpty()) {
                    allConflicts.add(new BoardPosition(row, col));
                }
            }
        }
        return Collections.unmodifiableSet(allConflicts);
    }

    /**
     * Computes the sorted set of candidate digits currently legal at {@code (row, col)}.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return sorted set of valid digits if the cell is empty, or an empty set if filled
     */
    public Set<Integer> getCandidates(int row, int col) {
        validateBounds(row, col);
        if (!grid[row][col].isEmpty()) {
            return Set.of();
        }
        Set<Integer> candidates = new TreeSet<>();
        for (int digit = 1; digit <= size; digit++) {
            if (isValidPlacement(row, col, digit)) {
                candidates.add(digit);
            }
        }
        return Collections.unmodifiableSet(candidates);
    }

    /**
     * Returns whether any placed digit on the board conflicts with a peer.
     *
     * @return {@code true} if at least one conflict exists
     */
    public boolean hasAnyConflict() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (!getConflictingPositions(row, col).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns whether every cell on the board contains a non-empty digit.
     *
     * @return {@code true} if no empty cells remain
     */
    public boolean isFull() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Returns whether the board is completely filled with zero rule conflicts.
     *
     * @return {@code true} if solved
     */
    public boolean isSolved() {
        return isFull() && !hasAnyConflict();
    }

    /**
     * Counts how many cells currently contain {@code digit}.
     *
     * @param digit digit to count
     * @return number of occurrences on the board
     */
    public int countPlacedDigit(int digit) {
        if (!isValidDigit(digit)) {
            return 0;
        }
        int count = 0;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col].getValue() == digit) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Returns how many additional placements of {@code digit} remain (clamped at 0).
     *
     * @param digit digit in {@code [1, size]}
     * @return remaining count needed to reach {@link #getSize()}
     */
    public int countRemainingForDigit(int digit) {
        return Math.max(0, size - countPlacedDigit(digit));
    }

    /**
     * Returns a map from each digit {@code 1..size} to its remaining placement count.
     *
     * @return ordered immutable map of digit to remaining count
     */
    public Map<Integer, Integer> getRemainingDigitCounts() {
        Map<Integer, Integer> remaining = new LinkedHashMap<>();
        for (int digit = 1; digit <= size; digit++) {
            remaining.put(digit, countRemainingForDigit(digit));
        }
        return Collections.unmodifiableMap(remaining);
    }

    /**
     * Counts the number of empty cells currently on the board.
     *
     * @return empty cell count
     */
    public int countEmptyCells() {
        int emptyCount = 0;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col].isEmpty()) {
                    emptyCount++;
                }
            }
        }
        return emptyCount;
    }

    /**
     * Counts the number of non-empty cells currently on the board.
     *
     * @return filled cell count
     */
    public int countFilledCells() {
        return (size * size) - countEmptyCells();
    }

    /**
     * Formats the board as a clean, coordinate-labeled ASCII grid for terminal display.
     *
     * @return multi-line ASCII representation of the grid
     */
    public String toPrettyString() {
        StringBuilder builder = new StringBuilder();
        appendColumnHeader(builder);
        String border = buildHorizontalBorder();
        for (int row = 0; row < size; row++) {
            if ((row % boxRows) == 0) {
                builder.append(border).append(System.lineSeparator());
            }
            appendGridRow(builder, row);
        }
        builder.append(border);
        return builder.toString();
    }

    /**
     * Builds the standard row, column, and rectangular sub-box constraint groups.
     *
     * @return mutable list containing all row, column, and box groups
     */
    protected List<ConstraintGroup> buildStandardRowColBoxGroups() {
        List<ConstraintGroup> groups = new ArrayList<>();
        for (int row = 0; row < size; row++) {
            groups.add(createRowGroup(row));
        }
        for (int col = 0; col < size; col++) {
            groups.add(createColumnGroup(col));
        }
        for (int boxRow = 0; boxRow < (size / boxRows); boxRow++) {
            for (int boxCol = 0; boxCol < (size / boxCols); boxCol++) {
                groups.add(createBoxGroup(boxRow, boxCol));
            }
        }
        return groups;
    }

    /**
     * Copies cell values, fixed flags, and pencil notes from {@code source} into this board.
     *
     * @param source board with identical dimensions to copy from
     * @throws IllegalArgumentException if {@code source} is null or has mismatched dimensions
     */
    protected void copyCellsFrom(AbstractSudokuBoard source) {
        if ((source == null) || (source.size != this.size)) {
            throw new IllegalArgumentException("Source board must be non-null with matching size");
        }
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Cell sourceCell = source.grid[row][col];
                grid[row][col].forceSetValue(sourceCell.getValue(), sourceCell.isFixed());
                grid[row][col].setNotes(sourceCell.getNotes());
            }
        }
    }

    private void ensureConstraintsInitialized() {
        if (constraintGroups != null) {
            return;
        }
        List<ConstraintGroup> builtGroups = List.copyOf(buildConstraintGroups());
        Map<BoardPosition, List<ConstraintGroup>> groupIndex = new LinkedHashMap<>();
        Map<BoardPosition, Set<BoardPosition>> peerIndex = new LinkedHashMap<>();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                BoardPosition pos = new BoardPosition(row, col);
                groupIndex.put(pos, new ArrayList<>());
                peerIndex.put(pos, new LinkedHashSet<>());
            }
        }
        for (ConstraintGroup group : builtGroups) {
            for (BoardPosition member : group.getPositions()) {
                groupIndex.get(member).add(group);
                for (BoardPosition other : group.getPositions()) {
                    if (!member.equals(other)) {
                        peerIndex.get(member).add(other);
                    }
                }
            }
        }
        freezeConstraintIndexes(builtGroups, groupIndex, peerIndex);
    }

    private void freezeConstraintIndexes(
        List<ConstraintGroup> builtGroups,
        Map<BoardPosition, List<ConstraintGroup>> groupIndex,
        Map<BoardPosition, Set<BoardPosition>> peerIndex
    ) {
        Map<BoardPosition, List<ConstraintGroup>> immutableGroups = new LinkedHashMap<>();
        for (Map.Entry<BoardPosition, List<ConstraintGroup>> entry : groupIndex.entrySet()) {
            immutableGroups.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        Map<BoardPosition, Set<BoardPosition>> immutablePeers = new LinkedHashMap<>();
        for (Map.Entry<BoardPosition, Set<BoardPosition>> entry : peerIndex.entrySet()) {
            immutablePeers.put(entry.getKey(), Collections.unmodifiableSet(entry.getValue()));
        }
        this.constraintGroups = builtGroups;
        this.groupsByPosition = Collections.unmodifiableMap(immutableGroups);
        this.peersByPosition = Collections.unmodifiableMap(immutablePeers);
    }

    private ConstraintGroup createRowGroup(int row) {
        List<BoardPosition> positions = new ArrayList<>(size);
        for (int col = 0; col < size; col++) {
            positions.add(new BoardPosition(row, col));
        }
        return new ConstraintGroup("Row " + (row + 1), ConstraintGroupType.ROW, positions);
    }

    private ConstraintGroup createColumnGroup(int col) {
        List<BoardPosition> positions = new ArrayList<>(size);
        for (int row = 0; row < size; row++) {
            positions.add(new BoardPosition(row, col));
        }
        return new ConstraintGroup("Column " + (col + 1), ConstraintGroupType.COLUMN, positions);
    }

    private ConstraintGroup createBoxGroup(int boxRow, int boxCol) {
        List<BoardPosition> positions = new ArrayList<>(size);
        int startRow = boxRow * boxRows;
        int startCol = boxCol * boxCols;
        for (int dr = 0; dr < boxRows; dr++) {
            for (int dc = 0; dc < boxCols; dc++) {
                positions.add(new BoardPosition(startRow + dr, startCol + dc));
            }
        }
        int boxNumber = (boxRow * (size / boxCols)) + boxCol + 1;
        return new ConstraintGroup("Box " + boxNumber, ConstraintGroupType.BOX, positions);
    }

    private void appendColumnHeader(StringBuilder builder) {
        builder.append("    ");
        for (int col = 0; col < size; col++) {
            if ((col > 0) && ((col % boxCols) == 0)) {
                builder.append("  ");
            }
            builder.append(col + 1).append(' ');
        }
        builder.append(System.lineSeparator());
    }

    private String buildHorizontalBorder() {
        StringBuilder border = new StringBuilder("  +");
        for (int col = 0; col < size; col++) {
            border.append("--");
            if (((col + 1) % boxCols) == 0) {
                border.append("-+");
            }
        }
        return border.toString();
    }

    private void appendGridRow(StringBuilder builder, int row) {
        builder.append(row + 1).append(" | ");
        for (int col = 0; col < size; col++) {
            int val = grid[row][col].getValue();
            builder.append(val == Cell.EMPTY_VALUE ? "." : Integer.toString(val)).append(' ');
            if (((col + 1) % boxCols) == 0) {
                builder.append("| ");
            }
        }
        builder.append(System.lineSeparator());
    }

    private void validateBounds(int row, int col) {
        if (!isInBounds(row, col)) {
            throw new IndexOutOfBoundsException(
                "Coordinates (" + row + ", " + col + ") out of bounds for size " + size
            );
        }
    }

    private void validateValueRange(int value) {
        if ((value < Cell.EMPTY_VALUE) || (value > size)) {
            throw new IllegalArgumentException(
                "Digit must be between 0 and " + size + ", got " + value
            );
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AbstractSudokuBoard other)) {
            return false;
        }
        return (getVariantType() == other.getVariantType())
            && (size == other.size)
            && (boxRows == other.boxRows)
            && (boxCols == other.boxCols)
            && Arrays.deepEquals(grid, other.grid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getVariantType(), size, boxRows, boxCols, Arrays.deepHashCode(grid));
    }

    @Override
    public String toString() {
        return getVariantType().getDisplayName() + " [" + countFilledCells()
            + "/" + (size * size) + " filled]";
    }
}
