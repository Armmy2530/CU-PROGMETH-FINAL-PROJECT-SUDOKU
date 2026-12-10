/*
 * Mouse-transparent celebration layer playing sparkle bursts and CP mascot animations on unit solve.
 */
package gui.component;

import gui.theme.ThemeAppearanceState;
import gui.theme.UiTheme;
import java.util.List;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import logic.board.ConstraintGroup;
import logic.theme.ThemeColorRole;

/**
 * Animated celebration overlay positioned above the 1440x1024 play canvas, matching Figma's
 * {@code Play - complete row/col/box/diagonally} and {@code CP Play - complete} motion frames.
 */
public class BoardCelebrationOverlay extends Pane {

    private static final double DESIGN_WIDTH = 1440.0;
    private static final double DESIGN_HEIGHT = 1024.0;

    /**
     * Creates a mouse-transparent overlay covering the 1440x1024 canvas.
     */
    public BoardCelebrationOverlay() {
        setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        setMouseTransparent(true);
        setPickOnBounds(false);
    }

    /**
     * Plays celebratory sparkles (and CP Chula mascot/salad pop-ups when in CP mode)
     * whenever one or more Sudoku rows, columns, 3x3 boxes, or diagonals are completed.
     *
     * @param groups newly completed constraint groups
     * @param state  active theme appearance state
     */
    public void playUnitCompleted(List<ConstraintGroup> groups, ThemeAppearanceState state) {
        if ((groups == null) || groups.isEmpty() || (state == null)) {
            return;
        }
        Color accent = Color.web(state.getPalette().getColor(ThemeColorRole.ACCENT));
        Color secondary = Color.web(state.getPalette().getColor(ThemeColorRole.TEXT_SECONDARY));

        double[][] positions = {
            {115, 240, 62},
            {90, 365, 52},
            {790, 560, 64},
            {625, 910, 66},
            {760, 260, 54}
        };
        for (int index = 0; index < positions.length; index++) {
            double[] pt = positions[index];
            Color color = (index % 2 == 0) ? accent : secondary;
            spawnSparkle(pt[0], pt[1], pt[2], color, Duration.millis(index * 70.0));
        }

        if (state.getUiTheme() == UiTheme.CP) {
            spawnCpMascotPop();
            spawnCpSaladBounce();
        }
    }

    private void spawnSparkle(double x, double y, double size, Color color, Duration delay) {
        Node sparkle = CpArtwork.createSparkleBurst(size, color);
        sparkle.setLayoutX(x - (size / 2.0));
        sparkle.setLayoutY(y - (size / 2.0));
        sparkle.setOpacity(0.0);
        sparkle.setScaleX(0.35);
        sparkle.setScaleY(0.35);
        sparkle.setCache(true);
        sparkle.setCacheHint(CacheHint.SCALE);
        getChildren().add(sparkle);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), sparkle);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        ScaleTransition grow = new ScaleTransition(Duration.millis(240), sparkle);
        grow.setFromX(0.35);
        grow.setFromY(0.35);
        grow.setToX(1.15);
        grow.setToY(1.15);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(320), sparkle);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        SequentialTransition seq = new SequentialTransition(
            new PauseTransition(delay),
            new ParallelTransition(fadeIn, grow),
            new PauseTransition(Duration.millis(260)),
            fadeOut
        );
        seq.setOnFinished(event -> getChildren().remove(sparkle));
        seq.play();
    }

    private void spawnCpMascotPop() {
        Node mascot = CpArtwork.createProfessorThumbsUp(215);
        mascot.setLayoutX(688);
        mascot.setLayoutY(482);
        mascot.setOpacity(0.0);
        mascot.setScaleX(0.5);
        mascot.setScaleY(0.5);
        mascot.setCache(true);
        mascot.setCacheHint(CacheHint.SCALE_AND_ROTATE);
        getChildren().add(mascot);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), mascot);
        fadeIn.setToValue(1.0);
        ScaleTransition popIn = new ScaleTransition(Duration.millis(240), mascot);
        popIn.setToX(1.0);
        popIn.setToY(1.0);

        RotateTransition wobble = new RotateTransition(Duration.millis(240), mascot);
        wobble.setFromAngle(-4.0);
        wobble.setToAngle(4.0);
        wobble.setAutoReverse(true);
        wobble.setCycleCount(4);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(280), mascot);
        fadeOut.setToValue(0.0);

        SequentialTransition seq = new SequentialTransition(
            new ParallelTransition(fadeIn, popIn),
            wobble,
            fadeOut
        );
        seq.setOnFinished(event -> getChildren().remove(mascot));
        seq.play();
    }

    private void spawnCpSaladBounce() {
        Node salad = CpArtwork.createTossedSaladBowl(175);
        salad.setLayoutX(24);
        salad.setLayoutY(748);
        salad.setOpacity(0.0);
        salad.setTranslateY(40);
        salad.setCache(true);
        salad.setCacheHint(CacheHint.SPEED);
        getChildren().add(salad);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), salad);
        fadeIn.setToValue(1.0);
        TranslateTransition slideUp = new TranslateTransition(Duration.millis(260), salad);
        slideUp.setToY(0);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(280), salad);
        fadeOut.setToValue(0.0);
        TranslateTransition slideDown = new TranslateTransition(Duration.millis(280), salad);
        slideDown.setToY(24);

        SequentialTransition seq = new SequentialTransition(
            new ParallelTransition(fadeIn, slideUp),
            new PauseTransition(Duration.millis(1000)),
            new ParallelTransition(fadeOut, slideDown)
        );
        seq.setOnFinished(event -> getChildren().remove(salad));
        seq.play();
    }
}
