/*
 * Interactive Board Creator screen allowing users to author, validate, import/export, and play puzzles.
 */
package gui.view;

import gui.component.BoardGridPane;
import gui.component.NumberPadPane;
import gui.theme.ThemeAppearanceState;
import gui.theme.UiStyles;
import java.io.File;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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
 * wired to {@link GameSession#enterBoardCreator(VariantType)},
 * {@link GameSession#validateCreatorBoard()}, {@link GameSession#playCreatorBoard(Difficulty)},
 * and {@link FileGameStorage} for puzzle import/export.
 */
public class BoardCreatorView extends StackPane {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;

    private final Pane canvas = new Pane();
    private final Group scaled;
    private final GameSession session;
    private final FileGameStorage storage;
    private final BoardGridPane boardPane;
    private final NumberPadPane numberPad;

    private final HBox header = new HBox(18);
    private final Button backButton = new Button("\u2190 Home");
    private final Label titleLabel = new Label("Board Creator");
    private final Button standardButton = new Button("Standard 9\u00D79");
    private final Button diagonalButton = new Button("Diagonal 9\u00D79");

    private final VBox controlPanel = new VBox(16);
    private final Label statusLabel = new Label("Place clues on the grid, then click Validate.");
    private final Button clearCellButton = new Button("Clear Cell");
    private final Button clearBoardButton = new Button("Clear Board");
    private final Button validateButton = new Button("Validate");
    private final Button importButton = new Button("Import");
    private final Button exportButton = new Button("Export");
    private final Button playButton = new Button("Play This Board");

    private ThemeAppearanceState appearanceState;
    private VariantType activeVariant = VariantType.STANDARD;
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

        canvas.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);

        this.session.enterBoardCreator(activeVariant);
        ThemePalette palette = appearanceState.getPalette();
        this.boardPane = new BoardGridPane(this.session.getBoard(), palette);
        this.numberPad = new NumberPadPane(palette);

        buildHeader();
        buildControls();

        canvas.getChildren().addAll(header, boardPane, controlPanel);
        scaled = new Group(canvas);
        getChildren().add(scaled);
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
     * Resets the creator session to a fresh empty board of {@code variant}.
     *
     * @param variant target board variant
     */
    public void resetCreator(VariantType variant) {
        this.activeVariant = Objects.requireNonNull(variant, "variant must not be null");
        session.enterBoardCreator(activeVariant);
        boardPane.setBoard(session.getBoard());
        numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        statusLabel.setText("Place clues on the grid, then click Validate.");
        playButton.setDisable(true);
        applyAppearance(appearanceState);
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
        String border = palette.getColor(ThemeColorRole.GRID_LINE);
        String accent = palette.getColor(ThemeColorRole.ACCENT);

        canvas.setStyle("-fx-background-color: " + bg + ";");
        setStyle("-fx-background-color: " + bg + ";");

        boardPane.onThemeChanged(palette);
        numberPad.onThemeChanged(palette);
        numberPad.setUiTheme(state.getUiTheme());

        header.setStyle("-fx-border-color: " + palette.getColor(ThemeColorRole.BOX_BORDER)
            + "; -fx-border-width: 0 0 3 0;");
        titleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 42px; -fx-text-fill: "
            + primary + ";");

        styleChip(backButton, false, palette);
        styleChip(standardButton, activeVariant == VariantType.STANDARD, palette);
        styleChip(diagonalButton, activeVariant == VariantType.DIAGONAL, palette);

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
        header.setPadding(new Insets(16, 72, 16, 72));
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
        statusLabel.setPrefWidth(460);

        numberPad.setOnNumberSelected(digit -> {
            BoardPosition pos = boardPane.getSelectedPosition();
            if (pos != null) {
                session.setCreatorCell(pos.getRow(), pos.getCol(), digit);
                boardPane.refresh();
                numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
                playButton.setDisable(true);
            }
        });

        clearCellButton.setOnAction(event -> {
            BoardPosition pos = boardPane.getSelectedPosition();
            if (pos != null) {
                session.setCreatorCell(pos.getRow(), pos.getCol(), Cell.EMPTY_VALUE);
                boardPane.refresh();
                numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
                playButton.setDisable(true);
            }
        });
        clearBoardButton.setOnAction(event -> resetCreator(activeVariant));
        validateButton.setOnAction(event -> runValidation());
        importButton.setOnAction(event -> importBoard());
        exportButton.setOnAction(event -> exportBoard());

        playButton.setPrefWidth(410);
        playButton.setMinHeight(64);
        playButton.setDisable(true);
        playButton.setOnAction(event -> {
            BoardValidationResult result = session.validateCreatorBoard();
            if (result.isSolvable() && result.getConflictingPositions().isEmpty()) {
                session.playCreatorBoard(Difficulty.MEDIUM);
                if (onPlayBoard != null) {
                    onPlayBoard.accept(Difficulty.MEDIUM);
                }
            } else {
                statusLabel.setText(result.getMessage());
            }
        });

        HBox row1 = new HBox(12, clearCellButton, clearBoardButton, validateButton);
        HBox row2 = new HBox(12, importButton, exportButton);
        row1.setAlignment(Pos.CENTER_LEFT);
        row2.setAlignment(Pos.CENTER_LEFT);

        controlPanel.setAlignment(Pos.TOP_LEFT);
        controlPanel.getChildren().addAll(statusLabel, row1, row2, numberPad, playButton);
        place(controlPanel, 860, 160, 480, 760);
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
            : palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT);
        String text = active ? "#FFFFFF" : palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        button.setStyle("-fx-background-color: " + fill + "; -fx-text-fill: " + text
            + "; -fx-font-family: 'Manrope'; -fx-font-size: 16px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-padding: 10 18; -fx-cursor: hand;");
    }

    private void place(Region node, double x, double y, double width, double height) {
        node.setManaged(false);
        node.resizeRelocate(x, y, width, height);
    }

    private void fit() {
        double factor = Math.min(getWidth() / DESIGN_WIDTH, getHeight() / DESIGN_HEIGHT);
        if (factor > 0) {
            scaled.setScaleX(factor);
            scaled.setScaleY(factor);
        }
    }
}
