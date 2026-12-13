/*
 * Unit tests for ThemeAppearanceState, ThemeModeOption, and UiStyles palette derivation.
 */
package gui.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;
import org.junit.jupiter.api.Test;

/**
 * Verifies Light, Dark, CP Chula, and Custom theme state transitions and contrast derivations.
 */
class ThemeAppearanceStateTest {

    @Test
    void defaultLightStartsInNormalLightMode() {
        ThemeAppearanceState state = ThemeAppearanceState.defaultLight();

        assertEquals(ThemeModeOption.LIGHT, state.getMode());
        assertEquals(UiTheme.NORMAL, state.getUiTheme());
        assertFalse(state.isDarkSurface());
        assertEquals("#F5F0E7", state.getPalette().getColor(ThemeColorRole.BACKGROUND));
    }

    @Test
    void switchingToDarkAndCpUpdatesUiThemeAndSurfaceLuminance() {
        ThemeAppearanceState light = ThemeAppearanceState.defaultLight();
        ThemeAppearanceState dark = light.withMode(ThemeModeOption.DARK);
        ThemeAppearanceState cp = dark.withMode(ThemeModeOption.CP_CHULA);

        assertEquals(ThemeModeOption.DARK, dark.getMode());
        assertEquals(UiTheme.NORMAL, dark.getUiTheme());
        assertTrue(dark.isDarkSurface());
        assertEquals("#231C17", dark.getPalette().getColor(ThemeColorRole.BACKGROUND));

        assertEquals(ThemeModeOption.CP_CHULA, cp.getMode());
        assertEquals(UiTheme.CP, cp.getUiTheme());
        assertFalse(cp.isDarkSurface());
    }

    @Test
    void customColorsDeriveReadableContrastingTokens() {
        ThemeAppearanceState customDark = ThemeAppearanceState.defaultLight()
            .withCustomColors("#D97757", "#181A1F", "#20242B");

        ThemePalette palette = customDark.getPalette();
        assertEquals(ThemeModeOption.CUSTOM, customDark.getMode());
        assertTrue(customDark.isDarkSurface());
        assertEquals("#D97757", palette.getColor(ThemeColorRole.ACCENT));
        assertEquals("#181A1F", palette.getColor(ThemeColorRole.BACKGROUND));
        assertEquals("#20242B", palette.getColor(ThemeColorRole.CELL_BACKGROUND));
        assertEquals("#F5F0E7", palette.getColor(ThemeColorRole.TEXT_PRIMARY));
        assertEquals("#F5F0E7", palette.getColor(ThemeColorRole.FIXED_NUMBER));
    }

    @Test
    void customOuterControlsFollowOuterThemeNotBoardColor() {
        ThemePalette lightBoardOnDarkOuter = UiStyles.customPalette("#3E6B89", "#1A2230", "#F5F0E7");
        ThemePalette darkBoardOnDarkOuter = UiStyles.customPalette("#3E6B89", "#1A2230", "#20242B");

        assertEquals(
            UiStyles.outerDividerColor(lightBoardOnDarkOuter),
            UiStyles.outerDividerColor(darkBoardOnDarkOuter));
        assertEquals(
            UiStyles.outerBorderColor(lightBoardOnDarkOuter),
            UiStyles.outerBorderColor(darkBoardOnDarkOuter));
        assertEquals(
            UiStyles.outerControlFill(lightBoardOnDarkOuter),
            UiStyles.outerControlFill(darkBoardOnDarkOuter));
        assertEquals(
            UiStyles.outerNumberPadFill(lightBoardOnDarkOuter),
            UiStyles.outerNumberPadFill(darkBoardOnDarkOuter));
        assertEquals("#D8C8AB", UiStyles.outerDividerColor(lightBoardOnDarkOuter));
    }

    @Test
    void customImagesAreActiveOnlyInCustomModeAndPreservedAcrossModeSwitches() {
        Image bgImage = new WritableImage(4, 4);
        Image boardImage = new WritableImage(4, 4);

        ThemeAppearanceState custom = ThemeAppearanceState.defaultLight()
            .withCustomBackgroundImage(bgImage)
            .withCustomBoardImage(boardImage);
        assertSame(bgImage, custom.getActiveCustomBackgroundImage());
        assertSame(boardImage, custom.getActiveCustomBoardImage());

        for (ThemeModeOption preset : new ThemeModeOption[] {
            ThemeModeOption.LIGHT, ThemeModeOption.DARK, ThemeModeOption.CP_CHULA
        }) {
            ThemeAppearanceState switched = custom.withMode(preset);
            assertNull(switched.getActiveCustomBackgroundImage());
            assertNull(switched.getActiveCustomBoardImage());
            assertSame(bgImage, switched.getCustomBackgroundImage());
            assertSame(boardImage, switched.getCustomBoardImage());
        }

        ThemeAppearanceState backToCustom = custom.withMode(ThemeModeOption.DARK)
            .withMode(ThemeModeOption.CUSTOM);
        assertSame(bgImage, backToCustom.getActiveCustomBackgroundImage());
        assertSame(boardImage, backToCustom.getActiveCustomBoardImage());
    }
}
