/*
 * Pure-Java immutable color palette model without any JavaFX dependency.
 */
package logic.theme;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Immutable UI-agnostic theme definition storing normalized hex color tokens
 * ({@code #RRGGBB}) and font metadata.
 */
public final class ThemePalette {

    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private final String name;
    private final String fontFamily;
    private final Map<ThemeColorRole, String> colors;

    /**
     * Creates an immutable theme palette, validating that every {@link ThemeColorRole}
     * is assigned a valid {@code #RRGGBB} hex string.
     *
     * @param name       theme display name
     * @param fontFamily primary font family name
     * @param colors     complete mapping of every {@link ThemeColorRole} to {@code #RRGGBB}
     * @throws IllegalArgumentException if any field or color token is missing or invalid
     */
    public ThemePalette(String name, String fontFamily, Map<ThemeColorRole, String> colors) {
        if ((name == null) || name.isBlank()) {
            throw new IllegalArgumentException("Theme name must not be blank");
        }
        if ((fontFamily == null) || fontFamily.isBlank()) {
            throw new IllegalArgumentException("Font family must not be blank");
        }
        if (colors == null) {
            throw new IllegalArgumentException("Colors map must not be null");
        }
        EnumMap<ThemeColorRole, String> normalized = new EnumMap<>(ThemeColorRole.class);
        for (ThemeColorRole role : ThemeColorRole.values()) {
            String rawHex = colors.get(role);
            normalized.put(role, normalizeHexColor(rawHex, role));
        }
        this.name = name.trim();
        this.fontFamily = fontFamily.trim();
        this.colors = Collections.unmodifiableMap(normalized);
    }

    /**
     * Validates and uppercases a {@code #RRGGBB} hex color string.
     *
     * @param hexColor hex string to validate
     * @return normalized uppercase {@code #RRGGBB} string
     * @throws IllegalArgumentException if invalid
     */
    public static String normalizeHexColor(String hexColor) {
        if ((hexColor == null) || !HEX_COLOR_PATTERN.matcher(hexColor.trim()).matches()) {
            throw new IllegalArgumentException("Invalid #RRGGBB hex color: " + hexColor);
        }
        return hexColor.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeHexColor(String hexColor, ThemeColorRole role) {
        if (hexColor == null) {
            throw new IllegalArgumentException("Missing color for role " + role);
        }
        return normalizeHexColor(hexColor);
    }

    /**
     * Returns the theme display name.
     *
     * @return palette name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the configured font family name.
     *
     * @return font family
     */
    public String getFontFamily() {
        return fontFamily;
    }

    /**
     * Returns the normalized hex color assigned to {@code role}.
     *
     * @param role target color token
     * @return uppercase {@code #RRGGBB} hex color
     * @throws IllegalArgumentException if {@code role} is null
     */
    public String getColor(ThemeColorRole role) {
        if (role == null) {
            throw new IllegalArgumentException("ThemeColorRole must not be null");
        }
        return colors.get(role);
    }

    /**
     * Returns an unmodifiable view of all color role mappings.
     *
     * @return immutable map of color roles to hex values
     */
    public Map<ThemeColorRole, String> getColors() {
        return colors;
    }

    /**
     * Returns a derived {@code ThemePalette} with one color role updated.
     *
     * @param role     color role to change
     * @param hexColor new {@code #RRGGBB} value
     * @return updated immutable {@code ThemePalette}
     */
    public ThemePalette withColor(ThemeColorRole role, String hexColor) {
        if (role == null) {
            throw new IllegalArgumentException("ThemeColorRole must not be null");
        }
        EnumMap<ThemeColorRole, String> copy = new EnumMap<>(colors);
        copy.put(role, normalizeHexColor(hexColor));
        return new ThemePalette(name, fontFamily, copy);
    }

    /**
     * Returns a derived {@code ThemePalette} with an updated display name.
     *
     * @param newName new theme name
     * @return updated immutable {@code ThemePalette}
     */
    public ThemePalette withName(String newName) {
        return new ThemePalette(newName, fontFamily, colors);
    }

    /**
     * Returns a derived {@code ThemePalette} with an updated font family.
     *
     * @param newFontFamily new font family
     * @return updated immutable {@code ThemePalette}
     */
    public ThemePalette withFontFamily(String newFontFamily) {
        return new ThemePalette(name, newFontFamily, colors);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ThemePalette other)) {
            return false;
        }
        return Objects.equals(name, other.name)
            && Objects.equals(fontFamily, other.fontFamily)
            && Objects.equals(colors, other.colors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, fontFamily, colors);
    }

    @Override
    public String toString() {
        return "ThemePalette[name=" + name + ", font=" + fontFamily + "]";
    }
}
