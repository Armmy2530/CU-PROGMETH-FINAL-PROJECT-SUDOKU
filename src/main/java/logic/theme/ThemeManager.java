/*
 * Theme manager handling active palettes, custom presets, persistence, and listener updates.
 */
package logic.theme;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import logic.persistence.StorageException;

/**
 * Pure-Java manager for active theme selection, live color customization, file persistence,
 * and {@link ThemeListener} notifications.
 */
public class ThemeManager {

    private static final String COLOR_KEY_PREFIX = "color.";

    private ThemePalette currentPalette;
    private final Map<String, ThemePalette> customThemes;
    private final List<ThemeListener> listeners;

    /**
     * Creates a {@code ThemeManager} initialized with {@link ThemePreset#LIGHT}.
     */
    public ThemeManager() {
        this.currentPalette = ThemePreset.LIGHT.toPalette();
        this.customThemes = new LinkedHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
    }

    /**
     * Returns the currently active immutable {@link ThemePalette}.
     *
     * @return active theme palette
     */
    public ThemePalette getCurrentPalette() {
        return currentPalette;
    }

    /**
     * Switches the active theme to a built-in {@link ThemePreset} and notifies listeners.
     *
     * @param preset target preset
     * @throws IllegalArgumentException if {@code preset} is null
     */
    public void applyPreset(ThemePreset preset) {
        if (preset == null) {
            throw new IllegalArgumentException("ThemePreset must not be null");
        }
        applyPalette(preset.toPalette());
    }

    /**
     * Switches the active theme to {@code palette} and notifies all {@link ThemeListener}s.
     *
     * @param palette target palette
     * @throws IllegalArgumentException if {@code palette} is null
     */
    public void applyPalette(ThemePalette palette) {
        if (palette == null) {
            throw new IllegalArgumentException("ThemePalette must not be null");
        }
        this.currentPalette = palette;
        notifyListeners();
    }

    /**
     * Updates a single color role on the active palette and notifies listeners.
     *
     * @param role     color token to update
     * @param hexColor new {@code #RRGGBB} value
     */
    public void updateColor(ThemeColorRole role, String hexColor) {
        applyPalette(currentPalette.withColor(role, hexColor));
    }

    /**
     * Registers or replaces a named custom theme palette in memory.
     *
     * @param palette custom theme to register
     * @throws IllegalArgumentException if {@code palette} is null
     */
    public void registerCustomTheme(ThemePalette palette) {
        if (palette == null) {
            throw new IllegalArgumentException("ThemePalette must not be null");
        }
        customThemes.put(palette.getName(), palette);
    }

    /**
     * Returns an unmodifiable view of registered custom themes keyed by name.
     *
     * @return map of custom theme names to palettes
     */
    public Map<String, ThemePalette> getCustomThemes() {
        return Collections.unmodifiableMap(customThemes);
    }

    /**
     * Persists a {@link ThemePalette} to a UTF-8 key-value file.
     *
     * @param palette  palette to export
     * @param filePath destination file path
     * @throws StorageException if writing fails
     */
    public void savePalette(ThemePalette palette, Path filePath) throws StorageException {
        if ((palette == null) || (filePath == null)) {
            throw new StorageException("Palette and filePath must not be null");
        }
        StringBuilder out = new StringBuilder();
        out.append("name=").append(palette.getName()).append(System.lineSeparator());
        out.append("fontFamily=").append(palette.getFontFamily()).append(System.lineSeparator());
        for (ThemeColorRole role : ThemeColorRole.values()) {
            out.append(COLOR_KEY_PREFIX)
                .append(role.name())
                .append('=')
                .append(palette.getColor(role))
                .append(System.lineSeparator());
        }
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, out.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new StorageException("Failed to write theme file: " + filePath, ex);
        }
    }

    /**
     * Loads and validates a {@link ThemePalette} from a UTF-8 key-value file.
     *
     * @param filePath source theme file path
     * @return parsed {@link ThemePalette}
     * @throws StorageException if reading or validation fails
     */
    public ThemePalette loadPalette(Path filePath) throws StorageException {
        if ((filePath == null) || !Files.isRegularFile(filePath)) {
            throw new StorageException("Theme file does not exist: " + filePath);
        }
        Map<String, String> entries = parseThemeEntries(filePath);
        String name = entries.get("name");
        String fontFamily = entries.get("fontFamily");
        Map<ThemeColorRole, String> colors = new EnumMap<>(ThemeColorRole.class);
        for (ThemeColorRole role : ThemeColorRole.values()) {
            String hex = entries.get(COLOR_KEY_PREFIX + role.name());
            if (hex != null) {
                colors.put(role, hex);
            }
        }
        try {
            return new ThemePalette(name, fontFamily, colors);
        } catch (IllegalArgumentException ex) {
            throw new StorageException("Invalid theme palette definition: " + ex.getMessage(), ex);
        }
    }

    /**
     * Registers a {@link ThemeListener} notified on palette changes.
     *
     * @param listener listener to add
     */
    public void addListener(ThemeListener listener) {
        if ((listener != null) && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Unregisters a previously added {@link ThemeListener}.
     *
     * @param listener listener to remove
     */
    public void removeListener(ThemeListener listener) {
        listeners.remove(listener);
    }

    private Map<String, String> parseThemeEntries(Path filePath) throws StorageException {
        try {
            Map<String, String> entries = new LinkedHashMap<>();
            for (String rawLine : Files.readAllLines(filePath, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int sep = line.indexOf('=');
                if (sep <= 0) {
                    throw new StorageException("Malformed line in theme file: " + line);
                }
                entries.put(line.substring(0, sep).trim(), line.substring(sep + 1).trim());
            }
            return entries;
        } catch (IOException ex) {
            throw new StorageException("Failed to read theme file: " + filePath, ex);
        }
    }

    private void notifyListeners() {
        for (ThemeListener listener : listeners) {
            listener.onThemeChanged(currentPalette);
        }
    }
}
