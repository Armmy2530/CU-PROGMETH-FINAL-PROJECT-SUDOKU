/*
 * Reversible Command interface for Sudoku gameplay mutations.
 */
package logic.command;

/**
 * Contract for reversible actions managed by {@link CommandHistory}.
 */
public interface GameCommand {

    /**
     * Executes this command against the target board.
     *
     * @return {@code true} if the board state changed and should be recorded for undo
     */
    boolean execute();

    /**
     * Reverts the exact changes made by the previous {@link #execute()} call.
     */
    void undo();

    /**
     * Returns a concise human-readable description of this action.
     *
     * @return command summary
     */
    String getDescription();
}
