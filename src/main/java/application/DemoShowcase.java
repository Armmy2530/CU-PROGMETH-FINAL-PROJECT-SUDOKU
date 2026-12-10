/*
 * Interactive Demo & Cheat Showcase launcher for testing every screen, theme, and animation in 1 click.
 */
package application;

import gui.audio.SoundEffect;
import gui.component.GameOverlayPane;
import gui.theme.ThemeAppearanceState;
import gui.theme.ThemeModeOption;
import gui.theme.ThemePreferencesStore;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import gui.view.AppShell;
import gui.view.SudokuPlayView;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Dimension2D;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import javax.imageio.ImageIO;
import logic.board.AbstractSudokuBoard;
import logic.board.Cell;
import logic.board.ConstraintGroup;
import logic.board.DiagonalSudokuBoard;
import logic.board.Difficulty;
import logic.board.StandardSudokuBoard;
import logic.game.GameSession;
import logic.game.GameStatus;

/**
 * Developer &amp; presenter showcase wrapping {@link AppShell} with a 1-click Demo/Cheat bar so
 * every theme, board variant, hint banner, unit-completion wave, Pause/Win/Lose animation, and
 * Board Creator state can be tested immediately without solving a full board manually.
 *
 * <p>Run interactively with {@code ./gradlew runDemo}, or pass
 * {@code --capture-dir=<path>} to export PNG screenshots and animation frames automatically.
 */
public class DemoShowcase extends Application {

    private static final double CAPTURE_WIDTH = 1152.0;
    private static final double CAPTURE_HEIGHT = 819.0;
    private static final double CHEAT_PANEL_WIDTH = 320.0;
    private static final double CHEAT_PANEL_HEIGHT = 520.0;

    private static final int[][] SAMPLE_STANDARD = {
        {5, 3, 0, 0, 7, 0, 0, 0, 0},
        {6, 0, 0, 1, 9, 5, 0, 0, 0},
        {0, 9, 8, 0, 0, 0, 0, 6, 0},
        {8, 0, 0, 0, 6, 0, 0, 0, 3},
        {4, 0, 0, 8, 0, 3, 0, 0, 1},
        {7, 0, 0, 0, 2, 0, 0, 0, 6},
        {0, 6, 0, 0, 0, 0, 2, 8, 0},
        {0, 0, 0, 4, 1, 9, 0, 0, 5},
        {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    private static final int[][] SAMPLE_DIAGONAL = {
        {1, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 2, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 3, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 4, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 5, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 6, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 7, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 8, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 9}
    };

    private AppShell shell;
    private Stage cheatStage;

    /**
     * Creates a new {@code DemoShowcase} JavaFX application instance.
     */
    public DemoShowcase() {
        // Required public no-arg constructor for JavaFX launcher.
    }

    /**
     * Starts the clean presentation window alongside a separate floating Presenter Cheat Panel,
     * or runs the automated screenshot/animation capture pipeline when {@code --capture-dir} is set.
     *
     * @param stage primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        Path tempAutosave = Path.of(System.getProperty("java.io.tmpdir"), "sudoku-demo-autosave.sudoku");
        Path tempTheme = Path.of(System.getProperty("java.io.tmpdir"), "sudoku-demo-theme.properties");
        shell = new AppShell(tempAutosave, new ThemePreferencesStore(tempTheme));

        String captureDirArg = findCaptureDirArg();
        if (captureDirArg != null) {
            shell.getSoundManager().setMuted(true);
            Scene scene = new Scene(shell, CAPTURE_WIDTH, CAPTURE_HEIGHT);
            stage.setTitle("CP Sudoku \u2014 Automated Capture");
            stage.setScene(scene);
            stage.show();
            runAutomatedCapture(stage, Path.of(captureDirArg));
            return;
        }

        Dimension2D fitted = UiStyles.computeFittedContentSize();
        Scene mainScene = new Scene(shell, fitted.getWidth(), fitted.getHeight());
        stage.setTitle("CP Sudoku");
        stage.setMinWidth(720.0);
        stage.setMinHeight(512.0);
        stage.setScene(mainScene);
        stage.centerOnScreen();
        stage.setOnCloseRequest(event -> {
            if (cheatStage != null) {
                cheatStage.close();
            }
            shell.shutdown();
            Platform.exit();
        });
        stage.show();

        openPresenterCheatWindow(stage);
    }

    /**
     * Shuts down session timers cleanly when closing the demo window.
     */
    @Override
    public void stop() {
        if (cheatStage != null) {
            cheatStage.close();
        }
        if (shell != null) {
            shell.shutdown();
        }
    }

    /**
     * Launches the Demo &amp; Cheat Showcase window.
     *
     * @param args optional {@code --capture-dir=<path>} flag
     */
    public static void main(String[] args) {
        launch(args);
    }

    private void openPresenterCheatWindow(Stage mainStage) {
        cheatStage = new Stage();
        cheatStage.setTitle("CP Sudoku \u2014 Presenter Cheat Panel");
        cheatStage.setScene(new Scene(buildPresenterPanel(), CHEAT_PANEL_WIDTH, CHEAT_PANEL_HEIGHT));
        cheatStage.setMinWidth(280.0);
        cheatStage.setMinHeight(420.0);
        cheatStage.sizeToScene();

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double idealX = mainStage.getX() + mainStage.getWidth() + 14.0;
        double clampedX = Math.min(idealX, screen.getMaxX() - CHEAT_PANEL_WIDTH - 12.0);
        double clampedY = Math.max(screen.getMinY() + 16.0, mainStage.getY());
        cheatStage.setX(Math.max(screen.getMinX() + 12.0, clampedX));
        cheatStage.setY(clampedY);
        cheatStage.show();
    }

    private VBox buildPresenterPanel() {
        VBox panel = new VBox(14);
        panel.setPadding(new Insets(16, 16, 18, 16));
        panel.setStyle("-fx-background-color: #241D18;");

        Label header = new Label("PRESENTER CHEAT PANEL");
        header.setStyle("-fx-text-fill: #F5D7A1; -fx-font-family: 'Manrope';"
            + " -fx-font-weight: 800; -fx-font-size: 15px;");

        Label subtitle = new Label("Controls the main CP Sudoku window cleanly during live demos.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: #CBBBA6; -fx-font-family: 'Manrope'; -fx-font-size: 12px;");

        Button muteBtn = chip("Sound: ON", null);
        muteBtn.setOnAction(event -> {
            boolean muted = shell.getSoundManager().toggleMuted();
            if (shell.getPlayView() != null) {
                shell.getPlayView().getStatusBar().setMuted(muted);
            }
            muteBtn.setText(muted ? "Sound: MUTED" : "Sound: ON");
        });

        panel.getChildren().addAll(
            header,
            subtitle,
            section("THEMES",
                chip("Light", () -> switchMode(ThemeModeOption.LIGHT)),
                chip("Dark", () -> switchMode(ThemeModeOption.DARK)),
                chip("CP Chula", () -> switchMode(ThemeModeOption.CP_CHULA)),
                chip("Custom Studio", () -> {
                    shell.applyAppearance(shell.getAppearanceState()
                        .withCustomColors("#3E6B89", "#EAF0F6", "#F5F0E7"));
                    if (shell.getChildren().contains(shell.getHomeView())) {
                        shell.getHomeView().setThemePopupOpen(true);
                    } else if ((shell.getPlayView() != null)
                            && shell.getChildren().contains(shell.getPlayView())) {
                        shell.getPlayView().setThemePopupOpen(true);
                    }
                })
            ),
            section("SCREENS",
                chip("Home", () -> {
                    shell.getHomeView().setHowToPlayOpen(false);
                    shell.showHome();
                }),
                chip("Standard 9\u00D79", this::startSampleStandard),
                chip("Diagonal 9\u00D79", this::startSampleDiagonal),
                chip("Board Creator", this::openDemoCreator),
                chip("How to Play", () -> {
                    shell.showHome();
                    shell.getHomeView().setHowToPlayOpen(true);
                })
            ),
            section("CHEATS & ANIMATIONS",
                chip("Row Complete Wave", this::cheatCompleteFirstRow),
                chip("1 Cell Left (Win Setup)", this::cheatFillToOneCellLeft),
                chip("Show Hint", this::cheatShowHint),
                chip("Pause Modal", this::cheatPause),
                chip("Win (Finish!) Modal", this::cheatWinOverlay),
                chip("Lose Modal", this::cheatLoseOverlay)
            ),
            section("AUDIO", muteBtn)
        );
        return panel;
    }

    private VBox section(String title, Button... buttons) {
        Label label = new Label(title);
        label.setStyle("-fx-text-fill: #BFA98D; -fx-font-family: 'Manrope';"
            + " -fx-font-weight: 700; -fx-font-size: 11px;");

        FlowPane flow = new FlowPane(8, 8);
        flow.setAlignment(Pos.CENTER_LEFT);
        flow.getChildren().addAll(buttons);

        return new VBox(6, label, flow);
    }

    private Button chip(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: #4A3728; -fx-text-fill: #F5F0E7;"
            + " -fx-font-family: 'Manrope'; -fx-font-size: 12px; -fx-font-weight: 700;"
            + " -fx-background-radius: 999; -fx-padding: 6 12; -fx-cursor: hand;");
        if (action != null) {
            btn.setOnAction(event -> action.run());
        }
        return btn;
    }

    private void switchMode(ThemeModeOption mode) {
        shell.applyAppearance(shell.getAppearanceState().withMode(mode));
    }

    private void startSampleStandard() {
        StandardSudokuBoard board = new StandardSudokuBoard();
        board.loadFromMatrix(SAMPLE_STANDARD, true);
        shell.startPuzzleImmediate(board, Difficulty.EASY);
        shell.getPlayView().getBoardPane().selectCell(0, 2);
    }

    private void startSampleDiagonal() {
        DiagonalSudokuBoard board = new DiagonalSudokuBoard();
        board.loadFromMatrix(SAMPLE_DIAGONAL, true);
        shell.startPuzzleImmediate(board, Difficulty.MEDIUM);
        shell.getPlayView().getBoardPane().selectCell(0, 1);
    }

    private void ensurePlayActive() {
        if ((shell.getPlayView() == null) || !shell.getChildren().contains(shell.getPlayView())) {
            startSampleStandard();
        }
        GameSession session = shell.getSession();
        if (session.getStatus() == GameStatus.PAUSED) {
            session.resume();
            shell.getPlayView().syncOverlayForSession(session);
        }
    }

    private void cheatCompleteFirstRow() {
        ensurePlayActive();
        GameSession session = shell.getSession();
        AbstractSudokuBoard solution = session.getSolutionBoard();
        if (solution == null) {
            return;
        }
        SudokuPlayView view = shell.getPlayView();
        for (int col = 0; col < 9; col++) {
            Cell cell = session.getBoard().getCell(0, col);
            if (!cell.isFixed() && cell.isEmpty()) {
                session.placeDigit(0, col, solution.getCell(0, col).getValue());
            }
        }
        view.refresh(session);
        ConstraintGroup row0 = session.getBoard().getConstraintGroups().get(0);
        view.celebrateCompletedUnits(List.of(row0));
        shell.getSoundManager().play(SoundEffect.UNIT_COMPLETE);
    }

    private void cheatFillToOneCellLeft() {
        startSampleStandard();
        GameSession session = shell.getSession();
        AbstractSudokuBoard solution = session.getSolutionBoard();
        if (solution == null) {
            return;
        }
        int lastRow = -1;
        int lastCol = -1;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (!session.getBoard().getCell(r, c).isFixed()) {
                    lastRow = r;
                    lastCol = c;
                }
            }
        }
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if ((r == lastRow) && (c == lastCol)) {
                    continue;
                }
                if (!session.getBoard().getCell(r, c).isFixed()) {
                    session.placeDigit(r, c, solution.getCell(r, c).getValue());
                }
            }
        }
        SudokuPlayView view = shell.getPlayView();
        view.getBoardPane().selectCell(lastRow, lastCol);
        view.refresh(session);
        cheatShowHint();
    }

    private void cheatShowHint() {
        ensurePlayActive();
        SudokuPlayView view = shell.getPlayView();
        shell.getSession().requestHint().ifPresent(hint -> {
            view.getHintBanner().showHint(hint);
            view.getBoardPane().setHintPositions(view.getHintBanner().getHighlightedPositions());
            view.showHintBanner(true);
            shell.getSoundManager().play(SoundEffect.HINT);
        });
    }

    private void cheatPause() {
        ensurePlayActive();
        GameSession session = shell.getSession();
        if (session.getStatus() == GameStatus.PLAYING) {
            session.pause();
        }
        shell.getPlayView().syncOverlayForSession(session);
    }

    private void cheatWinOverlay() {
        ensurePlayActive();
        SudokuPlayView view = shell.getPlayView();
        view.getGameOverlay().showOverlay(
            GameOverlayPane.OverlayKind.WON,
            154L,
            shell.getSession().getDifficulty(),
            shell.getSession().getBoard().getVariantType(),
            shell.getAppearanceState()
        );
        shell.getSoundManager().play(SoundEffect.WIN);
    }

    private void cheatLoseOverlay() {
        ensurePlayActive();
        SudokuPlayView view = shell.getPlayView();
        ThemeAppearanceState appearance = shell.getAppearanceState();
        view.getGameOverlay().showOverlay(
            GameOverlayPane.OverlayKind.LOST,
            215L,
            shell.getSession().getDifficulty(),
            shell.getSession().getBoard().getVariantType(),
            appearance
        );
        shell.getSoundManager().play(appearance.getUiTheme() == UiTheme.CP
            ? SoundEffect.LOSE_CP
            : SoundEffect.LOSE);
    }

    private void openDemoCreator() {
        shell.openBoardCreator();
        GameSession session = shell.getSession();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (SAMPLE_STANDARD[r][c] != 0) {
                    session.setCreatorCell(r, c, SAMPLE_STANDARD[r][c]);
                }
            }
        }
        shell.getCreatorView().refreshAndValidate();
    }

    private String findCaptureDirArg() {
        for (String arg : getParameters().getRaw()) {
            if (arg.startsWith("--capture-dir=")) {
                return arg.substring("--capture-dir=".length());
            }
        }
        return null;
    }

    private record CaptureStep(long delayMs, Runnable action) {
    }

    private void runAutomatedCapture(Stage stage, Path outputDir) {
        try {
            Files.createDirectories(outputDir);
            Files.createDirectories(outputDir.resolve("anim_frames"));
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot create capture directory", ex);
        }

        List<CaptureStep> steps = new ArrayList<>();
        // 1. Home Light
        steps.add(new CaptureStep(350, () -> {
            switchMode(ThemeModeOption.LIGHT);
            shell.showHome();
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("01_home_light.png"))));

        // 2. Home CP Chula
        steps.add(new CaptureStep(120, () -> switchMode(ThemeModeOption.CP_CHULA)));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("02_home_cp.png"))));

        // 3. Theme Mode — Custom Studio (outer theme & background tinted, board kept clean)
        steps.add(new CaptureStep(120, () -> {
            shell.applyAppearance(ThemeAppearanceState.defaultLight()
                .withCustomColors("#3E6B89", "#EAF0F6", "#F5F0E7"));
            shell.getHomeView().setThemePopupOpen(true);
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("03_theme_custom_studio.png"))));

        // 4. How-to-Play & Shortcuts
        steps.add(new CaptureStep(120, () -> {
            shell.getHomeView().setThemePopupOpen(false);
            switchMode(ThemeModeOption.LIGHT);
            shell.getHomeView().setHowToPlayOpen(true);
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("04_how_to_play.png"))));

        // 5. Play Normal + Hint Banner + Remaining Digit Badges
        steps.add(new CaptureStep(120, () -> {
            shell.getHomeView().setHowToPlayOpen(false);
            startSampleStandard();
            cheatShowHint();
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("05_play_normal_hint.png"))));

        // 6. Play Dark Mode (Diagonal 9x9)
        steps.add(new CaptureStep(120, () -> {
            switchMode(ThemeModeOption.DARK);
            startSampleDiagonal();
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("06_play_dark_diagonal.png"))));

        // 7. Pause Menu Overlay (Diagonal mode showing Medium(Diagonal))
        steps.add(new CaptureStep(120, () -> {
            switchMode(ThemeModeOption.LIGHT);
            startSampleDiagonal();
            cheatPause();
        }));
        steps.add(new CaptureStep(340, () -> saveNodePng(shell, outputDir.resolve("07_pause_menu.png"))));

        // 8. Board Creator (Preloaded & Validated)
        steps.add(new CaptureStep(120, this::openDemoCreator));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("08_board_creator.png"))));

        int[] frameCounter = {0};

        // 9. Normal Complete Row Wave
        steps.add(new CaptureStep(120, () -> {
            switchMode(ThemeModeOption.LIGHT);
            startSampleStandard();
            cheatCompleteFirstRow();
        }));
        addAnimationBurst(steps, outputDir, frameCounter, 12, 80, 4, "09_normal_row_complete_wave.png");

        // 10. Normal Finish! Modal + Sparkles
        steps.add(new CaptureStep(100, this::cheatWinOverlay));
        steps.add(new CaptureStep(340, () -> saveNodePng(shell, outputDir.resolve("10_normal_finish_win.png"))));
        addAnimationBurst(steps, outputDir, frameCounter, 12, 95, -1, null);

        // 11. Normal Lose Modal + Rain Streaks + Crying Salad
        steps.add(new CaptureStep(100, this::cheatLoseOverlay));
        steps.add(new CaptureStep(340, () -> saveNodePng(shell, outputDir.resolve("11_normal_lose_rain.png"))));
        addAnimationBurst(steps, outputDir, frameCounter, 12, 95, -1, null);

        // 12. CP Complete Row Wave + Real Thumbs-up Teacher + Tossed Salad
        steps.add(new CaptureStep(140, () -> {
            switchMode(ThemeModeOption.CP_CHULA);
            startSampleStandard();
            cheatCompleteFirstRow();
        }));
        addAnimationBurst(steps, outputDir, frameCounter, 14, 80, 5, "12_cp_row_complete_wave.png");

        // 13. CP Finish! Modal + Falling Lettuce Confetti + Laptop + Tossed Salad
        steps.add(new CaptureStep(100, this::cheatWinOverlay));
        steps.add(new CaptureStep(460, () -> saveNodePng(shell, outputDir.resolve("13_cp_finish_win.png"))));
        addAnimationBurst(steps, outputDir, frameCounter, 16, 95, -1, null);

        // 14. CP Lose Modal + Sunset Waves + Real Waving Teacher + Thai Quote
        steps.add(new CaptureStep(100, this::cheatLoseOverlay));
        steps.add(new CaptureStep(380, () -> saveNodePng(shell, outputDir.resolve("14_cp_lose_overlay.png"))));
        addAnimationBurst(steps, outputDir, frameCounter, 16, 95, -1, null);

        // 15. Play screen in Custom theme (dark outer + accent, independent clean board)
        steps.add(new CaptureStep(120, () -> {
            shell.applyAppearance(ThemeAppearanceState.defaultLight()
                .withCustomColors("#4E8EC2", "#1A2433", "#F5F0E7"));
            startSampleDiagonal();
        }));
        steps.add(new CaptureStep(220, () -> saveNodePng(shell, outputDir.resolve("15_play_custom_outer.png"))));

        // 16-18. 16:9 Widescreen resize verification (1280x720) — zero side borders or seams
        steps.add(new CaptureStep(160, () -> {
            stage.setWidth(1280.0);
            stage.setHeight(720.0);
            switchMode(ThemeModeOption.CP_CHULA);
            shell.showHome();
        }));
        steps.add(new CaptureStep(260, () -> saveNodePng(shell, outputDir.resolve("16_widescreen_cp_home.png"))));

        steps.add(new CaptureStep(140, () -> {
            startSampleStandard();
        }));
        steps.add(new CaptureStep(260, () -> saveNodePng(shell, outputDir.resolve("17_widescreen_cp_play.png"))));

        steps.add(new CaptureStep(140, this::cheatLoseOverlay));
        steps.add(new CaptureStep(360, () -> saveNodePng(shell, outputDir.resolve("18_widescreen_cp_lose.png"))));

        steps.add(new CaptureStep(180, () -> {
            shell.shutdown();
            Platform.exit();
        }));

        runStepChain(steps, 0);
    }

    private void addAnimationBurst(
            List<CaptureStep> steps,
            Path outputDir,
            int[] frameCounter,
            int count,
            long stepMs,
            int stillAtOffset,
            String stillFilename) {
        for (int i = 0; i < count; i++) {
            final int idx = frameCounter[0]++;
            final boolean saveStill = (i == stillAtOffset) && (stillFilename != null);
            steps.add(new CaptureStep(stepMs, () -> {
                Path framePath = outputDir.resolve(String.format("anim_frames/frame_%03d.png", idx));
                saveNodePng(shell, framePath);
                if (saveStill) {
                    saveNodePng(shell, outputDir.resolve(stillFilename));
                }
            }));
        }
    }

    private void runStepChain(List<CaptureStep> steps, int index) {
        if (index >= steps.size()) {
            return;
        }
        CaptureStep step = steps.get(index);
        PauseTransition pause = new PauseTransition(Duration.millis(step.delayMs()));
        pause.setOnFinished(event -> {
            step.action().run();
            runStepChain(steps, index + 1);
        });
        pause.play();
    }

    private static void saveNodePng(Node node, Path outputPath) {
        WritableImage fxImage = node.snapshot(new SnapshotParameters(), null);
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        try {
            ImageIO.write(buffered, "png", outputPath.toFile());
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write snapshot " + outputPath, ex);
        }
    }
}
