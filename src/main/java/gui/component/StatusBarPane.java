package gui.component;

import javafx.geometry.Insets;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.geometry.Pos;
import javafx.scene.control.Label;

import javafx.scene.layout.VBox;
import logic.game.GameSession;
import logic.game.GameTimer;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/** Displays game metadata. All updates must run on the JavaFX Application Thread. */
public class StatusBarPane extends HBox implements ThemeListener {
    private static final double GAP = 24.0;
    private static final double PADDING = 14.0;
    private final Label variantLabel = new Label("—");
    private final Label difficultyLabel = new Label("—");
    private final Label timerLabel = new Label("00:00");
    private final Label mistakesLabel = new Label("—");
    private final Label[] captions = {
            new Label("Variant"), new Label("Difficulty"),
            new Label("Time"), new Label("Mistakes")
    };
    private ThemePalette palette;
    private UiTheme theme = UiTheme.NORMAL;
    private final Button pauseButton = new Button();
    private boolean paused;
    private boolean hasMistakes;

    /**
     * Creates the status bar; the controller supplies game and timer updates.
     * @param initialPalette starting theme
     * @throws IllegalArgumentException if the palette is null
     */
    public StatusBarPane(ThemePalette initialPalette) {
        super(GAP);
        UiStyles.loadFonts();
        getStyleClass().add("status-bar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(PADDING));
        setPadding(new Insets(3, 106, 12, 105));
        VBox mode = new VBox(captions[1], difficultyLabel);
        mode.setMinWidth(201); captions[1].setText("Mode");
        VBox time = new VBox(captions[2], timerLabel);
        pauseButton.setStyle("-fx-padding: 0; -fx-background-color: transparent;");
        pauseButton.setAccessibleText("Pause");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label mistakeTitle = new Label("Mistake");
        mistakeTitle.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 48px; -fx-text-fill: #49372B;");
        variantLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 13px;");
        variantLabel.setVisible(false); variantLabel.setManaged(false);
        getChildren().addAll(mode, time, pauseButton, variantLabel, spacer, mistakeTitle, mistakesLabel);
        setMinHeight(114); setPrefHeight(114); setMaxHeight(114);
        onThemeChanged(initialPalette);
    }

    /**
     * Refreshes status from the team's GameSession, including the current time.
     * @param session source game session
     * @throws IllegalArgumentException if the session is null
     */
    public void render(GameSession session) {
        if (session == null) {
            throw new IllegalArgumentException("GameSession must not be null");
        }
        variantLabel.setText(session.getBoard() == null ? "—"
                : session.getBoard().getVariantType().getDisplayName());
        difficultyLabel.setText(session.getDifficulty() == null ? "—"
                : session.getDifficulty().getDisplayName());
        mistakesLabel.setText(session.getMistakes() + "/" + session.getMaxMistakes());
        hasMistakes = session.getMistakes() > 0;
        setElapsedSeconds(session.getElapsedSeconds());
        variantLabel.setVisible(session.getBoard() != null
            && !session.getBoard().getVariantType().name().equals("STANDARD"));
        variantLabel.setManaged(variantLabel.isVisible());
        applyStyles();
    }

    /**
     * Updates the display only; does not start another timer.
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

    public void setOnPause(Runnable handler) {
        pauseButton.setOnAction(event -> { if (handler != null) { handler.run(); } });
    }
    public void setUiTheme(UiTheme newTheme) { theme = newTheme; updatePauseGraphic(); }
    public void setPaused(boolean value) { paused = value; updatePauseGraphic(); }
    private void updatePauseGraphic() {
        pauseButton.setGraphic(paused ? null : UiStyles.image(
            theme == UiTheme.CP ? "pause-cp" : "pause-normal", theme == UiTheme.CP ? 85.25 : 71, 77));
        pauseButton.setText(paused ? "Resume" : "");
        pauseButton.setAccessibleText(paused ? "Resume" : "Pause");
    }
    private void applyStyles() {
        setStyle("-fx-background-color: " + "transparent"
                + "; -fx-border-color: " + palette.getColor(ThemeColorRole.BOX_BORDER)
                + "; -fx-border-width: 0 0 3 0;");
        for (Label caption : captions) {
            caption.setStyle(labelStyle(25.0, ThemeColorRole.TEXT_PRIMARY));
        }
        variantLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        difficultyLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        timerLabel.setStyle(labelStyle(48.0, ThemeColorRole.TEXT_PRIMARY));
        mistakesLabel.setStyle(labelStyle(48.0,
                hasMistakes ? ThemeColorRole.ERROR_TEXT : ThemeColorRole.ACCENT)
                + " -fx-font-weight: 800;");
    }

    private String labelStyle(double size, ThemeColorRole role) {
        return "-fx-font-family: 'Manrope'; -fx-font-size: " + size + "px; -fx-text-fill: "
                + palette.getColor(role) + ";";
    }
}
