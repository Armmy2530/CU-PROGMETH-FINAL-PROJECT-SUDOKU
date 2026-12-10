/*
 * Modal How-to-Play and Keyboard Shortcuts reference dialog matching the Figma card style.
 */
package gui.component;

import gui.theme.ThemeAppearanceState;
import gui.theme.ThemeModeOption;
import gui.theme.UiStyles;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;

/**
 * Centered modal displaying Sudoku variant rules (Standard 9x9 &amp; Diagonal 9x9)
 * alongside the full keyboard shortcuts guide.
 */
public class HowToPlayOverlay extends StackPane {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;
    private static final double CARD_WIDTH = 800.0;
    private static final double CARD_HEIGHT = 650.0;

    private final Region backdrop = new Region();
    private final VBox card = new VBox(22);
    private final Scale cardScale = new Scale(1.0, 1.0, 0.0, 0.0);
    private final Label titleLabel = new Label("How to Play & Shortcuts");
    private final Button closeButton = new Button("Got it");
    private final Label rulesHeader = new Label("Rules & Variants");
    private final Label rulesBody = new Label(
        "\u2022 Fill every row, column, and 3\u00D73 box with digits 1\u20139 without repeats.\n"
            + "\u2022 Diagonal 9\u00D79 (X-Sudoku) also requires digits 1\u20139 along both main diagonals.\n"
            + "\u2022 Up to 3 mistakes are allowed before Game Over. Use Pencil Notes and Hints anytime.\n"
            + "\u2022 Use Board Creator to design, validate, import/export, and play custom puzzles.");
    private final Label shortcutsHeader = new Label("Keyboard Shortcuts");
    private final GridPane shortcutsGrid = new GridPane();

    private ThemeAppearanceState appearanceState = ThemeAppearanceState.defaultLight();

    /**
     * Creates a hidden full-bleed How-to-Play overlay whose backdrop fills any window size
     * while scaling its centered card proportionally to the 1440x1024 design frame.
     */
    public HowToPlayOverlay() {
        UiStyles.loadFonts();
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setAlignment(Pos.CENTER);

        backdrop.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        backdrop.setOnMouseClicked(event -> hideDialog());

        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(38, 44, 38, 44));
        card.setMinSize(CARD_WIDTH, CARD_HEIGHT);
        card.setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        card.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        card.setManaged(false);
        card.getTransforms().add(cardScale);

        rulesBody.setWrapText(true);
        rulesBody.setMinHeight(Region.USE_PREF_SIZE);
        shortcutsGrid.setHgap(20);
        shortcutsGrid.setVgap(12);

        populateShortcuts();

        closeButton.setPrefWidth(220);
        closeButton.setMinHeight(58);
        closeButton.setOnAction(event -> hideDialog());

        HBox footer = new HBox(closeButton);
        footer.setAlignment(Pos.CENTER);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(
            titleLabel,
            rulesHeader,
            rulesBody,
            shortcutsHeader,
            shortcutsGrid,
            spacer,
            footer
        );
        getChildren().addAll(backdrop, card);
        widthProperty().addListener((obs, oldVal, newVal) -> fitCard());
        heightProperty().addListener((obs, oldVal, newVal) -> fitCard());
        hideDialog();
    }

    private void fitCard() {
        double w = getWidth();
        double h = getHeight();
        double factor = Math.min(w / DESIGN_WIDTH, h / DESIGN_HEIGHT);
        if (factor > 0.0) {
            cardScale.setX(factor);
            cardScale.setY(factor);
            double offsetX = (w - (CARD_WIDTH * factor)) * 0.5;
            double offsetY = (h - (CARD_HEIGHT * factor)) * 0.5;
            card.resizeRelocate(offsetX, offsetY, CARD_WIDTH, CARD_HEIGHT);
        }
    }

    /**
     * Displays the dialog styled with {@code state}.
     *
     * @param state active appearance state
     */
    public void showDialog(ThemeAppearanceState state) {
        applyAppearance(state);
        setVisible(true);
        setManaged(true);
    }

    /**
     * Hides the dialog.
     */
    public void hideDialog() {
        setVisible(false);
        setManaged(false);
    }

    /**
     * Updates colors and typography to match {@code state}.
     *
     * @param state active appearance state
     */
    public void applyAppearance(ThemeAppearanceState state) {
        this.appearanceState = Objects.requireNonNull(state, "state must not be null");
        ThemePalette palette = state.getPalette();
        boolean dark = state.isDarkSurface();

        backdrop.setStyle(dark
            ? "-fx-background-color: rgba(16,12,9,0.74);"
            : "-fx-background-color: rgba(245,240,231,0.74);");
        boolean custom = state.getMode() == ThemeModeOption.CUSTOM;
        String cardBg = (dark || custom) ? palette.getColor(ThemeColorRole.SURFACE) : "#F5F0E7";
        String border = UiStyles.outerBorderColor(palette);
        String primary = palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String secondary = palette.getColor(ThemeColorRole.TEXT_SECONDARY);
        String accent = palette.getColor(ThemeColorRole.ACCENT);
        String keyBg = UiStyles.outerControlFill(palette);

        card.setStyle("-fx-background-color: " + cardBg
            + "; -fx-background-radius: 26; -fx-border-color: " + border
            + "; -fx-border-radius: 26; -fx-border-width: 2;"
            + " -fx-effect: dropshadow(gaussian, rgba(35,24,14,0.28), 32, 0.12, 0, 12);");
        titleLabel.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 44px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + primary + ";");
        rulesHeader.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + accent + ";");
        rulesBody.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 16px; -fx-text-fill: "
            + primary + "; -fx-line-spacing: 5;");
        shortcutsHeader.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 20px;"
            + " -fx-font-weight: 700; -fx-text-fill: " + accent + ";");

        for (javafx.scene.Node node : shortcutsGrid.getChildren()) {
            if (node instanceof Label label) {
                boolean isKey = GridPane.getColumnIndex(node) % 2 == 0;
                label.setStyle(isKey
                    ? "-fx-font-family: 'Manrope'; -fx-font-size: 15px; -fx-font-weight: 800;"
                        + " -fx-text-fill: " + primary
                        + "; -fx-background-color: " + keyBg
                        + "; -fx-background-radius: 8; -fx-padding: 4 10;"
                    : "-fx-font-family: 'Manrope'; -fx-font-size: 15px; -fx-text-fill: "
                        + secondary + ";");
            }
        }

        closeButton.setStyle("-fx-background-color: " + accent
            + "; -fx-text-fill: white; -fx-font-family: 'Manrope'; -fx-font-size: 22px;"
            + " -fx-font-weight: 700; -fx-background-radius: 999; -fx-cursor: hand;");
    }

    private void populateShortcuts() {
        String[][] entries = {
            {"1\u20139", "Enter digit / toggle note"},
            {"Arrows / WASD", "Move selected cell"},
            {"N", "Toggle Pencil Notes mode"},
            {"Backspace / Del", "Erase selected cell"},
            {"Ctrl+Z / Ctrl+Y", "Undo or Redo action"},
            {"Space / Esc", "Pause or Resume"},
            {"H / Shift+H", "Show Hint / Apply Hint"},
            {"M", "Mute or Unmute sound"}
        };
        for (int index = 0; index < entries.length; index++) {
            int colPair = (index % 2) * 2;
            int row = index / 2;
            Label key = new Label(entries[index][0]);
            Label desc = new Label(entries[index][1]);
            key.setMinWidth(Region.USE_PREF_SIZE);
            desc.setMinWidth(Region.USE_PREF_SIZE);
            shortcutsGrid.add(key, colPair, row);
            shortcutsGrid.add(desc, colPair + 1, row);
        }
    }
}
