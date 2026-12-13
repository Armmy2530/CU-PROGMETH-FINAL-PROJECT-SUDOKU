/*
 * Immutable JavaFX theme appearance bundle pairing ThemePalette with visual artwork options.
 */
package gui.theme;

import java.util.Objects;
import javafx.scene.image.Image;
import logic.theme.ThemePalette;

/**
 * Immutable snapshot of the active UI appearance: selected {@link ThemeModeOption},
 * pure-Java {@link ThemePalette}, artwork family ({@link UiTheme}), custom hex picks,
 * and optional user-uploaded background or 9x9 board images.
 */
public final class ThemeAppearanceState {

    private final ThemeModeOption mode;
    private final UiTheme uiTheme;
    private final ThemePalette palette;
    private final String customThemeHex;
    private final String customBackgroundHex;
    private final String customBoardHex;
    private final Image customBackgroundImage;
    private final Image customBoardImage;

    /**
     * Creates an immutable theme appearance snapshot.
     *
     * @param mode                  selected theme mode option
     * @param uiTheme               artwork family
     * @param palette               active color palette
     * @param customThemeHex        custom accent color hex ({@code #RRGGBB})
     * @param customBackgroundHex   custom background color hex ({@code #RRGGBB})
     * @param customBoardHex        custom 9x9 board color hex ({@code #RRGGBB})
     * @param customBackgroundImage optional custom background image, or null
     * @param customBoardImage      optional custom 9x9 board image, or null
     */
    public ThemeAppearanceState(
            ThemeModeOption mode,
            UiTheme uiTheme,
            ThemePalette palette,
            String customThemeHex,
            String customBackgroundHex,
            String customBoardHex,
            Image customBackgroundImage,
            Image customBoardImage) {
        this.mode = Objects.requireNonNull(mode, "mode must not be null");
        this.uiTheme = Objects.requireNonNull(uiTheme, "uiTheme must not be null");
        this.palette = Objects.requireNonNull(palette, "palette must not be null");
        this.customThemeHex = ThemePalette.normalizeHexColor(customThemeHex);
        this.customBackgroundHex = ThemePalette.normalizeHexColor(customBackgroundHex);
        this.customBoardHex = ThemePalette.normalizeHexColor(customBoardHex);
        this.customBackgroundImage = customBackgroundImage;
        this.customBoardImage = customBoardImage;
    }

    /**
     * Creates the default earth-tone Light appearance state.
     *
     * @return default Light appearance state
     */
    public static ThemeAppearanceState defaultLight() {
        return new ThemeAppearanceState(
            ThemeModeOption.LIGHT,
            UiTheme.NORMAL,
            UiStyles.palette(UiTheme.NORMAL),
            UiStyles.DEFAULT_CUSTOM_THEME_HEX,
            UiStyles.DEFAULT_CUSTOM_BACKGROUND_HEX,
            UiStyles.DEFAULT_CUSTOM_BOARD_HEX,
            null,
            null
        );
    }

    /**
     * Returns the selected theme mode option.
     *
     * @return active {@link ThemeModeOption}
     */
    public ThemeModeOption getMode() {
        return mode;
    }

    /**
     * Returns the active artwork family.
     *
     * @return active {@link UiTheme}
     */
    public UiTheme getUiTheme() {
        return uiTheme;
    }

    /**
     * Returns the active {@link ThemePalette}.
     *
     * @return immutable color palette
     */
    public ThemePalette getPalette() {
        return palette;
    }

    /**
     * Returns the user's selected custom theme accent hex.
     *
     * @return normalized {@code #RRGGBB} hex string
     */
    public String getCustomThemeHex() {
        return customThemeHex;
    }

    /**
     * Returns the user's selected custom background hex.
     *
     * @return normalized {@code #RRGGBB} hex string
     */
    public String getCustomBackgroundHex() {
        return customBackgroundHex;
    }

    /**
     * Returns the user's selected custom 9x9 board cell hex.
     *
     * @return normalized {@code #RRGGBB} hex string
     */
    public String getCustomBoardHex() {
        return customBoardHex;
    }

    /**
     * Returns the optional user-uploaded custom background image.
     *
     * @return custom background {@link Image}, or null if none
     */
    public Image getCustomBackgroundImage() {
        return customBackgroundImage;
    }

    /**
     * Returns the optional user-uploaded custom 9x9 board image.
     *
     * @return custom board {@link Image}, or null if none
     */
    public Image getCustomBoardImage() {
        return customBoardImage;
    }

    /**
     * Returns the custom background image only when {@link ThemeModeOption#CUSTOM} is active.
     *
     * @return active custom background {@link Image}, or null in Light/Dark/CP modes
     */
    public Image getActiveCustomBackgroundImage() {
        return mode == ThemeModeOption.CUSTOM ? customBackgroundImage : null;
    }

    /**
     * Returns the custom 9x9 board image only when {@link ThemeModeOption#CUSTOM} is active.
     *
     * @return active custom board {@link Image}, or null in Light/Dark/CP modes
     */
    public Image getActiveCustomBoardImage() {
        return mode == ThemeModeOption.CUSTOM ? customBoardImage : null;
    }

    /**
     * Returns whether this state represents a dark surface palette.
     *
     * @return {@code true} when dark contrast styling should be used
     */
    public boolean isDarkSurface() {
        return UiStyles.isDarkHex(palette.getColor(logic.theme.ThemeColorRole.BACKGROUND));
    }

    /**
     * Returns a new state switched to {@code nextMode}, preserving custom selections.
     *
     * @param nextMode target theme mode option
     * @return derived appearance state
     */
    public ThemeAppearanceState withMode(ThemeModeOption nextMode) {
        Objects.requireNonNull(nextMode, "nextMode must not be null");
        ThemePalette nextPalette = UiStyles.paletteFor(
            nextMode, customThemeHex, customBackgroundHex, customBoardHex);
        return new ThemeAppearanceState(
            nextMode,
            nextMode.getUiTheme(),
            nextPalette,
            customThemeHex,
            customBackgroundHex,
            customBoardHex,
            customBackgroundImage,
            customBoardImage
        );
    }

    /**
     * Returns a new state in {@link ThemeModeOption#CUSTOM} mode with updated colors.
     *
     * @param themeHex      accent color hex
     * @param backgroundHex background color hex
     * @param boardHex      board cell color hex
     * @return derived custom appearance state
     */
    public ThemeAppearanceState withCustomColors(
            String themeHex,
            String backgroundHex,
            String boardHex) {
        ThemePalette nextPalette = UiStyles.customPalette(themeHex, backgroundHex, boardHex);
        return new ThemeAppearanceState(
            ThemeModeOption.CUSTOM,
            UiTheme.NORMAL,
            nextPalette,
            themeHex,
            backgroundHex,
            boardHex,
            customBackgroundImage,
            customBoardImage
        );
    }

    /**
     * Returns a new state in {@link ThemeModeOption#CUSTOM} mode with an updated background image.
     *
     * @param image custom background image, or null to clear
     * @return derived custom appearance state
     */
    public ThemeAppearanceState withCustomBackgroundImage(Image image) {
        ThemePalette nextPalette = UiStyles.customPalette(
            customThemeHex, customBackgroundHex, customBoardHex);
        return new ThemeAppearanceState(
            ThemeModeOption.CUSTOM,
            UiTheme.NORMAL,
            nextPalette,
            customThemeHex,
            customBackgroundHex,
            customBoardHex,
            image,
            customBoardImage
        );
    }

    /**
     * Returns a new state in {@link ThemeModeOption#CUSTOM} mode with an updated 9x9 board image.
     *
     * @param image custom board image, or null to clear
     * @return derived custom appearance state
     */
    public ThemeAppearanceState withCustomBoardImage(Image image) {
        ThemePalette nextPalette = UiStyles.customPalette(
            customThemeHex, customBackgroundHex, customBoardHex);
        return new ThemeAppearanceState(
            ThemeModeOption.CUSTOM,
            UiTheme.NORMAL,
            nextPalette,
            customThemeHex,
            customBackgroundHex,
            customBoardHex,
            customBackgroundImage,
            image
        );
    }
}
