/*
 * Lightweight key-value persistence for active ThemeModeOption and custom color hexes.
 */
package gui.theme;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import logic.theme.ThemePalette;

/**
 * Persists and restores {@link ThemeAppearanceState} preferences (mode and custom color hexes)
 * in a UTF-8 properties file so theme choices survive across application restarts.
 */
public class ThemePreferencesStore {

    private final Path preferencesPath;

    /**
     * Creates a store backed by the default {@code ~/.sudoku-studio/theme.properties} path.
     */
    public ThemePreferencesStore() {
        this(defaultPreferencesPath());
    }

    /**
     * Creates a store backed by {@code preferencesPath}.
     *
     * @param preferencesPath file path for reading and writing theme preferences
     */
    public ThemePreferencesStore(Path preferencesPath) {
        this.preferencesPath = Objects.requireNonNull(
            preferencesPath, "preferencesPath must not be null");
    }

    /**
     * Returns the default theme preferences file path under the user's home directory.
     *
     * @return default preferences path
     */
    public static Path defaultPreferencesPath() {
        String userHome = System.getProperty("user.home", ".");
        return Path.of(userHome, ".sudoku-studio", "theme.properties");
    }

    /**
     * Loads saved theme preferences or returns {@link ThemeAppearanceState#defaultLight()} if
     * the file is absent or malformed.
     *
     * @return restored {@link ThemeAppearanceState}
     */
    public ThemeAppearanceState loadOrDefault() {
        if (!Files.isRegularFile(preferencesPath)) {
            return ThemeAppearanceState.defaultLight();
        }
        try {
            Map<String, String> entries = parseEntries(preferencesPath);
            String modeRaw = entries.getOrDefault("mode", ThemeModeOption.LIGHT.name());
            ThemeModeOption mode = ThemeModeOption.valueOf(modeRaw);
            String themeHex = ThemePalette.normalizeHexColor(
                entries.getOrDefault("customThemeHex", UiStyles.DEFAULT_CUSTOM_THEME_HEX));
            String bgHex = ThemePalette.normalizeHexColor(
                entries.getOrDefault("customBackgroundHex", UiStyles.DEFAULT_CUSTOM_BACKGROUND_HEX));
            String boardHex = ThemePalette.normalizeHexColor(
                entries.getOrDefault("customBoardHex", UiStyles.DEFAULT_CUSTOM_BOARD_HEX));
            ThemePalette palette = UiStyles.paletteFor(mode, themeHex, bgHex, boardHex);
            return new ThemeAppearanceState(
                mode,
                mode.getUiTheme(),
                palette,
                themeHex,
                bgHex,
                boardHex,
                null,
                null
            );
        } catch (IOException | IllegalArgumentException ex) {
            return ThemeAppearanceState.defaultLight();
        }
    }

    /**
     * Saves the active theme mode and custom color hexes to disk.
     *
     * @param state appearance state to persist
     */
    public void saveQuietly(ThemeAppearanceState state) {
        if (state == null) {
            return;
        }
        String content = "mode=" + state.getMode().name() + System.lineSeparator()
            + "customThemeHex=" + state.getCustomThemeHex() + System.lineSeparator()
            + "customBackgroundHex=" + state.getCustomBackgroundHex() + System.lineSeparator()
            + "customBoardHex=" + state.getCustomBoardHex() + System.lineSeparator();
        try {
            Path parent = preferencesPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(preferencesPath, content, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Non-fatal persistence failure.
        }
    }

    private Map<String, String> parseEntries(Path path) throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        for (String raw : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int sep = line.indexOf('=');
            if (sep > 0) {
                map.put(line.substring(0, sep).trim(), line.substring(sep + 1).trim());
            }
        }
        return map;
    }
}
