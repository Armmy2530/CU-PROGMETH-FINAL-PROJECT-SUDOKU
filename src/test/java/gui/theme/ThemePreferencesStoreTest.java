/*
 * Unit tests for ThemePreferencesStore saving, restoring, and handling invalid files.
 */
package gui.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import logic.theme.ThemeColorRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies theme mode and custom color persistence across restarts.
 */
class ThemePreferencesStoreTest {

    @Test
    void returnsDefaultLightWhenFileDoesNotExist(@TempDir Path tempDir) {
        ThemePreferencesStore store = new ThemePreferencesStore(tempDir.resolve("missing.properties"));
        ThemeAppearanceState loaded = store.loadOrDefault();

        assertEquals(ThemeModeOption.LIGHT, loaded.getMode());
        assertEquals(UiTheme.NORMAL, loaded.getUiTheme());
    }

    @Test
    void savesAndRestoresCustomModeAndColors(@TempDir Path tempDir) {
        Path file = tempDir.resolve("theme.properties");
        ThemePreferencesStore store = new ThemePreferencesStore(file);
        ThemeAppearanceState custom = ThemeAppearanceState.defaultLight()
            .withCustomColors("#CC6644", "#1F242D", "#2B313C");

        store.saveQuietly(custom);
        ThemeAppearanceState restored = store.loadOrDefault();

        assertEquals(ThemeModeOption.CUSTOM, restored.getMode());
        assertEquals("#CC6644", restored.getCustomThemeHex());
        assertEquals("#1F242D", restored.getCustomBackgroundHex());
        assertEquals("#2B313C", restored.getCustomBoardHex());
        assertEquals("#1F242D", restored.getPalette().getColor(ThemeColorRole.BACKGROUND));
    }

    @Test
    void fallsBackToDefaultLightWhenFileIsCorrupt(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("corrupt.properties");
        Files.writeString(file, "mode=UNKNOWN_MODE\ncustomThemeHex=not-a-hex\n", StandardCharsets.UTF_8);

        ThemePreferencesStore store = new ThemePreferencesStore(file);
        ThemeAppearanceState restored = store.loadOrDefault();

        assertEquals(ThemeModeOption.LIGHT, restored.getMode());
    }
}
