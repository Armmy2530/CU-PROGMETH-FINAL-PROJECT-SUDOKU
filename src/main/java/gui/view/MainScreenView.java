/*
 * Non-interactive mock main screen wireframe placeholder (Phase 4 pre-UI shell).
 */
package gui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Minimal non-interactive mock main screen layout for Sudoku Studio.
 *
 * <p>Provides wireframe placeholder zones for navigation, the Sudoku board, and the
 * hint/controls panel while containing zero buttons, menus, input controls, or event handlers.
 */
public class MainScreenView extends BorderPane implements ThemeListener {

    private static final double OUTER_PADDING = 20.0;
    private static final double HEADER_PADDING = 14.0;
    private static final double FOOTER_PADDING = 10.0;
    private static final double SECTION_SPACING = 16.0;
    private static final double SIDEBAR_WIDTH = 200.0;
    private static final double RIGHT_PANEL_WIDTH = 220.0;
    private static final double CARD_PADDING = 16.0;

    private final HBox headerBox;
    private final Label titleLabel;
    private final Label subtitleLabel;
    private final HBox workspaceBox;
    private final StackPane navigationPlaceholder;
    private final StackPane boardPlaceholder;
    private final StackPane inspectorPlaceholder;
    private final Label navigationLabel;
    private final Label boardLabel;
    private final Label inspectorLabel;
    private final HBox footerBox;
    private final Label footerLabel;

    /**
     * Constructs the non-interactive mock main screen styled with {@code initialPalette}.
     *
     * @param initialPalette starting pure-Java theme palette
     * @throws IllegalArgumentException if {@code initialPalette} is {@code null}
     */
    public MainScreenView(ThemePalette initialPalette) {
        if (initialPalette == null) {
            throw new IllegalArgumentException("Initial ThemePalette must not be null");
        }
        this.titleLabel = new Label("Sudoku Studio");
        this.subtitleLabel = new Label("Multi-Variant Sudoku Platform — Mock Main Screen");
        this.headerBox = buildHeaderBox();

        this.navigationLabel = createPlaceholderLabel("Navigation / Modes\n(Placeholder)");
        this.boardLabel = createPlaceholderLabel("Sudoku Board Area\n(9x9 Grid Placeholder)");
        this.inspectorLabel = createPlaceholderLabel("Controls & Hint Panel\n(Placeholder)");

        this.navigationPlaceholder = createPlaceholderCard(navigationLabel, SIDEBAR_WIDTH);
        this.boardPlaceholder = createPlaceholderCard(boardLabel, Region.USE_COMPUTED_SIZE);
        this.inspectorPlaceholder = createPlaceholderCard(inspectorLabel, RIGHT_PANEL_WIDTH);
        this.workspaceBox = buildWorkspaceBox();

        this.footerLabel = new Label("Mock Main Screen — No interactive UI or buttons implemented yet");
        this.footerBox = buildFooterBox();

        setPadding(new Insets(OUTER_PADDING));
        setTop(headerBox);
        setCenter(workspaceBox);
        setBottom(footerBox);
        BorderPane.setMargin(workspaceBox, new Insets(SECTION_SPACING, 0.0, SECTION_SPACING, 0.0));

        onThemeChanged(initialPalette);
    }

    /**
     * Updates the wireframe container and label styling when the active theme changes.
     *
     * @param newPalette active immutable {@link ThemePalette}
     */
    @Override
    public void onThemeChanged(ThemePalette newPalette) {
        if (newPalette == null) {
            return;
        }
        String background = newPalette.getColor(ThemeColorRole.BACKGROUND);
        String surface = newPalette.getColor(ThemeColorRole.SURFACE);
        String textPrimary = newPalette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String textSecondary = newPalette.getColor(ThemeColorRole.TEXT_SECONDARY);
        String border = newPalette.getColor(ThemeColorRole.GRID_LINE);
        String accent = newPalette.getColor(ThemeColorRole.ACCENT);

        setStyle("-fx-background-color: " + background + ";");
        headerBox.setStyle(buildSolidCardStyle(surface, border));
        footerBox.setStyle(buildSolidCardStyle(surface, border));

        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textSecondary + ";");
        footerLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textSecondary + ";");

        String placeholderStyle = buildDashedCardStyle(surface, border);
        navigationPlaceholder.setStyle(placeholderStyle);
        boardPlaceholder.setStyle(placeholderStyle);
        inspectorPlaceholder.setStyle(placeholderStyle);

        String placeholderTextStyle = "-fx-font-size: 14px; -fx-text-fill: " + textPrimary + ";";
        navigationLabel.setStyle(placeholderTextStyle);
        boardLabel.setStyle(placeholderTextStyle);
        inspectorLabel.setStyle(placeholderTextStyle);
    }

    private HBox buildHeaderBox() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox box = new HBox(SECTION_SPACING, titleLabel, spacer, subtitleLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(HEADER_PADDING));
        return box;
    }

    private HBox buildWorkspaceBox() {
        HBox.setHgrow(boardPlaceholder, Priority.ALWAYS);
        HBox box = new HBox(SECTION_SPACING, navigationPlaceholder, boardPlaceholder, inspectorPlaceholder);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private HBox buildFooterBox() {
        HBox box = new HBox(footerLabel);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(FOOTER_PADDING));
        return box;
    }

    private Label createPlaceholderLabel(String text) {
        Label label = new Label(text);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setWrapText(true);
        return label;
    }

    private StackPane createPlaceholderCard(Label content, double preferredWidth) {
        StackPane pane = new StackPane(content);
        pane.setPadding(new Insets(CARD_PADDING));
        pane.setAlignment(Pos.CENTER);
        if (preferredWidth > 0.0) {
            pane.setPrefWidth(preferredWidth);
            pane.setMinWidth(preferredWidth);
        } else {
            pane.setMaxWidth(Double.MAX_VALUE);
        }
        pane.setMaxHeight(Double.MAX_VALUE);
        return pane;
    }

    private String buildSolidCardStyle(String surface, String border) {
        return "-fx-background-color: " + surface + ";"
            + " -fx-border-color: " + border + ";"
            + " -fx-border-width: 1;"
            + " -fx-background-radius: 8;"
            + " -fx-border-radius: 8;";
    }

    private String buildDashedCardStyle(String surface, String border) {
        return "-fx-background-color: " + surface + ";"
            + " -fx-border-color: " + border + ";"
            + " -fx-border-width: 1.5;"
            + " -fx-border-style: dashed;"
            + " -fx-background-radius: 8;"
            + " -fx-border-radius: 8;";
    }
}
