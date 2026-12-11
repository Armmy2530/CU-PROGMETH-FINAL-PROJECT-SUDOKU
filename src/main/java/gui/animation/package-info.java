/*
 * Unit-completion tracking and animation helper package.
 */

/**
 * Tracks newly completed Sudoku constraint groups (rows, columns, 3x3 boxes,
 * and diagonals) to trigger coordinated board celebration animations and audio.
 *
 * <p><strong>Dependency Rules:</strong> Consumes read-only board state from
 * {@code logic.board} without mutating domain models.
 */
package gui.animation;
