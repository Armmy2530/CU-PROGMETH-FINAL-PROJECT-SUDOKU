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
import logic.game.GameSession;
import logic.game.GameTimer;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays game metadata. All updates must run on the JavaFX Application Thread.
 */
public class StatusBarPane extends HBox implements ThemeListener {
    private static final double GAP = 24.0;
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
    private final Button backHomeButton = new Button("\u2190");
    private final Button redoButton = new Button("\u21AA");
    private final Button muteButton = new Button("\uD83D\uDD0A");
    private final Button themeButton = new Button();
    private final Button pauseButton = new Button();
    private ThemePalette palette;
    private UiTheme theme = UiTheme.NORMAL;
    private boolean paused;
    private boolean muted;
    private boolean hasMistakes;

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
        setPadding(new Insets(3, 106, 12, 56));

        backHomeButton.setAccessibleText("Back to Home");
        backHomeButton.setMinSize(48, 48);
        backHomeButton.setPrefSize(48, 48);
        backHomeButton.setVisible(false);
        backHomeButton.setManaged(false);

        redoButton.setAccessibleText("Redo");
        redoButton.setMinSize(48, 48);
        redoButton.setPrefSize(48, 48);
        redoButton.setDisable(true);
        redoButton.setVisible(false);
        redoButton.setManaged(false);

        muteButton.setAccessibleText("Toggle Sound");
        muteButton.setMinSize(48, 48);
        muteButton.setPrefSize(48, 48);
        muteButton.setVisible(false);
        muteButton.setManaged(false);

        themeButton.setAccessibleText("Theme Mode");
        themeButton.setGraphic(CpArtwork.createSaladBowlIcon(46));
        themeButton.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        themeButton.setVisible(false);
        themeButton.setManaged(false);

        VBox mode = new VBox(captions[1], difficultyLabel);
        mode.setMinWidth(185);
        captions[1].setText("Mode");

        VBox time = new VBox(captions[2], timerLabel);
        pauseButton.setStyle("-fx-padding: 0; -fx-background-color: transparent; -fx-cursor: hand;");
        pauseButton.setAccessibleText("Pause");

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
        variantLabel.setText(session.getBoard() == null
            ? "\u2014"
            : session.getBoard().getVariantType().getDisplayName());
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
        muteButton.setText(muted ? "\uD83D\uDD07" : "\uD83D\uDD0A");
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
        setStyle("-fx-background-color: transparent"
                + "; -fx-border-color: " + palette.getColor(ThemeColorRole.BOX_BORDER)
                + "; -fx-border-width: 0 0 3 0;");
        for (Label caption : captions) {
            caption.setStyle(labelStyle(25.0, ThemeColorRole.TEXT_PRIMARY));
        }
        variantLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 18px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + palette.getColor(ThemeColorRole.ACCENT)
            + "; -fx-background-color: " + palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT)
            + "; -fx-background-radius: 999; -fx-padding: 6 14;");
        difficultyLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        timerLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        mistakeTitle.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        mistakesLabel.setStyle(labelStyle(48.0,
                hasMistakes ? ThemeColorRole.ERROR_TEXT : ThemeColorRole.ACCENT)
                + " -fx-font-weight: 800;");
        backHomeButton.setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT)
            + "; -fx-text-fill: " + palette.getColor(ThemeColorRole.TEXT_PRIMARY)
            + "; -fx-font-family: 'Manrope'; -fx-font-size: 26px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-cursor: hand;");
        redoButton.setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT)
            + "; -fx-text-fill: " + palette.getColor(ThemeColorRole.TEXT_PRIMARY)
            + "; -fx-font-family: 'Manrope'; -fx-font-size: 24px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-cursor: hand;");
        muteButton.setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT)
            + "; -fx-text-fill: " + palette.getColor(ThemeColorRole.TEXT_PRIMARY)
            + "; -fx-font-size: 22px; -fx-background-radius: 999; -fx-cursor: hand;");
    }

    private String labelStyle(double size, ThemeColorRole role) {
        return "-fx-font-family: 'Manrope'; -fx-font-size: " + size + "px; -fx-text-fill: "
                + palette.getColor(role) + ";";
    }
}
