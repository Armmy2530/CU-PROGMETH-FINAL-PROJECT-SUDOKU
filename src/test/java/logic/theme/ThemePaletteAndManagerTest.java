/*
 * Unit tests for ThemePalette validation, ThemePreset palettes, and ThemeManager.
 */
package logic.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import logic.persistence.StorageException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies {@link ThemePalette}, {@link ThemePreset}, and {@link ThemeManager}.
 */
class ThemePaletteAndManagerTest {

    @TempDir
    private Path tempDir;

    @Test
    void testPresetsContainAllColorRolesAndNormalizeHex() {
        for (ThemePreset preset : ThemePreset.values()) {
            ThemePalette palette = preset.toPalette();
            assertEquals(ThemeColorRole.values().length, palette.getColors().size());
            assertTrue(palette.getColor(ThemeColorRole.ACCENT).startsWith("#"));
        }

        ThemePalette customized = ThemePreset.LIGHT.toPalette()
            .withName("Custom Accent")
            .withColor(ThemeColorRole.ACCENT, "#aa11cc");
        assertEquals("#AA11CC", customized.getColor(ThemeColorRole.ACCENT));
        assertThrows(
            IllegalArgumentException.class,
            () -> customized.withColor(ThemeColorRole.ACCENT, "not-a-color")
        );
    }

    @Test
    void testThemeManagerNotificationsAndPersistence() throws Exception {
        ThemeManager manager = new ThemeManager();
        List<String> observedNames = new ArrayList<>();
        ThemeListener listener = palette -> observedNames.add(palette.getName());
        manager.addListener(listener);

        manager.applyPreset(ThemePreset.DARK);
        manager.updateColor(ThemeColorRole.ACCENT, "#123456");
        manager.registerCustomTheme(manager.getCurrentPalette().withName("My Midnight"));

        assertEquals(List.of("Dark", "Dark"), observedNames);
        assertEquals("#123456", manager.getCurrentPalette().getColor(ThemeColorRole.ACCENT));
        assertTrue(manager.getCustomThemes().containsKey("My Midnight"));

        Path themeFile = tempDir.resolve("custom.theme");
        ThemePalette custom = manager.getCustomThemes().get("My Midnight");
        manager.savePalette(custom, themeFile);
        ThemePalette reloaded = manager.loadPalette(themeFile);
        assertEquals(custom, reloaded);

        assertThrows(
            StorageException.class,
            () -> manager.loadPalette(tempDir.resolve("missing.theme"))
        );
    }
}
