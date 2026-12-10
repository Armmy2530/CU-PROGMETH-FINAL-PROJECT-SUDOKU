/*
 * Reusable CP Chula vector fallback artwork that automatically prefers exported PNGs when present.
 */
package gui.component;

import gui.theme.UiStyles;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Provides Figma-aligned artwork nodes (salad bowl emblem, sun/moon icons, lettuce badges)
 * using bundled PNGs from {@code /images/ui/} when present and clean vector fallbacks otherwise.
 */
public final class CpArtwork {

    private CpArtwork() {
    }

    /**
     * Builds the top-left salad bowl "Theme Mode" badge shown in Figma Home and CP-Home frames.
     *
     * @param size target width/height in pixels
     * @return visual node representing the salad bowl badge
     */
    public static Node createSaladBowlIcon(double size) {
        return UiStyles.optionalImage("salad-bowl", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorSaladBowl(size, false));
    }

    /**
     * Builds the large CP Salad hero emblem shown on the Figma {@code CP - Home} screen.
     *
     * @param width  emblem width
     * @param height emblem height
     * @return visual node for the CP Salad hero emblem
     */
    public static Node createCpHeroEmblem(double width, double height) {
        return UiStyles.optionalImage("cp-hero-logo", width, height)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorCpHero(width, height));
    }

    /**
     * Builds a clean lettuce leaf icon for the Normal Home {@code CP [lettuce]} title.
     *
     * @param size icon width/height
     * @return visual node representing a lettuce leaf
     */
    public static Node createLettuceAccent(double size) {
        return UiStyles.optionalImage("lettuce-accent", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> UiStyles.image("lettuce-1", size, size));
    }

    /**
     * Builds a minimalist sun icon for the Light theme row.
     *
     * @param strokeColor stroke color
     * @return sun icon node
     */
    public static Node createSunIcon(Color strokeColor) {
        Pane pane = new Pane();
        pane.setPrefSize(26, 26);
        pane.setMinSize(26, 26);
        pane.setMaxSize(26, 26);
        pane.setMouseTransparent(true);

        Circle core = new Circle(13, 13, 5.5);
        core.setFill(Color.TRANSPARENT);
        core.setStroke(strokeColor);
        core.setStrokeWidth(1.8);
        pane.getChildren().add(core);

        for (int index = 0; index < 8; index++) {
            double angle = Math.toRadians(index * 45.0);
            double x1 = 13 + Math.cos(angle) * 8.2;
            double y1 = 13 + Math.sin(angle) * 8.2;
            double x2 = 13 + Math.cos(angle) * 11.4;
            double y2 = 13 + Math.sin(angle) * 11.4;
            Line ray = new Line(x1, y1, x2, y2);
            ray.setStroke(strokeColor);
            ray.setStrokeWidth(1.7);
            pane.getChildren().add(ray);
        }
        return pane;
    }

    /**
     * Builds a minimalist crescent moon icon for the Dark theme row.
     *
     * @param strokeColor stroke color
     * @return moon icon node
     */
    public static Node createMoonIcon(Color strokeColor) {
        SVGPath moon = new SVGPath();
        moon.setContent("M19 14.5A7.5 7.5 0 0 1 9.5 5a7.5 7.5 0 1 0 9.5 9.5z");
        moon.setFill(Color.TRANSPARENT);
        moon.setStroke(strokeColor);
        moon.setStrokeWidth(1.8);
        moon.setMouseTransparent(true);
        StackPane wrapper = new StackPane(moon);
        wrapper.setPrefSize(26, 26);
        wrapper.setMinSize(26, 26);
        wrapper.setMaxSize(26, 26);
        wrapper.setMouseTransparent(true);
        return wrapper;
    }

    private static Node buildVectorSaladBowl(double size, boolean showLabel) {
        double scale = size / 88.0;
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);

        // Lettuce leaves peeking out of the bowl
        Circle leafLeft = new Circle(28 * scale, 33 * scale, 16 * scale, Color.web("#8DBB5B"));
        Circle leafCenter = new Circle(44 * scale, 26 * scale, 18 * scale, Color.web("#9ECC67"));
        Circle leafRight = new Circle(60 * scale, 34 * scale, 15 * scale, Color.web("#7EAA4E"));
        for (Circle leaf : new Circle[] {leafLeft, leafCenter, leafRight}) {
            leaf.setStroke(Color.web("#4A3728"));
            leaf.setStrokeWidth(1.6 * scale);
        }

        // Cherry tomatoes
        Circle tomatoLeft = new Circle(32 * scale, 28 * scale, 7.5 * scale, Color.web("#D95338"));
        Circle tomatoRight = new Circle(56 * scale, 30 * scale, 7.0 * scale, Color.web("#E16549"));
        tomatoLeft.setStroke(Color.web("#4A3728"));
        tomatoLeft.setStrokeWidth(1.4 * scale);
        tomatoRight.setStroke(Color.web("#4A3728"));
        tomatoRight.setStrokeWidth(1.4 * scale);

        // Wooden salad bowl arc
        Arc bowl = new Arc(44 * scale, 43 * scale, 34 * scale, 30 * scale, 180, 180);
        bowl.setType(ArcType.CHORD);
        bowl.setFill(Color.web("#D8B88C"));
        bowl.setStroke(Color.web("#4A3728"));
        bowl.setStrokeWidth(2.0 * scale);

        // Rim ellipse
        Ellipse rim = new Ellipse(44 * scale, 43 * scale, 34 * scale, 6 * scale);
        rim.setFill(Color.web("#E8CFA9"));
        rim.setStroke(Color.web("#4A3728"));
        rim.setStrokeWidth(1.8 * scale);

        pane.getChildren().addAll(leafLeft, leafCenter, leafRight, tomatoLeft, tomatoRight, bowl, rim);

        if (showLabel) {
            Label tag = new Label("Theme Mode");
            tag.setFont(Font.font("Manrope", FontWeight.BOLD, Math.max(8, 10 * scale)));
            tag.setTextFill(Color.web("#4A3728"));
            tag.setLayoutX(12 * scale);
            tag.setLayoutY(52 * scale);
            pane.getChildren().add(tag);
        }
        return pane;
    }

    private static Node buildVectorCpHero(double width, double height) {
        StackPane root = new StackPane();
        root.setPrefSize(width, height);
        root.setMinSize(width, height);
        root.setMaxSize(width, height);
        root.setAlignment(Pos.CENTER);
        root.setMouseTransparent(true);

        Pane artwork = new Pane();
        artwork.setPrefSize(width, height);
        double sx = width / 460.0;
        double sy = height / 340.0;

        // Lush layered lettuce crown
        double[][] leaves = {
            {120, 155, 72}, {175, 108, 76}, {235, 88, 82},
            {298, 108, 74}, {348, 155, 70}, {232, 150, 96}
        };
        for (int i = 0; i < leaves.length; i++) {
            Circle c = new Circle(leaves[i][0] * sx, leaves[i][1] * sy, leaves[i][2] * sx);
            c.setFill(i % 2 == 0 ? Color.web("#98C95B") : Color.web("#AEDB72"));
            c.setStroke(Color.web("#4A3728"));
            c.setStrokeWidth(3.0 * sx);
            artwork.getChildren().add(c);
        }

        // White porcelain CP salad bowl
        Arc bowl = new Arc(230 * sx, 222 * sy, 186 * sx, 104 * sy, 180, 180);
        bowl.setType(ArcType.CHORD);
        bowl.setFill(Color.web("#FFFFFF"));
        bowl.setStroke(Color.web("#4A3728"));
        bowl.setStrokeWidth(4.0 * sx);
        artwork.getChildren().add(bowl);

        // Bold "CP" lettering resting inside the lettuce crown
        Label cpText = new Label("CP");
        cpText.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: " + Math.round(138 * sx)
            + "px; -fx-font-weight: bold; -fx-text-fill: #4A3728;"
            + " -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.95), 8, 0.7, 0, 0);");
        cpText.setTranslateY(-24 * sy);

        root.getChildren().addAll(artwork, cpText);
        return root;
    }
}
