/*
 * Theme mode choices matching the Figma Theme Mode popover.
 */
package gui.theme;

/**
 * High-level theme modes selectable from the Figma Theme Mode menu.
 */
public enum ThemeModeOption {
    /** Earth-tone warm cream Light theme. */
    LIGHT("Light", UiTheme.NORMAL),
    /** Warm cacao-charcoal Dark theme. */
    DARK("Dark", UiTheme.NORMAL),
    /** Chulalongkorn CP themed artwork mode. */
    CP_CHULA("CP Chula", UiTheme.CP),
    /** User-customized colors and optional background/board images. */
    CUSTOM("Custom!", UiTheme.NORMAL);

    private final String displayName;
    private final UiTheme uiTheme;

    ThemeModeOption(String displayName, UiTheme uiTheme) {
        this.displayName = displayName;
        this.uiTheme = uiTheme;
    }

    /**
     * Returns the display label shown in the Theme Mode popover.
     *
     * @return human-readable theme label
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the underlying artwork family associated with this mode.
     *
     * @return {@link UiTheme#CP} for CP Chula mode, {@link UiTheme#NORMAL} otherwise
     */
    public UiTheme getUiTheme() {
        return uiTheme;
    }
}
