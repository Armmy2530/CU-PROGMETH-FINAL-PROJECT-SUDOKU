/*
 * Theme selector popover and Custom theme studio matching Figma Theme Selected wireframes.
 */
package gui.component;

import gui.theme.ThemeAppearanceState;
import gui.theme.ThemeModeOption;
import gui.theme.UiStyles;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;

/**
 * Floating Theme Mode popover matching Figma's {@code Theme Selected} and
 * {@code Theme Selected — Custom} screens, supporting {@code Light}, {@code Dark},
 * {@code CP Chula}, and {@code Custom!} (color pickers + optional background/board images).
 */
public class ThemePopupPane extends HBox {

    private final VBox themeCard = new VBox(12);
    private final VBox customCard = new VBox(18);
    private final Label themeTitle = new Label("THEME");
    private final Button closeButton = new Button("\u00D7");
    private final Label customTitle = new Label("CUSTOM");
    private final Label colorHeader = new Label("Color");
    private final Label imageHeader = new Label("Image");

    private final Map<ThemeModeOption, Button> modeButtons = new EnumMap<>(ThemeModeOption.class);
    private final Label[] customRowLabels = {
        new Label("Theme color"),
        new Label("Background"),
        new Label("Board 9\u00D79")
    };

    private final ColorPicker themeColorPicker = new ColorPicker();
    private final ColorPicker backgroundColorPicker = new ColorPicker();
    private final ColorPicker boardColorPicker = new ColorPicker();
    private final Button backgroundImageButton = new Button("+");
    private final Button clearBackgroundImageButton = new Button("\u00D7");
    private final Button boardImageButton = new Button("+");
    private final Button clearBoardImageButton = new Button("\u00D7");

    private ThemeAppearanceState state;
    private Consumer<ThemeAppearanceState> onAppearanceChanged;
    private Runnable onCloseRequested;
    private boolean customPanelVisible;
    private boolean updatingControls;

    /**
     * Creates a theme selector popup initialized from {@code initialState}.
     *
     * @param initialState starting theme appearance state
     */
    public ThemePopupPane(ThemeAppearanceState initialState) {
        super(18);
        UiStyles.loadFonts();
        this.state = Objects.requireNonNull(initialState, "initialState must not be null");
        this.customPanelVisible = initialState.getMode() == ThemeModeOption.CUSTOM;

        setAlignment(Pos.TOP_LEFT);
        setPickOnBounds(false);

        buildThemeCard();
        buildCustomCard();
        getChildren().addAll(themeCard, customCard);

        syncFromState(this.state);
    }

    /**
     * Registers a callback invoked whenever the user picks a theme mode, color, or image.
     *
     * @param handler callback receiving the updated {@link ThemeAppearanceState}
     */
    public void setOnAppearanceChanged(Consumer<ThemeAppearanceState> handler) {
        this.onAppearanceChanged = handler;
    }

    /**
     * Registers a callback invoked when the user clicks the popover close button.
     *
     * @param handler close callback
     */
    public void setOnCloseRequested(Runnable handler) {
        this.onCloseRequested = handler;
    }

    /**
     * Synchronizes all visual swatches, active row highlight, and custom panel visibility
     * with {@code newState}.
     *
     * @param newState latest appearance state
     */
    public void syncFromState(ThemeAppearanceState newState) {
        this.state = Objects.requireNonNull(newState, "newState must not be null");
        updatingControls = true;
        try {
            themeColorPicker.setValue(Color.web(state.getCustomThemeHex()));
            backgroundColorPicker.setValue(Color.web(state.getCustomBackgroundHex()));
            boardColorPicker.setValue(Color.web(state.getCustomBoardHex()));
            if (state.getMode() == ThemeModeOption.CUSTOM) {
                customPanelVisible = true;
            }
            updateImageButtonState(backgroundImageButton, clearBackgroundImageButton,
                state.getCustomBackgroundImage() != null);
            updateImageButtonState(boardImageButton, clearBoardImageButton,
                state.getCustomBoardImage() != null);
        } finally {
            updatingControls = false;
        }
        customCard.setVisible(customPanelVisible);
        customCard.setManaged(customPanelVisible);
        applyCardStyles();
    }

    private void buildThemeCard() {
        themeCard.setPadding(new Insets(24, 22, 24, 22));
        themeCard.setMinWidth(286);
        themeCard.setPrefWidth(286);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        closeButton.setOnAction(event -> {
            if (onCloseRequested != null) {
                onCloseRequested.run();
            }
        });
        header.getChildren().addAll(themeTitle, spacer, closeButton);

        VBox list = new VBox(8);
        for (ThemeModeOption option : ThemeModeOption.values()) {
            Button row = createModeRow(option);
            modeButtons.put(option, row);
            list.getChildren().add(row);
        }

        themeCard.getChildren().addAll(header, list);
    }

    private Button createModeRow(ThemeModeOption option) {
        Button button = new Button();
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(56);
        button.setPrefHeight(56);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setAccessibleText("Theme " + option.getDisplayName());
        button.setOnAction(event -> handleModeSelected(option));
        return button;
    }

    private void buildCustomCard() {
        customCard.setPadding(new Insets(26, 30, 28, 30));
        customCard.setMinWidth(460);
        customCard.setPrefWidth(460);
        customCard.setTranslateY(138);

        HBox columnsHeader = new HBox();
        columnsHeader.setAlignment(Pos.CENTER_LEFT);
        Region nameSpacer = new Region();
        nameSpacer.setMinWidth(210);
        nameSpacer.setPrefWidth(210);
        colorHeader.setMinWidth(92);
        colorHeader.setAlignment(Pos.CENTER);
        imageHeader.setMinWidth(92);
        imageHeader.setAlignment(Pos.CENTER);
        columnsHeader.getChildren().addAll(nameSpacer, colorHeader, imageHeader);

        configureColorPicker(themeColorPicker, "Pick theme accent color");
        configureColorPicker(backgroundColorPicker, "Pick background color");
        configureColorPicker(boardColorPicker, "Pick board 9x9 color");

        configureImageButtons(backgroundImageButton, clearBackgroundImageButton,
            "Choose background image", true);
        configureImageButtons(boardImageButton, clearBoardImageButton,
            "Choose board 9x9 image", false);

        HBox themeColorRow = buildCustomRow(customRowLabels[0], themeColorPicker, null, null);
        HBox backgroundRow = buildCustomRow(customRowLabels[1], backgroundColorPicker,
            backgroundImageButton, clearBackgroundImageButton);
        HBox boardRow = buildCustomRow(customRowLabels[2], boardColorPicker,
            boardImageButton, clearBoardImageButton);

        customCard.getChildren().addAll(
            customTitle,
            columnsHeader,
            themeColorRow,
            backgroundRow,
            boardRow
        );
    }

    private void configureColorPicker(ColorPicker picker, String accessibleLabel) {
        picker.setAccessibleText(accessibleLabel);
        picker.setPrefSize(52, 42);
        picker.setMinSize(52, 42);
        picker.setMaxSize(52, 42);
        picker.setOnAction(event -> {
            if (!updatingControls) {
                applyCustomColors();
            }
        });
    }

    private void configureImageButtons(
            Button pickButton,
            Button clearButton,
            String accessibleLabel,
            boolean isBackground) {
        pickButton.setAccessibleText(accessibleLabel);
        pickButton.setMinSize(44, 44);
        pickButton.setPrefSize(44, 44);
        pickButton.setOnAction(event -> chooseCustomImage(isBackground));

        clearButton.setAccessibleText("Clear custom image");
        clearButton.setMinSize(26, 26);
        clearButton.setPrefSize(26, 26);
        clearButton.setOnAction(event -> {
            ThemeAppearanceState next = isBackground
                ? state.withCustomBackgroundImage(null)
                : state.withCustomBoardImage(null);
            emitState(next);
        });
    }

    private HBox buildCustomRow(
            Label rowLabel,
            ColorPicker picker,
            Button imageButton,
            Button clearButton) {
        rowLabel.setMinWidth(210);
        rowLabel.setPrefWidth(210);

        HBox colorCell = new HBox(picker);
        colorCell.setMinWidth(92);
        colorCell.setAlignment(Pos.CENTER);

        HBox imageCell = new HBox(6);
        imageCell.setMinWidth(92);
        imageCell.setAlignment(Pos.CENTER);
        if ((imageButton != null) && (clearButton != null)) {
            imageCell.getChildren().addAll(imageButton, clearButton);
        }

        HBox row = new HBox(rowLabel, colorCell, imageCell);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void handleModeSelected(ThemeModeOption option) {
        if (option == ThemeModeOption.CUSTOM) {
            customPanelVisible = true;
            emitState(state.withMode(ThemeModeOption.CUSTOM));
        } else {
            customPanelVisible = false;
            emitState(state.withMode(option));
        }
    }

    private void applyCustomColors() {
        String themeHex = UiStyles.toHex(themeColorPicker.getValue());
        String bgHex = UiStyles.toHex(backgroundColorPicker.getValue());
        String boardHex = UiStyles.toHex(boardColorPicker.getValue());
        emitState(state.withCustomColors(themeHex, bgHex, boardHex));
    }

    private void chooseCustomImage(boolean isBackground) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(isBackground ? "Select Background Image" : "Select Board 9x9 Image");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        Window owner = getScene() == null ? null : getScene().getWindow();
        File chosen = chooser.showOpenDialog(owner);
        if (chosen != null) {
            Image image = new Image(chosen.toURI().toString());
            if (!image.isError()) {
                ThemeAppearanceState next = isBackground
                    ? state.withCustomBackgroundImage(image)
                    : state.withCustomBoardImage(image);
                emitState(next);
            }
        }
    }

    private void emitState(ThemeAppearanceState next) {
        syncFromState(next);
        if (onAppearanceChanged != null) {
            onAppearanceChanged.accept(next);
        }
    }

    private void updateImageButtonState(Button pickButton, Button clearButton, boolean hasImage) {
        pickButton.setText(hasImage ? "\u2713" : "+");
        clearButton.setVisible(hasImage);
        clearButton.setManaged(hasImage);
    }

    private void applyCardStyles() {
        ThemePalette palette = state.getPalette();
        String surface = palette.getColor(ThemeColorRole.SURFACE);
        String textPrimary = palette.getColor(ThemeColorRole.TEXT_PRIMARY);
        String textSecondary = palette.getColor(ThemeColorRole.TEXT_SECONDARY);
        String selectedBg = palette.getColor(ThemeColorRole.CELL_SELECTED);
        String border = palette.getColor(ThemeColorRole.GRID_LINE);
        String accent = palette.getColor(ThemeColorRole.ACCENT);

        String cardStyle = "-fx-background-color: " + surface
            + "; -fx-background-radius: 22; -fx-border-color: " + border
            + "; -fx-border-radius: 22; -fx-border-width: 1.5;"
            + " -fx-effect: dropshadow(gaussian, rgba(40,28,18,0.22), 22, 0.1, 0, 8);";
        themeCard.setStyle(cardStyle);
        customCard.setStyle(cardStyle);

        themeTitle.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 32px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + textPrimary + ";");
        customTitle.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: 30px;"
            + " -fx-font-weight: 600; -fx-text-fill: " + textPrimary + ";");
        closeButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'Manrope';"
            + " -fx-font-size: 26px; -fx-font-weight: 700; -fx-text-fill: " + textPrimary
            + "; -fx-cursor: hand; -fx-padding: 0 4;");

        String colHeaderStyle = "-fx-font-family: 'Manrope'; -fx-font-size: 15px; -fx-text-fill: "
            + textSecondary + ";";
        colorHeader.setStyle(colHeaderStyle);
        imageHeader.setStyle(colHeaderStyle);

        for (Label label : customRowLabels) {
            label.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-text-fill: "
                + textPrimary + ";");
        }

        Color iconStroke = Color.web(textPrimary);
        for (ThemeModeOption option : ThemeModeOption.values()) {
            Button rowButton = modeButtons.get(option);
            boolean active = state.getMode() == option;
            rowButton.setGraphic(buildModeRowGraphic(option, textPrimary, iconStroke, active));
            rowButton.setStyle("-fx-background-color: " + (active ? selectedBg : "transparent")
                + "; -fx-background-radius: 14; -fx-padding: 8 14; -fx-cursor: hand;");
        }

        stylePicker(themeColorPicker, state.getCustomThemeHex(), border);
        stylePicker(backgroundColorPicker, state.getCustomBackgroundHex(), border);
        stylePicker(boardColorPicker, state.getCustomBoardHex(), border);

        String imgBtnStyle = "-fx-background-color: transparent; -fx-border-color: " + textPrimary
            + "; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;"
            + " -fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-font-weight: 700;"
            + " -fx-text-fill: " + textPrimary + "; -fx-cursor: hand;";
        backgroundImageButton.setStyle(imgBtnStyle);
        boardImageButton.setStyle(imgBtnStyle);

        String clearStyle = "-fx-background-color: " + accent + "; -fx-background-radius: 999;"
            + " -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: 700;"
            + " -fx-padding: 0; -fx-cursor: hand;";
        clearBackgroundImageButton.setStyle(clearStyle);
        clearBoardImageButton.setStyle(clearStyle);
    }

    private Node buildModeRowGraphic(
            ThemeModeOption option,
            String textColor,
            Color iconStroke,
            boolean active) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefWidth(214);
        row.setMouseTransparent(true);

        Label label = new Label(option.getDisplayName());
        label.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 20px; -fx-font-weight: "
            + (active ? "700" : "500") + "; -fx-text-fill: " + textColor + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Node icon = switch (option) {
            case LIGHT -> CpArtwork.createSunIcon(iconStroke);
            case DARK -> CpArtwork.createMoonIcon(iconStroke);
            case CP_CHULA -> CpArtwork.createSaladBowlIcon(34);
            case CUSTOM -> createTriangleArrow(textColor);
        };

        row.getChildren().addAll(label, spacer, icon);
        return row;
    }

    private Node createTriangleArrow(String textColor) {
        Label arrow = new Label(customPanelVisible ? "\u25BC" : "\u25B6");
        arrow.setStyle("-fx-font-size: 16px; -fx-text-fill: " + textColor + ";");
        return arrow;
    }

    private void stylePicker(ColorPicker picker, String swatchHex, String borderHex) {
        picker.setStyle("-fx-background-color: " + swatchHex
            + "; -fx-background-radius: 999; -fx-border-color: " + borderHex
            + "; -fx-border-radius: 999; -fx-border-width: 2; -fx-color-label-visible: false;"
            + " -fx-cursor: hand;");
        Circle preview = new Circle(10, Color.web(swatchHex));
        preview.setStroke(Color.web(borderHex));
        picker.setAccessibleHelp("Current color " + swatchHex);
    }
}
