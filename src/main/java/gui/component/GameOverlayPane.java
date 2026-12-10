/*
 * Unified modal overlay for Paused, Won (Finish!), and Lost (Lose) screens matching Figma frames.
 */
package gui.component;

import gui.theme.ThemeAppearanceState;
import gui.theme.ThemeModeOption;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;
import javafx.util.Duration;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.GameTimer;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;

/**
 * Centered Figma-aligned overlay modal for {@link OverlayKind#PAUSED}, {@link OverlayKind#WON},
 * and {@link OverlayKind#LOST} states, complete with Normal and CP Chula motion decorations.
 */
public class GameOverlayPane extends StackPane {

    /**
     * Supported modal overlay states.
     */
    public enum OverlayKind {
        /** Pause menu offering Resume, Restart, and Home. */
        PAUSED,
        /** Victory modal matching Figma {@code Play - finish} / {@code CP Play - finish}. */
        WON,
        /** Game-over modal matching Figma {@code Play - Lose} / {@code CP Play - Lose}. */
        LOST
    }

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;

    private final Region backdrop = new Region();
    private final StackPane stageCanvas = new StackPane();
    private final Scale stageScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final Rectangle rootClip = new Rectangle();
    private final Pane decorationLayer = new Pane();
    private final Pane foregroundLayer = new Pane();
    private final VBox card = new VBox(22);
    private final HBox titleRow = new HBox(10);
    private final Label titleLabel = new Label();
    private final Label subtitleLabel = new Label();
    private final VBox statsCard = new VBox(10);
    private final Label timeCaption = new Label("Time");
    private final Label timeValue = new Label("00:00");
    private final Region divider = new Region();
    private final Label modeCaption = new Label("Mode");
    private final Label modeValue = new Label("Easy");
    private final VBox buttonStack = new VBox(16);

    private final Button resumeButton = new Button("Resume");
    private final Button restartButton = new Button("Restart");
    private final Button newGameButton = new Button("New Game");
    private final Button retryButton = new Button("Retry");
    private final Button homeButton = new Button("Home");
    private final List<Animation> activeAnimations = new ArrayList<>();

    private OverlayKind activeKind;
    private ThemeAppearanceState appearanceState = ThemeAppearanceState.defaultLight();
    private Runnable onResume;
    private Runnable onRestart;
    private Runnable onNewGame;
    private Runnable onHome;

    /**
     * Creates a hidden full-bleed game overlay whose backdrop covers any window size
     * while its centered card and motion decorations scale proportionally to 1440x1024.
     */
    public GameOverlayPane() {
        UiStyles.loadFonts();
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setAlignment(Pos.CENTER);
        rootClip.widthProperty().bind(widthProperty());
        rootClip.heightProperty().bind(heightProperty());
        setClip(rootClip);

        backdrop.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        stageCanvas.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        stageCanvas.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        stageCanvas.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        stageCanvas.setAlignment(Pos.CENTER);
        stageCanvas.setManaged(false);
        stageCanvas.getTransforms().add(stageScale);

        decorationLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        decorationLayer.setMouseTransparent(true);
        foregroundLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        foregroundLayer.setMouseTransparent(true);

        buildCard();
        stageCanvas.getChildren().addAll(decorationLayer, card, foregroundLayer);
        getChildren().addAll(backdrop, stageCanvas);
        widthProperty().addListener((obs, oldVal, newVal) -> fitStage());
        heightProperty().addListener((obs, oldVal, newVal) -> fitStage());
        hideOverlay();
    }

    private void fitStage() {
        double w = getWidth();
        double h = getHeight();
        double factor = Math.min(w / DESIGN_WIDTH, h / DESIGN_HEIGHT);
        if (factor > 0.0) {
            stageScale.setX(factor);
            stageScale.setY(factor);
            double offsetX = (w - (DESIGN_WIDTH * factor)) * 0.5;
            double offsetY = (h - (DESIGN_HEIGHT * factor)) * 0.5;
            stageCanvas.resizeRelocate(offsetX, offsetY, DESIGN_WIDTH, DESIGN_HEIGHT);
        }
    }

    /**
     * Registers the callback for clicking {@code Resume} in the pause menu.
     *
     * @param handler resume callback
     */
    public void setOnResume(Runnable handler) {
        this.onResume = handler;
    }

    /**
     * Registers the callback for clicking {@code Restart} or {@code Retry}.
     *
     * @param handler restart/retry callback
     */
    public void setOnRestart(Runnable handler) {
        this.onRestart = handler;
    }

    /**
     * Registers the callback for clicking {@code New Game} on the Victory modal.
     *
     * @param handler new-game callback
     */
    public void setOnNewGame(Runnable handler) {
        this.onNewGame = handler;
    }

    /**
     * Registers the callback for clicking {@code Home} from any modal.
     *
     * @param handler home navigation callback
     */
    public void setOnHome(Runnable handler) {
        this.onHome = handler;
    }

    /**
     * Displays the requested modal kind with current game metadata and entrance animation.
     *
     * @param kind           overlay type ({@code PAUSED}, {@code WON}, or {@code LOST})
     * @param elapsedSeconds elapsed gameplay seconds
     * @param difficulty     puzzle difficulty
     * @param variant        board variant
     * @param state          active theme appearance state
     */
    public void showOverlay(
            OverlayKind kind,
            long elapsedSeconds,
            Difficulty difficulty,
            VariantType variant,
            ThemeAppearanceState state) {
        this.activeKind = Objects.requireNonNull(kind, "kind must not be null");
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");

        timeValue.setText(GameTimer.formatDuration(Math.max(0L, elapsedSeconds)));
        String diffText = difficulty == null ? "Easy" : difficulty.getDisplayName();
        if (variant == VariantType.DIAGONAL) {
            modeValue.setText(diffText + "(Diagonal)");
        } else {
            modeValue.setText(diffText);
        }

        configureContentForKind();
        applyStyles();
        rebuildDecorations();

        setVisible(true);
        setManaged(true);
        playEntranceAnimation();
    }

    /**
     * Hides the modal overlay and stops all transient animations.
     */
    public void hideOverlay() {
        stopActiveAnimations();
        activeKind = null;
        decorationLayer.getChildren().clear();
        foregroundLayer.getChildren().clear();
        setVisible(false);
        setManaged(false);
    }

    /**
     * Updates modal colors and artwork if the theme changes while hidden or visible.
     *
     * @param state latest appearance state
     */
    public void applyAppearance(ThemeAppearanceState state) {
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");
        if (activeKind != null) {
            configureContentForKind();
            applyStyles();
            rebuildDecorations();
        }
    }

    /**
     * Returns the currently displayed overlay kind, or null when hidden.
     *
     * @return active {@link OverlayKind}, or null
     */
    public OverlayKind getActiveKind() {
        return activeKind;
    }

    private void buildCard() {
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(46, 44, 46, 44));
        card.setMaxSize(460, 720);
        card.setPrefSize(460, 720);

        titleRow.setAlignment(Pos.CENTER);
        titleRow.getChildren().add(titleLabel);

        statsCard.setAlignment(Pos.CENTER);
        statsCard.setPadding(new Insets(20, 20, 20, 20));
        statsCard.setMaxWidth(366);
        statsCard.setPrefWidth(366);
        modeValue.setMinWidth(Region.USE_PREF_SIZE);
        divider.setPrefHeight(1.5);
        divider.setMaxWidth(260);
        statsCard.getChildren().addAll(timeCaption, timeValue, divider, modeCaption, modeValue);

        buttonStack.setAlignment(Pos.CENTER);
        configurePillButton(resumeButton, () -> {
            if (onResume != null) {
                onResume.run();
            }
        });
        configurePillButton(restartButton, () -> {
            if (onRestart != null) {
                onRestart.run();
            }
        });
        configurePillButton(newGameButton, () -> {
            if (onNewGame != null) {
                onNewGame.run();
            }
        });
        configurePillButton(retryButton, () -> {
            if (onRestart != null) {
                onRestart.run();
            }
        });
        retryButton.setGraphic(createRetryIcon());
        retryButton.setContentDisplay(ContentDisplay.RIGHT);
        retryButton.setGraphicTextGap(12);

        configurePillButton(homeButton, () -> {
            if (onHome != null) {
                onHome.run();
            }
        });
        homeButton.setGraphic(createHomeIcon());
        homeButton.setContentDisplay(ContentDisplay.RIGHT);
        homeButton.setGraphicTextGap(12);

        card.getChildren().addAll(titleRow, subtitleLabel, statsCard, buttonStack);
    }

    private void configurePillButton(Button button, Runnable action) {
        button.setPrefWidth(320);
        button.setMinHeight(76);
        button.setPrefHeight(76);
        button.setOnAction(event -> action.run());
        button.setOnMousePressed(event -> {
            button.setScaleX(0.96);
            button.setScaleY(0.96);
        });
        button.setOnMouseReleased(event -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
        button.setOnMouseExited(event -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
    }

    private void configureContentForKind() {
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        titleRow.getChildren().clear();
        buttonStack.getChildren().clear();

        switch (activeKind) {
            case PAUSED -> {
                titleLabel.setText("Paused");
                subtitleLabel.setText("Take a quiet breath.");
                titleRow.getChildren().add(titleLabel);
                buttonStack.getChildren().addAll(resumeButton, restartButton, homeButton);
                card.setPrefHeight(740);
                card.setMaxHeight(740);
            }
            case WON -> {
                titleLabel.setText("Finish!");
                subtitleLabel.setText("You do the best.");
                if (cp) {
                    titleRow.getChildren().addAll(
                        CpArtwork.createTomatoAccent(58),
                        titleLabel,
                        CpArtwork.createFallingLettuceLeaf(58)
                    );
                } else {
                    titleRow.getChildren().add(titleLabel);
                }
                buttonStack.getChildren().addAll(newGameButton, homeButton);
                card.setPrefHeight(690);
                card.setMaxHeight(690);
            }
            case LOST -> {
                titleLabel.setText("Lose");
                subtitleLabel.setText("You do the best.");
                titleRow.getChildren().addAll(titleLabel, createGloomyLines());
                buttonStack.getChildren().addAll(retryButton, homeButton);
                card.setPrefHeight(690);
                card.setMaxHeight(690);
            }
        }
    }

    private Node createGloomyLines() {
        Pane lines = new Pane();
        lines.setPrefSize(32, 46);
        lines.setMouseTransparent(true);
        Color color = Color.web("#6B8296");
        for (int i = 0; i < 4; i++) {
            Line line = new Line(4 + (i * 8), 2, 4 + (i * 8), 24 + ((i % 2) * 14));
            line.setStroke(color);
            line.setStrokeWidth(2.4);
            lines.getChildren().add(line);
        }
        return lines;
    }

    private static Node createHomeIcon() {
        SVGPath house = new SVGPath();
        house.setContent("M 12 3 L 2 12 H 5 V 21 H 10 V 15 H 14 V 21 H 19 V 12 H 22 Z");
        house.setFill(Color.WHITE);
        house.setScaleX(1.15);
        house.setScaleY(1.15);
        return house;
    }

    private static Node createRetryIcon() {
        SVGPath retry = new SVGPath();
        retry.setContent("M 20 12 A 8 8 0 1 1 17.6 6.3 M 18 3 V 7.5 H 13.5");
        retry.setFill(Color.TRANSPARENT);
        retry.setStroke(Color.WHITE);
        retry.setStrokeWidth(2.6);
        retry.setStrokeLineCap(StrokeLineCap.ROUND);
        retry.setStrokeLineJoin(StrokeLineJoin.ROUND);
        retry.setScaleX(1.1);
        retry.setScaleY(1.1);
        return retry;
    }

    private void applyStyles() {
        ThemePalette palette = appearanceState.getPalette();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        boolean dark = appearanceState.isDarkSurface();

        if (cp && (activeKind == OverlayKind.LOST)) {
            backdrop.setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "rgba(196,122,140,0.78) 0%, rgba(242,168,116,0.82) 52%, "
                + "rgba(136,130,168,0.88) 76%, rgba(112,118,154,0.92) 100%);");
        } else if (activeKind == OverlayKind.LOST) {
            backdrop.setStyle(dark
                ? "-fx-background-color: rgba(18,20,24,0.78);"
                : "-fx-background-color: rgba(208,202,196,0.74);");
        } else if (dark) {
            backdrop.setStyle("-fx-background-color: rgba(16,12,9,0.74);");
        } else {
            backdrop.setStyle("-fx-background-color: rgba(245,240,231,0.72);");
        }

        boolean custom = appearanceState.getMode() == ThemeModeOption.CUSTOM;
        boolean usePaletteSurfaces = dark || custom;
        String cardBg = usePaletteSurfaces ? palette.getColor(ThemeColorRole.SURFACE) : "#D8C8AB";
        String innerBg = usePaletteSurfaces ? palette.getColor(ThemeColorRole.BACKGROUND) : "#EBE0CC";
        String primaryText = usePaletteSurfaces ? palette.getColor(ThemeColorRole.TEXT_PRIMARY) : "#4A3728";
        String secondaryText = usePaletteSurfaces ? palette.getColor(ThemeColorRole.TEXT_SECONDARY) : "#6D5A48";
        String dividerColor = usePaletteSurfaces ? UiStyles.outerBorderColor(palette) : "#C7B79B";

        card.setStyle("-fx-background-color: " + cardBg
            + "; -fx-background-radius: 26; -fx-border-color: " + dividerColor
            + "; -fx-border-radius: 26; -fx-border-width: 2;"
            + " -fx-effect: dropshadow(gaussian, rgba(35,24,14,0.28), 32, 0.12, 0, 12);");

        statsCard.setStyle("-fx-background-color: " + innerBg
            + "; -fx-background-radius: 20;");
        divider.setStyle("-fx-background-color: " + dividerColor + ";");

        titleLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 74px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + primaryText + ";");
        subtitleLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-style: italic;"
            + " -fx-font-size: 28px; -fx-text-fill: " + secondaryText + ";");

        String captionStyle = "-fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-text-fill: "
            + secondaryText + ";";
        timeCaption.setStyle(captionStyle);
        modeCaption.setStyle(captionStyle);

        timeValue.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 52px;"
            + " -fx-font-weight: 700; -fx-text-fill: " + primaryText + ";");
        boolean diagonalMode = (modeValue.getText() != null) && modeValue.getText().contains("(Diagonal)");
        modeValue.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: "
            + (diagonalMode ? "38px" : "46px") + ";"
            + " -fx-font-weight: 600; -fx-text-fill: " + primaryText + ";");

        String cacao = "#4A3728";
        String olive = "#72785D";
        String terracotta = "#AD7150";
        String accent = palette.getColor(ThemeColorRole.ACCENT);

        stylePill(resumeButton, usePaletteSurfaces ? accent : cacao);
        stylePill(restartButton, terracotta);
        stylePill(newGameButton, usePaletteSurfaces ? accent : cacao);
        stylePill(retryButton, terracotta);
        stylePill(homeButton, olive);
    }

    private void stylePill(Button button, String fillHex) {
        button.setStyle("-fx-background-color: " + fillHex
            + "; -fx-text-fill: #FFFFFF; -fx-font-family: 'Manrope'; -fx-font-size: 32px;"
            + " -fx-font-weight: 700; -fx-background-radius: 999;"
            + " -fx-border-color: rgba(255,255,255,0.72); -fx-border-width: 3;"
            + " -fx-border-radius: 999; -fx-cursor: hand;"
            + " -fx-effect: dropshadow(gaussian, rgba(40,28,18,0.22), 14, 0.1, 0, 5);");
    }

    private void rebuildDecorations() {
        stopActiveAnimations();
        decorationLayer.getChildren().clear();
        foregroundLayer.getChildren().clear();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        Color accent = Color.web(appearanceState.getPalette().getColor(ThemeColorRole.ACCENT));
        Color olive = Color.web("#72785D");

        if (activeKind == OverlayKind.WON) {
            double[][] sparkles = {
                {150, 220, 72}, {320, 380, 62}, {210, 620, 66},
                {1080, 210, 70}, {1260, 360, 62}, {1220, 560, 64}
            };
            for (int i = 0; i < sparkles.length; i++) {
                Node burst = CpArtwork.createSparkleBurst(sparkles[i][2], (i % 2 == 0) ? accent : olive);
                burst.setLayoutX(sparkles[i][0]);
                burst.setLayoutY(sparkles[i][1]);
                cacheNode(burst, CacheHint.SCALE);
                decorationLayer.getChildren().add(burst);
                pulseLoop(burst, Duration.millis(i * 150.0));
            }
            if (cp) {
                Node salad = CpArtwork.createTossedSaladBowl(215);
                salad.setLayoutX(220);
                salad.setLayoutY(695);
                cacheNode(salad, CacheHint.SPEED);
                decorationLayer.getChildren().add(salad);
                bobLoop(salad, -12);

                Node laptop = CpArtwork.createLaptopCongrats(445, 355);
                laptop.setLayoutX(958);
                laptop.setLayoutY(635);
                cacheNode(laptop, CacheHint.SPEED);
                decorationLayer.getChildren().add(laptop);
                bobLoop(laptop, -10);

                spawnFallingLettuceConfetti();
            }
        } else if (activeKind == OverlayKind.LOST) {
            // Crying salad bowl overlaps left edge of Lose card (in both Normal and CP themes)
            Node cryingSalad = CpArtwork.createCryingSaladBowl(110);
            cryingSalad.setLayoutX(434);
            cryingSalad.setLayoutY(262);
            cacheNode(cryingSalad, CacheHint.SPEED);
            foregroundLayer.getChildren().add(cryingSalad);
            bobLoop(cryingSalad, -6);

            if (cp) {
                spawnSunsetOceanWaves();

                // Real two-hands waving Ajarn standing in the sunset ocean on the left
                Node leftProf = CpArtwork.createProfessorWave(315);
                leftProf.setLayoutX(118);
                leftProf.setLayoutY(490);
                cacheNode(leftProf, CacheHint.ROTATE);
                decorationLayer.getChildren().add(leftProf);
                swayAndBobLoop(leftProf, -3.5, 3.5, -10);

                // Smaller semi-transparent waving Ajarn bottom-right in the sunset waves
                Node rightProf = CpArtwork.createProfessorWave(195);
                rightProf.setLayoutX(1155);
                rightProf.setLayoutY(725);
                rightProf.setOpacity(0.58);
                cacheNode(rightProf, CacheHint.ROTATE);
                decorationLayer.getChildren().add(rightProf);
                swayAndBobLoop(rightProf, 3.0, -3.0, -7);

                decorationLayer.getChildren().add(buildCpLoseQuoteBlock());
            } else {
                spawnRainStreaks();
            }
        }
    }

    private void spawnFallingLettuceConfetti() {
        double[][] leaves = {
            {130, -40, 38, 0}, {285, -40, 32, 480}, {410, -40, 34, 980},
            {1005, -40, 36, 260}, {1165, -40, 32, 740}, {1300, -40, 36, 1240}
        };
        for (int i = 0; i < leaves.length; i++) {
            Node leaf = CpArtwork.createFallingLettuceLeaf(leaves[i][2]);
            leaf.setLayoutX(leaves[i][0]);
            leaf.setLayoutY(leaves[i][1]);
            cacheNode(leaf, CacheHint.ROTATE);
            decorationLayer.getChildren().add(leaf);

            TranslateTransition fall = new TranslateTransition(Duration.millis(2700 + (i * 220.0)), leaf);
            fall.setFromY(0);
            fall.setToY(DESIGN_HEIGHT + 120);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setCycleCount(Animation.INDEFINITE);

            RotateTransition spin = new RotateTransition(Duration.millis(2000 + (i * 160.0)), leaf);
            spin.setFromAngle(i % 2 == 0 ? -25 : 25);
            spin.setToAngle(i % 2 == 0 ? 335 : -335);
            spin.setInterpolator(Interpolator.LINEAR);
            spin.setCycleCount(Animation.INDEFINITE);

            ParallelTransition drift = new ParallelTransition(fall, spin);
            activeAnimations.add(drift);
            drift.playFrom(Duration.millis(leaves[i][3] + 400.0));
        }
    }

    private void spawnRainStreaks() {
        double[][] drops = {
            {120, 60, 28}, {270, 210, 32}, {390, 110, 26},
            {170, 470, 30}, {340, 620, 32}, {220, 810, 28},
            {1010, 80, 30}, {1170, 220, 28}, {1320, 130, 32},
            {1060, 460, 32}, {1240, 580, 28}, {1130, 790, 30}
        };
        Color rainColor = appearanceState.isDarkSurface()
            ? Color.web("#9EB4C7", 0.55)
            : Color.web("#6D7F91", 0.55);
        for (int i = 0; i < drops.length; i++) {
            double x = drops[i][0];
            double y = drops[i][1];
            double len = drops[i][2];
            Line drop = new Line(x, y, x - (len * 0.22), y + len);
            drop.setStroke(rainColor);
            drop.setStrokeWidth(2.2);
            drop.setStrokeLineCap(StrokeLineCap.ROUND);
            cacheNode(drop, CacheHint.SPEED);
            decorationLayer.getChildren().add(drop);

            TranslateTransition fall = new TranslateTransition(Duration.millis(950 + ((i % 4) * 140.0)), drop);
            fall.setFromX(0);
            fall.setToX(-34);
            fall.setFromY(-120);
            fall.setToY(240);
            fall.setInterpolator(Interpolator.LINEAR);
            fall.setCycleCount(Animation.INDEFINITE);
            activeAnimations.add(fall);
            fall.play();
        }
    }

    private void spawnSunsetOceanWaves() {
        double[][] ripples = {
            {70, 730, 220}, {320, 785, 180}, {1010, 745, 220}, {1210, 800, 175},
            {115, 855, 260}, {980, 865, 245}, {65, 935, 285}, {1060, 950, 250}
        };
        for (int i = 0; i < ripples.length; i++) {
            Rectangle wave = new Rectangle(ripples[i][0], ripples[i][1], ripples[i][2], 5.0);
            wave.setArcWidth(5.0);
            wave.setArcHeight(5.0);
            wave.setFill(Color.web("#FFF4E6", 0.34));
            cacheNode(wave, CacheHint.SPEED);
            decorationLayer.getChildren().add(wave);

            TranslateTransition drift = new TranslateTransition(Duration.millis(2200 + ((i % 3) * 450.0)), wave);
            drift.setFromX(i % 2 == 0 ? -16 : 16);
            drift.setToX(i % 2 == 0 ? 16 : -16);
            drift.setAutoReverse(true);
            drift.setCycleCount(Animation.INDEFINITE);
            activeAnimations.add(drift);
            drift.play();
        }
    }

    private Node buildCpLoseQuoteBlock() {
        Pane quotePane = new Pane();
        quotePane.setLayoutX(985);
        quotePane.setLayoutY(390);
        quotePane.setPrefSize(415, 340);

        VBox lines = new VBox(8);
        lines.getChildren().addAll(
            styledQuoteLine("\u0E2D\u0E31\u0E19\u0E14\u0E31\u0E1A\u0E41\u0E23\u0E01\u0E04\u0E23\u0E31\u0E1A",
                23, "700"),
            styledQuoteLine("\u0E43\u0E08\u0E40\u0E22\u0E47\u0E19 \u0E46 \u0E01\u0E48\u0E2D\u0E19",
                40, "800"),
            styledQuoteLine("\u0E21\u0E35\u0E2D\u0E30\u0E44\u0E23\u0E01\u0E47\u0E43\u0E08\u0E40\u0E22\u0E47\u0E19 \u0E46 \u0E01\u0E48\u0E2D\u0E19",
                22, "700"),
            styledQuoteLine("\u0E04\u0E34\u0E14\u0E2D\u0E30\u0E44\u0E23\u0E44\u0E21\u0E48\u0E2D\u0E2D\u0E01\u0E01\u0E47\u0E41\u0E1A\u0E1A...",
                22, "700"),
            styledQuoteLine("\u0E2B\u0E25\u0E31\u0E1A\u0E15\u0E32 \u0E2B\u0E25\u0E31\u0E1A\u0E15\u0E32 \u0E41\u0E25\u0E49\u0E27\u0E01\u0E47",
                28, "800"),
            styledQuoteLine("\u0E41\u0E25\u0E49\u0E27\u0E04\u0E48\u0E2D\u0E22\u0E04\u0E34\u0E14",
                25, "800")
        );

        // Tilted "ซู้ดดดดดด" floating above the smaller bottom-right professor
        Label inhale = styledQuoteLine("\u0E0B\u0E39\u0E49\u0E14\u0E14\u0E14\u0E14\u0E14\u0E14", 22, "800");
        inhale.setLayoutX(238);
        inhale.setLayoutY(262);
        inhale.setRotate(-24);

        quotePane.getChildren().addAll(lines, inhale);
        cacheNode(quotePane, CacheHint.SPEED);
        return quotePane;
    }

    private Label styledQuoteLine(String text, int fontSize, String weight) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: " + fontSize + "px;"
            + " -fx-font-weight: " + weight + "; -fx-text-fill: #1E2B37;");
        return label;
    }

    private void playEntranceAnimation() {
        card.setOpacity(0.0);
        card.setTranslateY(36.0);
        card.setScaleX(0.95);
        card.setScaleY(0.95);
        cacheNode(card, CacheHint.SPEED);

        FadeTransition fade = new FadeTransition(Duration.millis(220), card);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        TranslateTransition slideUp = new TranslateTransition(Duration.millis(240), card);
        slideUp.setFromY(36.0);
        slideUp.setToY(0.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(240), card);
        scale.setFromX(0.95);
        scale.setFromY(0.95);
        scale.setToX(1.0);
        scale.setToY(1.0);

        ParallelTransition entrance = new ParallelTransition(fade, slideUp, scale);
        entrance.setOnFinished(event -> card.setCache(false));
        activeAnimations.add(entrance);
        entrance.play();
    }

    private static void cacheNode(Node node, CacheHint hint) {
        node.setCache(true);
        node.setCacheHint(hint);
    }

    private void swayAndBobLoop(Node node, double fromDeg, double toDeg, double deltaY) {
        RotateTransition sway = new RotateTransition(Duration.millis(1300), node);
        sway.setFromAngle(fromDeg);
        sway.setToAngle(toDeg);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);

        TranslateTransition bob = new TranslateTransition(Duration.millis(1100), node);
        bob.setFromY(0);
        bob.setToY(deltaY);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);

        ParallelTransition combo = new ParallelTransition(sway, bob);
        activeAnimations.add(combo);
        combo.play();
    }

    private void pulseLoop(Node node, Duration delay) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(900), node);
        pulse.setDelay(delay);
        pulse.setFromX(0.84);
        pulse.setFromY(0.84);
        pulse.setToX(1.12);
        pulse.setToY(1.12);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        activeAnimations.add(pulse);
        pulse.play();
    }

    private void bobLoop(Node node, double deltaY) {
        TranslateTransition bob = new TranslateTransition(Duration.millis(1100), node);
        bob.setFromY(0);
        bob.setToY(deltaY);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        activeAnimations.add(bob);
        bob.play();
    }

    private void stopActiveAnimations() {
        for (Animation animation : activeAnimations) {
            animation.stop();
        }
        activeAnimations.clear();
    }
}
