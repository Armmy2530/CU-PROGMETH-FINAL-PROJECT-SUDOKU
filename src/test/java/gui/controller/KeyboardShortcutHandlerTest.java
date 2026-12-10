/*
 * Unit tests for KeyboardShortcutHandler mapping all gameplay shortcuts.
 */
package gui.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gui.controller.KeyboardShortcutHandler.ActionType;
import gui.controller.KeyboardShortcutHandler.ShortcutAction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

/**
 * Verifies keyboard shortcut resolution for digits, navigation, notes, erase, undo/redo, hints,
 * pause, and audio mute.
 */
class KeyboardShortcutHandlerTest {

    @Test
    void mapsTopRowAndNumpadDigits() {
        assertEquals(new ShortcutAction(ActionType.DIGIT, 1),
            KeyboardShortcutHandler.resolve(KeyCode.DIGIT1, false, false).orElseThrow());
        assertEquals(new ShortcutAction(ActionType.DIGIT, 9),
            KeyboardShortcutHandler.resolve(KeyCode.NUMPAD9, false, false).orElseThrow());
    }

    @Test
    void mapsNavigationAndUtilityKeys() {
        assertEquals(ActionType.MOVE_UP,
            KeyboardShortcutHandler.resolve(KeyCode.UP, false, false).orElseThrow().type());
        assertEquals(ActionType.MOVE_LEFT,
            KeyboardShortcutHandler.resolve(KeyCode.A, false, false).orElseThrow().type());
        assertEquals(ActionType.TOGGLE_NOTE_MODE,
            KeyboardShortcutHandler.resolve(KeyCode.N, false, false).orElseThrow().type());
        assertEquals(ActionType.ERASE,
            KeyboardShortcutHandler.resolve(KeyCode.BACK_SPACE, false, false).orElseThrow().type());
        assertEquals(ActionType.HINT,
            KeyboardShortcutHandler.resolve(KeyCode.H, false, false).orElseThrow().type());
        assertEquals(ActionType.APPLY_HINT,
            KeyboardShortcutHandler.resolve(KeyCode.H, false, true).orElseThrow().type());
        assertEquals(ActionType.TOGGLE_PAUSE,
            KeyboardShortcutHandler.resolve(KeyCode.SPACE, false, false).orElseThrow().type());
        assertEquals(ActionType.TOGGLE_MUTE,
            KeyboardShortcutHandler.resolve(KeyCode.M, false, false).orElseThrow().type());
    }

    @Test
    void mapsUndoAndRedoModifiers() {
        assertEquals(ActionType.UNDO,
            KeyboardShortcutHandler.resolve(KeyCode.Z, true, false).orElseThrow().type());
        assertEquals(ActionType.REDO,
            KeyboardShortcutHandler.resolve(KeyCode.Y, true, false).orElseThrow().type());
        assertEquals(ActionType.REDO,
            KeyboardShortcutHandler.resolve(KeyCode.Z, true, true).orElseThrow().type());
        assertTrue(KeyboardShortcutHandler.resolve(KeyCode.F12, false, false).isEmpty());
    }
}
