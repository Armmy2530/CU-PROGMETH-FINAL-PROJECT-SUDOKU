/*
 * JavaFX UI event and keyboard shortcut controller package.
 */

/**
 * Connects JavaFX input events and keyboard shortcuts to {@code logic.game},
 * {@code logic.theme}, and {@code gui.audio}.
 *
 * <p><strong>Owner:</strong> Mai (UX/UI).
 *
 * <p><strong>Dependency Rules:</strong> Acts as the thin bridge between
 * {@code gui.view}/{@code gui.component} and {@code logic.*}; ensures thread
 * safety when marshaling background updates onto the JavaFX thread.
 */
package gui.controller;
