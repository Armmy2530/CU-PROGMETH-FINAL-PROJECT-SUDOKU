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
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import logic.board.Difficulty;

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
     * Builds the Home-screen Theme Mode salad bowl button with curved {@code Theme Mode} lettering
     * when {@code theme-mode-bowl.png} is bundled, falling back to the plain salad bowl vector.
     *
     * @param width  target fit width in pixels
     * @param height target fit height in pixels
     * @return visual node for the Theme Mode button
     */
    public static Node createThemeModeBowlBadge(double width, double height) {
        return UiStyles.optionalImage("theme-mode-bowl", width, height)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorSaladBowl(Math.min(width, height), true));
    }

    /**
     * Loads the official CP Chula monkey icon for Easy, Medium, or Hard buttons when bundled.
     *
     * @param difficulty target puzzle difficulty
     * @param size       icon width/height in pixels
     * @return icon node, or {@code null} when no icon exists for {@code difficulty}
     */
    public static Node createDifficultyMonkeyIcon(Difficulty difficulty, double size) {
        String assetName = switch (difficulty) {
            case EASY -> "monkey-easy";
            case MEDIUM -> "monkey-medium";
            case HARD -> "monkey-hard";
            case EVIL -> null;
        };
        if (assetName == null) {
            return null;
        }
        return UiStyles.optionalImage(assetName, size, size)
            .<Node>map(view -> view)
            .orElse(null);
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
        cpText.setStyle("-fx-font-family: '" + UiStyles.HEADER_FONT + "'; -fx-font-size: "
            + Math.round(138 * sx)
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
            .orElseGet(() -> buildVectorProfessorSticker(size, ProfessorPose.THUMBS_UP, "#7E8A6D"));
    }

    /**
     * Builds the waving CP professor sticker shown on the left side of {@code CP Play - Lose}.
     *
     * @param size badge diameter
     * @return mascot sticker node
     */
    public static Node createProfessorWave(double size) {
        return UiStyles.optionalImage("prof-wave", size, size)
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorProfessorSticker(size, ProfessorPose.WAVE, "#D89A6C"));
    }

    /**
     * Builds the calm-breathing CP professor sticker shown on the right side of {@code CP Play - Lose}.
     * Prefers {@code prof-lose-right.png}, then {@code prof-wave.png} (matching Figma's dual-avatar
     * Lose frame), and falls back to a clean vector illustration.
     *
     * @param size badge diameter
     * @return mascot sticker node
     */
    public static Node createProfessorCalm(double size) {
        return UiStyles.optionalImage("prof-lose-right", size, size)
            .or(() -> UiStyles.optionalImage("prof-wave", size, size))
            .<Node>map(view -> view)
            .orElseGet(() -> buildVectorProfessorSticker(size, ProfessorPose.CALM_BREATHE, "#8B95B2"));
    }

    /**
     * Builds a playful tossed salad bowl with floating cherry tomato, cucumber, and lettuce pieces
     * popping above the bowl rim, matching Figma's {@code CP Play - complete} and
     * {@code CP Play - finish} animations.
     *
     * @param size visual width/height in pixels
     * @return tossed salad bowl node
     */
    public static Node createTossedSaladBowl(double size) {
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);

        double s = size / 160.0;
        Node bowl = createSaladBowlIcon(size * 0.78);
        bowl.setLayoutX(size * 0.11);
        bowl.setLayoutY(size * 0.28);
        pane.getChildren().add(bowl);

        // Floating tossed lettuce leaf left & right
        Node leafLeft = createFallingLettuceLeaf(28 * s);
        leafLeft.setLayoutX(12 * s);
        leafLeft.setLayoutY(16 * s);
        leafLeft.setRotate(-25);

        Node leafRight = createFallingLettuceLeaf(24 * s);
        leafRight.setLayoutX(114 * s);
        leafRight.setLayoutY(22 * s);
        leafRight.setRotate(30);

        // Floating sliced cherry tomato & cucumber slice
        Node tomato = createTomatoAccent(22 * s);
        tomato.setLayoutX(46 * s);
        tomato.setLayoutY(8 * s);

        Circle cucumber = new Circle(102 * s, 26 * s, 9.5 * s, Color.web("#C7E39C"));
        cucumber.setStroke(Color.web("#4E7334"));
        cucumber.setStrokeWidth(2.0 * s);
        Circle cucumberInner = new Circle(102 * s, 26 * s, 4.5 * s, Color.web("#E8F5CC"));

        pane.getChildren().addAll(leafLeft, leafRight, tomato, cucumber, cucumberInner);
        return pane;
    }

    /**
     * Builds a scalloped green lettuce leaf used for celebratory falling confetti on
     * {@code CP Play - finish}.
     *
     * @param size leaf width/height in pixels
     * @return green lettuce leaf node
     */
    public static Node createFallingLettuceLeaf(double size) {
        Pane pane = new Pane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);

        double s = size / 36.0;
        SVGPath leaf = new SVGPath();
        leaf.setContent("M 18 3 C 23 3 26 7 25 11 C 30 12 32 17 29 22 C 30 27 25 32 20 31 "
            + "C 18 34 14 34 12 30 C 7 31 4 26 6 21 C 3 16 6 10 11 10 C 11 5 14 3 18 3 Z");
        leaf.setFill(Color.web("#9AD05D"));
        leaf.setStroke(Color.web("#4A6332"));
        leaf.setStrokeWidth(1.8);
        leaf.setScaleX(s);
        leaf.setScaleY(s);
        leaf.setLayoutX((size - 36.0) / 2.0);
        leaf.setLayoutY((size - 36.0) / 2.0);

        Line vein = new Line(18 * s, 9 * s, 18 * s, 28 * s);
        vein.setStroke(Color.web("#5B7C3C"));
        vein.setStrokeWidth(1.3 * s);
        vein.setStrokeLineCap(StrokeLineCap.ROUND);

        pane.getChildren().addAll(leaf, vein);
        return pane;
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

    private enum ProfessorPose {
        THUMBS_UP,
        WAVE,
        CALM_BREATHE
    }

    private static Node buildVectorProfessorSticker(double size, ProfessorPose pose, String ringHex) {
        Pane root = new Pane();
        root.setPrefSize(size, size);
        root.setMinSize(size, size);
        root.setMaxSize(size, size);
        root.setMouseTransparent(true);

        double s = size / 140.0;
        Color ink = Color.web("#3D2C20");
        Color skin = Color.web("#F3CFB0");
        Color skinShade = Color.web("#E3B48F");
        Color hair = Color.web("#3A2B24");
        String shirtHex = switch (pose) {
            case THUMBS_UP -> "#5E7358";
            case WAVE -> "#4F6B88";
            case CALM_BREATHE -> "#7C5D6D";
        };

        // Soft backdrop circle with inner warm tint
        Circle badge = new Circle(70 * s, 70 * s, 62 * s, Color.web("#FFF8EE"));
        badge.setStroke(Color.web(ringHex));
        badge.setStrokeWidth(4.2 * s);

        // Portrait group clipped cleanly to the inner circle
        Pane portrait = new Pane();
        portrait.setPrefSize(size, size);
        portrait.setClip(new Circle(70 * s, 70 * s, 60 * s));

        // Subtle inner backdrop glow
        Circle innerHalo = new Circle(70 * s, 68 * s, 56 * s,
            pose == ProfessorPose.CALM_BREATHE ? Color.web("#F1EDF5") : Color.web("#FBF1E2"));

        // Shoulders & collared CP professor shirt
        Ellipse shoulders = new Ellipse(70 * s, 128 * s, 46 * s, 28 * s);
        shoulders.setFill(Color.web(shirtHex));
        shoulders.setStroke(ink);
        shoulders.setStrokeWidth(2.4 * s);

        // Shirt collar V-neck
        Polygon collar = new Polygon(
            56 * s, 102 * s,
            70 * s, 118 * s,
            84 * s, 102 * s
        );
        collar.setFill(Color.web("#FFFFFF"));
        collar.setStroke(ink);
        collar.setStrokeWidth(1.8 * s);

        // Neck
        Rectangle neck = new Rectangle(61 * s, 88 * s, 18 * s, 20 * s);
        neck.setArcWidth(8 * s);
        neck.setArcHeight(8 * s);
        neck.setFill(skinShade);
        neck.setStroke(ink);
        neck.setStrokeWidth(2.0 * s);

        // Back hair volume behind head
        Ellipse backHair = new Ellipse(70 * s, 52 * s, 32 * s, 28 * s);
        backHair.setFill(hair);

        // Ears
        Circle earL = new Circle(41 * s, 64 * s, 6.2 * s, skin);
        Circle earR = new Circle(99 * s, 64 * s, 6.2 * s, skin);
        for (Circle ear : new Circle[] {earL, earR}) {
            ear.setStroke(ink);
            ear.setStrokeWidth(2.0 * s);
        }

        // Head shape (warm rounded oval)
        Ellipse face = new Ellipse(70 * s, 63 * s, 28.5 * s, 31.5 * s);
        face.setFill(skin);
        face.setStroke(ink);
        face.setStrokeWidth(2.4 * s);

        // Neat combed top hair & side swoop
        Arc hairCap = new Arc(70 * s, 52 * s, 29.5 * s, 24 * s, 12, 156);
        hairCap.setType(ArcType.CHORD);
        hairCap.setFill(hair);
        hairCap.setStroke(ink);
        hairCap.setStrokeWidth(1.8 * s);

        Ellipse hairSwoop = new Ellipse(57 * s, 39 * s, 17 * s, 9 * s);
        hairSwoop.setRotate(-14);
        hairSwoop.setFill(hair);

        // Rosy cheeks
        Ellipse cheekL = new Ellipse(52 * s, 72 * s, 5.2 * s, 3.0 * s);
        Ellipse cheekR = new Ellipse(88 * s, 72 * s, 5.2 * s, 3.0 * s);
        cheekL.setFill(Color.web("#E8927C", 0.45));
        cheekR.setFill(Color.web("#E8927C", 0.45));

        // Eyebrows
        Arc browL = new Arc(57 * s, 53 * s, 7.5 * s, 3.0 * s, 15, 150);
        Arc browR = new Arc(83 * s, 53 * s, 7.5 * s, 3.0 * s, 15, 150);
        for (Arc brow : new Arc[] {browL, browR}) {
            brow.setType(ArcType.OPEN);
            brow.setFill(Color.TRANSPARENT);
            brow.setStroke(hair);
            brow.setStrokeWidth(2.0 * s);
            brow.setStrokeLineCap(StrokeLineCap.ROUND);
        }

        // Round glasses with subtle reflection tint
        Circle lensL = new Circle(57 * s, 62 * s, 9.5 * s, Color.web("#FFFFFF", 0.35));
        Circle lensR = new Circle(83 * s, 62 * s, 9.5 * s, Color.web("#FFFFFF", 0.35));
        Line bridge = new Line(66.5 * s, 62 * s, 73.5 * s, 62 * s);
        Line templeL = new Line(41.5 * s, 61 * s, 47.5 * s, 62 * s);
        Line templeR = new Line(92.5 * s, 62 * s, 98.5 * s, 61 * s);
        for (javafx.scene.shape.Shape shape : new javafx.scene.shape.Shape[] {
            lensL, lensR, bridge, templeL, templeR
        }) {
            shape.setStroke(ink);
            shape.setStrokeWidth(2.1 * s);
        }

        // Nose
        Arc nose = new Arc(70 * s, 69 * s, 2.6 * s, 2.2 * s, 200, 140);
        nose.setType(ArcType.OPEN);
        nose.setFill(Color.TRANSPARENT);
        nose.setStroke(Color.web("#A87756"));
        nose.setStrokeWidth(1.7 * s);

        portrait.getChildren().addAll(
            innerHalo, shoulders, collar, neck, backHair, earL, earR,
            face, hairCap, hairSwoop, cheekL, cheekR, browL, browR,
            lensL, lensR, bridge, templeL, templeR, nose
        );

        // Eyes & Mouth tailored to pose
        if (pose == ProfessorPose.CALM_BREATHE) {
            // Closed serene eyes matching "หลับตา หลับตา แล้วก็... แล้วค่อยคิด"
            Arc eyeL = new Arc(57 * s, 63 * s, 5.2 * s, 3.2 * s, 195, 150);
            Arc eyeR = new Arc(83 * s, 63 * s, 5.2 * s, 3.2 * s, 195, 150);
            for (Arc eye : new Arc[] {eyeL, eyeR}) {
                eye.setType(ArcType.OPEN);
                eye.setFill(Color.TRANSPARENT);
                eye.setStroke(ink);
                eye.setStrokeWidth(2.2 * s);
                eye.setStrokeLineCap(StrokeLineCap.ROUND);
            }
            Arc calmSmile = new Arc(70 * s, 77 * s, 8.5 * s, 5.2 * s, 200, 140);
            calmSmile.setType(ArcType.OPEN);
            calmSmile.setFill(Color.TRANSPARENT);
            calmSmile.setStroke(ink);
            calmSmile.setStrokeWidth(2.2 * s);
            calmSmile.setStrokeLineCap(StrokeLineCap.ROUND);
            portrait.getChildren().addAll(eyeL, eyeR, calmSmile);
        } else {
            // Bright friendly eyes with highlights
            Circle pupilL = new Circle(57 * s, 62 * s, 2.9 * s, ink);
            Circle pupilR = new Circle(83 * s, 62 * s, 2.9 * s, ink);
            Circle glintL = new Circle(58 * s, 61 * s, 1.0 * s, Color.WHITE);
            Circle glintR = new Circle(84 * s, 61 * s, 1.0 * s, Color.WHITE);
            Arc smile = new Arc(70 * s, 75 * s, 11 * s, 7.5 * s, 195, 150);
            smile.setType(ArcType.CHORD);
            smile.setFill(Color.WHITE);
            smile.setStroke(ink);
            smile.setStrokeWidth(2.0 * s);
            portrait.getChildren().addAll(pupilL, pupilR, glintL, glintR, smile);
        }

        // Vector gesture badge in bottom-right corner (replaces missing OS emoji)
        Node gestureBadge = createProfessorGestureBadge(pose, s, ringHex, ink, skin);
        root.getChildren().addAll(badge, portrait, gestureBadge);
        return root;
    }

    private static Node createProfessorGestureBadge(
            ProfessorPose pose,
            double s,
            String ringHex,
            Color ink,
            Color skin) {
        Pane badge = new Pane();
        badge.setMouseTransparent(true);

        double cx = 108 * s;
        double cy = 104 * s;
        Circle pill = new Circle(cx, cy, 21 * s, Color.web("#FFFDF9"));
        pill.setStroke(Color.web(ringHex));
        pill.setStrokeWidth(2.8 * s);
        badge.getChildren().add(pill);

        if (pose == ProfessorPose.THUMBS_UP) {
            // Crisp vector thumbs-up hand
            Rectangle cuff = new Rectangle(cx - 12 * s, cy - 2 * s, 6 * s, 12 * s);
            cuff.setArcWidth(3 * s);
            cuff.setArcHeight(3 * s);
            cuff.setFill(Color.web("#5E7358"));
            cuff.setStroke(ink);
            cuff.setStrokeWidth(1.6 * s);

            SVGPath thumb = new SVGPath();
            thumb.setContent("M -6 -2 L -2 -10 C -1 -12 2 -12 3 -9 L 2 -3 L 9 -3 "
                + "C 11 -3 12 -1 11 1 L 10 8 C 9.5 10 8 11 6 11 L -6 11 Z");
            thumb.setFill(skin);
            thumb.setStroke(ink);
            thumb.setStrokeWidth(1.7);
            thumb.setStrokeLineJoin(StrokeLineJoin.ROUND);
            thumb.setScaleX(s);
            thumb.setScaleY(s);
            thumb.setLayoutX(cx);
            thumb.setLayoutY(cy);
            badge.getChildren().addAll(cuff, thumb);
        } else if (pose == ProfessorPose.WAVE) {
            // Open waving hand + motion arcs
            SVGPath hand = new SVGPath();
            hand.setContent("M -7 10 L -9 -1 C -9 -3 -6 -3 -5 -1 L -4 -8 C -4 -10 -1 -10 -1 -8 "
                + "L 0 -10 C 1 -12 4 -11 3 -8 L 4 -7 C 6 -9 8 -7 7 -4 L 7 1 "
                + "C 10 0 11 3 8 6 L 4 11 C 1 13 -5 13 -7 10 Z");
            hand.setFill(skin);
            hand.setStroke(ink);
            hand.setStrokeWidth(1.6);
            hand.setStrokeLineJoin(StrokeLineJoin.ROUND);
            hand.setScaleX(s * 0.95);
            hand.setScaleY(s * 0.95);
            hand.setLayoutX(cx - 1 * s);
            hand.setLayoutY(cy + 1 * s);

            Arc waveArc = new Arc(cx + 8 * s, cy - 8 * s, 7 * s, 7 * s, 10, 75);
            waveArc.setType(ArcType.OPEN);
            waveArc.setFill(Color.TRANSPARENT);
            waveArc.setStroke(Color.web(ringHex));
            waveArc.setStrokeWidth(2.0 * s);
            waveArc.setStrokeLineCap(StrokeLineCap.ROUND);
            badge.getChildren().addAll(hand, waveArc);
        } else {
            // Calm breathing spiral / breeze lines ("ซู้ดดดด")
            SVGPath breeze = new SVGPath();
            breeze.setContent("M -10 -4 H 3 C 7 -4 7 -10 3 -10 C 0 -10 -1 -8 0 -7 "
                + "M -11 2 H 7 C 11 2 11 8 7 8 C 4 8 3 6 4 5 "
                + "M -7 7 H 1");
            breeze.setFill(Color.TRANSPARENT);
            breeze.setStroke(Color.web("#5B7491"));
            breeze.setStrokeWidth(2.1);
            breeze.setStrokeLineCap(StrokeLineCap.ROUND);
            breeze.setScaleX(s);
            breeze.setScaleY(s);
            breeze.setLayoutX(cx);
            breeze.setLayoutY(cy);
            badge.getChildren().add(breeze);
        }
        return badge;
    }
}
