/*
 * Built-in Light, Dark, Ocean, and Forest theme presets.
 */
package logic.theme;

import java.util.EnumMap;
import java.util.Map;

/**
 * Enumerates built-in {@link ThemePalette} presets available out of the box.
 */
public enum ThemePreset {

    /**
     * Clean daytime light theme.
     */
    LIGHT(createLightPalette()),

    /**
     * Low-glare dark mode theme.
     */
    DARK(createDarkPalette()),

    /**
     * Cool slate-and-ocean theme.
     */
    OCEAN(createOceanPalette()),

    /**
     * Warm sage-and-forest theme.
     */
    FOREST(createForestPalette());

    private static final String DEFAULT_FONT = "System";

    private final ThemePalette palette;

    ThemePreset(ThemePalette palette) {
        this.palette = palette;
    }

    /**
     * Returns the immutable {@link ThemePalette} corresponding to this preset.
     *
     * @return preset {@link ThemePalette}
     */
    public ThemePalette toPalette() {
        return palette;
    }

    private static ThemePalette createLightPalette() {
        Map<ThemeColorRole, String> map = new EnumMap<>(ThemeColorRole.class);
        map.put(ThemeColorRole.BACKGROUND, "#F8FAFC");
        map.put(ThemeColorRole.SURFACE, "#FFFFFF");
        map.put(ThemeColorRole.TEXT_PRIMARY, "#0F172A");
        map.put(ThemeColorRole.TEXT_SECONDARY, "#475569");
        map.put(ThemeColorRole.GRID_LINE, "#CBD5E1");
        map.put(ThemeColorRole.BOX_BORDER, "#1E293B");
        map.put(ThemeColorRole.DIAGONAL_TINT, "#EFF6FF");
        map.put(ThemeColorRole.CELL_BACKGROUND, "#FFFFFF");
        map.put(ThemeColorRole.CELL_SELECTED, "#BFDBFE");
        map.put(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#E2E8F0");
        map.put(ThemeColorRole.CELL_SAME_DIGIT, "#DBEAFE");
        map.put(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#FEF08A");
        map.put(ThemeColorRole.FIXED_NUMBER, "#0F172A");
        map.put(ThemeColorRole.USER_NUMBER, "#2563EB");
        map.put(ThemeColorRole.NOTE_TEXT, "#64748B");
        map.put(ThemeColorRole.ERROR_TEXT, "#DC2626");
        map.put(ThemeColorRole.ERROR_BACKGROUND, "#FEE2E2");
        map.put(ThemeColorRole.ACCENT, "#2563EB");
        return new ThemePalette("Light", DEFAULT_FONT, map);
    }

    private static ThemePalette createDarkPalette() {
        Map<ThemeColorRole, String> map = new EnumMap<>(ThemeColorRole.class);
        map.put(ThemeColorRole.BACKGROUND, "#0F172A");
        map.put(ThemeColorRole.SURFACE, "#1E293B");
        map.put(ThemeColorRole.TEXT_PRIMARY, "#F8FAFC");
        map.put(ThemeColorRole.TEXT_SECONDARY, "#94A3B8");
        map.put(ThemeColorRole.GRID_LINE, "#334155");
        map.put(ThemeColorRole.BOX_BORDER, "#E2E8F0");
        map.put(ThemeColorRole.DIAGONAL_TINT, "#1E293B");
        map.put(ThemeColorRole.CELL_BACKGROUND, "#111827");
        map.put(ThemeColorRole.CELL_SELECTED, "#1D4ED8");
        map.put(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#1F2937");
        map.put(ThemeColorRole.CELL_SAME_DIGIT, "#1E3A8A");
        map.put(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#854D0E");
        map.put(ThemeColorRole.FIXED_NUMBER, "#F8FAFC");
        map.put(ThemeColorRole.USER_NUMBER, "#60A5FA");
        map.put(ThemeColorRole.NOTE_TEXT, "#94A3B8");
        map.put(ThemeColorRole.ERROR_TEXT, "#F87171");
        map.put(ThemeColorRole.ERROR_BACKGROUND, "#7F1D1D");
        map.put(ThemeColorRole.ACCENT, "#3B82F6");
        return new ThemePalette("Dark", DEFAULT_FONT, map);
    }

    private static ThemePalette createOceanPalette() {
        Map<ThemeColorRole, String> map = new EnumMap<>(ThemeColorRole.class);
        map.put(ThemeColorRole.BACKGROUND, "#ECFEFF");
        map.put(ThemeColorRole.SURFACE, "#FFFFFF");
        map.put(ThemeColorRole.TEXT_PRIMARY, "#083344");
        map.put(ThemeColorRole.TEXT_SECONDARY, "#0E7490");
        map.put(ThemeColorRole.GRID_LINE, "#A5F3FC");
        map.put(ThemeColorRole.BOX_BORDER, "#164E63");
        map.put(ThemeColorRole.DIAGONAL_TINT, "#CFFAFE");
        map.put(ThemeColorRole.CELL_BACKGROUND, "#FFFFFF");
        map.put(ThemeColorRole.CELL_SELECTED, "#67E8F9");
        map.put(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#E0F2FE");
        map.put(ThemeColorRole.CELL_SAME_DIGIT, "#BAE6FD");
        map.put(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#FDE68A");
        map.put(ThemeColorRole.FIXED_NUMBER, "#083344");
        map.put(ThemeColorRole.USER_NUMBER, "#0284C7");
        map.put(ThemeColorRole.NOTE_TEXT, "#155E75");
        map.put(ThemeColorRole.ERROR_TEXT, "#DC2626");
        map.put(ThemeColorRole.ERROR_BACKGROUND, "#FEE2E2");
        map.put(ThemeColorRole.ACCENT, "#0891B2");
        return new ThemePalette("Ocean", DEFAULT_FONT, map);
    }

    private static ThemePalette createForestPalette() {
        Map<ThemeColorRole, String> map = new EnumMap<>(ThemeColorRole.class);
        map.put(ThemeColorRole.BACKGROUND, "#F0FDF4");
        map.put(ThemeColorRole.SURFACE, "#FFFFFF");
        map.put(ThemeColorRole.TEXT_PRIMARY, "#14532D");
        map.put(ThemeColorRole.TEXT_SECONDARY, "#15803D");
        map.put(ThemeColorRole.GRID_LINE, "#BBF7D0");
        map.put(ThemeColorRole.BOX_BORDER, "#14532D");
        map.put(ThemeColorRole.DIAGONAL_TINT, "#DCFCE7");
        map.put(ThemeColorRole.CELL_BACKGROUND, "#FFFFFF");
        map.put(ThemeColorRole.CELL_SELECTED, "#86EFAC");
        map.put(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#ECFDF5");
        map.put(ThemeColorRole.CELL_SAME_DIGIT, "#BBF7D0");
        map.put(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#FEF08A");
        map.put(ThemeColorRole.FIXED_NUMBER, "#14532D");
        map.put(ThemeColorRole.USER_NUMBER, "#16A34A");
        map.put(ThemeColorRole.NOTE_TEXT, "#166534");
        map.put(ThemeColorRole.ERROR_TEXT, "#DC2626");
        map.put(ThemeColorRole.ERROR_BACKGROUND, "#FEE2E2");
        map.put(ThemeColorRole.ACCENT, "#16A34A");
        return new ThemePalette("Forest", DEFAULT_FONT, map);
    }
}
