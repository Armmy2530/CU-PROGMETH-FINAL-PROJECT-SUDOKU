/*
 * Shared Figma palette definitions, bundled fonts, and artwork loaders.
 */
package gui.theme;

import java.net.URL;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javafx.geometry.Dimension2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.transform.Transform;
import javafx.stage.Screen;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;
import logic.theme.ThemePreset;

/**
 * Shared Figma palette, bundled fonts, and artwork helpers for the JavaFX UI.
 */
public final class UiStyles {

    /** Logical design canvas width matching the Figma 1440x1024 frames. */
    public static final double DESIGN_WIDTH = 1440.0;
    /** Logical design canvas height matching the Figma 1440x1024 frames. */
    public static final double DESIGN_HEIGHT = 1024.0;
    /** Default custom accent color matching Figma Terracotta. */
    public static final String DEFAULT_CUSTOM_THEME_HEX = "#AC7759";
    /** Default custom background color matching Figma Warm Cream. */
    public static final String DEFAULT_CUSTOM_BACKGROUND_HEX = "#F5F0E7";
    /** Default custom 9x9 board color matching Figma Light Warm Cream. */
    public static final String DEFAULT_CUSTOM_BOARD_HEX = "#F5F0E7";

    /** Display serif font family used for screen headers and titles. */
    public static final String HEADER_FONT = "Cormorant Garamond";

    private static final double LUMINANCE_DARK_THRESHOLD = 0.42;
    private static final Map<String, Image> IMAGE_CACHE = new ConcurrentHashMap<>();
    private static boolean fontsLoaded;

    private UiStyles() {
    }

    /**
     * Loads the bundled Manrope, Inter, and Cormorant Garamond font resources once per JVM session.
     */
    public static void loadFonts() {
        if (!fontsLoaded) {
            String[] fontNames = {
                "Manrope-Regular",
                "Manrope-Bold",
                "Manrope-ExtraBold",
                "Inter-Regular",
                "Inter-Bold",
                "CormorantGaramond-Regular",
                "CormorantGaramond-SemiBold",
                "CormorantGaramond-Bold",
                "CormorantGaramond-Italic"
            };
            for (String name : fontNames) {
                try (var stream = Objects.requireNonNull(
                        UiStyles.class.getResourceAsStream("/fonts/" + name + ".ttf"))) {
                    if (Font.loadFont(stream, 16) == null) {
                        throw new IllegalStateException("Cannot load font " + name);
                    }
                } catch (java.io.IOException ex) {
                    throw new IllegalStateException("Cannot read font " + name, ex);
                }
            }
            fontsLoaded = true;
        }
    }

    /**
     * Loads a required bundled UI PNG image from {@code /images/ui/}.
     *
     * @param name   base filename without the {@code .png} extension
     * @param width  desired fit width in pixels
     * @param height desired fit height in pixels
     * @return configured mouse-transparent {@link ImageView}
     */
    public static ImageView image(String name, double width, double height) {
        Image image = IMAGE_CACHE.computeIfAbsent(name, key -> new Image(Objects.requireNonNull(
            UiStyles.class.getResource("/images/ui/" + key + ".png"), key).toExternalForm()));
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setMouseTransparent(true);
        return view;
    }

    /**
     * Loads an optional bundled UI PNG image from {@code /images/ui/} when present.
     *
     * @param name   base filename without the {@code .png} extension
     * @param width  desired fit width in pixels
     * @param height desired fit height in pixels
     * @return {@link Optional} containing the configured {@link ImageView}, or empty if absent
     */
    public static Optional<ImageView> optionalImage(String name, double width, double height) {
        Image cached = IMAGE_CACHE.get(name);
        if (cached == null) {
            URL resource = UiStyles.class.getResource("/images/ui/" + name + ".png");
            if (resource == null) {
                return Optional.empty();
            }
            cached = IMAGE_CACHE.computeIfAbsent(name, key -> new Image(resource.toExternalForm()));
        }
        ImageView view = new ImageView(cached);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.setMouseTransparent(true);
        return Optional.of(view);
    }

    /**
     * Applies a centered CSS-{@code cover} crop of {@code source} onto {@code target} so full-bleed
     * background photos fill {@code targetWidth x targetHeight} cleanly at any window aspect ratio
     * without stretching or letterbox margins.
     *
     * @param target       destination {@link ImageView}
     * @param source       source {@link Image} (ignored if null)
     * @param targetWidth  live viewport width in CSS pixels
     * @param targetHeight live viewport height in CSS pixels
     */
    public static void applyCoverViewport(
            ImageView target,
            Image source,
            double targetWidth,
            double targetHeight) {
        if ((target == null) || (source == null) || (targetWidth <= 0.0) || (targetHeight <= 0.0)) {
            return;
        }
        if (target.getImage() != source) {
            target.setImage(source);
        }
        double imageWidth = source.getWidth();
        double imageHeight = source.getHeight();
        if ((imageWidth > 0.0) && (imageHeight > 0.0)) {
            double coverScale = Math.max(targetWidth / imageWidth, targetHeight / imageHeight);
            double cropWidth = targetWidth / coverScale;
            double cropHeight = targetHeight / coverScale;
            target.setViewport(new Rectangle2D(
                (imageWidth - cropWidth) / 2.0,
                (imageHeight - cropHeight) / 2.0,
                cropWidth,
                cropHeight
            ));
        }
        target.setFitWidth(targetWidth);
        target.setFitHeight(targetHeight);
        target.setPreserveRatio(false);
    }

    /**
     * Captures a half-resolution ({@code 0.5x}) snapshot of {@code source} for cheap, single-pass
     * cached modal background blur without re-blurring live nodes every animation frame.
     *
     * @param source       node to capture
     * @param designWidth  logical width of {@code source}
     * @param designHeight logical height of {@code source}
     * @return half-resolution {@link WritableImage}
     */
    public static WritableImage captureHalfResSnapshot(
            Node source,
            double designWidth,
            double designHeight) {
        double scaledW = designWidth * 0.5;
        double scaledH = designHeight * 0.5;
        SnapshotParameters params = new SnapshotParameters();
        params.setTransform(Transform.scale(0.5, 0.5));
        params.setViewport(new Rectangle2D(0, 0, scaledW, scaledH));
        int width = Math.max(1, (int) Math.round(scaledW));
        int height = Math.max(1, (int) Math.round(scaledH));
        return source.snapshot(params, new WritableImage(width, height));
    }

    /**
     * Computes an initial JavaFX {@link javafx.scene.Scene} size matching the exact
     * {@code 1440x1024} design aspect ratio scaled to fit 100% cleanly inside the primary screen's
     * visual bounds without letterbox/pillarbox margins or bottom overflow.
     *
     * @return fitted scene width and height in CSS pixels
     */
    public static Dimension2D computeFittedContentSize() {
        double scale = 0.80;
        try {
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            if ((bounds != null) && (bounds.getWidth() > 0) && (bounds.getHeight() > 0)) {
                double maxW = Math.max(640.0, bounds.getWidth() - 48.0);
                double maxH = Math.max(480.0, bounds.getHeight() - 72.0);
                scale = Math.min(1.0, Math.min(maxW / DESIGN_WIDTH, maxH / DESIGN_HEIGHT));
                scale = Math.max(0.55, scale);
            }
        } catch (RuntimeException ignored) {
            // Fall back to default 0.80 scale in headless test runs.
        }
        return new Dimension2D(
            Math.round(DESIGN_WIDTH * scale),
            Math.round(DESIGN_HEIGHT * scale)
        );
    }

    /**
     * Returns the default warm earth-tone palette for {@link UiTheme#NORMAL} or {@link UiTheme#CP}.
     *
     * @param theme target visual artwork family
     * @return Figma-aligned earth-tone {@link ThemePalette}
     */
    public static ThemePalette palette(UiTheme theme) {
        loadFonts();
        return ThemePreset.LIGHT.toPalette().withName(theme == UiTheme.CP ? "CP" : "Normal")
            .withFontFamily("Manrope")
            .withColor(ThemeColorRole.BACKGROUND, "#F5F0E7")
            .withColor(ThemeColorRole.SURFACE, "#F5F0E7")
            .withColor(ThemeColorRole.TEXT_PRIMARY, "#49372B")
            .withColor(ThemeColorRole.TEXT_SECONDARY, "#72785D")
            .withColor(ThemeColorRole.GRID_LINE, "#A49B91")
            .withColor(ThemeColorRole.BOX_BORDER, "#49372B")
            .withColor(ThemeColorRole.CELL_BACKGROUND, "#F5F0E7")
            .withColor(ThemeColorRole.FIXED_NUMBER, "#49372B")
            .withColor(ThemeColorRole.USER_NUMBER, "#72785D")
            .withColor(ThemeColorRole.NOTE_TEXT, "#72785D")
            .withColor(ThemeColorRole.CELL_SELECTED, "#D8C5AB")
            .withColor(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#E9E1D5")
            .withColor(ThemeColorRole.CELL_SAME_DIGIT, "#DDDCCB")
            .withColor(ThemeColorRole.DIAGONAL_TINT, "#EDEBDD")
            .withColor(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#E5E6C7")
            .withColor(ThemeColorRole.ERROR_TEXT, "#B44038")
            .withColor(ThemeColorRole.ERROR_BACKGROUND, "#F2D9D0")
            .withColor(ThemeColorRole.ACCENT, "#AC7759");
    }

    /**
     * Returns the warm cacao-charcoal Dark palette matching the Figma earth-tone brand identity.
     *
     * @return dark-mode {@link ThemePalette}
     */
    public static ThemePalette darkPalette() {
        loadFonts();
        return ThemePreset.DARK.toPalette().withName("Dark")
            .withFontFamily("Manrope")
            .withColor(ThemeColorRole.BACKGROUND, "#231C17")
            .withColor(ThemeColorRole.SURFACE, "#2F2620")
            .withColor(ThemeColorRole.TEXT_PRIMARY, "#F5F0E7")
            .withColor(ThemeColorRole.TEXT_SECONDARY, "#C9B99F")
            .withColor(ThemeColorRole.GRID_LINE, "#635449")
            .withColor(ThemeColorRole.BOX_BORDER, "#D8C8AB")
            .withColor(ThemeColorRole.CELL_BACKGROUND, "#2B231D")
            .withColor(ThemeColorRole.FIXED_NUMBER, "#F5F0E7")
            .withColor(ThemeColorRole.USER_NUMBER, "#B9C9A2")
            .withColor(ThemeColorRole.NOTE_TEXT, "#C9B99F")
            .withColor(ThemeColorRole.CELL_SELECTED, "#5B4737")
            .withColor(ThemeColorRole.CELL_PEER_HIGHLIGHT, "#3A3028")
            .withColor(ThemeColorRole.CELL_SAME_DIGIT, "#4A4E3B")
            .withColor(ThemeColorRole.DIAGONAL_TINT, "#342C24")
            .withColor(ThemeColorRole.CELL_HINT_HIGHLIGHT, "#505436")
            .withColor(ThemeColorRole.ERROR_TEXT, "#F4978E")
            .withColor(ThemeColorRole.ERROR_BACKGROUND, "#522826")
            .withColor(ThemeColorRole.ACCENT, "#D4956E");
    }

    /**
     * Derives a complete, accessible {@link ThemePalette} from the three Figma Custom theme picks:
     * accent theme color, window background color, and 9x9 board cell color.
     *
     * @param themeHex      primary accent color hex ({@code #RRGGBB})
     * @param backgroundHex window background color hex ({@code #RRGGBB})
     * @param boardHex      9x9 board cell background color hex ({@code #RRGGBB})
     * @return derived custom {@link ThemePalette}
     */
    public static ThemePalette customPalette(String themeHex, String backgroundHex, String boardHex) {
        loadFonts();
        Color accent = Color.web(ThemePalette.normalizeHexColor(themeHex));
        Color bg = Color.web(ThemePalette.normalizeHexColor(backgroundHex));
        Color cell = Color.web(ThemePalette.normalizeHexColor(boardHex));
        boolean darkBg = isDarkColor(bg);
        boolean darkCell = isDarkColor(cell);

        Color surface = darkBg
            ? bg.interpolate(accent, 0.22).interpolate(Color.WHITE, 0.08)
            : bg.interpolate(accent, 0.20);
        Color primaryText = darkBg ? Color.web("#F5F0E7") : Color.web("#49372B");
        Color secondaryText = darkBg ? Color.web("#D4C6B2") : Color.web("#6B5B4D");
        Color fixedText = darkCell ? Color.web("#F5F0E7") : Color.web("#49372B");
        Color userText = darkCell ? accent.interpolate(Color.WHITE, 0.35) : accent.interpolate(Color.BLACK, 0.20);
        Color noteText = darkCell ? Color.web("#D4C6B2") : Color.web("#6D6659");
        Color gridLine = darkCell ? cell.interpolate(Color.WHITE, 0.25) : cell.interpolate(Color.BLACK, 0.25);
        Color boxBorder = darkCell ? Color.web("#E3D5BE") : Color.web("#49372B");
        Color selected = cell.interpolate(accent, 0.28);
        Color peer = cell.interpolate(accent, 0.12);
        Color sameDigit = cell.interpolate(accent, 0.20);
        Color diagonal = darkCell ? cell.interpolate(Color.WHITE, 0.09) : cell.interpolate(Color.BLACK, 0.06);
        Color hint = darkCell ? Color.web("#505436") : Color.web("#E5E6C7");
        Color errorText = darkCell ? Color.web("#F4978E") : Color.web("#B44038");
        Color errorBg = darkCell ? Color.web("#522826") : Color.web("#F2D9D0");

        return ThemePreset.LIGHT.toPalette().withName("Custom")
            .withFontFamily("Manrope")
            .withColor(ThemeColorRole.BACKGROUND, toHex(bg))
            .withColor(ThemeColorRole.SURFACE, toHex(surface))
            .withColor(ThemeColorRole.TEXT_PRIMARY, toHex(primaryText))
            .withColor(ThemeColorRole.TEXT_SECONDARY, toHex(secondaryText))
            .withColor(ThemeColorRole.GRID_LINE, toHex(gridLine))
            .withColor(ThemeColorRole.BOX_BORDER, toHex(boxBorder))
            .withColor(ThemeColorRole.CELL_BACKGROUND, toHex(cell))
            .withColor(ThemeColorRole.FIXED_NUMBER, toHex(fixedText))
            .withColor(ThemeColorRole.USER_NUMBER, toHex(userText))
            .withColor(ThemeColorRole.NOTE_TEXT, toHex(noteText))
            .withColor(ThemeColorRole.CELL_SELECTED, toHex(selected))
            .withColor(ThemeColorRole.CELL_PEER_HIGHLIGHT, toHex(peer))
            .withColor(ThemeColorRole.CELL_SAME_DIGIT, toHex(sameDigit))
            .withColor(ThemeColorRole.DIAGONAL_TINT, toHex(diagonal))
            .withColor(ThemeColorRole.CELL_HINT_HIGHLIGHT, toHex(hint))
            .withColor(ThemeColorRole.ERROR_TEXT, toHex(errorText))
            .withColor(ThemeColorRole.ERROR_BACKGROUND, toHex(errorBg))
            .withColor(ThemeColorRole.ACCENT, toHex(accent));
    }

    /**
     * Resolves the {@link ThemePalette} for the requested {@link ThemeModeOption}.
     *
     * @param mode          selected theme mode
     * @param customTheme   custom accent hex used when {@code mode == CUSTOM}
     * @param customBg      custom background hex used when {@code mode == CUSTOM}
     * @param customBoard   custom board hex used when {@code mode == CUSTOM}
     * @return resolved {@link ThemePalette}
     */
    public static ThemePalette paletteFor(
            ThemeModeOption mode,
            String customTheme,
            String customBg,
            String customBoard) {
        Objects.requireNonNull(mode, "mode must not be null");
        return switch (mode) {
            case LIGHT -> palette(UiTheme.NORMAL);
            case DARK -> darkPalette();
            case CP_CHULA -> palette(UiTheme.CP);
            case CUSTOM -> customPalette(customTheme, customBg, customBoard);
        };
    }

    /**
     * Returns the outer header divider color derived from the outer page background in Custom mode
     * (and {@link ThemeColorRole#BOX_BORDER} in preset modes) so board color picks never obscure
     * outer screen borders.
     *
     * @param palette active theme palette
     * @return hex color string for outer horizontal dividers
     */
    public static String outerDividerColor(ThemePalette palette) {
        Objects.requireNonNull(palette, "palette must not be null");
        if ("Custom".equals(palette.getName())) {
            Color bg = Color.web(palette.getColor(ThemeColorRole.BACKGROUND));
            return isDarkColor(bg) ? "#D8C8AB" : "#49372B";
        }
        return palette.getColor(ThemeColorRole.BOX_BORDER);
    }

    /**
     * Returns the outer card/control border color derived from the outer background and accent in
     * Custom mode (and {@link ThemeColorRole#GRID_LINE} in preset modes).
     *
     * @param palette active theme palette
     * @return hex color string for outer borders
     */
    public static String outerBorderColor(ThemePalette palette) {
        Objects.requireNonNull(palette, "palette must not be null");
        if ("Custom".equals(palette.getName())) {
            Color bg = Color.web(palette.getColor(ThemeColorRole.BACKGROUND));
            Color accent = Color.web(palette.getColor(ThemeColorRole.ACCENT));
            return toHex(isDarkColor(bg)
                ? bg.interpolate(Color.WHITE, 0.26)
                : bg.interpolate(accent, 0.42));
        }
        return palette.getColor(ThemeColorRole.GRID_LINE);
    }

    /**
     * Returns the outer chip/button surface fill derived from the outer background and accent in
     * Custom mode (and {@link ThemeColorRole#CELL_PEER_HIGHLIGHT} in preset modes), isolating
     * outer controls from 9x9 board color changes.
     *
     * @param palette active theme palette
     * @return hex color string for outer pills and icon buttons
     */
    public static String outerControlFill(ThemePalette palette) {
        Objects.requireNonNull(palette, "palette must not be null");
        if ("Custom".equals(palette.getName())) {
            Color bg = Color.web(palette.getColor(ThemeColorRole.BACKGROUND));
            Color accent = Color.web(palette.getColor(ThemeColorRole.ACCENT));
            return toHex(isDarkColor(bg)
                ? bg.interpolate(accent, 0.24)
                : bg.interpolate(accent, 0.16));
        }
        return palette.getColor(ThemeColorRole.CELL_PEER_HIGHLIGHT);
    }

    /**
     * Returns the circular number-pad and active-option fill derived from the outer background and
     * accent in Custom mode (and {@link ThemeColorRole#CELL_SELECTED} in preset modes), keeping
     * outer digits high-contrast regardless of 9x9 board color.
     *
     * @param palette active theme palette
     * @return hex color string for circular digit buttons and active rows
     */
    public static String outerNumberPadFill(ThemePalette palette) {
        Objects.requireNonNull(palette, "palette must not be null");
        if ("Custom".equals(palette.getName())) {
            Color bg = Color.web(palette.getColor(ThemeColorRole.BACKGROUND));
            Color accent = Color.web(palette.getColor(ThemeColorRole.ACCENT));
            return toHex(isDarkColor(bg)
                ? bg.interpolate(accent, 0.34)
                : bg.interpolate(accent, 0.28));
        }
        return palette.getColor(ThemeColorRole.CELL_SELECTED);
    }

    /**
     * Formats a JavaFX {@link Color} as an uppercase {@code #RRGGBB} string.
     *
     * @param color JavaFX color
     * @return uppercase {@code #RRGGBB} hex string
     */
    public static String toHex(Color color) {
        Objects.requireNonNull(color, "color must not be null");
        int red = (int) Math.round(color.getRed() * 255.0);
        int green = (int) Math.round(color.getGreen() * 255.0);
        int blue = (int) Math.round(color.getBlue() * 255.0);
        return String.format(Locale.ROOT, "#%02X%02X%02X", red, green, blue);
    }

    /**
     * Returns whether a {@code #RRGGBB} hex color is perceptually dark.
     *
     * @param hexColor hex color string
     * @return {@code true} if relative luminance is below the dark threshold
     */
    public static boolean isDarkHex(String hexColor) {
        return isDarkColor(Color.web(ThemePalette.normalizeHexColor(hexColor)));
    }

    /**
     * Returns whether a JavaFX {@link Color} is perceptually dark.
     *
     * @param color JavaFX color
     * @return {@code true} if relative luminance is below the dark threshold
     */
    public static boolean isDarkColor(Color color) {
        double luminance = (0.2126 * color.getRed())
            + (0.7152 * color.getGreen())
            + (0.0722 * color.getBlue());
        return luminance < LUMINANCE_DARK_THRESHOLD;
    }
}
