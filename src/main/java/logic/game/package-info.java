/*
 * Game session lifecycle, timer, and state observer package (JavaFX-free).
 */

/**
 * Manages active game sessions, mistake tracking, elapsed timing, and
 * listener notifications between game logic and the presentation layer.
 *
 * <p><strong>Owner:</strong> Armmy (Logic).
 *
 * <p><strong>Dependency Rules:</strong> Coordinates {@code logic.board},
 * {@code logic.solver}, {@code logic.command}, and {@code logic.persistence};
 * must contain zero {@code javafx.*} imports.
 */
package logic.game;
