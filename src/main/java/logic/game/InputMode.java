/*
 * Active input tool mode selected by the player.
 */
package logic.game;

/**
 * Represents the active digit-entry tool in a {@link GameSession}.
 */
public enum InputMode {

    /**
     * Places final digit values into cells.
     */
    PEN,

    /**
     * Toggles pencil-mark candidate notes in empty cells.
     */
    NOTE,

    /**
     * Clears values and notes from editable cells.
     */
    ERASE
}
