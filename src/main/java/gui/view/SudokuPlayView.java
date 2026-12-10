/*
 * Scaled 1440x1024 gameplay screen matching Figma Play and CP - Play compositions.
 */
package gui.view;

import gui.component.BoardCelebrationOverlay;
import gui.component.BoardGridPane;
import gui.component.BoardPresentationPane;
import gui.component.GameOverlayPane;
import gui.component.HintBannerPane;
import gui.component.NumberPadPane;
import gui.component.StatusBarPane;
import gui.component.ThemePopupPane;
import gui.component.ToolbarPane;
import gui.theme.ThemeAppearanceState;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.CacheHint;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import logic.board.ConstraintGroup;
import logic.game.GameSession;
import logic.game.GameStatus;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Scales the Figma 1440x1024 play composition while preserving its proportions,
 * supporting Light, Dark, CP Chula, and Custom themes with live theme switching.
 */
public class SudokuPlayView extends StackPane implements ThemeListener {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;
    private static final double HALF_RES_BLUR_RADIUS = 8.0;

    private final Pane canvas = new Pane();
    private final Pane playContentLayer = new Pane();
    private final ImageView blurredBackdropView = new ImageView();
    private final Group scaled;
    private final ImageView background = UiStyles.image("background-cp", DESIGN_WIDTH, DESIGN_HEIGHT);
    private final ImageView customBackground = new ImageView();
    private final Region veil = new Region();
    private final BoardGridPane board;
    private final BoardPresentationPane presentation;
    private final NumberPadPane numberPad;
    private final ToolbarPane toolbar;
    private final StatusBarPane statusBar;
    private final HintBannerPane hintBanner;
    private final BoardCelebrationOverlay celebrationOverlay = new BoardCelebrationOverlay();
    private final GameOverlayPane gameOverlay = new GameOverlayPane();
    private final Region themeBackdrop = new Region();
    private final ThemePopupPane themePopup;
    private final Label footer = new Label(
        "We love Prog Meth, Data Structure, Digital Logic, Digital Logic Lab, Discrete, Stat, Com Eng Ess!");

    private UiTheme theme = UiTheme.NORMAL;
    private ThemeAppearanceState appearanceState;
    private Consumer<ThemeAppearanceState> onAppearanceChanged;

    /**
     * Creates a gameplay view bound to {@code session}'s active board and {@code initialTheme}.
     *
     * @param session      active game session
     * @param initialTheme starting artwork family
     */
    public SudokuPlayView(GameSession session, UiTheme initialTheme) {
        this(session, initialTheme == UiTheme.CP
            ? ThemeAppearanceState.defaultLight().withMode(gui.theme.ThemeModeOption.CP_CHULA)
            : ThemeAppearanceState.defaultLight());
    }

    /**
     * Creates a gameplay view bound to {@code session} and initialized with {@code initialState}.
     *
     * @param session      active game session
     * @param initialState starting theme appearance state
     */
    public SudokuPlayView(GameSession session, ThemeAppearanceState initialState) {
        this.appearanceState = Objects.requireNonNull(initialState, "initialState must not be null");
        ThemePalette palette = appearanceState.getPalette();
        canvas.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        canvas.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);

        playContentLayer.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        playContentLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        playContentLayer.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        playContentLayer.setClip(new Rectangle(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT));

        blurredBackdropView.setFitWidth(DESIGN_WIDTH);
        blurredBackdropView.setFitHeight(DESIGN_HEIGHT);
        blurredBackdropView.setPreserveRatio(false);
        blurredBackdropView.setSmooth(true);
        blurredBackdropView.setMouseTransparent(true);
        blurredBackdropView.setEffect(new GaussianBlur(HALF_RES_BLUR_RADIUS));
        blurredBackdropView.setCache(true);
        blurredBackdropView.setCacheHint(CacheHint.SPEED);
        blurredBackdropView.setClip(new Rectangle(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT));
        blurredBackdropView.setVisible(false);
        blurredBackdropView.setManaged(false);

        board = new BoardGridPane(session.getBoard(), palette);
        presentation = new BoardPresentationPane(board);
        numberPad = new NumberPadPane(palette);
        toolbar = new ToolbarPane(palette);
        toolbar.setHeaderPauseUsed(true);
        toolbar.takeSupplementalControls();
        statusBar = new StatusBarPane(palette);
        hintBanner = new HintBannerPane(palette);
        themePopup = new ThemePopupPane(appearanceState);

        applyCoverImage(background, background.getImage());
        customBackground.setFitWidth(DESIGN_WIDTH);
        customBackground.setFitHeight(DESIGN_HEIGHT);
        customBackground.setPreserveRatio(false);
        customBackground.setMouseTransparent(true);
        customBackground.setVisible(false);

        veil.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        veil.setMouseTransparent(true);

        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 24px; -fx-font-weight: 400;"
            + " -fx-text-fill: #000000;");

        themeBackdrop.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        themeBackdrop.setStyle("-fx-background-color: rgba(245,240,231,0.40);");
        themeBackdrop.setOnMouseClicked(event -> setThemePopupOpen(false));
        themePopup.setOnCloseRequested(() -> setThemePopupOpen(false));
        themePopup.setOnAppearanceChanged(nextState -> {
            applyAppearance(nextState);
            if (onAppearanceChanged != null) {
                onAppearanceChanged.accept(nextState);
            }
        });
        place(themePopup, 620, 120, 780, 480);
        setThemePopupOpen(false);

        playContentLayer.getChildren().addAll(
            background,
            customBackground,
            veil,
            presentation,
            toolbar,
            numberPad,
            statusBar,
            footer,
            hintBanner,
            celebrationOverlay
        );
        gameOverlay.visibleProperty().addListener((obs, oldVal, newVal) -> syncBlurredBackdrop());
        themePopup.visibleProperty().addListener((obs, oldVal, newVal) -> syncBlurredBackdrop());

        canvas.getChildren().addAll(
            playContentLayer,
            blurredBackdropView,
            gameOverlay,
            themeBackdrop,
            themePopup
        );
        scaled = new Group(canvas);
        getChildren().add(scaled);
        widthProperty().addListener((obs, oldVal, newVal) -> fit());
        heightProperty().addListener((obs, oldVal, newVal) -> fit());

        applyAppearance(appearanceState);
        refresh(session);
        showHintBanner(false);
    }

    /**
     * Returns the interactive 9x9 board grid component.
     *
     * @return board grid pane
     */
    public BoardGridPane getBoardPane() {
        return board;
    }

    /**
     * Returns the 3x3 digit input pad component.
     *
     * @return number pad pane
     */
    public NumberPadPane getNumberPad() {
        return numberPad;
    }

    /**
     * Returns the action toolbar component.
     *
     * @return toolbar pane
     */
    public ToolbarPane getToolbar() {
        return toolbar;
    }

    /**
     * Returns the top status bar component.
     *
     * @return status bar pane
     */
    public StatusBarPane getStatusBar() {
        return statusBar;
    }

    /**
     * Returns the hint explanation banner component.
     *
     * @return hint banner pane
     */
    public HintBannerPane getHintBanner() {
        return hintBanner;
    }

    /**
     * Returns the Paused/Won/Lost modal overlay pane.
     *
     * @return game overlay pane
     */
    public GameOverlayPane getGameOverlay() {
        return gameOverlay;
    }

    /**
     * Plays both the board cell wave and surrounding celebration sparkles/CP artwork
     * for newly solved rows, columns, 3x3 boxes, or diagonals.
     *
     * @param completedGroups newly solved constraint groups
     */
    public void celebrateCompletedUnits(List<ConstraintGroup> completedGroups) {
        if ((completedGroups == null) || completedGroups.isEmpty()) {
            return;
        }
        board.playUnitCompletionWave(completedGroups);
        celebrationOverlay.playUnitCompleted(completedGroups, appearanceState);
    }

    /**
     * Synchronizes the Paused/Won/Lost modal overlay and board pause mask with {@code session}.
     *
     * @param session active game session
     */
    public void syncOverlayForSession(GameSession session) {
        GameStatus status = session.getStatus();
        if (status == GameStatus.PAUSED) {
            board.setPausedMask(true);
            numberPad.setInputEnabled(false);
            statusBar.setPaused(true);
            toolbar.setPaused(true);
            gameOverlay.showOverlay(
                GameOverlayPane.OverlayKind.PAUSED,
                session.getElapsedSeconds(),
                session.getDifficulty(),
                session.getBoard().getVariantType(),
                appearanceState
            );
        } else if (status == GameStatus.WON) {
            board.setPausedMask(false);
            numberPad.setInputEnabled(false);
            statusBar.setPaused(false);
            toolbar.setPaused(false);
            gameOverlay.showOverlay(
                GameOverlayPane.OverlayKind.WON,
                session.getElapsedSeconds(),
                session.getDifficulty(),
                session.getBoard().getVariantType(),
                appearanceState
            );
        } else if (status == GameStatus.LOST) {
            board.setPausedMask(false);
            numberPad.setInputEnabled(false);
            statusBar.setPaused(false);
            toolbar.setPaused(false);
            gameOverlay.showOverlay(
                GameOverlayPane.OverlayKind.LOST,
                session.getElapsedSeconds(),
                session.getDifficulty(),
                session.getBoard().getVariantType(),
                appearanceState
            );
        } else {
            board.setPausedMask(false);
            numberPad.setInputEnabled(true);
            statusBar.setPaused(false);
            toolbar.setPaused(false);
            gameOverlay.hideOverlay();
        }
    }

    /**
     * Registers a callback invoked when the player changes theme mid-game via the popup.
     *
     * @param handler appearance update callback
     */
    public void setOnAppearanceChanged(Consumer<ThemeAppearanceState> handler) {
        this.onAppearanceChanged = handler;
    }

    /**
     * Opens or closes the floating Theme Mode popup on the Play screen.
     *
     * @param open {@code true} to show the Theme Mode popup
     */
    public void setThemePopupOpen(boolean open) {
        themeBackdrop.setVisible(open);
        themeBackdrop.setManaged(open);
        themePopup.setVisible(open);
        themePopup.setManaged(open);
        if (open) {
            themePopup.syncFromState(appearanceState);
        }
    }

    /**
     * Returns whether the floating Theme Mode popup is currently visible.
     *
     * @return {@code true} when open
     */
    public boolean isThemePopupOpen() {
        return themePopup.isVisible();
    }

    /**
     * Refreshes board cells, remaining digit counts, status bar, and toolbar state from {@code session}.
     *
     * @param session active game session
     */
    public void refresh(GameSession session) {
        board.refresh();
        numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        statusBar.render(session);
        statusBar.setRedoEnabled(session.canRedo());
        toolbar.setInputMode(session.getInputMode());
        toolbar.setActionEnabled(ToolbarPane.Action.UNDO, session.canUndo());
        toolbar.setActionEnabled(ToolbarPane.Action.REDO, session.canRedo());
    }

    /**
     * Shows or hides the hint explanation banner.
     *
     * @param show {@code true} to display the banner
     */
    public void showHintBanner(boolean show) {
        hintBanner.setVisible(show);
        hintBanner.setManaged(show);
    }

    /**
     * Switches artwork layout between Normal and CP themes using the default palette for that family.
     *
     * @param value target visual artwork family
     */
    public void setUiTheme(UiTheme value) {
        Objects.requireNonNull(value, "UiTheme must not be null");
        ThemeAppearanceState derived = value == UiTheme.CP
            ? appearanceState.withMode(gui.theme.ThemeModeOption.CP_CHULA)
            : appearanceState.withMode(gui.theme.ThemeModeOption.LIGHT);
        applyAppearance(derived);
    }

    /**
     * Applies a full {@link ThemeAppearanceState} including palette, artwork family, and custom images.
     *
     * @param state active appearance state
     */
    public void applyAppearance(ThemeAppearanceState state) {
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");
        this.theme = state.getUiTheme();
        boolean cp = theme == UiTheme.CP;
        boolean hasCustomBg = state.getCustomBackgroundImage() != null;

        onThemeChanged(state.getPalette());
        presentation.setUiTheme(theme);
        presentation.setCustomBoardImage(state.getCustomBoardImage());
        numberPad.setUiTheme(theme);
        statusBar.setUiTheme(theme);

        background.setVisible(cp);
        if (hasCustomBg) {
            applyCoverImage(customBackground, state.getCustomBackgroundImage());
            customBackground.setVisible(true);
            veil.setStyle(state.isDarkSurface()
                ? "-fx-background-color: rgba(28,22,18,0.68);"
                : "-fx-background-color: rgba(245,240,231,0.74);");
            veil.setVisible(true);
        } else {
            customBackground.setVisible(false);
            veil.setStyle("-fx-background-color: linear-gradient(to right, "
                + "rgba(245,240,231,0.96) 0%, rgba(245,240,231,0.92) 48%, "
                + "rgba(245,240,231,0.82) 100%);");
            veil.setVisible(cp);
        }

        themeBackdrop.setStyle(state.isDarkSurface()
            ? "-fx-background-color: rgba(16,12,9,0.45);"
            : "-fx-background-color: rgba(245,240,231,0.40);");

        footer.setVisible(cp);
        place(statusBar, 0, 0, DESIGN_WIDTH, 114);
        place(presentation, cp ? 105 : 106, cp ? 124 : 220, cp ? 680 : 675, cp ? 776 : 675);
        place(toolbar, 938.5, cp ? 228.0 : 246.0, 365, 236);
        place(numberPad, cp ? 912.0 : 926.0, cp ? 458.0 : 505.0,
            cp ? 418.0 : 390.0, cp ? 446.0 : 390.0);
        place(footer, 114, 933, 1226, 67);
        hintBanner.setPrefWidth(520);
        hintBanner.setMaxWidth(520);
        place(hintBanner, 861, 118, 520, 102);
        place(celebrationOverlay, 0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        place(gameOverlay, 0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        gameOverlay.applyAppearance(state);
        themePopup.syncFromState(state);
        if (blurredBackdropView.isVisible()) {
            captureBlurredBackdrop();
        }
    }

    private void syncBlurredBackdrop() {
        boolean modalOpen = gameOverlay.isVisible() || themePopup.isVisible();
        if (modalOpen) {
            captureBlurredBackdrop();
            blurredBackdropView.setVisible(true);
            playContentLayer.setVisible(false);
        } else {
            blurredBackdropView.setVisible(false);
            blurredBackdropView.setImage(null);
            playContentLayer.setVisible(true);
        }
    }

    private void captureBlurredBackdrop() {
        if (getScene() == null) {
            return;
        }
        boolean wasVisible = playContentLayer.isVisible();
        playContentLayer.setVisible(true);
        playContentLayer.applyCss();
        playContentLayer.layout();
        blurredBackdropView.setImage(
            UiStyles.captureHalfResSnapshot(playContentLayer, DESIGN_WIDTH, DESIGN_HEIGHT));
        playContentLayer.setVisible(wasVisible);
    }

    /**
     * Propagates {@link ThemePalette} changes to all play-screen subcomponents.
     *
     * @param palette active theme palette
     */
    @Override
    public void onThemeChanged(ThemePalette palette) {
        board.onThemeChanged(palette);
        numberPad.onThemeChanged(palette);
        toolbar.onThemeChanged(palette);
        statusBar.onThemeChanged(palette);
        hintBanner.onThemeChanged(palette);
        String bgHex = palette.getColor(ThemeColorRole.BACKGROUND);
        playContentLayer.setStyle("-fx-background-color: " + bgHex + ";");
        canvas.setStyle("-fx-background-color: " + bgHex + ";");
        setStyle("-fx-background-color: " + bgHex + ";");
    }

    private void applyCoverImage(ImageView target, Image source) {
        if (source == null) {
            return;
        }
        target.setImage(source);
        double imageWidth = source.getWidth();
        double imageHeight = source.getHeight();
        if ((imageWidth > 0) && (imageHeight > 0)) {
            double coverScale = Math.max(DESIGN_WIDTH / imageWidth, DESIGN_HEIGHT / imageHeight);
            double cropWidth = DESIGN_WIDTH / coverScale;
            double cropHeight = DESIGN_HEIGHT / coverScale;
            target.setViewport(new Rectangle2D(
                (imageWidth - cropWidth) / 2.0,
                (imageHeight - cropHeight) / 2.0,
                cropWidth,
                cropHeight
            ));
        }
        target.setFitWidth(DESIGN_WIDTH);
        target.setFitHeight(DESIGN_HEIGHT);
        target.setPreserveRatio(false);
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
