/*
 * Observer interface for UI theme updates.
 */
package logic.theme;

/**
 * Listener notified whenever the active {@link ThemePalette} changes in {@link ThemeManager}.
 */
public interface ThemeListener {

    /**
     * Called when a new {@link ThemePalette} becomes active.
     *
     * @param newPalette active immutable theme palette
     */
    void onThemeChanged(ThemePalette newPalette);
}
