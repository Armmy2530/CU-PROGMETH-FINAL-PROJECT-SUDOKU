/*
 * Game action and input mode toolbar matching the Figma 2x2 feature controls.
 */
package gui.component;

import gui.theme.UiStyles;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import logic.game.InputMode;
import logic.theme.ThemeColorRole;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/**
 * Game tool controls; the controller executes commands. Use on the FX thread.
 */
public class ToolbarPane extends VBox implements ThemeListener {

    /**
     * Commands emitted to the controller. {@code PAUSE} toggles pause/resume there.
     */
    public enum Action {
        /** Undo the latest edit. */
        UNDO,
        /** Redo an undone edit. */
        REDO,
        /** Request a hint. */
        HINT,
        /** Apply the current hint. */
        APPLY_HINT,
        /** Pause or resume the game. */
        PAUSE,
        /** Request a restart, with confirmation handled by the screen. */
        RESTART
    }

    private static final double SPACING = 8.0;
    private final Map<InputMode, ToggleButton> modeButtons = new EnumMap<>(InputMode.class);
    private final Map<Action, Button> actionButtons = new EnumMap<>(Action.class);
    private final FlowPane supplemental = new FlowPane(SPACING, SPACING);
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Label noteBadge = new Label("OFF");
    private ThemePalette palette;
    private Consumer<InputMode> onModeChanged;
    private Consumer<Action> onAction;
    private Runnable onImmediateErase;

    /**
     * Creates controls with Pen selected; Undo, Redo and Apply Hint start disabled.
     *
     * @param initialPalette initial theme
     * @throws IllegalArgumentException if the palette is null
     */
    public ToolbarPane(ThemePalette initialPalette) {
        super(SPACING);
        UiStyles.loadFonts();
        getStyleClass().add("game-toolbar");
        FlowPane modes = new FlowPane(SPACING, SPACING);
        addMode(modes, InputMode.PEN, "Pen");
        addMode(modes, InputMode.NOTE, "Notes");
        addMode(modes, InputMode.ERASE, "Erase");
        FlowPane actions = supplemental;
        for (Action action : Action.values()) {
            addAction(actions, action);
        }
        modes.getChildren().clear();
        actions.getChildren().clear();

        GridPane primary = new GridPane();
        primary.setHgap(32.5);
        primary.setVgap(0);
        primary.add(actionButtons.get(Action.UNDO), 0, 0);
        primary.add(actionButtons.get(Action.HINT), 1, 0);
        primary.add(modeButtons.get(InputMode.NOTE), 0, 1);
        primary.add(modeButtons.get(InputMode.ERASE), 1, 1);

        actions.getChildren().addAll(
            modeButtons.get(InputMode.PEN),
            actionButtons.get(Action.REDO),
            actionButtons.get(Action.APPLY_HINT),
            actionButtons.get(Action.PAUSE),
            actionButtons.get(Action.RESTART)
        );
        getChildren().addAll(primary, actions);
        modeGroup.selectToggle(modeButtons.get(InputMode.PEN));
        setActionEnabled(Action.UNDO, false);
        setActionEnabled(Action.REDO, false);
        setActionEnabled(Action.APPLY_HINT, false);
        onThemeChanged(initialPalette);
    }

    /**
     * Sets the mode-selection callback invoked when Pen, Notes, or Erase is toggled.
     *
     * @param handler mode-selection callback, or null to remove it
     */
    public void setOnModeChanged(Consumer<InputMode> handler) {
        onModeChanged = handler;
    }

    /**
     * Sets the command callback invoked when an action button is clicked.
     *
     * @param handler command callback, or null to remove it
     */
    public void setOnAction(Consumer<Action> handler) {
        onAction = handler;
    }

    /**
     * Registers an immediate-erase handler. When set, clicking Erase clears the selected cell
     * immediately without switching out of Pen or Pencil Notes mode.
     *
     * @param handler immediate erase callback, or null to use sticky {@link InputMode#ERASE}
     */
    public void setOnImmediateErase(Runnable handler) {
        onImmediateErase = handler;
    }

    /**
     * Synchronizes selection from game state without emitting a callback.
     *
     * @param mode current mode
     * @throws IllegalArgumentException if mode is null
     */
    public void setInputMode(InputMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("InputMode must not be null");
        }
        modeGroup.selectToggle(modeButtons.get(mode));
        applyStyles();
    }

    /**
     * Sets command availability, such as Undo history or an available hint.
     *
     * @param action  command to update
     * @param enabled whether it can be used
     * @throws IllegalArgumentException if action is null
     */
    public void setActionEnabled(Action action, boolean enabled) {
        if (action == null) {
            throw new IllegalArgumentException("Action must not be null");
        }
        actionButtons.get(action).setDisable(!enabled);
    }

    /**
     * Enables or disables Pen/Notes/Erase mode toggles.
     *
     * @param enabled whether Pen/Notes/Erase mode selection is available
     */
    public void setModeSelectionEnabled(boolean enabled) {
        for (ToggleButton button : modeButtons.values()) {
            button.setDisable(!enabled);
        }
    }

    /**
     * Updates only the pause label; the controller manages pause and input availability.
     *
     * @param paused whether the game is paused
     */
    public void setPaused(boolean paused) {
        actionButtons.get(Action.PAUSE).setText(paused ? "Resume" : "Pause");
    }

    /**
     * Applies the active theme palette to toolbar icons and buttons.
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
     * Detaches supplemental commands for custom placement by the owning screen.
     *
     * @return the detached supplemental {@link FlowPane}
     */
    public FlowPane takeSupplementalControls() {
        getChildren().remove(supplemental);
        return supplemental;
    }

    /**
     * Hides duplicate Pause control when the screen uses the header Pause button.
     *
     * @param used {@code true} when the header already hosts a Pause control
     */
    public void setHeaderPauseUsed(boolean used) {
        Button button = actionButtons.get(Action.PAUSE);
        button.setVisible(!used);
        button.setManaged(!used);
    }

    private void addMode(FlowPane pane, InputMode mode, String text) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(modeGroup);
        button.setMinHeight(40.0);
        button.setOnAction(event -> {
            if ((mode == InputMode.ERASE) && (onImmediateErase != null)) {
                InputMode preserved = modeButtons.get(InputMode.NOTE).isSelected()
                    ? InputMode.NOTE
                    : InputMode.PEN;
                setInputMode(preserved);
                onImmediateErase.run();
                return;
            }
            InputMode chosen = ((mode == InputMode.NOTE) && !button.isSelected())
                ? InputMode.PEN
                : mode;
            setInputMode(chosen);
            if (onModeChanged != null) {
                onModeChanged.accept(chosen);
            }
        });
        modeButtons.put(mode, button);
        pane.getChildren().add(button);
    }

    private void addAction(FlowPane pane, Action action) {
        Button button = new Button(switch (action) {
            case UNDO -> "Undo";
            case REDO -> "Redo";
            case HINT -> "Hint";
            case APPLY_HINT -> "Apply Hint";
            case PAUSE -> "Pause";
            case RESTART -> "Restart";
        });
        button.setMinHeight(40.0);
        button.setOnAction(event -> {
            if (onAction != null) {
                onAction.accept(action);
            }
        });
        actionButtons.put(action, button);
        pane.getChildren().add(button);
    }

    private void applyStyles() {
        boolean dark = UiStyles.isDarkHex(palette.getColor(ThemeColorRole.BACKGROUND));
        for (ToggleButton button : modeButtons.values()) {
            button.setStyle(buttonStyle(button.isSelected()));
        }
        for (Button button : actionButtons.values()) {
            button.setStyle(buttonStyle(false));
        }
        decorate(actionButtons.get(Action.UNDO), "undo", "Undo", dark, false);
        decorate(actionButtons.get(Action.HINT), "hint", "Hint", dark, false);
        ToggleButton eraseButton = modeButtons.get(InputMode.ERASE);
        decorate(eraseButton, "erase", "Erase", dark, eraseButton.isSelected());

        ToggleButton pencil = modeButtons.get(InputMode.NOTE);
        decorate(pencil, "pencil", "Pencil", dark, pencil.isSelected());
        ImageView pencilIcon = UiStyles.image("pencil", 60, 60);
        if (dark) {
            ColorAdjust lighten = new ColorAdjust();
            lighten.setBrightness(0.85);
            pencilIcon.setEffect(lighten);
        }
        StackPane icon = new StackPane(pencilIcon);
        noteBadge.setText(pencil.isSelected() ? "ON" : "OFF");
        noteBadge.setStyle("-fx-font-family: 'Inter'; -fx-font-size: 10px; -fx-text-fill: white; "
            + "-fx-background-color: " + (pencil.isSelected()
                ? palette.getColor(ThemeColorRole.ACCENT)
                : "#72785D")
            + "; -fx-background-radius: 11; -fx-padding: 1 4;");
        StackPane.setAlignment(noteBadge, Pos.BOTTOM_RIGHT);
        icon.getChildren().add(noteBadge);
        pencil.setGraphic(icon);
    }

    private void decorate(
            ButtonBase button,
            String asset,
            String text,
            boolean dark,
            boolean active) {
        button.setText(text);
        ImageView icon = UiStyles.image(asset, 60, 60);
        if (dark) {
            ColorAdjust lighten = new ColorAdjust();
            lighten.setBrightness(0.85);
            icon.setEffect(lighten);
        }
        button.setGraphic(icon);
        button.setContentDisplay(ContentDisplay.TOP);
        button.setGraphicTextGap(13.3);
        button.setPrefSize(150.2, 113.5);
        button.setStyle("-fx-background-color: "
            + (active ? palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT) : "transparent")
            + "; -fx-background-radius: 16; -fx-padding: 6; -fx-cursor: hand; "
            + "-fx-font-family: 'Inter'; -fx-font-size: 18.36px; -fx-text-fill: "
            + palette.getColor(ThemeColorRole.TEXT_PRIMARY) + ";");
    }

    private String buttonStyle(boolean selected) {
        return "-fx-font-family: 'Manrope'; -fx-font-size: 13px; -fx-background-color: "
            + (selected ? palette.getColor(ThemeColorRole.CELL_SELECTED) : "transparent")
            + "; -fx-text-fill: " + palette.getColor(ThemeColorRole.TEXT_PRIMARY)
            + "; -fx-background-radius: 10; -fx-padding: 6 10; -fx-cursor: hand;";
    }
}
