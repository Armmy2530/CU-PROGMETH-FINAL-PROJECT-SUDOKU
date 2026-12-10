package gui.component;

import java.util.function.Consumer;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays a digit or a 3x3 pencil-note grid without modifying the game model.
 *
 * <p>Use on the JavaFX Application Thread. The owning board supplies highlight
 * flags and calls {@link #render(Cell)} after model changes. The board also draws
 * the thick 3x3 boundaries and forwards theme changes to its cells.
 */
public class CellPane extends StackPane implements ThemeListener {

    private static final int GRID_SIZE = 9;
    private static final int NOTE_SIDE = 3;
    private static final double PREFERRED_SIZE = 75.0;
    private static final double MINIMUM_SIZE = 36.0;
    private static final double CONTENT_PADDING = 2.0;
    private static final double NOTE_PERCENT = 100.0 / NOTE_SIDE;
    private static final double DIGIT_SCALE = 0.55;
    private static final double NOTE_SCALE = 0.19;
    private static final double GRID_WIDTH = 0.5;
    private static final double SELECTION_WIDTH = 2.0;

    private final BoardPosition position;
    private final Label valueLabel = new Label();
    private final GridPane notesGrid = new GridPane();
    private final Label[] noteLabels = new Label[GRID_SIZE];
    private ThemePalette palette;
    private Consumer<BoardPosition> onCellSelected;
    private boolean isFixed;
    private boolean isSelected;
    private boolean isPeerHighlighted;
    private boolean isSameDigitHighlighted;
    private boolean hasConflict;
    private boolean isHintHighlighted;
    private boolean isDiagonalHighlighted;
    private boolean isCompletionHighlighted;
    private boolean isMasked;

    /**
     * Creates an empty cell view using the supplied theme.
     *
     * @param row zero-based row, from 0 to 8
     * @param col zero-based column, from 0 to 8
     * @param initialPalette initial theme
     * @throws IllegalArgumentException if coordinates or palette are invalid
     */
    public CellPane(int row, int col, ThemePalette initialPalette) {
        if ((row < 0) || (row >= GRID_SIZE) || (col < 0) || (col >= GRID_SIZE)) {
            throw new IllegalArgumentException("Cell coordinates must be between 0 and 8");
        }
        gui.theme.UiStyles.loadFonts();
        position = new BoardPosition(row, col);
        configureLayout();
        buildNotesGrid();
        getChildren().addAll(notesGrid, valueLabel);
        configureInput();
        widthProperty().addListener((observable, oldValue, newValue) -> updateFonts());
        heightProperty().addListener((observable, oldValue, newValue) -> updateFonts());
        focusedProperty().addListener((observable, oldValue, newValue) -> refreshAppearance());
        onThemeChanged(initialPalette);
        render(new Cell(row, col));
    }

    /**
     * Returns the immutable coordinate associated with this view.
     *
     * @return zero-based board position
     */
    public BoardPosition getPosition() {
        return position;
    }

    /**
     * Copies the model's current display state; does not change the model.
     *
     * @param cell model cell at this view's coordinate
     * @throws IllegalArgumentException if the cell is null, mismatched, or outside 1-9
     */
    public void render(Cell cell) {
        validateCell(cell);
        isFixed = cell.isFixed();
        valueLabel.setText(cell.isEmpty() ? "" : Integer.toString(cell.getValue()));
        valueLabel.setVisible(!cell.isEmpty());
        notesGrid.setVisible(cell.isEmpty());
        valueLabel.setOpacity(isMasked ? 0.0 : 1.0);
        notesGrid.setOpacity(isMasked ? 0.0 : 1.0);
        for (int digit = 1; digit <= GRID_SIZE; digit++) {
            noteLabels[digit - 1].setText(cell.hasNote(digit) ? Integer.toString(digit) : "");
        }
        setAccessibleText(position.toDisplayLabel() + ", "
                + (cell.isEmpty() ? "empty, notes " + cell.getNotes() : "value " + cell.getValue())
                + (isFixed ? ", fixed clue" : ", editable"));
        refreshAppearance();
        updateFonts();
    }

    /**
     * Sets the selection callback for primary click, Enter, or Space.
     * Fixed clues remain selectable so their peers can be highlighted.
     *
     * @param handler selection callback, or null to remove it
     */
    public void setOnCellSelected(Consumer<BoardPosition> handler) {
        onCellSelected = handler;
    }

    /**
     * Updates the selected state, including an outline visible during errors.
     *
     * @param selected whether this is the selected cell
     */
    public void setSelected(boolean selected) {
        isSelected = selected;
        refreshAppearance();
    }

    /**
     * Updates the highlight for a row, column, box, or variant peer.
     *
     * @param highlighted whether this cell is a peer
     */
    public void setPeerHighlighted(boolean highlighted) {
        isPeerHighlighted = highlighted;
        refreshAppearance();
    }

    /**
     * Updates the highlight for a matching nonzero digit.
     *
     * @param highlighted whether the digit matches the selected digit
     */
    public void setSameDigitHighlighted(boolean highlighted) {
        isSameDigitHighlighted = highlighted;
        refreshAppearance();
    }

    /**
     * Updates conflict styling using a result computed by the game logic.
     *
     * @param conflict whether this cell participates in a conflict
     */
    public void setConflict(boolean conflict) {
        hasConflict = conflict;
        refreshAppearance();
    }

    /**
     * Updates the highlight for a hint target or supporting cell.
     *
     * @param highlighted whether this cell belongs to the current hint
     */
    public void setHintHighlighted(boolean highlighted) {
        isHintHighlighted = highlighted;
        refreshAppearance();
    }

    /**
     * Updates the diagonal tint. The board decides this from its highlight groups.
     *
     * @param highlighted whether this cell lies on an active constrained diagonal
     */
    public void setDiagonalHighlighted(boolean highlighted) {
        isDiagonalHighlighted = highlighted;
        refreshAppearance();
    }

    /**
     * Hides or restores digit and note visibility when the game is paused.
     *
     * @param masked {@code true} to conceal cell contents behind the pause overlay
     */
    public void setMasked(boolean masked) {
        this.isMasked = masked;
        valueLabel.setOpacity(masked ? 0.0 : 1.0);
        notesGrid.setOpacity(masked ? 0.0 : 1.0);
    }

    /**
     * Plays the sequential pop-and-glow wave animation when this cell's row, column,
     * 3x3 box, or diagonal is completed.
     *
     * @param delay staggered start delay for left-to-right / top-to-bottom wave motion
     */
    public void playCompletionPulse(Duration delay) {
        PauseTransition wait = new PauseTransition(delay);
        wait.setOnFinished(event -> {
            isCompletionHighlighted = true;
            setViewOrder(-1.0);
            refreshAppearance();
        });

        ScaleTransition popUp = new ScaleTransition(Duration.millis(160), this);
        popUp.setToX(1.07);
        popUp.setToY(1.07);
        TranslateTransition liftUp = new TranslateTransition(Duration.millis(160), this);
        liftUp.setToY(-12.0);
        ParallelTransition rise = new ParallelTransition(popUp, liftUp);

        ScaleTransition settleScale = new ScaleTransition(Duration.millis(210), this);
        settleScale.setToX(1.0);
        settleScale.setToY(1.0);
        TranslateTransition dropBack = new TranslateTransition(Duration.millis(210), this);
        dropBack.setToY(0.0);
        ParallelTransition settle = new ParallelTransition(settleScale, dropBack);

        PauseTransition hold = new PauseTransition(Duration.millis(520));
        hold.setOnFinished(event -> {
            isCompletionHighlighted = false;
            setViewOrder(0.0);
            refreshAppearance();
        });

        SequentialTransition sequence = new SequentialTransition(wait, rise, settle, hold);
        sequence.play();
    }

    /**
     * Applies a theme while preserving the displayed value, notes, and highlights.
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
        refreshAppearance();
        updateFonts();
    }

    private void configureLayout() {
        getStyleClass().add("sudoku-cell");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(CONTENT_PADDING));
        setMinSize(MINIMUM_SIZE, MINIMUM_SIZE);
        setPrefSize(PREFERRED_SIZE, PREFERRED_SIZE);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(true);
        setAccessibleRole(AccessibleRole.BUTTON);
        valueLabel.getStyleClass().add("cell-value");
        valueLabel.setMinSize(0.0, 0.0);
        valueLabel.setMouseTransparent(true);
        notesGrid.getStyleClass().add("cell-notes");
        notesGrid.setMinSize(0.0, 0.0);
        notesGrid.setMouseTransparent(true);
    }

    private void buildNotesGrid() {
        for (int index = 0; index < NOTE_SIDE; index++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(NOTE_PERCENT);
            notesGrid.getColumnConstraints().add(column);
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(NOTE_PERCENT);
            notesGrid.getRowConstraints().add(row);
        }
        for (int index = 0; index < GRID_SIZE; index++) {
            Label note = new Label();
            note.getStyleClass().add("cell-note");
            note.setAlignment(Pos.CENTER);
            note.setMinSize(0.0, 0.0);
            note.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            noteLabels[index] = note;
            notesGrid.add(note, index % NOTE_SIDE, index / NOTE_SIDE);
        }
    }

    private void configureInput() {
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                requestFocus();
                notifySelection();
                event.consume();
            }
        });
        setOnKeyPressed(event -> {
            if ((event.getCode() == KeyCode.ENTER) || (event.getCode() == KeyCode.SPACE)) {
                notifySelection();
                event.consume();
            }
        });
    }

    private void notifySelection() {
        if (onCellSelected != null) {
            onCellSelected.accept(position);
        }
    }

    private void validateCell(Cell cell) {
        if ((cell == null) || !position.equals(cell.getPosition())) {
            throw new IllegalArgumentException("Expected a cell at " + position);
        }
        if ((cell.getValue() < Cell.EMPTY_VALUE) || (cell.getValue() > GRID_SIZE)) {
            throw new IllegalArgumentException("Cell value must be between 0 and 9");
        }
        for (Integer note : cell.getNotes()) {
            if ((note == null) || (note < 1) || (note > GRID_SIZE)) {
                throw new IllegalArgumentException("Notes must be between 1 and 9");
            }
        }
    }

    private void refreshAppearance() {
        if (palette == null) {
            return;
        }
        setBackground(new Background(new BackgroundFill(
                color(backgroundRole()), CornerRadii.EMPTY, Insets.EMPTY)));
        BorderStroke grid = stroke(ThemeColorRole.GRID_LINE, GRID_WIDTH);
        setBorder((isSelected || isFocused())
                ? new Border(grid, stroke(ThemeColorRole.ACCENT, SELECTION_WIDTH))
                : new Border(grid));
        valueLabel.setTextFill(color(hasConflict ? ThemeColorRole.ERROR_TEXT
                : (isFixed ? ThemeColorRole.FIXED_NUMBER : ThemeColorRole.USER_NUMBER)));
        for (Label note : noteLabels) {
            note.setTextFill(color(ThemeColorRole.NOTE_TEXT));
        }
    }

    private ThemeColorRole backgroundRole() {
        ThemeColorRole role = ThemeColorRole.CELL_BACKGROUND;
        if (isDiagonalHighlighted) {
            role = ThemeColorRole.DIAGONAL_TINT;
        }
        if (isPeerHighlighted) {
            role = ThemeColorRole.CELL_PEER_HIGHLIGHT;
        }
        if (isSameDigitHighlighted) {
            role = ThemeColorRole.CELL_SAME_DIGIT;
        }
        if (isSelected) {
            role = ThemeColorRole.CELL_SELECTED;
        }
        if (isHintHighlighted) {
            role = ThemeColorRole.CELL_HINT_HIGHLIGHT;
        }
        if (isCompletionHighlighted) {
            role = ThemeColorRole.CELL_SAME_DIGIT;
        }
        return hasConflict ? ThemeColorRole.ERROR_BACKGROUND : role;
    }

    private void updateFonts() {
        if (palette == null) {
            return;
        }
        double side = Math.min(getWidth(), getHeight());
        if (side <= 0.0) {
            side = PREFERRED_SIZE;
        }
        String family = palette.getFontFamily();
        valueLabel.setFont(Font.font(family,
                isFixed ? FontWeight.BOLD : FontWeight.NORMAL, side * DIGIT_SCALE));
        for (Label note : noteLabels) {
            note.setFont(Font.font(family, side * NOTE_SCALE));
        }
    }

    private Color color(ThemeColorRole role) {
        return Color.web(palette.getColor(role));
    }

    private BorderStroke stroke(ThemeColorRole role, double width) {
        return new BorderStroke(color(role), BorderStrokeStyle.SOLID,
                CornerRadii.EMPTY, new BorderWidths(width));
    }
}
