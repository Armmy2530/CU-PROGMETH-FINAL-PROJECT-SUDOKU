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
import javafx.scene.shape.Rectangle;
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

    /**
     * Builds the 4-point dashed firework sparkle burst shown in Figma completion and Finish frames.
     *
     * @param size  width and height of the burst in pixels
     * @param color primary stroke color
     * @return sparkle burst node
     */
    public static Node createSparkleBurst(double size, Color color) {
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);

        double center = size / 2.0;
        double inner = size * 0.16;
        double outer = size * 0.44;
        double stroke = Math.max(1.8, size * 0.045);

        Line top = new Line(center, center - inner, center, center - outer);
        Line bottom = new Line(center, center + inner, center, center + outer);
        Line left = new Line(center - inner, center, center - outer, center);
        Line right = new Line(center + inner, center, center + outer, center);
        for (Line line : new Line[] {top, bottom, left, right}) {
            line.setStroke(color);
            line.setStrokeWidth(stroke);
            pane.getChildren().add(line);
        }

        double dotOffset = size * 0.25;
        double dotRadius = Math.max(1.6, size * 0.036);
        double[][] dots = {
            {center - dotOffset, center - dotOffset},
            {center + dotOffset, center - dotOffset},
            {center - dotOffset, center + dotOffset},
            {center + dotOffset, center + dotOffset}
        };
        for (double[] pt : dots) {
            Circle dot = new Circle(pt[0], pt[1], dotRadius, color);
            pane.getChildren().add(dot);
        }
        return pane;
    }

    /**
     * Builds the crying salad bowl icon shown on the Figma {@code CP Play - Lose} frame.
     *
     * @param size width and height in pixels
     * @return crying salad bowl node
     */
    public static Node createCryingSaladBowl(double size) {
        return UiStyles.optionalImage("crying-salad", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorCryingSalad(size));
    }

    /**
     * Builds the celebratory VS Code {@code print("CONGRATS!")} laptop shown on
     * {@code CP Play - finish}.
     *
     * @param width  laptop width
     * @param height laptop height
     * @return laptop visual node
     */
    public static Node createLaptopCongrats(double width, double height) {
        return UiStyles.optionalImage("laptop-congrats", width, height)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorLaptopCongrats(width, height));
    }

    /**
     * Builds the thumbs-up CP mascot sticker shown on {@code CP Play - complete}.
     *
     * @param size badge diameter
     * @return mascot sticker node
     */
    public static Node createProfessorThumbsUp(double size) {
        return UiStyles.optionalImage("prof-thumbsup", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorProfessorSticker(size, "\uD83D\uDC4D", "#7E8A6D"));
    }

    /**
     * Builds the waving CP mascot sticker shown on {@code CP Play - Lose}.
     *
     * @param size badge diameter
     * @return mascot sticker node
     */
    public static Node createProfessorWave(double size) {
        return UiStyles.optionalImage("prof-wave", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorProfessorSticker(size, "\uD83D\uDC4B", "#D89A6C"));
    }

    /**
     * Builds a sliced cherry tomato ornament shown on the Figma {@code CP Play - finish} header.
     *
     * @param size icon diameter
     * @return tomato icon node
     */
    public static Node createTomatoAccent(double size) {
        return UiStyles.optionalImage("tomato", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> {
                double r = size / 2.0;
                Pane pane = new Pane();
                pane.setPrefSize(size, size);
                pane.setMouseTransparent(true);
                Circle outer = new Circle(r, r, r * 0.90, Color.web("#D95338"));
                outer.setStroke(Color.web("#4A3728"));
                outer.setStrokeWidth(2.2);
                Circle inner = new Circle(r, r, r * 0.68, Color.web("#F08C6E"));
                pane.getChildren().addAll(outer, inner);
                for (int i = 0; i < 6; i++) {
                    double angle = Math.toRadians(i * 60.0);
                    Circle seed = new Circle(
                        r + Math.cos(angle) * r * 0.36,
                        r + Math.sin(angle) * r * 0.36,
                        Math.max(1.8, size * 0.045),
                        Color.web("#F5E2B8"));
                    pane.getChildren().add(seed);
                }
                return pane;
            });
    }

    private static Node buildVectorCryingSalad(double size) {
        StackPane stack = new StackPane();
        stack.setPrefSize(size, size);
        stack.setMouseTransparent(true);
        Node bowl = buildVectorSaladBowl(size, false);
        Pane tears = new Pane();
        tears.setPrefSize(size, size);
        double s = size / 100.0;
        Circle tearLeft = new Circle(38 * s, 68 * s, 4.2 * s, Color.web("#66B3E8"));
        Circle tearRight = new Circle(62 * s, 68 * s, 4.2 * s, Color.web("#66B3E8"));
        Arc frown = new Arc(50 * s, 72 * s, 8 * s, 5 * s, 20, 140);
        frown.setType(ArcType.OPEN);
        frown.setFill(Color.TRANSPARENT);
        frown.setStroke(Color.web("#4A3728"));
        frown.setStrokeWidth(2.2 * s);
        tears.getChildren().addAll(tearLeft, tearRight, frown);
        stack.getChildren().addAll(bowl, tears);
        return stack;
    }

    private static Node buildVectorLaptopCongrats(double width, double height) {
        Pane pane = new Pane();
        pane.setPrefSize(width, height);
        pane.setMinSize(width, height);
        pane.setMaxSize(width, height);
        pane.setMouseTransparent(true);

        double screenW = width * 0.86;
        double screenH = height * 0.72;
        double screenX = (width - screenW) / 2.0;

        Rectangle bezel = new Rectangle(screenX, 0, screenW, screenH);
        bezel.setArcWidth(18);
        bezel.setArcHeight(18);
        bezel.setFill(Color.web("#D9BF90"));
        bezel.setStroke(Color.web("#4A3728"));
        bezel.setStrokeWidth(3.0);

        Rectangle display = new Rectangle(screenX + 12, 12, screenW - 24, screenH - 24);
        display.setArcWidth(10);
        display.setArcHeight(10);
        display.setFill(Color.web("#1E222B"));

        Label codeLine = new Label("print(\"CONGRATS!\")");
        codeLine.setLayoutX(screenX + 26);
        codeLine.setLayoutY(36);
        codeLine.setStyle("-fx-font-family: 'Monospace'; -fx-font-size: 16px;"
            + " -fx-text-fill: #E6D8B8;");

        Label outputLine = new Label("CONGRATS!");
        outputLine.setLayoutX(screenX + 28);
        outputLine.setLayoutY(screenH * 0.52);
        outputLine.setStyle("-fx-font-family: 'Monospace'; -fx-font-size: 28px;"
            + " -fx-font-weight: bold; -fx-text-fill: #98D670;");

        Rectangle base = new Rectangle(0, screenH + 4, width, height - screenH - 8);
        base.setArcWidth(14);
        base.setArcHeight(14);
        base.setFill(Color.web("#E6CE9E"));
        base.setStroke(Color.web("#4A3728"));
        base.setStrokeWidth(3.0);

        pane.getChildren().addAll(bezel, display, codeLine, outputLine, base);
        pane.setRotate(7.0);
        return pane;
    }

    private static Node buildVectorProfessorSticker(double size, String gesture, String ringHex) {
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);

        double s = size / 140.0;
        Circle badge = new Circle(70 * s, 70 * s, 62 * s, Color.web("#FFF8EE"));
        badge.setStroke(Color.web(ringHex));
        badge.setStrokeWidth(4.0 * s);

        Circle face = new Circle(70 * s, 68 * s, 36 * s, Color.web("#F3D0B2"));
        face.setStroke(Color.web("#4A3728"));
        face.setStrokeWidth(2.4 * s);

        // Friendly round glasses
        Circle lensL = new Circle(56 * s, 64 * s, 11 * s, Color.TRANSPARENT);
        Circle lensR = new Circle(84 * s, 64 * s, 11 * s, Color.TRANSPARENT);
        Line bridge = new Line(67 * s, 64 * s, 73 * s, 64 * s);
        for (javafx.scene.shape.Shape shape : new javafx.scene.shape.Shape[] {lensL, lensR, bridge}) {
            shape.setStroke(Color.web("#4A3728"));
            shape.setStrokeWidth(2.4 * s);
        }

        // Big smile
        Arc smile = new Arc(70 * s, 77 * s, 14 * s, 10 * s, 195, 150);
        smile.setType(ArcType.CHORD);
        smile.setFill(Color.WHITE);
        smile.setStroke(Color.web("#4A3728"));
        smile.setStrokeWidth(2.0 * s);

        Label hand = new Label(gesture);
        hand.setLayoutX(88 * s);
        hand.setLayoutY(86 * s);
        hand.setStyle("-fx-font-size: " + Math.round(32 * s) + "px;");

        pane.getChildren().addAll(badge, face, lensL, lensR, bridge, smile, hand);
        return pane;
    }
}
