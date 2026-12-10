/*
 * Pure shortcut resolution and JavaFX KeyEvent dispatcher for Sudoku gameplay.
 */
package gui.controller;

import java.util.Optional;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Maps keyboard presses to high-level Sudoku gameplay intents ({@link ShortcutAction})
 * so shortcuts are easy to unit test and reuse across views.
 */
public final class KeyboardShortcutHandler {

    /**
     * High-level keyboard commands supported during Sudoku gameplay.
     */
    public enum ActionType {
        /** Enter a digit 1-9 into the selected cell. */
        DIGIT,
        /** Erase the selected cell. */
        ERASE,
        /** Move board selection up. */
        MOVE_UP,
        /** Move board selection down. */
        MOVE_DOWN,
        /** Move board selection left. */
        MOVE_LEFT,
        /** Move board selection right. */
        MOVE_RIGHT,
        /** Toggle between Pen and Pencil Notes input modes. */
        TOGGLE_NOTE_MODE,
        /** Undo the last command. */
        UNDO,
        /** Redo an undone command. */
        REDO,
        /** Request a hint explanation. */
        HINT,
        /** Apply the next hint directly. */
        APPLY_HINT,
        /** Pause or resume the active game. */
        TOGGLE_PAUSE,
        /** Toggle sound effect mute. */
        TOGGLE_MUTE
    }

    /**
     * Resolved keyboard command pairing an {@link ActionType} with an optional digit payload.
     *
     * @param type  resolved action type
     * @param digit digit in {@code 1..9} when {@code type == ActionType.DIGIT}, else {@code 0}
     */
    public record ShortcutAction(ActionType type, int digit) {
    }

    private KeyboardShortcutHandler() {
    }

    /**
     * Resolves a JavaFX {@link KeyEvent} to a {@link ShortcutAction}, if bound.
     *
     * @param event JavaFX key event
     * @return resolved shortcut action, or empty if unbound
     */
    public static Optional<ShortcutAction> resolve(KeyEvent event) {
        if (event == null) {
            return Optional.empty();
        }
        return resolve(event.getCode(), event.isShortcutDown(), event.isShiftDown());
    }

    /**
     * Resolves a key code and modifier combination to a {@link ShortcutAction}.
     *
     * @param code         JavaFX key code
     * @param shortcutDown {@code true} when Ctrl (or Cmd on macOS) is pressed
     * @param shiftDown    {@code true} when Shift is pressed
     * @return resolved shortcut action, or empty if unbound
     */
    public static Optional<ShortcutAction> resolve(
            KeyCode code,
            boolean shortcutDown,
            boolean shiftDown) {
        if (code == null) {
            return Optional.empty();
        }
        if (shortcutDown) {
            if (code == KeyCode.Z) {
                return Optional.of(new ShortcutAction(
                    shiftDown ? ActionType.REDO : ActionType.UNDO, 0));
            }
            if (code == KeyCode.Y) {
                return Optional.of(new ShortcutAction(ActionType.REDO, 0));
            }
            return Optional.empty();
        }

        int digit = mapDigit(code);
        if (digit > 0) {
            return Optional.of(new ShortcutAction(ActionType.DIGIT, digit));
        }

        return switch (code) {
            case BACK_SPACE, DELETE, DIGIT0, NUMPAD0 ->
                Optional.of(new ShortcutAction(ActionType.ERASE, 0));
            case UP, W -> Optional.of(new ShortcutAction(ActionType.MOVE_UP, 0));
            case DOWN, S -> Optional.of(new ShortcutAction(ActionType.MOVE_DOWN, 0));
            case LEFT, A -> Optional.of(new ShortcutAction(ActionType.MOVE_LEFT, 0));
            case RIGHT, D -> Optional.of(new ShortcutAction(ActionType.MOVE_RIGHT, 0));
            case N -> Optional.of(new ShortcutAction(ActionType.TOGGLE_NOTE_MODE, 0));
            case H -> Optional.of(new ShortcutAction(
                shiftDown ? ActionType.APPLY_HINT : ActionType.HINT, 0));
            case SPACE, ESCAPE -> Optional.of(new ShortcutAction(ActionType.TOGGLE_PAUSE, 0));
            case M -> Optional.of(new ShortcutAction(ActionType.TOGGLE_MUTE, 0));
            default -> Optional.empty();
        };
    }

    private static int mapDigit(KeyCode code) {
        return switch (code) {
            case DIGIT1, NUMPAD1 -> 1;
            case DIGIT2, NUMPAD2 -> 2;
            case DIGIT3, NUMPAD3 -> 3;
            case DIGIT4, NUMPAD4 -> 4;
            case DIGIT5, NUMPAD5 -> 5;
            case DIGIT6, NUMPAD6 -> 6;
            case DIGIT7, NUMPAD7 -> 7;
            case DIGIT8, NUMPAD8 -> 8;
            case DIGIT9, NUMPAD9 -> 9;
            default -> 0;
        };
    }
}
