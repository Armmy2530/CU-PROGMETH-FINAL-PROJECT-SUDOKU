package gui.theme;

import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Font;
import logic.theme.ThemeColorRole;
import logic.theme.ThemePalette;
import logic.theme.ThemePreset;

/** Shared Figma palette, bundled fonts, and artwork. */
public final class UiStyles {
    private static boolean fontsLoaded;
    private UiStyles() { }
    public static void loadFonts() {
        if (!fontsLoaded) {
            for (String name : new String[] {"Manrope-Regular", "Manrope-Bold", "Manrope-ExtraBold", "Inter-Regular", "Inter-Bold"}) {
                try (var stream = Objects.requireNonNull(UiStyles.class.getResourceAsStream(
                        "/fonts/" + name + ".ttf"))) {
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
    public static ImageView image(String name, double width, double height) {
        Image image = new Image(Objects.requireNonNull(UiStyles.class.getResource(
            "/images/ui/" + name + ".png"), name).toExternalForm());
        ImageView view = new ImageView(image);
        view.setFitWidth(width); view.setFitHeight(height);
        view.setPreserveRatio(true); view.setMouseTransparent(true);
        return view;
    }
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
}
