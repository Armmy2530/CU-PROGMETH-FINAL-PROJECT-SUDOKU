/*
 * Sudoku board view composed of 81 reusable CellPane instances.
 */
package gui.component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.ConstraintGroup;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays a 9x9 board, selection, peers, matching digits, conflicts, and hints.
 *
 * <p>All methods must be called on the JavaFX Application Thread. Game edits
 * belong to the controller/GameSession; call {@link #refresh()} after an edit.
 * The parent layout should give this grid a square area.
 */
public class BoardGridPane extends GridPane implements ThemeListener {

    private static final int GRID_SIZE = 9;
    private static final int BOX_SIZE = 3;
    private static final double CELL_SIZE = 75.0;
    private static final double MIN_CELL_SIZE = 36.0;
    private static final double TRACK_PERCENT = 100.0 / GRID_SIZE;
    private static final double BOX_LINE_WIDTH = 1.5;

    private final CellPane[][] cells = new CellPane[GRID_SIZE][GRID_SIZE];
    private final List<Region> boxBorders = new ArrayList<>();
    private AbstractSudokuBoard board;
    private ThemePalette palette;
    private BoardPosition selectedPosition;
    private Set<BoardPosition> hintPositions = Set.of();
    private Consumer<BoardPosition> onCellSelected;

    /**
     * Creates a board view with the supplied model and theme.
     *
     * @param board source 9x9 board with 3x3 boxes
     * @param initialPalette initial theme
     * @throws IllegalArgumentException if the board or palette is invalid
     */
    public BoardGridPane(AbstractSudokuBoard board, ThemePalette initialPalette) {
        validateBoard(board);
        if (initialPalette == null) {
            throw new IllegalArgumentException("ThemePalette must not be null");
        }
        this.board = board;
        this.palette = initialPalette;
        configureGrid();
        buildCells();
        buildBoxBorders();
        refresh();
    }

    /**
     * Displays a new puzzle and clears the previous selection and hints.
     *
     * @param newBoard replacement 9x9 board
     * @throws IllegalArgumentException if the board is null or unsupported
     */
    public void setBoard(AbstractSudokuBoard newBoard) {
        validateBoard(newBoard);
        board = newBoard;
        selectedPosition = null;
        hintPositions = Set.of();
        refresh();
    }

    /**
     * Returns the selected coordinate, if any.
     *
     * @return selected position, or null before selection
     */
    public BoardPosition getSelectedPosition() {
        return selectedPosition;
    }

    /**
     * Registers the controller callback invoked after a cell is selected.
     *
     * @param handler selection callback, or null to remove it
     */
    public void setOnCellSelected(Consumer<BoardPosition> handler) {
        onCellSelected = handler;
    }

    /**
     * Selects a cell and notifies the controller; also supports keyboard navigation.
     *
     * @param row zero-based row
     * @param col zero-based column
     * @throws IllegalArgumentException if coordinates are outside the board
     */
    public void selectCell(int row, int col) {
        validatePosition(new BoardPosition(row, col));
        selectedPosition = new BoardPosition(row, col);
        cells[row][col].requestFocus();
        refresh();
        if (onCellSelected != null) {
            onCellSelected.accept(selectedPosition);
        }
    }

    /**
     * Sets hint target/supporting cells. Pass an empty set to clear the hint.
     *
     * @param positions hint coordinates, or null to clear
     * @throws IllegalArgumentException if any coordinate is null or out of bounds
     */
    public void setHintPositions(Set<BoardPosition> positions) {
        Set<BoardPosition> copy = new HashSet<>();
        if (positions != null) {
            for (BoardPosition position : positions) {
                validatePosition(position);
                copy.add(position);
            }
        }
        hintPositions = Set.copyOf(copy);
        refresh();
    }

    /**
     * Refreshes values, notes, and highlights from the current model.
     */
    public void refresh() {
        Set<BoardPosition> conflicts = board.getAllConflictingPositions();
        Set<BoardPosition> peers = selectedPosition == null
                ? Set.of() : board.getPeerPositions(selectedPosition);
        Set<BoardPosition> diagonalPositions = getDiagonalPositions();
        int selectedValue = selectedPosition == null
                ? Cell.EMPTY_VALUE : board.getCell(selectedPosition).getValue();
        for (CellPane[] row : cells) {
            for (CellPane cellPane : row) {
                updateCell(cellPane, peers, conflicts, diagonalPositions, selectedValue);
            }
        }
    }

    /**
     * Hides or restores digits and notes across all 81 cells while the game is paused.
     *
     * @param masked {@code true} to conceal puzzle values behind the pause menu
     */
    public void setPausedMask(boolean masked) {
        for (CellPane[] row : cells) {
            for (CellPane cellPane : row) {
                cellPane.setMasked(masked);
            }
        }
    }

    /**
     * Plays a staggered left-to-right / top-to-bottom wave pulse across every newly completed
     * row, column, 3x3 box, or diagonal.
     *
     * @param completedGroups newly solved constraint groups
     */
    public void playUnitCompletionWave(List<ConstraintGroup> completedGroups) {
        if ((completedGroups == null) || completedGroups.isEmpty()) {
            return;
        }
        Set<BoardPosition> animated = new HashSet<>();
        for (ConstraintGroup group : completedGroups) {
            List<BoardPosition> positions = group.getPositions();
            for (int index = 0; index < positions.size(); index++) {
                BoardPosition pos = positions.get(index);
                if (animated.add(pos)) {
                    cells[pos.getRow()][pos.getCol()]
                        .playCompletionPulse(Duration.millis(index * 55.0));
                }
            }
        }
    }

    /**
     * Applies a palette to all cells and the 3x3 boundary overlays.
     * Register this board with ThemeManager, and remove it when the view is disposed.
     *
     * @param newPalette active theme
     * @throws IllegalArgumentException if the palette is null
     */
    @Override
    public void onThemeChanged(ThemePalette newPalette) {
        if (newPalette == null) {
            throw new IllegalArgumentException("ThemePalette must not be null");
        }
        palette = newPalette;
        for (CellPane[] row : cells) {
            for (CellPane cell : row) {
                cell.onThemeChanged(newPalette);
            }
        }
        for (Region border : boxBorders) {
            border.setBorder(createBoxBorder());
        }
    }

    private void configureGrid() {
        getStyleClass().add("sudoku-board");
        setMinSize(GRID_SIZE * MIN_CELL_SIZE, GRID_SIZE * MIN_CELL_SIZE);
        setPrefSize(GRID_SIZE * CELL_SIZE, GRID_SIZE * CELL_SIZE);
        setHgap(0.0);
        setVgap(0.0);
        for (int index = 0; index < GRID_SIZE; index++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(TRACK_PERCENT);
            getColumnConstraints().add(column);
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(TRACK_PERCENT);
            getRowConstraints().add(row);
        }
    }

    private void buildCells() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                CellPane cell = new CellPane(row, col, palette);
                cell.setOnCellSelected(position ->
                        selectCell(position.getRow(), position.getCol()));
                cells[row][col] = cell;
                add(cell, col, row);
            }
        }
    }

    private void buildBoxBorders() {
        for (int row = 0; row < GRID_SIZE; row += BOX_SIZE) {
            for (int col = 0; col < GRID_SIZE; col += BOX_SIZE) {
                Region border = new Region();
                border.setMinSize(0.0, 0.0);
                border.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                border.setMouseTransparent(true);
                border.setFocusTraversable(false);
                border.setViewOrder(-10.0);
                border.setBorder(createBoxBorder());
                boxBorders.add(border);
                add(border, col, row, BOX_SIZE, BOX_SIZE);
            }
        }
    }

    private void updateCell(CellPane pane, Set<BoardPosition> peers,
                            Set<BoardPosition> conflicts, Set<BoardPosition> diagonalPositions,
                            int selectedValue) {
        BoardPosition position = pane.getPosition();
        Cell cell = board.getCell(position);
        pane.render(cell);
        pane.setSelected(position.equals(selectedPosition));
        pane.setPeerHighlighted(peers.contains(position));
        pane.setSameDigitHighlighted((selectedValue != Cell.EMPTY_VALUE)
                && (cell.getValue() == selectedValue));
        pane.setConflict(conflicts.contains(position));
        pane.setHintHighlighted(hintPositions.contains(position));
        pane.setDiagonalHighlighted(diagonalPositions.contains(position));
    }

    private Set<BoardPosition> getDiagonalPositions() {
        Set<BoardPosition> positions = new HashSet<>();
        for (ConstraintGroup group : board.getHighlightGroups()) {
            positions.addAll(group.getPositions());
        }
        return positions;
    }

    private Border createBoxBorder() {
        Color color = Color.web(palette.getColor(ThemeColorRole.BOX_BORDER));
        return new Border(new BorderStroke(color, BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY, new BorderWidths(BOX_LINE_WIDTH)));
    }

    private void validateBoard(AbstractSudokuBoard candidate) {
        if ((candidate == null) || (candidate.getSize() != GRID_SIZE)
                || (candidate.getBoxRows() != BOX_SIZE) || (candidate.getBoxCols() != BOX_SIZE)) {
            throw new IllegalArgumentException("BoardGridPane requires a 9x9 board with 3x3 boxes");
        }
    }

    private void validatePosition(BoardPosition position) {
        if ((position == null) || !board.isInBounds(position.getRow(), position.getCol())) {
            throw new IllegalArgumentException("Position must be inside the board");
        }
    }
}
