/*
 * JavaFX audio playback package.
 */

/**
 * Manages sound-effect playback for board interactions, mistakes, hints, and
 * puzzle completion using resources loaded via {@link ClassLoader}.
 *
 * <p><strong>Owner:</strong> Mai (UX/UI).
 *
 * <p><strong>Dependency Rules:</strong> Isolated to {@code gui.audio} so
 * sound assets are loaded safely from inside the exported JAR without
 * introducing {@code javafx.scene.media} dependencies into {@code logic.*}.
 */
package gui.audio;
