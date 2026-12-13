/*
 * Scaled 1440x1024 Home screen matching Figma Home, CP - Home, and Theme Mode layouts.
 */
package gui.view;

import gui.component.CpArtwork;
import gui.component.HowToPlayOverlay;
import gui.component.ThemePopupPane;
import gui.theme.ThemeAppearanceState;
import gui.theme.ThemeModeOption;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;

/**
 * Interactive Home screen matching the Figma {@code Home}, {@code CP - Home}, and
 * {@code CP - Home button press} frames with live Theme Mode selection and variant/difficulty launch.
 */
public class HomeView extends StackPane {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;
    private static final double HALF_RES_BLUR_RADIUS = 7.5;
    private static final Duration PRESS_ANIM_DURATION = Duration.millis(110);

    private final StackPane liveBackdropStack = new StackPane();
    private final Pane homeContentLayer = new Pane();
    private final Pane themeOverlayLayer = new Pane();
    private final ImageView blurredBackdropView = new ImageView();
    private final Rectangle rootClip = new Rectangle();
    private final Rectangle blurredBackdropClip = new Rectangle();
    private final PauseTransition resizeBlurDebounce = new PauseTransition(Duration.millis(120));
    private final Scale contentScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final Scale overlayScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final ImageView cpBackground = UiStyles.image("background-cp", DESIGN_WIDTH, DESIGN_HEIGHT);
    private final ImageView customBackground = new ImageView();
    private final Region cpVeil = new Region();
    private final Region modalBackdrop = new Region();

    private final Button themeModeButton = new Button();
    private final ThemePopupPane themePopup;

    private final VBox normalBrandBox = new VBox(8);
    private final Label normalCpLabel = new Label("CP");
    private final Label normalSudokuLabel = new Label("SUDOKU");
    private final Label normalSubtitleLabel = new Label("for everyone who loves CP and\nNUMBERS.");

    private final VBox cpBrandBox = new VBox(6);
    private final Label cpSudokuLabel = new Label("SUDOKU");
    private final Label cpSubtitleLabel = new Label("we love CP and NUMBERS.");

    private final VBox puzzleCard = new VBox(24);
    private final Label chooseTitle = new Label("Choose your puzzle");
    private final HBox variantBar = new HBox(12);
    private final Map<VariantType, Button> variantButtons = new EnumMap<>(VariantType.class);
    private final Map<Difficulty, Button> difficultyButtons = new EnumMap<>(Difficulty.class);
    private final HBox utilityBar = new HBox(12);
    private final Button continueButton = new Button("Continue Saved");
    private final Button creatorButton = new Button("Board Creator");
    private final Button helpButton = new Button("? Help");
    private final Label loadingLabel = new Label("Generating puzzle...");
    private final HowToPlayOverlay howToPlayOverlay = new HowToPlayOverlay();

    private ThemeAppearanceState appearanceState;
    private VariantType selectedVariant = VariantType.STANDARD;
    private BiConsumer<VariantType, Difficulty> onStartGame;
    private Consumer<ThemeAppearanceState> onAppearanceChanged;
    private Runnable onContinueSaved;
    private Runnable onOpenBoardCreator;

    /**
     * Creates the Home screen initialized with {@code initialState}.
     *
     * @param initialState starting appearance state
     */
    public HomeView(ThemeAppearanceState initialState) {
        UiStyles.loadFonts();
        this.appearanceState = Objects.requireNonNull(initialState, "initialState must not be null");
        this.themePopup = new ThemePopupPane(this.appearanceState);

        setMinSize(0.0, 0.0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        rootClip.widthProperty().bind(widthProperty());
        rootClip.heightProperty().bind(heightProperty());
        setClip(rootClip);

        homeContentLayer.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        homeContentLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        homeContentLayer.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        homeContentLayer.setManaged(false);
        homeContentLayer.getTransforms().add(contentScale);

        themeOverlayLayer.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        themeOverlayLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        themeOverlayLayer.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        themeOverlayLayer.setPickOnBounds(false);
        themeOverlayLayer.setManaged(false);
        themeOverlayLayer.getTransforms().add(overlayScale);

        blurredBackdropView.setPreserveRatio(false);
        blurredBackdropView.setSmooth(true);
        blurredBackdropView.setMouseTransparent(true);
        blurredBackdropView.setEffect(new GaussianBlur(HALF_RES_BLUR_RADIUS));
        blurredBackdropView.setCache(true);
        blurredBackdropView.setCacheHint(CacheHint.SPEED);
        blurredBackdropView.setClip(blurredBackdropClip);
        blurredBackdropView.setVisible(false);
        blurredBackdropView.setManaged(false);
        resizeBlurDebounce.setOnFinished(event -> {
            if (blurredBackdropView.isVisible()) {
                captureBlurredBackdrop();
            }
        });

        configureBackgroundLayers();
        configureThemeModeButton();
        configureNormalBrand();
        configureCpBrand();
        configurePuzzleCard();
        configureThemeOverlay();

        homeContentLayer.getChildren().addAll(
            normalBrandBox,
            cpBrandBox,
            puzzleCard,
            themeModeButton
        );
        liveBackdropStack.setAlignment(Pos.CENTER);
        liveBackdropStack.setMinSize(0.0, 0.0);
        liveBackdropStack.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        liveBackdropStack.getChildren().addAll(
            cpBackground,
            customBackground,
            cpVeil,
            homeContentLayer
        );

        themeOverlayLayer.getChildren().add(themePopup);

        themePopup.visibleProperty().addListener((obs, oldVal, newVal) -> syncBlurredBackdrop());
        howToPlayOverlay.visibleProperty().addListener((obs, oldVal, newVal) -> syncBlurredBackdrop());

        setAlignment(Pos.CENTER);
        getChildren().addAll(
            liveBackdropStack,
            blurredBackdropView,
            modalBackdrop,
            themeOverlayLayer,
            howToPlayOverlay
        );

        widthProperty().addListener((obs, oldVal, newVal) -> fit());
        heightProperty().addListener((obs, oldVal, newVal) -> fit());

        applyAppearance(this.appearanceState);
    }

    /**
     * Registers the callback invoked when the player chooses a difficulty to start a puzzle.
     *
     * @param handler callback receiving chosen {@link VariantType} and {@link Difficulty}
     */
    public void setOnStartGame(BiConsumer<VariantType, Difficulty> handler) {
        this.onStartGame = handler;
    }

    /**
     * Registers the callback invoked when the player updates the theme from the Home popover.
     *
     * @param handler callback receiving the updated {@link ThemeAppearanceState}
     */
    public void setOnAppearanceChanged(Consumer<ThemeAppearanceState> handler) {
        this.onAppearanceChanged = handler;
    }

    /**
     * Registers the callback invoked when resuming an autosaved game.
     *
     * @param handler resume-saved-game callback
     */
    public void setOnContinueSaved(Runnable handler) {
        this.onContinueSaved = handler;
    }

    /**
     * Registers the callback invoked when opening Board Creator.
     *
     * @param handler open-board-creator callback
     */
    public void setOnOpenBoardCreator(Runnable handler) {
        this.onOpenBoardCreator = handler;
    }

    /**
     * Shows or hides the {@code Continue Saved} button depending on autosave availability.
     *
     * @param available {@code true} if an in-progress autosave exists
     */
    public void setSavedGameAvailable(boolean available) {
        continueButton.setVisible(available);
        continueButton.setManaged(available);
    }

    /**
     * Toggles the puzzle-generation loading state, disabling puzzle start buttons while busy.
     *
     * @param generating {@code true} while a puzzle is being generated on a background thread
     */
    public void setGenerating(boolean generating) {
        loadingLabel.setVisible(generating);
        loadingLabel.setManaged(generating);
        for (Button button : difficultyButtons.values()) {
            button.setDisable(generating);
        }
        for (Button button : variantButtons.values()) {
            button.setDisable(generating);
        }
        continueButton.setDisable(generating);
        creatorButton.setDisable(generating);
    }

    /**
     * Returns the currently selected Sudoku board variant.
     *
     * @return selected {@link VariantType}
     */
    public VariantType getSelectedVariant() {
        return selectedVariant;
    }

    /**
     * Updates the selected Sudoku board variant shown in the card toggle.
     *
     * @param variant target board variant
     */
    public void setSelectedVariant(VariantType variant) {
        this.selectedVariant = Objects.requireNonNull(variant, "variant must not be null");
        styleVariantButtons();
    }

    /**
     * Opens or closes the floating Theme Mode popover.
     *
     * @param open {@code true} to display the popover
     */
    public void setThemePopupOpen(boolean open) {
        modalBackdrop.setVisible(open);
        modalBackdrop.setManaged(open);
        themePopup.setVisible(open);
        themePopup.setManaged(open);
        if (open) {
            themePopup.syncFromState(appearanceState);
        }
    }

    /**
     * Opens or closes the How-to-Play and Keyboard Shortcuts modal dialog.
     *
     * @param open {@code true} to show the dialog
     */
    public void setHowToPlayOpen(boolean open) {
        if (open) {
            howToPlayOverlay.showDialog(appearanceState);
        } else {
            howToPlayOverlay.hideDialog();
        }
    }

    /**
     * Applies the supplied {@link ThemeAppearanceState} across all Home screen visuals.
     *
     * @param state active appearance state
     */
    public void applyAppearance(ThemeAppearanceState state) {
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");
        ThemePalette palette = state.getPalette();
        boolean cp = state.getUiTheme() == UiTheme.CP;
        javafx.scene.image.Image activeCustomBg = state.getActiveCustomBackgroundImage();
        boolean hasCustomBg = activeCustomBg != null;

        String bgHex = palette.getColor(ThemeColorRole.BACKGROUND);
        liveBackdropStack.setStyle("-fx-background-color: " + bgHex + ";");
        setStyle("-fx-background-color: " + bgHex + ";");

        cpBackground.setVisible(cp);
        cpVeil.setVisible(cp || hasCustomBg);

        if (hasCustomBg) {
            UiStyles.applyCoverViewport(
                customBackground,
                activeCustomBg,
                viewportWidth(),
                viewportHeight());
            customBackground.setVisible(true);
            cpVeil.setStyle(state.isDarkSurface()
                ? "-fx-background-color: rgba(28,22,18,0.62);"
                : "-fx-background-color: rgba(245,240,231,0.72);");
        } else {
            customBackground.setImage(null);
            customBackground.setVisible(false);
            cpVeil.setStyle("-fx-background-color: linear-gradient(to right, "
                + "rgba(245,240,231,0.76) 0%, rgba(245,240,231,0.68) 50%, "
                + "rgba(245,240,231,0.64) 100%);");
        }

        normalBrandBox.setVisible(!cp);
        normalBrandBox.setManaged(!cp);
        cpBrandBox.setVisible(cp);
        cpBrandBox.setManaged(cp);

        String primaryText = palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String secondaryText = palette.getColor(ThemeColorRole.TEXT_SECONDARY);
        normalCpLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 178px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + primaryText + ";");
        normalSudokuLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 108px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + primaryText + ";");
        normalSubtitleLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 28px;"
            + " -fx-text-alignment: center; -fx-text-fill: " + secondaryText + ";");

        cpSudokuLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 108px;"
            + " -fx-font-weight: 600; -fx-text-fill: #49372B;");
        cpSubtitleLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 26px;"
            + " -fx-text-fill: #594A3E;");

        boolean custom = state.getMode() == ThemeModeOption.CUSTOM;
        String cardBg = cp
            ? "#D8C5AB"
            : ((state.isDarkSurface() || custom)
                ? palette.getColor(ThemeColorRole.SURFACE)
                : "#D8C5AB");
        String cardBorder = (state.isDarkSurface() || custom)
            ? UiStyles.outerBorderColor(palette)
            : "rgba(73,55,43,0.12)";
        puzzleCard.setStyle("-fx-background-color: " + cardBg
            + "; -fx-background-radius: 36; -fx-border-color: " + cardBorder
            + "; -fx-border-radius: 36; -fx-border-width: 1.5;"
            + " -fx-effect: dropshadow(gaussian, rgba(40,28,18,0.16), 24, 0.08, 0, 10);");

        modalBackdrop.setStyle(state.isDarkSurface()
            ? "-fx-background-color: rgba(16,12,9,0.45);"
            : "-fx-background-color: rgba(245,240,231,0.45);");

        chooseTitle.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 52px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + (cp ? "#49372B" : primaryText) + ";");

        themeModeButton.setStyle("-fx-background-color: transparent; -fx-padding: 4;"
            + " -fx-cursor: hand;");

        styleVariantButtons();
        styleDifficultyButtons();
        styleUtilityButtons();
        themePopup.syncFromState(state);
        howToPlayOverlay.applyAppearance(state);
        if (blurredBackdropView.isVisible()) {
            captureBlurredBackdrop();
        }
    }

    private void syncBlurredBackdrop() {
        boolean modalOpen = themePopup.isVisible() || howToPlayOverlay.isVisible();
        if (modalOpen) {
            captureBlurredBackdrop();
            blurredBackdropView.setVisible(true);
            liveBackdropStack.setVisible(false);
        } else {
            resizeBlurDebounce.stop();
            blurredBackdropView.setVisible(false);
            blurredBackdropView.setImage(null);
            liveBackdropStack.setVisible(true);
        }
    }

    private void captureBlurredBackdrop() {
        if (getScene() == null) {
            return;
        }
        double w = viewportWidth();
        double h = viewportHeight();
        boolean wasVisible = liveBackdropStack.isVisible();
        liveBackdropStack.setVisible(true);
        liveBackdropStack.applyCss();
        liveBackdropStack.layout();
        blurredBackdropView.setImage(UiStyles.captureHalfResSnapshot(liveBackdropStack, w, h));
        blurredBackdropView.relocate(0.0, 0.0);
        blurredBackdropView.setFitWidth(w);
        blurredBackdropView.setFitHeight(h);
        blurredBackdropClip.setWidth(w);
        blurredBackdropClip.setHeight(h);
        liveBackdropStack.setVisible(wasVisible);
    }

    private void configureBackgroundLayers() {
        cpBackground.setManaged(false);
        cpBackground.setMouseTransparent(true);
        UiStyles.applyCoverViewport(cpBackground, cpBackground.getImage(), DESIGN_WIDTH, DESIGN_HEIGHT);

        customBackground.setManaged(false);
        customBackground.setPreserveRatio(false);
        customBackground.setMouseTransparent(true);
        customBackground.setVisible(false);

        cpVeil.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        cpVeil.setMouseTransparent(true);
    }

    private double viewportWidth() {
        return getWidth() > 1.0 ? getWidth() : DESIGN_WIDTH;
    }

    private double viewportHeight() {
        return getHeight() > 1.0 ? getHeight() : DESIGN_HEIGHT;
    }

    private void configureThemeModeButton() {
        Node bowlBadge = CpArtwork.createThemeModeBowlBadge(118, 148);
        themeModeButton.setGraphic(bowlBadge);
        themeModeButton.setAccessibleText("Open Theme Mode selector");
        themeModeButton.setOnAction(event -> setThemePopupOpen(!themePopup.isVisible()));
        installPressAnimation(themeModeButton);
        place(themeModeButton, 36, 20, 128, 148);
    }

    private void configureNormalBrand() {
        HBox cpRow = new HBox(18, normalCpLabel, CpArtwork.createLettuceAccent(144));
        cpRow.setAlignment(Pos.CENTER);
        normalSubtitleLabel.setWrapText(true);
        normalSubtitleLabel.setAlignment(Pos.CENTER);
        VBox.setMargin(normalSudokuLabel, new Insets(-24, 0, 0, 0));
        VBox.setMargin(normalSubtitleLabel, new Insets(10, 0, 0, 0));
        normalBrandBox.setAlignment(Pos.CENTER);
        normalBrandBox.getChildren().addAll(cpRow, normalSudokuLabel, normalSubtitleLabel);
        place(normalBrandBox, 88, 250, 580, 480);
    }

    private void configureCpBrand() {
        Node hero = CpArtwork.createCpHeroEmblem(500, 385);
        cpBrandBox.setAlignment(Pos.CENTER);
        cpBrandBox.getChildren().addAll(hero, cpSudokuLabel, cpSubtitleLabel);
        place(cpBrandBox, 88, 160, 580, 640);
    }

    private void configurePuzzleCard() {
        puzzleCard.setAlignment(Pos.CENTER);
        puzzleCard.setPadding(new Insets(36, 54, 36, 54));

        variantBar.setAlignment(Pos.CENTER);
        for (VariantType variant : VariantType.values()) {
            Button button = new Button(variant == VariantType.STANDARD
                ? "Standard 9\u00D79"
                : "Diagonal 9\u00D79");
            button.setMinHeight(42);
            button.setPrefWidth(196);
            button.setOnAction(event -> setSelectedVariant(variant));
            installPressAnimation(button);
            variantButtons.put(variant, button);
            variantBar.getChildren().add(button);
        }

        VBox diffStack = new VBox(20);
        diffStack.setAlignment(Pos.CENTER);
        for (Difficulty difficulty : Difficulty.values()) {
            Button button = new Button();
            button.setPrefWidth(378);
            button.setMinHeight(88);
            button.setPrefHeight(88);
            button.setOnAction(event -> {
                if (onStartGame != null) {
                    onStartGame.accept(selectedVariant, difficulty);
                }
            });
            installPressAnimation(button);
            difficultyButtons.put(difficulty, button);
            diffStack.getChildren().add(button);
        }

        continueButton.setOnAction(event -> {
            if (onContinueSaved != null) {
                onContinueSaved.run();
            }
        });
        creatorButton.setOnAction(event -> {
            if (onOpenBoardCreator != null) {
                onOpenBoardCreator.run();
            }
        });
        helpButton.setOnAction(event -> howToPlayOverlay.showDialog(appearanceState));
        installPressAnimation(continueButton);
        installPressAnimation(creatorButton);
        installPressAnimation(helpButton);
        setSavedGameAvailable(false);

        utilityBar.setAlignment(Pos.CENTER);
        utilityBar.getChildren().addAll(continueButton, creatorButton, helpButton);

        loadingLabel.setVisible(false);
        loadingLabel.setManaged(false);

        puzzleCard.getChildren().addAll(chooseTitle, variantBar, diffStack, utilityBar, loadingLabel);
        place(puzzleCard, 742, 168, 578, 688);
    }

    private void configureThemeOverlay() {
        modalBackdrop.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        modalBackdrop.setStyle("-fx-background-color: rgba(245,240,231,0.45);");
        modalBackdrop.setOnMouseClicked(event -> setThemePopupOpen(false));

        themePopup.setOnCloseRequested(() -> setThemePopupOpen(false));
        themePopup.setOnAppearanceChanged(nextState -> {
            applyAppearance(nextState);
            if (onAppearanceChanged != null) {
                onAppearanceChanged.accept(nextState);
            }
        });

        place(themePopup, 56, 146, 780, 480);
        setThemePopupOpen(false);
    }

    private void styleVariantButtons() {
        ThemePalette palette = appearanceState.getPalette();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        String activeFill = cp ? "#4A3728" : palette.getColor(ThemeColorRole.ACCENT);
        String inactiveBg = appearanceState.isDarkSurface()
            ? "rgba(255,255,255,0.08)"
            : "rgba(255,255,255,0.45)";
        String inactiveText = cp ? "#49372B" : palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String border = cp ? "#6D785B" : UiStyles.outerBorderColor(palette);

        for (Map.Entry<VariantType, Button> entry : variantButtons.entrySet()) {
            boolean active = entry.getKey() == selectedVariant;
            entry.getValue().setStyle("-fx-background-color: " + (active ? activeFill : inactiveBg)
                + "; -fx-text-fill: " + (active ? "#FFFFFF" : inactiveText)
                + "; -fx-font-family: 'Manrope'; -fx-font-size: 17px; -fx-font-weight: 700;"
                + " -fx-background-radius: 999; -fx-border-color: "
                + (active ? activeFill : border)
                + "; -fx-border-radius: 999; -fx-border-width: 1.5; -fx-cursor: hand;");
        }
    }

    private void styleDifficultyButtons() {
        ThemePalette palette = appearanceState.getPalette();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        String pillFill = cp ? "#72785D" : palette.getColor(ThemeColorRole.ACCENT);
        String pillBorder = cp ? "#ECE3D5" : "rgba(255,255,255,0.55)";

        for (Map.Entry<Difficulty, Button> entry : difficultyButtons.entrySet()) {
            Difficulty difficulty = entry.getKey();
            Button button = entry.getValue();
            button.setText(difficulty.getDisplayName());
            Node monkeyIcon = cp ? CpArtwork.createDifficultyMonkeyIcon(difficulty, 44) : null;
            button.setGraphic(monkeyIcon);
            button.setGraphicTextGap(14);
            button.setStyle("-fx-background-color: " + pillFill
                + "; -fx-text-fill: #FFFFFF; -fx-font-family: 'Manrope'; -fx-font-size: 42px;"
                + " -fx-font-weight: 700; -fx-background-radius: 999;"
                + " -fx-border-color: " + pillBorder + "; -fx-border-width: 3;"
                + " -fx-border-radius: 999; -fx-cursor: hand;"
                + " -fx-effect: dropshadow(gaussian, rgba(45,32,20,0.22), 14, 0.1, 0, 5);");
        }
    }

    private void styleUtilityButtons() {
        ThemePalette palette = appearanceState.getPalette();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        String text = cp ? "#49372B" : palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String fill = appearanceState.isDarkSurface()
            ? "rgba(255,255,255,0.10)"
            : "rgba(255,255,255,0.55)";
        String border = cp ? "#6D785B" : UiStyles.outerBorderColor(palette);
        String continueFill = appearanceState.getMode() == ThemeModeOption.CUSTOM
            ? palette.getColor(ThemeColorRole.ACCENT)
            : "#4A3728";
        String baseStyle = "-fx-font-family: 'Manrope'; -fx-font-size: 15px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-border-radius: 999; -fx-border-width: 1.5;"
            + " -fx-padding: 8 16; -fx-cursor: hand;";
        continueButton.setStyle(baseStyle + " -fx-background-color: " + continueFill + ";"
            + " -fx-text-fill: #FFFFFF; -fx-border-color: " + continueFill + ";");
        creatorButton.setStyle(baseStyle + " -fx-background-color: " + fill
            + "; -fx-text-fill: " + text + "; -fx-border-color: " + border + ";");
        helpButton.setStyle(baseStyle + " -fx-background-color: " + fill
            + "; -fx-text-fill: " + text + "; -fx-border-color: " + border + ";");
        loadingLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 16px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + text + ";");
    }

    private void installPressAnimation(Button button) {
        button.setOnMousePressed(event -> animateScale(button, 0.95));
        button.setOnMouseReleased(event -> animateScale(button, 1.0));
        button.setOnMouseExited(event -> animateScale(button, 1.0));
    }

    private void animateScale(Node node, double target) {
        ScaleTransition transition = new ScaleTransition(PRESS_ANIM_DURATION, node);
        transition.setToX(target);
        transition.setToY(target);
        transition.play();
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
            contentScale.setX(factor);
            contentScale.setY(factor);
            overlayScale.setX(factor);
            overlayScale.setY(factor);

            double offsetX = (w - (DESIGN_WIDTH * factor)) * 0.5;
            double offsetY = (h - (DESIGN_HEIGHT * factor)) * 0.5;
            homeContentLayer.resizeRelocate(offsetX, offsetY, DESIGN_WIDTH, DESIGN_HEIGHT);
            themeOverlayLayer.resizeRelocate(offsetX, offsetY, DESIGN_WIDTH, DESIGN_HEIGHT);
        }
        cpBackground.relocate(0.0, 0.0);
        UiStyles.applyCoverViewport(cpBackground, cpBackground.getImage(), w, h);
        javafx.scene.image.Image activeCustomBg = appearanceState.getActiveCustomBackgroundImage();
        if (activeCustomBg != null) {
            customBackground.relocate(0.0, 0.0);
            UiStyles.applyCoverViewport(customBackground, activeCustomBg, w, h);
        }
        if (blurredBackdropView.isVisible()) {
            blurredBackdropView.relocate(0.0, 0.0);
            blurredBackdropView.setFitWidth(w);
            blurredBackdropView.setFitHeight(h);
            blurredBackdropClip.setWidth(w);
            blurredBackdropClip.setHeight(h);
            resizeBlurDebounce.playFromStart();
        }
    }
}
