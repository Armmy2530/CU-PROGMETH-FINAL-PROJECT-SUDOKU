/*
 * Observer interface decoupling GameSession state changes from any presentation layer.
 */
package logic.game;

import logic.board.AbstractSudokuBoard;
import logic.solver.HintStep;

/**
 * Listener notified when board state, status, mistakes, timer, or hints update in a
 * {@link GameSession}.
 */
public interface GameStateListener {

    /**
     * Called whenever the board cells or notes change.
     *
     * @param board updated board instance
     */
    default void onBoardChanged(AbstractSudokuBoard board) {
        // Default no-op listener callback.
    }

    /**
     * Called whenever the session transitions to a new {@link GameStatus}.
     *
     * @param newStatus updated session status
     */
    default void onStatusChanged(GameStatus newStatus) {
        // Default no-op listener callback.
    }

    /**
     * Called when the mistake counter changes.
     *
     * @param mistakes    current mistake count
     * @param maxMistakes configured mistake limit
     */
    default void onMistakeCountChanged(int mistakes, int maxMistakes) {
        // Default no-op listener callback.
    }

    /**
     * Called each second while the game timer advances.
     *
     * @param elapsedSeconds total elapsed gameplay seconds
     */
    default void onTimerTick(long elapsedSeconds) {
        // Default no-op listener callback.
    }

    /**
     * Called when a hint is produced or applied.
     *
     * @param hint generated {@link HintStep}
     */
    default void onHintGenerated(HintStep hint) {
        // Default no-op listener callback.
    }

    /**
     * Called when the session concludes in either victory or defeat.
     *
     * @param isVictory      {@code true} if solved, {@code false} if mistake limit exceeded
     * @param elapsedSeconds final elapsed time in seconds
     * @param mistakes       final mistake count
     */
    default void onGameCompleted(boolean isVictory, long elapsedSeconds, int mistakes) {
        // Default no-op listener callback.
    }
}
