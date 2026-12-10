/*
 * Displays hint strategy, action, reasoning, and an interactive Apply Hint button.
 */
package gui.component;

import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import logic.board.BoardPosition;
import logic.solver.HintActionType;
import logic.solver.HintStep;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Displays a hint and its reasoning alongside optional Apply Hint and Dismiss buttons
 * without directly mutating the game model.
 */
public class HintBannerPane extends VBox implements ThemeListener {
    private static final double SPACING = 6.0;
    private static final double PADDING = 12.0;

    private final Label strategyLabel = new Label("Hint");
    private final Label actionLabel = new Label();
    private final Label explanationLabel = new Label();
    private final Button applyButton = new Button("Apply Hint");
    private final Button dismissButton = new Button("\u00D7");

    private ThemePalette palette;
    private HintStep currentHint;
    private Runnable onApplyHint;
    private Runnable onDismiss;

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

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        applyButton.setAccessibleText("Apply displayed hint");
        applyButton.setOnAction(event -> {
            if (onApplyHint != null) {
                onApplyHint.run();
            }
        });
        dismissButton.setAccessibleText("Dismiss hint banner");
        dismissButton.setOnAction(event -> {
            if (onDismiss != null) {
                onDismiss.run();
            }
        });
        headerRow.getChildren().addAll(strategyLabel, spacer, applyButton, dismissButton);

        for (Label label : new Label[] {strategyLabel, actionLabel, explanationLabel}) {
            label.setWrapText(true);
            label.setMinWidth(0.0);
            label.setMaxWidth(Double.MAX_VALUE);
        }
        getChildren().addAll(headerRow, actionLabel, explanationLabel);
        onThemeChanged(initialPalette);
        clearHint();
    }

    /**
     * Registers a callback invoked when the player clicks {@code Apply Hint}.
     *
     * @param handler apply-hint callback, or null to hide the button
     */
    public void setOnApplyHint(Runnable handler) {
        this.onApplyHint = handler;
        updateActionButtonsVisibility();
    }

    /**
     * Registers a callback invoked when the player clicks the dismiss button.
     *
     * @param handler dismiss callback, or null to hide the button
     */
    public void setOnDismiss(Runnable handler) {
        this.onDismiss = handler;
        dismissButton.setVisible(handler != null);
        dismissButton.setManaged(handler != null);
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
        updateActionButtonsVisibility();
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
        updateActionButtonsVisibility();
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
     * Applies the active theme palette to the banner surface, buttons, and labels.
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
        String accent = palette.getColor(ThemeColorRole.ACCENT);
        String primary = palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        setStyle("-fx-background-color: " + palette.getColor(ThemeColorRole.SURFACE)
                + "; -fx-border-color: " + accent
                + "; -fx-border-width: 1.5; -fx-background-radius: 14; -fx-border-radius: 14;"
                + " -fx-effect: dropshadow(gaussian, rgba(40,28,18,0.16), 12, 0.08, 0, 4);");
        strategyLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 17px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + accent + ";");
        actionLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 14px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + primary + ";");
        explanationLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 13px; -fx-text-fill: "
                + primary + ";");
        applyButton.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: white;"
                + " -fx-font-family: 'Manrope'; -fx-font-size: 13px; -fx-font-weight: 700;"
                + " -fx-background-radius: 999; -fx-padding: 5 14; -fx-cursor: hand;");
        dismissButton.setStyle("-fx-background-color: transparent; -fx-text-fill: " + primary
                + "; -fx-font-family: 'Manrope'; -fx-font-size: 18px; -fx-font-weight: 700;"
                + " -fx-padding: 0 4; -fx-cursor: hand;");
    }

    private void updateActionButtonsVisibility() {
        boolean showApply = (currentHint != null) && (onApplyHint != null);
        applyButton.setVisible(showApply);
        applyButton.setManaged(showApply);
        dismissButton.setVisible(onDismiss != null);
        dismissButton.setManaged(onDismiss != null);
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
