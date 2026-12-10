/*
 * Interactive Board Creator screen allowing users to author, validate, import/export, and play puzzles.
 */
package gui.view;

import gui.component.BoardGridPane;
import gui.component.NumberPadPane;
import gui.controller.KeyboardShortcutHandler.ShortcutAction;
import gui.theme.ThemeAppearanceState;
import gui.theme.UiStyles;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.BoardValidationResult;
import logic.game.GameSession;
import logic.persistence.FileGameStorage;
import logic.persistence.GameSnapshot;
import logic.persistence.StorageException;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;

/**
 * Scaled 1440x1024 Board Creator workspace reusing {@link BoardGridPane} and {@link NumberPadPane},
 * supporting keyboard entry, variant and difficulty selection, live validation, `.sudoku`
 * import/export, and one-click launch into gameplay.
 */
public class BoardCreatorView extends StackPane {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;
    private static final double HEADER_HEIGHT = 114.0;
    private static final double HEADER_DIVIDER_THICKNESS = 3.0;

    private final Pane headerDividerLayer = new Pane();
    private final Region headerDivider = new Region();
    private final Pane canvas = new Pane();
    private final Scale canvasScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final Rectangle rootClip = new Rectangle();
    private final GameSession session;
    private final FileGameStorage storage;
    private final BoardGridPane boardPane;
    private final NumberPadPane numberPad;

    private final HBox header = new HBox(18);
    private final Button backButton = new Button("\u2190 Home");
    private final Label titleLabel = new Label("Board Creator");
    private final Button standardButton = new Button("Standard 9\u00D79");
    private final Button diagonalButton = new Button("Diagonal 9\u00D79");

    private final VBox controlPanel = new VBox(14);
    private final Label statusLabel = new Label("Place clues (mouse or keyboard 1\u20139), then Validate.");
    private final Map<Difficulty, Button> difficultyButtons = new EnumMap<>(Difficulty.class);
    private final Button clearCellButton = new Button("Clear Cell");
    private final Button clearBoardButton = new Button("Clear Board");
    private final Button validateButton = new Button("Validate");
    private final Button importButton = new Button("Import");
    private final Button exportButton = new Button("Export");
    private final Button playButton = new Button("Play This Board");

    private ThemeAppearanceState appearanceState;
    private VariantType activeVariant = VariantType.STANDARD;
    private Difficulty selectedDifficulty = Difficulty.MEDIUM;
    private Runnable onBackHome;
    private Consumer<Difficulty> onPlayBoard;

    /**
     * Creates a Board Creator screen bound to {@code session} and {@code storage}.
     *
     * @param session      game session used for creator mode and validation
     * @param storage      storage backend for import/export
     * @param initialState starting theme appearance state
     */
    public BoardCreatorView(
            GameSession session,
            FileGameStorage storage,
            ThemeAppearanceState initialState) {
        UiStyles.loadFonts();
        this.session = Objects.requireNonNull(session, "session must not be null");
        this.storage = Objects.requireNonNull(storage, "storage must not be null");
        this.appearanceState = Objects.requireNonNull(initialState, "initialState must not be null");

        setMinSize(0.0, 0.0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        rootClip.widthProperty().bind(widthProperty());
        rootClip.heightProperty().bind(heightProperty());
        setClip(rootClip);

        canvas.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setManaged(false);
        canvas.getTransforms().add(canvasScale);

        this.session.enterBoardCreator(activeVariant);
        ThemePalette palette = appearanceState.getPalette();
        this.boardPane = new BoardGridPane(this.session.getBoard(), palette);
        this.numberPad = new NumberPadPane(palette);

        buildHeader();
        buildControls();

        headerDividerLayer.setMouseTransparent(true);
        headerDividerLayer.setMinSize(0.0, 0.0);
        headerDividerLayer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        headerDivider.setManaged(false);
        headerDividerLayer.getChildren().add(headerDivider);

        canvas.getChildren().addAll(header, boardPane, controlPanel);
        setAlignment(Pos.CENTER);
        getChildren().addAll(headerDividerLayer, canvas);
        widthProperty().addListener((obs, oldVal, newVal) -> fit());
        heightProperty().addListener((obs, oldVal, newVal) -> fit());

        applyAppearance(this.appearanceState);
    }

    /**
     * Registers the callback invoked when returning to Home.
     *
     * @param handler home navigation callback
     */
    public void setOnBackHome(Runnable handler) {
        this.onBackHome = handler;
    }

    /**
     * Registers the callback invoked when the player launches their validated custom board.
     *
     * @param handler callback receiving chosen {@link Difficulty}
     */
    public void setOnPlayBoard(Consumer<Difficulty> handler) {
        this.onPlayBoard = handler;
    }

    /**
     * Handles keyboard shortcuts (digits 1-9, erase, arrow/WASD navigation) while authoring.
     *
     * @param shortcut resolved keyboard action
     * @return {@code true} if the shortcut was handled
     */
    public boolean handleShortcut(ShortcutAction shortcut) {
        if (shortcut == null) {
            return false;
        }
        return switch (shortcut.type()) {
            case DIGIT -> {
                applyCreatorDigit(shortcut.digit());
                yield true;
            }
            case ERASE -> {
                applyCreatorDigit(Cell.EMPTY_VALUE);
                yield true;
            }
            case MOVE_UP -> {
                moveSelection(-1, 0);
                yield true;
            }
            case MOVE_DOWN -> {
                moveSelection(1, 0);
                yield true;
            }
            case MOVE_LEFT -> {
                moveSelection(0, -1);
                yield true;
            }
            case MOVE_RIGHT -> {
                moveSelection(0, 1);
                yield true;
            }
            default -> false;
        };
    }

    /**
     * Resets the creator session to a fresh empty board of {@code variant}.
     *
     * @param variant target board variant
     */
    public void resetCreator(VariantType variant) {
        this.activeVariant = Objects.requireNonNull(variant, "variant must not be null");
        session.enterBoardCreator(activeVariant);
        boardPane.setBoard(session.getBoard());
        numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        statusLabel.setText("Place clues (mouse or keyboard 1\u20139), then Validate.");
        playButton.setDisable(true);
        applyAppearance(appearanceState);
    }

    /**
     * Refreshes the displayed creator grid and number-pad counts from the current session board
     * and runs validation so the status banner and Play button reflect the latest clues.
     */
    public void refreshAndValidate() {
        boardPane.setBoard(session.getBoard());
        numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        applyAppearance(appearanceState);
        runValidation();
    }

    /**
     * Applies the supplied {@link ThemeAppearanceState} across all creator UI elements.
     *
     * @param state active appearance state
     */
    public void applyAppearance(ThemeAppearanceState state) {
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");
        ThemePalette palette = state.getPalette();
        String bg = palette.getColor(ThemeColorRole.BACKGROUND);
        String surface = palette.getColor(ThemeColorRole.SURFACE);
        String primary = palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String border = UiStyles.outerBorderColor(palette);
        String accent = palette.getColor(ThemeColorRole.ACCENT);

        setStyle("-fx-background-color: " + bg + ";");
        headerDivider.setStyle("-fx-background-color: " + UiStyles.outerDividerColor(palette) + ";");

        boardPane.onThemeChanged(palette);
        numberPad.onThemeChanged(palette);
        numberPad.setUiTheme(state.getUiTheme());

        header.setStyle("-fx-background-color: transparent;");
        titleLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 48px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + primary + ";");

        styleChip(backButton, false, palette);
        styleChip(standardButton, activeVariant == VariantType.STANDARD, palette);
        styleChip(diagonalButton, activeVariant == VariantType.DIAGONAL, palette);
        for (Map.Entry<Difficulty, Button> entry : difficultyButtons.entrySet()) {
            styleChip(entry.getValue(), entry.getKey() == selectedDifficulty, palette);
        }

        statusLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 16px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + primary + "; -fx-background-color: " + surface
            + "; -fx-border-color: " + border + "; -fx-border-radius: 14; -fx-background-radius: 14;"
            + " -fx-padding: 12 16;");

        styleChip(clearCellButton, false, palette);
        styleChip(clearBoardButton, false, palette);
        styleChip(validateButton, true, palette);
        styleChip(importButton, false, palette);
        styleChip(exportButton, false, palette);

        playButton.setStyle("-fx-background-color: " + accent
            + "; -fx-text-fill: white; -fx-font-family: 'Manrope'; -fx-font-size: 24px;"
            + " -fx-font-weight: 700; -fx-background-radius: 999; -fx-cursor: hand;");
    }

    private void buildHeader() {
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 106, 16, 106));
        backButton.setOnAction(event -> {
            if (onBackHome != null) {
                onBackHome.run();
            }
        });
        standardButton.setOnAction(event -> resetCreator(VariantType.STANDARD));
        diagonalButton.setOnAction(event -> resetCreator(VariantType.DIAGONAL));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(backButton, titleLabel, spacer, standardButton, diagonalButton);
        place(header, 0, 0, DESIGN_WIDTH, 114);
    }

    private void buildControls() {
        place(boardPane, 106, 180, 675, 675);

        statusLabel.setWrapText(true);
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.setPrefWidth(390);
        statusLabel.setMaxWidth(390);

        numberPad.setMaxSize(390, 390);
        numberPad.setPrefSize(390, 390);
        numberPad.setOnNumberSelected(this::applyCreatorDigit);
        clearCellButton.setOnAction(event -> applyCreatorDigit(Cell.EMPTY_VALUE));
        clearBoardButton.setOnAction(event -> resetCreator(activeVariant));
        validateButton.setOnAction(event -> runValidation());
        importButton.setOnAction(event -> importBoard());
        exportButton.setOnAction(event -> exportBoard());

        HBox difficultyRow = new HBox(10);
        difficultyRow.setAlignment(Pos.CENTER);
        for (Difficulty difficulty : Difficulty.values()) {
            Button btn = new Button(difficulty.getDisplayName());
            btn.setOnAction(event -> {
                selectedDifficulty = difficulty;
                applyAppearance(appearanceState);
            });
            difficultyButtons.put(difficulty, btn);
            difficultyRow.getChildren().add(btn);
        }

        playButton.setPrefWidth(390);
        playButton.setMinHeight(60);
        playButton.setDisable(true);
        playButton.setOnAction(event -> {
            BoardValidationResult result = session.validateCreatorBoard();
            if (result.isSolvable() && result.getConflictingPositions().isEmpty()) {
                session.playCreatorBoard(selectedDifficulty);
                if (onPlayBoard != null) {
                    onPlayBoard.accept(selectedDifficulty);
                }
            } else {
                statusLabel.setText(result.getMessage());
            }
        });

        HBox row1 = new HBox(12, clearCellButton, clearBoardButton, validateButton);
        HBox row2 = new HBox(12, importButton, exportButton);
        row1.setAlignment(Pos.CENTER);
        row2.setAlignment(Pos.CENTER);

        controlPanel.setAlignment(Pos.TOP_CENTER);
        controlPanel.getChildren().addAll(
            statusLabel, row1, row2, difficultyRow, numberPad, playButton);
        place(controlPanel, 912, 152, 422, 780);
    }

    private void applyCreatorDigit(int digit) {
        BoardPosition pos = boardPane.getSelectedPosition();
        if (pos == null) {
            return;
        }
        session.setCreatorCell(pos.getRow(), pos.getCol(), digit);
        boardPane.refresh();
        numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        playButton.setDisable(true);
    }

    private void moveSelection(int dRow, int dCol) {
        BoardPosition current = boardPane.getSelectedPosition();
        int row = current == null ? 0 : Math.max(0, Math.min(8, current.getRow() + dRow));
        int col = current == null ? 0 : Math.max(0, Math.min(8, current.getCol() + dCol));
        boardPane.selectCell(row, col);
    }

    private void runValidation() {
        BoardValidationResult result = session.validateCreatorBoard();
        statusLabel.setText(result.getMessage());
        playButton.setDisable(!result.isSolvable() || !result.getConflictingPositions().isEmpty());
    }

    private void importBoard() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Sudoku Board");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Sudoku Files", "*.sudoku", "*.txt"));
        Window owner = getScene() == null ? null : getScene().getWindow();
        File file = chooser.showOpenDialog(owner);
        if (file == null) {
            return;
        }
        try {
            GameSnapshot snapshot = storage.loadGame(file.toPath());
            this.activeVariant = snapshot.getVariantType();
            session.enterBoardCreator(activeVariant);
            int[][] matrix = snapshot.toBoard().toValueMatrix();
            for (int r = 0; r < matrix.length; r++) {
                for (int c = 0; c < matrix[r].length; c++) {
                    if (matrix[r][c] != Cell.EMPTY_VALUE) {
                        session.setCreatorCell(r, c, matrix[r][c]);
                    }
                }
            }
            boardPane.setBoard(session.getBoard());
            numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
            applyAppearance(appearanceState);
            runValidation();
        } catch (StorageException ex) {
            statusLabel.setText("Import failed: " + ex.getMessage());
        }
    }

    private void exportBoard() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Sudoku Board");
        chooser.setInitialFileName("custom-board.sudoku");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Sudoku Files", "*.sudoku"));
        Window owner = getScene() == null ? null : getScene().getWindow();
        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return;
        }
        try {
            session.saveTo(storage, file.toPath());
            statusLabel.setText("Exported board to " + file.getName());
        } catch (StorageException ex) {
            statusLabel.setText("Export failed: " + ex.getMessage());
        }
    }

    private void styleChip(Button button, boolean active, ThemePalette palette) {
        String fill = active
            ? palette.getColor(ThemeColorRole.ACCENT)
            : UiStyles.outerControlFill(palette);
        String text = active ? "#FFFFFF" : palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        button.setStyle("-fx-background-color: " + fill + "; -fx-text-fill: " + text
            + "; -fx-font-family: 'Manrope'; -fx-font-size: 15px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-padding: 8 16; -fx-cursor: hand;");
    }

    private void place(Region node, double x, double y, double width, double height) {
        node.setManaged(false);
        node.resizeRelocate(x, y, width, height);
    }

    private void fit() {
        double w = getWidth();
        double h = getHeight();
        if ((w <= 0.0) || (h <= 0.0)) {
            return;
        }
        double factor = Math.min(w / DESIGN_WIDTH, h / DESIGN_HEIGHT);
        if (factor > 0.0) {
            canvasScale.setX(factor);
            canvasScale.setY(factor);

            double offsetX = (w - (DESIGN_WIDTH * factor)) * 0.5;
            double offsetY = (h - (DESIGN_HEIGHT * factor)) * 0.5;
            canvas.resizeRelocate(offsetX, offsetY, DESIGN_WIDTH, DESIGN_HEIGHT);

            double lineThickness = Math.max(2.0, HEADER_DIVIDER_THICKNESS * factor);
            double lineY = offsetY + (HEADER_HEIGHT * factor) - lineThickness;
            headerDivider.resizeRelocate(0.0, lineY, w, lineThickness);
        }
    }
}
