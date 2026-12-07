/*
 * Top-level JavaFX screens and dialogs package.
 */

/**
 * Provides top-level JavaFX screens and modal dialogs such as the main menu,
 * active game workspace, board creator, theme editor, and how-to guide.
 *
 * <p><strong>Owner:</strong> Mai (UX/UI).
 *
 * <p><strong>Dependency Rules:</strong> Renders state from {@code logic.game}
 * and {@code logic.theme} and delegates user actions through
 * {@code gui.controller}; must not embed domain validation or solver logic.
 */
package gui.view;
