/*
 * Game header status bar showing mode, timer, pause button, mistakes, and optional nav triggers.
 */
package gui.component;

import gui.theme.UiStyles;
import gui.theme.UiTheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import logic.board.VariantType;
import logic.game.GameSession;
import logic.game.GameTimer;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays game metadata. All updates must run on the JavaFX Application Thread.
 */
public class StatusBarPane extends HBox implements ThemeListener {
    private static final double GAP = 18.0;
    private static final String BACK_ICON_PATH = "M 18 12 H 6 M 11 7 L 6 12 L 11 17";
    private static final String REDO_ICON_PATH = "M 17 8 H 9 A 5 5 0 0 0 9 18 H 13 M 14 5 L 17 8 L 14 11";
    private static final String SOUND_ON_PATH =
        "M 5 10 H 8 L 13 6 V 18 L 8 14 H 5 Z M 16 9 A 4 4 0 0 1 16 15 M 18.5 6.5 A 7.5 7.5 0 0 1 18.5 17.5";
    private static final String SOUND_MUTED_PATH =
        "M 5 10 H 8 L 13 6 V 18 L 8 14 H 5 Z M 16 9 L 21 15 M 21 9 L 16 15";
    private final Label variantLabel = new Label("\u2014");
    private final Label difficultyLabel = new Label("\u2014");
    private final Label timerLabel = new Label("00:00");
    private final Label mistakesLabel = new Label("\u2014");
    private final Label mistakeTitle = new Label("Mistake");
    private final Label[] captions = {
        new Label("Variant"),
        new Label("Difficulty"),
        new Label("Time"),
        new Label("Mistakes")
    };
    private final Button backHomeButton = new Button();
    private final Button redoButton = new Button();
    private final Button muteButton = new Button();
    private final SVGPath backIcon = createStrokeIcon(BACK_ICON_PATH);
    private final SVGPath redoIcon = createStrokeIcon(REDO_ICON_PATH);
    private final SVGPath muteIcon = createStrokeIcon(SOUND_ON_PATH);
    private final Button themeButton = new Button();
    private final Button pauseButton = new Button();
    private ThemePalette palette;
    private UiTheme theme = UiTheme.NORMAL;
    private boolean paused;
    private boolean muted;
    private boolean hasMistakes;
    private boolean bottomBorderVisible = true;

    /**
     * Creates the status bar; the controller supplies game and timer updates.
     *
     * @param initialPalette starting theme
     * @throws IllegalArgumentException if the palette is null
     */
    public StatusBarPane(ThemePalette initialPalette) {
        super(GAP);
        UiStyles.loadFonts();
        getStyleClass().add("status-bar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(6, 106, 12, 106));

        backHomeButton.setAccessibleText("Back to Home");
        backHomeButton.setGraphic(backIcon);
        backHomeButton.setMinSize(48, 48);
        backHomeButton.setPrefSize(48, 48);
        backHomeButton.setVisible(false);
        backHomeButton.setManaged(false);

        redoButton.setAccessibleText("Redo");
        redoButton.setGraphic(redoIcon);
        redoButton.setMinSize(48, 48);
        redoButton.setPrefSize(48, 48);
        redoButton.setDisable(true);
        redoButton.setVisible(false);
        redoButton.setManaged(false);

        muteButton.setAccessibleText("Toggle Sound");
        muteButton.setGraphic(muteIcon);
        muteButton.setMinSize(48, 48);
        muteButton.setPrefSize(48, 48);
        muteButton.setVisible(false);
        muteButton.setManaged(false);

        themeButton.setAccessibleText("Theme Mode");
        themeButton.setGraphic(CpArtwork.createSaladBowlIcon(46));
        themeButton.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        themeButton.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        themeButton.setVisible(false);
        themeButton.setManaged(false);

        VBox mode = new VBox(captions[1], difficultyLabel);
        mode.setAlignment(Pos.CENTER_LEFT);
        mode.setMinWidth(200);
        mode.setPrefWidth(200);
        captions[1].setText("Mode");
        difficultyLabel.setMinWidth(200);
        difficultyLabel.setPrefWidth(200);

        VBox time = new VBox(captions[2], timerLabel);
        time.setAlignment(Pos.CENTER_LEFT);
        time.setMinWidth(168);
        time.setPrefWidth(168);
        timerLabel.setMinWidth(168);
        timerLabel.setPrefWidth(168);
        pauseButton.setStyle("-fx-padding: 0; -fx-background-color: transparent; -fx-cursor: hand;");
        pauseButton.setMinWidth(Region.USE_PREF_SIZE);
        pauseButton.setAccessibleText("Pause");

        mistakeTitle.setMinWidth(Region.USE_PREF_SIZE);
        mistakesLabel.setMinWidth(88);
        mistakesLabel.setPrefWidth(88);
        mistakesLabel.setAlignment(Pos.CENTER_RIGHT);
        variantLabel.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        variantLabel.setVisible(false);
        variantLabel.setManaged(false);

        getChildren().addAll(
            backHomeButton,
            mode,
            time,
            pauseButton,
            variantLabel,
            spacer,
            redoButton,
            muteButton,
            themeButton,
            mistakeTitle,
            mistakesLabel
        );
        setMinHeight(114);
        setPrefHeight(114);
        setMaxHeight(114);
        onThemeChanged(initialPalette);
    }

    /**
     * Refreshes status from the team's GameSession, including the current time.
     *
     * @param session source game session
     * @throws IllegalArgumentException if the session is null
     */
    public void render(GameSession session) {
        if (session == null) {
            throw new IllegalArgumentException("GameSession must not be null");
        }
        if (session.getBoard() == null) {
            variantLabel.setText("\u2014");
        } else if (session.getBoard().getVariantType() == VariantType.DIAGONAL) {
            variantLabel.setText("Diagonal 9\u00D79");
        } else {
            variantLabel.setText(session.getBoard().getVariantType().getDisplayName());
        }
        difficultyLabel.setText(session.getDifficulty() == null
            ? "\u2014"
            : session.getDifficulty().getDisplayName());
        mistakesLabel.setText(session.getMistakes() + "/" + session.getMaxMistakes());
        hasMistakes = session.getMistakes() > 0;
        setElapsedSeconds(session.getElapsedSeconds());
        boolean showVariant = (session.getBoard() != null)
            && !session.getBoard().getVariantType().name().equals("STANDARD");
        variantLabel.setVisible(showVariant);
        variantLabel.setManaged(showVariant);
        applyStyles();
    }

    /**
     * Updates the display only; does not start another timer.
     *
     * @param seconds elapsed non-negative seconds from GameTimer
     * @throws IllegalArgumentException if seconds is negative
     */
    public void setElapsedSeconds(long seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("Elapsed seconds must be non-negative");
        }
        timerLabel.setText(GameTimer.formatDuration(seconds));
    }

    /**
     * Applies the active theme palette to the status bar.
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
        applyStyles();
        updatePauseGraphic();
    }

    /**
     * Registers the pause/resume button callback.
     *
     * @param handler callback invoked when pause is clicked, or null to clear
     */
    public void setOnPause(Runnable handler) {
        pauseButton.setOnAction(event -> {
            if (handler != null) {
                handler.run();
            }
        });
    }

    /**
     * Registers the back-to-home navigation callback and reveals the back button when non-null.
     *
     * @param handler callback invoked when returning to Home, or null to hide the button
     */
    public void setOnBackHome(Runnable handler) {
        boolean visible = handler != null;
        backHomeButton.setVisible(visible);
        backHomeButton.setManaged(visible);
        backHomeButton.setOnAction(event -> {
            if (handler != null) {
                handler.run();
            }
        });
    }

    /**
     * Registers the Theme Mode button callback and reveals the theme button when non-null.
     *
     * @param handler callback invoked when toggling the Theme Mode popover, or null to hide
     */
    public void setOnThemeToggle(Runnable handler) {
        boolean visible = handler != null;
        themeButton.setVisible(visible);
        themeButton.setManaged(visible);
        themeButton.setOnAction(event -> {
            if (handler != null) {
                handler.run();
            }
        });
    }

    /**
     * Registers the Redo button callback and reveals the Redo control when non-null.
     *
     * @param handler callback invoked when Redo is clicked, or null to hide
     */
    public void setOnRedo(Runnable handler) {
        boolean visible = handler != null;
        redoButton.setVisible(visible);
        redoButton.setManaged(visible);
        redoButton.setOnAction(event -> {
            if (handler != null) {
                handler.run();
            }
        });
    }

    /**
     * Enables or disables the header Redo button.
     *
     * @param enabled {@code true} when redo is available
     */
    public void setRedoEnabled(boolean enabled) {
        redoButton.setDisable(!enabled);
    }

    /**
     * Registers the mute toggle callback and reveals the sound toggle button when non-null.
     *
     * @param handler callback invoked when toggling audio mute, or null to hide
     */
    public void setOnMuteToggle(Runnable handler) {
        boolean visible = handler != null;
        muteButton.setVisible(visible);
        muteButton.setManaged(visible);
        muteButton.setOnAction(event -> {
            if (handler != null) {
                handler.run();
            }
        });
    }

    /**
     * Updates the mute icon label to reflect current audio state.
     *
     * @param value {@code true} when muted
     */
    public void setMuted(boolean value) {
        muted = value;
        muteIcon.setContent(muted ? SOUND_MUTED_PATH : SOUND_ON_PATH);
        muteButton.setAccessibleText(muted ? "Unmute Sound" : "Mute Sound");
    }

    /**
     * Switches the pause button artwork between Normal and CP themes.
     *
     * @param newTheme active visual artwork family
     */
    public void setUiTheme(UiTheme newTheme) {
        theme = newTheme;
        updatePauseGraphic();
    }

    /**
     * Controls whether this status bar draws its own bottom divider border. Full-bleed parent
     * screens can hide it when rendering an edge-to-edge full-window divider instead.
     *
     * @param visible {@code true} to render the status bar's own bottom border
     */
    public void setBottomBorderVisible(boolean visible) {
        this.bottomBorderVisible = visible;
        if (palette != null) {
            applyStyles();
        }
    }

    /**
     * Updates the pause button state to reflect whether gameplay is paused.
     *
     * @param value {@code true} when paused
     */
    public void setPaused(boolean value) {
        paused = value;
        updatePauseGraphic();
    }

    private void updatePauseGraphic() {
        pauseButton.setGraphic(paused ? null : UiStyles.image(
            theme == UiTheme.CP ? "pause-cp" : "pause-normal",
            theme == UiTheme.CP ? 85.25 : 71,
            77));
        pauseButton.setText(paused ? "Resume" : "");
        pauseButton.setAccessibleText(paused ? "Resume" : "Pause");
        if (paused && (palette != null)) {
            pauseButton.setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.ACCENT)
                + "; -fx-text-fill: white; -fx-font-family: 'Manrope'; -fx-font-size: 20px;"
                + " -fx-font-weight: 700; -fx-background-radius: 999; -fx-padding: 10 22;"
                + " -fx-cursor: hand;");
        } else {
            pauseButton.setStyle("-fx-padding: 0; -fx-background-color: transparent; -fx-cursor: hand;");
        }
    }

    private void applyStyles() {
        String controlFill = UiStyles.outerControlFill(palette);
        setStyle(bottomBorderVisible
                ? "-fx-background-color: transparent; -fx-border-color: "
                    + UiStyles.outerDividerColor(palette) + "; -fx-border-width: 0 0 3 0;"
                : "-fx-background-color: transparent;");
        for (Label caption : captions) {
            caption.setStyle(labelStyle(25.0, ThemeColorRole.TEXT_PRIMARY));
        }
        variantLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 18px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + palette.getColor(ThemeColorRole.ACCENT)
            + "; -fx-background-color: " + controlFill
            + "; -fx-background-radius: 999; -fx-padding: 6 14;");
        difficultyLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        timerLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        mistakeTitle.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        mistakesLabel.setStyle(labelStyle(48.0,
                hasMistakes ? ThemeColorRole.ERROR_TEXT : ThemeColorRole.ACCENT)
                + " -fx-font-weight: 800;");
        String circleButtonStyle = "-fx-background-color: " + controlFill
            + "; -fx-background-radius: 999; -fx-padding: 0; -fx-cursor: hand;";
        backHomeButton.setStyle(circleButtonStyle);
        redoButton.setStyle(circleButtonStyle);
        muteButton.setStyle(circleButtonStyle);
        Color iconColor = Color.web(palette.getColor(ThemeColorRole.TEXT_PRIMARY));
        backIcon.setStroke(iconColor);
        redoIcon.setStroke(iconColor);
        muteIcon.setStroke(iconColor);
    }

    private String labelStyle(double size, ThemeColorRole role) {
        return "-fx-font-family: 'Manrope'; -fx-font-size: " + size + "px; -fx-text-fill: "
                + palette.getColor(role) + ";";
    }

    private static SVGPath createStrokeIcon(String svgData) {
        SVGPath path = new SVGPath();
        path.setContent(svgData);
        path.setFill(Color.TRANSPARENT);
        path.setStrokeWidth(2.2);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        path.setScaleX(1.1);
        path.setScaleY(1.1);
        return path;
    }
}
