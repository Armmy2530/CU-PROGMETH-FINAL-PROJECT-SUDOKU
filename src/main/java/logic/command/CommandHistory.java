/*
 * Undo/Redo stack manager for GameCommand instances.
 */
package logic.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Maintains execution history and undo/redo stacks for {@link GameCommand} instances.
 */
public class CommandHistory {

    private final Deque<GameCommand> undoStack;
    private final Deque<GameCommand> redoStack;

    /**
     * Creates an empty {@code CommandHistory}.
     */
    public CommandHistory() {
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
    }

    /**
     * Executes {@code command}; if it modifies state, pushes it onto the undo stack and
     * clears the redo stack.
     *
     * @param command command to execute
     * @return {@code true} if the command modified state
     * @throws IllegalArgumentException if {@code command} is null
     */
    public boolean executeCommand(GameCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("Command must not be null");
        }
        if (!command.execute()) {
            return false;
        }
        undoStack.push(command);
        redoStack.clear();
        return true;
    }

    /**
     * Returns whether at least one command can be undone.
     *
     * @return {@code true} if undo is available
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Returns whether at least one undone command can be redone.
     *
     * @return {@code true} if redo is available
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Undoes the most recent executed command.
     *
     * @return {@code true} if an action was undone
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        GameCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return true;
    }

    /**
     * Re-executes the most recently undone command.
     *
     * @return {@code true} if an action was redone
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        GameCommand command = redoStack.pop();
        if (command.execute()) {
            undoStack.push(command);
            return true;
        }
        return false;
    }

    /**
     * Returns the number of commands currently on the undo stack.
     *
     * @return undo history depth
     */
    public int getUndoCount() {
        return undoStack.size();
    }

    /**
     * Returns the number of commands currently on the redo stack.
     *
     * @return redo history depth
     */
    public int getRedoCount() {
        return redoStack.size();
    }

    /**
     * Clears both undo and redo history stacks.
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
