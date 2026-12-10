/*
 * Unified modal overlay for Paused, Won (Finish!), and Lost (Lose) screens matching Figma frames.
 */
package gui.component;

import gui.theme.ThemeAppearanceState;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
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
    private static final String CP_LOSE_QUOTE =
        "\u0E2D\u0E31\u0E19\u0E14\u0E31\u0E1A\u0E41\u0E23\u0E01\u0E04\u0E23\u0E31\u0E1A\n"
            + "\u0E43\u0E08\u0E40\u0E22\u0E47\u0E19 \u0E46 \u0E01\u0E48\u0E2D\u0E19\n"
            + "\u0E21\u0E35\u0E2D\u0E30\u0E44\u0E23\u0E01\u0E47\u0E43\u0E08\u0E40\u0E22\u0E47\u0E19 \u0E46 \u0E01\u0E48\u0E2D\u0E19\n"
            + "\u0E04\u0E34\u0E14\u0E2D\u0E30\u0E44\u0E23\u0E44\u0E21\u0E48\u0E2D\u0E2D\u0E01\u0E01\u0E47\u0E41\u0E1A\u0E1A...\n"
            + "\u0E2B\u0E25\u0E31\u0E1A\u0E15\u0E32 \u0E2B\u0E25\u0E31\u0E1A\u0E15\u0E32 \u0E41\u0E25\u0E49\u0E27\u0E01\u0E47\n"
            + "\u0E41\u0E25\u0E49\u0E27\u0E04\u0E48\u0E2D\u0E22\u0E04\u0E34\u0E14   \u0E0B\u0E39\u0E49\u0E14\u0E14\u0E14\u0E14\u0E14\u0E14";

    private final Region backdrop = new Region();
    private final Pane decorationLayer = new Pane();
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
    private final Button retryButton = new Button("Retry \u21BB");
    private final Button homeButton = new Button("Home \u2302");
    private final List<Animation> activeAnimations = new ArrayList<>();

    private OverlayKind activeKind;
    private ThemeAppearanceState appearanceState = ThemeAppearanceState.defaultLight();
    private Runnable onResume;
    private Runnable onRestart;
    private Runnable onNewGame;
    private Runnable onHome;

    /**
     * Creates a hidden game overlay covering the 1440x1024 play canvas.
     */
    public GameOverlayPane() {
        UiStyles.loadFonts();
        setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setAlignment(Pos.CENTER);

        backdrop.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        decorationLayer.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        decorationLayer.setMouseTransparent(true);

        buildCard();
        getChildren().addAll(backdrop, decorationLayer, card);
        hideOverlay();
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
            modeValue.setText(diffText + " \u00B7 Diagonal");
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
        statsCard.setPadding(new Insets(26, 28, 26, 28));
        statsCard.setMaxWidth(366);
        statsCard.setPrefWidth(366);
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
        configurePillButton(homeButton, () -> {
            if (onHome != null) {
                onHome.run();
            }
        });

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
                        CpArtwork.createTomatoAccent(56),
                        titleLabel,
                        CpArtwork.createLettuceAccent(56)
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
                if (cp) {
                    titleRow.getChildren().addAll(
                        CpArtwork.createCryingSaladBowl(68),
                        titleLabel,
                        createGloomyLines()
                    );
                } else {
                    titleRow.getChildren().addAll(titleLabel, createGloomyLines());
                }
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

    private void applyStyles() {
        ThemePalette palette = appearanceState.getPalette();
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        boolean dark = appearanceState.isDarkSurface();

        if (cp && (activeKind == OverlayKind.LOST)) {
            backdrop.setStyle("-fx-background-color: linear-gradient(to bottom, "
                + "rgba(210,132,126,0.72) 0%, rgba(242,179,118,0.76) 48%, "
                + "rgba(130,126,162,0.82) 100%);");
        } else if (dark) {
            backdrop.setStyle("-fx-background-color: rgba(16,12,9,0.74);");
        } else {
            backdrop.setStyle("-fx-background-color: rgba(245,240,231,0.72);");
        }

        String cardBg = dark ? palette.getColor(ThemeColorRole.SURFACE) : "#D8C8AB";
        String innerBg = dark ? palette.getColor(ThemeColorRole.BACKGROUND) : "#EBE0CC";
        String primaryText = dark ? palette.getColor(ThemeColorRole.TEXT_PRIMARY) : "#4A3728";
        String secondaryText = dark ? palette.getColor(ThemeColorRole.TEXT_SECONDARY) : "#6D5A48";
        String dividerColor = dark ? palette.getColor(ThemeColorRole.GRID_LINE) : "#C7B79B";

        card.setStyle("-fx-background-color: " + cardBg
            + "; -fx-background-radius: 26; -fx-border-color: " + dividerColor
            + "; -fx-border-radius: 26; -fx-border-width: 2;"
            + " -fx-effect: dropshadow(gaussian, rgba(35,24,14,0.28), 32, 0.12, 0, 12);");

        statsCard.setStyle("-fx-background-color: " + innerBg
            + "; -fx-background-radius: 20;");
        divider.setStyle("-fx-background-color: " + dividerColor + ";");

        titleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 66px; -fx-text-fill: "
            + primaryText + ";");
        subtitleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-style: italic;"
            + " -fx-font-size: 24px; -fx-text-fill: " + secondaryText + ";");

        String captionStyle = "-fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-text-fill: "
            + secondaryText + ";";
        timeCaption.setStyle(captionStyle);
        modeCaption.setStyle(captionStyle);

        timeValue.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 56px; -fx-text-fill: "
            + primaryText + ";");
        modeValue.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 40px; -fx-text-fill: "
            + primaryText + ";");

        String cacao = "#4A3728";
        String olive = "#72785D";
        String terracotta = "#AD7150";
        String accent = palette.getColor(ThemeColorRole.ACCENT);

        stylePill(resumeButton, dark ? accent : cacao);
        stylePill(restartButton, terracotta);
        stylePill(newGameButton, dark ? accent : cacao);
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
        boolean cp = appearanceState.getUiTheme() == UiTheme.CP;
        Color accent = Color.web(appearanceState.getPalette().getColor(ThemeColorRole.ACCENT));
        Color olive = Color.web("#72785D");

        if (activeKind == OverlayKind.WON) {
            double[][] sparkles = {
                {160, 220, 74}, {310, 350, 62}, {190, 580, 68}, {350, 780, 60},
                {1080, 220, 72}, {1260, 340, 64}, {1120, 540, 58}, {1270, 760, 70}
            };
            for (int i = 0; i < sparkles.length; i++) {
                Node burst = CpArtwork.createSparkleBurst(sparkles[i][2], (i % 2 == 0) ? accent : olive);
                burst.setLayoutX(sparkles[i][0]);
                burst.setLayoutY(sparkles[i][1]);
                decorationLayer.getChildren().add(burst);
                pulseLoop(burst, Duration.millis(i * 140.0));
            }
            if (cp) {
                Node salad = CpArtwork.createSaladBowlIcon(184);
                salad.setLayoutX(235);
                salad.setLayoutY(660);
                decorationLayer.getChildren().add(salad);
                bobLoop(salad, -14);

                Node laptop = CpArtwork.createLaptopCongrats(340, 250);
                laptop.setLayoutX(990);
                laptop.setLayoutY(565);
                decorationLayer.getChildren().add(laptop);
                bobLoop(laptop, -10);
            }
        } else if ((activeKind == OverlayKind.LOST) && cp) {
            Node leftProf = CpArtwork.createProfessorWave(260);
            leftProf.setLayoutX(108);
            leftProf.setLayoutY(360);
            decorationLayer.getChildren().add(leftProf);
            bobLoop(leftProf, -10);

            Node rightProf = CpArtwork.createProfessorCalm(200);
            rightProf.setLayoutX(1135);
            rightProf.setLayoutY(610);
            decorationLayer.getChildren().add(rightProf);
            bobLoop(rightProf, -8);

            Label quote = new Label(CP_LOSE_QUOTE);
            quote.setLayoutX(985);
            quote.setLayoutY(265);
            quote.setWrapText(true);
            quote.setPrefWidth(395);
            quote.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 26px; -fx-font-weight: 800;"
                + " -fx-text-fill: #243746; -fx-line-spacing: 8;"
                + " -fx-background-color: rgba(255,248,238,0.78); -fx-background-radius: 22;"
                + " -fx-border-color: rgba(216,154,108,0.65); -fx-border-radius: 22;"
                + " -fx-border-width: 2; -fx-padding: 20 24;"
                + " -fx-effect: dropshadow(gaussian, rgba(40,28,18,0.14), 16, 0.1, 0, 6);");
            decorationLayer.getChildren().add(quote);
        }
    }

    private void playEntranceAnimation() {
        card.setOpacity(0.0);
        card.setScaleX(0.90);
        card.setScaleY(0.90);

        FadeTransition fade = new FadeTransition(Duration.millis(220), card);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(240), card);
        scale.setFromX(0.90);
        scale.setFromY(0.90);
        scale.setToX(1.0);
        scale.setToY(1.0);

        ParallelTransition entrance = new ParallelTransition(fade, scale);
        activeAnimations.add(entrance);
        entrance.play();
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
