/*
 * 3x3 digit input pad supporting circular Normal buttons, lettuce CP buttons, and remaining badges.
 */
package gui.component;

import gui.theme.UiStyles;
import gui.theme.UiTheme;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Digit buttons with visible remaining-count badges and completed-digit dimming.
 * Use on the JavaFX Application Thread.
 */
public class NumberPadPane extends GridPane implements ThemeListener {
    private static final int DIGITS = 9;
    private static final int SIDE = 3;
    private static final double GAP = 23.6;

    private final Button[] buttons = new Button[DIGITS];
    private final Label[] numbers = new Label[DIGITS];
    private final Label[] countBadges = new Label[DIGITS];
    private final int[] remainingCounts = new int[DIGITS];
    private boolean countsInitialized;
    private ThemePalette palette;
    private UiTheme theme = UiTheme.NORMAL;
    private IntConsumer onNumberSelected;
    private int selectedDigit;

    /**
     * Creates the nine buttons. Counts are hidden until supplied by the board.
     *
     * @param initialPalette initial theme
     * @throws IllegalArgumentException if the palette is null
     */
    public NumberPadPane(ThemePalette initialPalette) {
        UiStyles.loadFonts();
        getStyleClass().add("number-pad");
        setHgap(GAP);
        setVgap(GAP);
        for (int index = 0; index < SIDE; index++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / SIDE);
            getColumnConstraints().add(column);
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / SIDE);
            getRowConstraints().add(row);
        }
        for (int digit = 1; digit <= DIGITS; digit++) {
            remainingCounts[digit - 1] = -1;
            createButton(digit);
        }
        onThemeChanged(initialPalette);
    }

    /**
     * Registers the callback invoked when a digit button (1-9) is clicked.
     *
     * @param handler callback receiving 1-9, or null to remove it
     */
    public void setOnNumberSelected(IntConsumer handler) {
        onNumberSelected = handler;
    }

    /**
     * Updates visible and accessible remaining counts from {@code board.getRemainingDigitCounts()}.
     * Counts dim completed digits ({@code 0} remaining) without disabling clicks so corrections stay
     * possible.
     *
     * @param remaining digit-to-count map
     * @throws IllegalArgumentException if the map is null or a supplied count is negative
     */
    public void updateRemainingCounts(Map<Integer, Integer> remaining) {
        if (remaining == null) {
            throw new IllegalArgumentException("Remaining counts must not be null");
        }
        for (int digit = 1; digit <= DIGITS; digit++) {
            Integer count = remaining.get(digit);
            if ((count != null) && (count < 0)) {
                throw new IllegalArgumentException("Remaining count must be non-negative");
            }
        }
        countsInitialized = true;
        for (int digit = 1; digit <= DIGITS; digit++) {
            Integer count = remaining.get(digit);
            int idx = digit - 1;
            remainingCounts[idx] = (count == null) ? -1 : count;
            buttons[idx].setAccessibleText("Digit " + digit + ", Remaining: "
                + (count == null ? "\u2014" : count));
        }
        applyStyles();
    }

    /**
     * Updates the selected appearance without emitting an input event.
     *
     * @param digit 1-9, or 0 to clear selection
     * @throws IllegalArgumentException if the digit is outside 0-9
     */
    public void setSelectedDigit(int digit) {
        if ((digit < 0) || (digit > DIGITS)) {
            throw new IllegalArgumentException("Selected digit must be between 0 and 9");
        }
        selectedDigit = digit;
        applyStyles();
    }

    /**
     * Enables or disables user input on the number pad.
     *
     * @param enabled whether the player may use the number pad
     */
    public void setInputEnabled(boolean enabled) {
        setDisable(!enabled);
    }

    /**
     * Applies a new color palette to all nine digit buttons.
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
    }

    /**
     * Changes button artwork family; the palette remains independently customizable.
     *
     * @param newTheme target artwork family
     */
    public void setUiTheme(UiTheme newTheme) {
        theme = Objects.requireNonNull(newTheme, "UiTheme must not be null");
        applyStyles();
    }

    private void createButton(int digit) {
        int index = digit - 1;
        numbers[index] = new Label(Integer.toString(digit));
        countBadges[index] = new Label();
        countBadges[index].setMouseTransparent(true);

        Button button = new Button();
        button.getStyleClass().add("number-button");
        button.setAccessibleText("Digit " + digit);
        button.setMinSize(114.0, 114.0);
        button.setPrefSize(114.0, 114.0);
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        button.setOnAction(event -> {
            if (onNumberSelected != null) {
                onNumberSelected.accept(digit);
            }
        });
        buttons[index] = button;
        add(button, index % SIDE, index / SIDE);
    }

    private void applyStyles() {
        setHgap(theme == UiTheme.CP ? 19.218 : 23.6);
        setVgap(theme == UiTheme.CP ? 14.127 : 23.6);
        String normalCircleBg = palette.getColor(ThemeColorRole.CELL_SELECTED);
        String badgeBg = palette.getColor(ThemeColorRole.SURFACE);
        String badgeText = palette.getColor(ThemeColorRole.TEXT_SECONDARY);
        String badgeBorder = palette.getColor(ThemeColorRole.GRID_LINE);

        for (int index = 0; index < DIGITS; index++) {
            Button button = buttons[index];
            boolean cp = theme == UiTheme.CP;
            boolean selected = selectedDigit == (index + 1);
            int remaining = remainingCounts[index];
            boolean completed = countsInitialized && (remaining == 0);

            double width = cp ? 126.522 : 114.0;
            double height = cp ? 139.333 : 114.0;
            StackPane face = new StackPane();
            if (cp) {
                face.getChildren().add(UiStyles.image("lettuce-" + (index + 1), width, height));
            }
            numbers[index].setTranslateY(cp ? 4.0 : 0.0);
            face.getChildren().add(numbers[index]);

            Label badge = countBadges[index];
            if (countsInitialized && (remaining >= 0)) {
                badge.setText(Integer.toString(remaining));
                badge.setVisible(true);
                badge.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 13px;"
                    + " -fx-font-weight: 800; -fx-text-fill: " + badgeText
                    + "; -fx-background-color: " + badgeBg + "; -fx-border-color: " + badgeBorder
                    + "; -fx-border-width: 1; -fx-background-radius: 999; -fx-border-radius: 999;"
                    + " -fx-padding: 1 7;");
                StackPane.setAlignment(badge, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(badge, new Insets(0, cp ? 10 : 4, cp ? 12 : 4, 0));
                face.getChildren().add(badge);
            } else {
                badge.setVisible(false);
            }

            face.setPrefSize(width, height);
            face.setMouseTransparent(true);

            boolean heavyCpDigit = (index == 1) || (index == 4) || (index == 5) || (index == 6);
            FontWeight weight = cp
                ? (heavyCpDigit ? FontWeight.EXTRA_BOLD : FontWeight.NORMAL)
                : FontWeight.BOLD;
            numbers[index].setFont(Font.font("Manrope", weight, cp ? 80.0 : 59.1));
            numbers[index].setStyle("-fx-font-family: 'Manrope'; -fx-font-size: " + (cp ? 80 : 59.1)
                + "px; -fx-font-weight: " + (cp ? (heavyCpDigit ? "800" : "400") : "700")
                + "; -fx-text-fill: " + palette.getColor(cp
                    ? ThemeColorRole.USER_NUMBER : ThemeColorRole.TEXT_PRIMARY) + ";");

            StackPane graphic = new StackPane(face);
            graphic.setMouseTransparent(true);
            button.setGraphic(graphic);
            button.setOpacity(completed ? 0.45 : 1.0);
            button.setMinSize(width, height);
            button.setPrefSize(width, height);
            button.setMaxSize(width, height);
            button.setStyle("-fx-padding: 0; -fx-background-color: transparent; -fx-cursor: hand;"
                + " -fx-border-color: "
                + (selected ? palette.getColor(ThemeColorRole.ACCENT) : "transparent")
                + "; -fx-border-radius: 16; -fx-border-width: 2;");
            face.setStyle(cp
                ? "-fx-background-color: transparent;"
                : "-fx-background-color: " + normalCircleBg + "; -fx-background-radius: 50.8; "
                    + "-fx-effect: dropshadow(gaussian, rgba(73,55,43,0.12), 6, 0, 0, 3);");
        }
    }
}
