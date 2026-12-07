/*
 * Lifecycle states of a Sudoku game session.
 */
package logic.game;

/**
 * Enumerates the lifecycle states of a {@link GameSession}.
 */
public enum GameStatus {

    /**
     * Initial state before any puzzle is started or loaded.
     */
    NOT_STARTED,

    /**
     * Active gameplay state with the session timer running.
     */
    PLAYING,

    /**
     * Temporarily paused gameplay state.
     */
    PAUSED,

    /**
     * Puzzle solved cleanly within mistake limits.
     */
    WON,

    /**
     * Mistake limit reached before completing the puzzle.
     */
    LOST,

    /**
     * Interactive board-creator editing mode.
     */
    CREATING_BOARD
}
