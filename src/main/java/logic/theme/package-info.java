/*
 * Theme palette model and listener management package (JavaFX-free).
 */

/**
 * Defines UI-agnostic color palettes, built-in Light/Dark theme presets,
 * custom theme serialization, and theme-change listener notifications.
 *
 * <p><strong>Owner:</strong> Armmy (Logic) &amp; Mai (Palette design).
 *
 * <p><strong>Dependency Rules:</strong> Stores hex/token palette values in
 * pure Java so {@code logic.theme} remains 100% free of {@code javafx.*}
 * imports and can be tested headlessly.
 */
package logic.theme;
