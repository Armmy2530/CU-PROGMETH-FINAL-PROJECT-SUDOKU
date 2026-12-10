/*
 * Displays hint strategy, action, and reasoning without mutating game state.
 */
package gui.component;

import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import logic.board.BoardPosition;
import logic.solver.HintActionType;
import logic.solver.HintStep;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays a hint and its reasoning without applying changes to the game.
 */
public class HintBannerPane extends VBox implements ThemeListener {
    private static final double SPACING = 8.0;
    private static final double PADDING = 14.0;
    private final Label strategyLabel = new Label("Hint");
    private final Label actionLabel = new Label();
    private final Label explanationLabel = new Label();
    private ThemePalette palette;
    private HintStep currentHint;

    /**
     * Creates a hint panel. Use this component on the JavaFX Application Thread.
     *
     * @param initialPalette initial theme
     * @throws IllegalArgumentException if the palette is null
     */
    public HintBannerPane(ThemePalette initialPalette) {
        super(SPACING);
        gui.theme.UiStyles.loadFonts();
        getStyleClass().add("hint-banner");
        setPadding(new Insets(PADDING));
        setMinWidth(0.0);
        for (Label label : new Label[] {strategyLabel, actionLabel, explanationLabel}) {
            label.setWrapText(true);
            label.setMinWidth(0.0);
            label.setMaxWidth(Double.MAX_VALUE);
            getChildren().add(label);
        }
        onThemeChanged(initialPalette);
        clearHint();
    }

    /**
     * Displays a placement or candidate-elimination hint.
     *
     * @param hint the hint to display, or null to clear
     */
    public void showHint(HintStep hint) {
        if (hint == null) {
            clearHint();
            return;
        }
        currentHint = hint;
        strategyLabel.setText(hint.getStrategyName());
        actionLabel.setText(formatAction(hint));
        actionLabel.setVisible(true);
        actionLabel.setManaged(true);
        explanationLabel.setText(hint.getExplanation());
    }

    /**
     * Clears the hint, such as after an edit or when starting another puzzle.
     */
    public void clearHint() {
        showMessage("Press Hint to see a suggestion.");
    }

    /**
     * Displays informational text and clears any previous hint/highlight data.
     *
     * @param message information to display, such as no available hint
     * @throws IllegalArgumentException if the message is null
     */
    public void showMessage(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Message must not be null");
        }
        currentHint = null;
        strategyLabel.setText("Hint");
        actionLabel.setText("");
        actionLabel.setVisible(false);
        actionLabel.setManaged(false);
        explanationLabel.setText(message);
    }

    /**
     * Returns the currently displayed hint step.
     *
     * @return the displayed hint, or null when showing an informational message
     */
    public HintStep getCurrentHint() {
        return currentHint;
    }

    /**
     * Includes supporting cells, placement target, and elimination targets.
     *
     * @return immutable highlight coordinates, empty when there is no hint
     */
    public Set<BoardPosition> getHighlightedPositions() {
        if (currentHint == null) {
            return Set.of();
        }
        Set<BoardPosition> positions = new HashSet<>(currentHint.getRelatedPositions());
        if (currentHint.getTargetPosition() != null) {
            positions.add(currentHint.getTargetPosition());
        }
        positions.addAll(currentHint.getEliminations().keySet());
        return Set.copyOf(positions);
    }

    /**
     * Applies the active theme palette to the banner surface and labels.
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
        setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.SURFACE)
                + "; -fx-border-color: " + palette.getColor(ThemeColorRole.ACCENT)
                + "; -fx-background-radius: 12; -fx-border-radius: 12;");
        strategyLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 18px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + palette.getColor(ThemeColorRole.ACCENT) + ";");
        actionLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 14px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + palette.getColor(ThemeColorRole.TEXT_PRIMARY) + ";");
        explanationLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 14px; -fx-text-fill: "
                + palette.getColor(ThemeColorRole.TEXT_PRIMARY) + ";");
    }

    private String formatAction(HintStep hint) {
        if (hint.getActionType() == HintActionType.SET_VALUE) {
            return "Place " + hint.getSuggestedValue() + " at "
                    + hint.getTargetPosition().toDisplayLabel();
        }
        StringJoiner lines = new StringJoiner("\n");
        hint.getEliminations().forEach((position, digits) ->
                lines.add("Remove " + digits + " from notes at " + position.toDisplayLabel()));
        return lines.toString();
    }
}
