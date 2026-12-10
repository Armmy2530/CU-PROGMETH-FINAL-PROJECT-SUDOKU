/*
 * Root application shell routing between HomeView and SudokuPlayView with shared theme state.
 */
package gui.view;

import gui.animation.UnitCompletionTracker;
import gui.audio.SoundEffect;
import gui.audio.SoundManager;
import gui.component.ToolbarPane;
import gui.theme.ThemeAppearanceState;
import java.util.List;
import java.util.Set;
import java.util.function.LongConsumer;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.GameSession;
import logic.game.GameStatus;
import logic.game.InputMode;
import logic.theme.ThemeManager;

/**
 * Coordinates navigation between {@link HomeView} and {@link SudokuPlayView}, synchronizing
 * {@link ThemeManager} palettes, {@link ThemeAppearanceState}, unit-completion animations,
 * modal overlays (Paused/Won/Lost), and {@link GameSession} playback.
 */
public class AppShell extends StackPane {

    private final ThemeManager themeManager;
    private final GameSession session;
    private final SoundManager soundManager = new SoundManager();
    private final UnitCompletionTracker completionTracker = new UnitCompletionTracker();
    private final HomeView homeView;
    private SudokuPlayView playView;
    private ThemeAppearanceState appearanceState;
    private VariantType activeVariant = VariantType.STANDARD;
    private Difficulty activeDifficulty = Difficulty.EASY;
    private final LongConsumer timerTickListener;

    /**
     * Creates a new {@code AppShell} initialized on the Home screen with the default Light theme.
     */
    public AppShell() {
        this.themeManager = new ThemeManager();
        this.session = new GameSession();
        this.appearanceState = ThemeAppearanceState.defaultLight();
        this.themeManager.applyPalette(appearanceState.getPalette());

        this.homeView = new HomeView(appearanceState);
        this.homeView.setOnAppearanceChanged(this::applyAppearance);
        this.homeView.setOnStartGame(this::startNewGame);

        this.timerTickListener = seconds -> Platform.runLater(() -> {
            if (playView != null) {
                playView.getStatusBar().setElapsedSeconds(seconds);
            }
        });
        this.session.getTimer().addTickListener(timerTickListener);

        getChildren().setAll(homeView);
    }

    /**
     * Returns the shared pure-Java {@link ThemeManager}.
     *
     * @return active theme manager
     */
    public ThemeManager getThemeManager() {
        return themeManager;
    }

    /**
     * Returns the shared {@link GameSession}.
     *
     * @return active game session
     */
    public GameSession getSession() {
        return session;
    }

    /**
     * Returns the {@link SoundManager} controlling gameplay audio cues and mute state.
     *
     * @return sound manager
     */
    public SoundManager getSoundManager() {
        return soundManager;
    }

    /**
     * Returns the active {@link ThemeAppearanceState}.
     *
     * @return current appearance state
     */
    public ThemeAppearanceState getAppearanceState() {
        return appearanceState;
    }

    /**
     * Returns the {@link HomeView} instance managed by this shell.
     *
     * @return home view
     */
    public HomeView getHomeView() {
        return homeView;
    }

    /**
     * Returns the current {@link SudokuPlayView}, or null if no game has been started yet.
     *
     * @return active play view, or null
     */
    public SudokuPlayView getPlayView() {
        return playView;
    }

    /**
     * Starts a fresh puzzle of the requested {@code variant} and {@code difficulty} and navigates
     * to {@link SudokuPlayView}.
     *
     * @param variant    board variant ({@code STANDARD} or {@code DIAGONAL})
     * @param difficulty puzzle difficulty
     */
    public void startNewGame(VariantType variant, Difficulty difficulty) {
        this.activeVariant = variant;
        this.activeDifficulty = difficulty;
        homeView.setThemePopupOpen(false);
        session.startNewGame(variant, difficulty);
        completionTracker.reset(session.getBoard());
        if (playView == null) {
            playView = createPlayView();
        } else {
            playView.getBoardPane().setBoard(session.getBoard());
            playView.getHintBanner().clearHint();
            playView.showHintBanner(false);
            playView.applyAppearance(appearanceState);
            playView.refresh(session);
        }
        playView.syncOverlayForSession(session);
        getChildren().setAll(playView);
    }

    /**
     * Pauses any active game and navigates back to {@link HomeView}.
     */
    public void showHome() {
        if (session.getStatus() == GameStatus.PLAYING) {
            session.pause();
        }
        if (playView != null) {
            playView.setThemePopupOpen(false);
            playView.getGameOverlay().hideOverlay();
            playView.getBoardPane().setPausedMask(false);
        }
        homeView.applyAppearance(appearanceState);
        getChildren().setAll(homeView);
    }

    /**
     * Applies a new {@link ThemeAppearanceState} to {@link ThemeManager}, {@link HomeView},
     * and {@link SudokuPlayView}.
     *
     * @param nextState updated appearance state
     */
    public void applyAppearance(ThemeAppearanceState nextState) {
        this.appearanceState = nextState;
        themeManager.applyPalette(nextState.getPalette());
        homeView.applyAppearance(nextState);
        if (playView != null) {
            playView.applyAppearance(nextState);
        }
    }

    /**
     * Releases background timer resources when the application closes.
     */
    public void shutdown() {
        session.getTimer().removeTickListener(timerTickListener);
        session.shutdown();
    }

    private SudokuPlayView createPlayView() {
        SudokuPlayView view = new SudokuPlayView(session, appearanceState);
        view.setOnAppearanceChanged(this::applyAppearance);
        view.getStatusBar().setOnBackHome(this::showHome);
        view.getStatusBar().setOnMuteToggle(() -> {
            boolean muted = soundManager.toggleMuted();
            view.getStatusBar().setMuted(muted);
            if (!muted) {
                soundManager.play(SoundEffect.CLICK);
            }
        });
        view.getStatusBar().setMuted(soundManager.isMuted());
        view.getStatusBar().setOnThemeToggle(() ->
            view.setThemePopupOpen(!view.isThemePopupOpen()));

        view.getNumberPad().setOnNumberSelected(digit -> {
            if (session.getStatus() != GameStatus.PLAYING) {
                return;
            }
            BoardPosition position = view.getBoardPane().getSelectedPosition();
            if (position != null) {
                int mistakesBefore = session.getMistakes();
                InputMode mode = session.getInputMode();
                session.applyInput(position.getRow(), position.getCol(), digit);
                view.getHintBanner().clearHint();
                view.showHintBanner(false);
                view.getBoardPane().setHintPositions(Set.of());
                afterBoardMutation(view, mistakesBefore, mode);
            }
        });

        view.getToolbar().setOnModeChanged(mode -> {
            session.setInputMode(mode);
            soundManager.play(SoundEffect.CLICK);
        });

        Runnable pauseToggle = () -> togglePause(view);
        view.getStatusBar().setOnPause(pauseToggle);
        view.getToolbar().setOnAction(action -> handleToolbarAction(view, action, pauseToggle));

        view.getGameOverlay().setOnResume(() -> {
            if (session.getStatus() == GameStatus.PAUSED) {
                session.resume();
                view.refresh(session);
                view.syncOverlayForSession(session);
            }
        });
        view.getGameOverlay().setOnRestart(() -> restartPuzzle(view));
        view.getGameOverlay().setOnNewGame(() -> startNewGame(activeVariant, activeDifficulty));
        view.getGameOverlay().setOnHome(this::showHome);

        return view;
    }

    private void togglePause(SudokuPlayView view) {
        if (session.getStatus() == GameStatus.PLAYING) {
            session.pause();
        } else if (session.getStatus() == GameStatus.PAUSED) {
            session.resume();
        }
        view.refresh(session);
        view.syncOverlayForSession(session);
    }

    private void restartPuzzle(SudokuPlayView view) {
        session.restartCurrentPuzzle();
        completionTracker.reset(session.getBoard());
        view.getBoardPane().setBoard(session.getBoard());
        view.getHintBanner().clearHint();
        view.showHintBanner(false);
        view.refresh(session);
        view.syncOverlayForSession(session);
    }

    private void afterBoardMutation(SudokuPlayView view, int mistakesBefore, InputMode mode) {
        view.refresh(session);
        List<ConstraintGroup> completed = completionTracker.detectNewlyCompleted(session.getBoard());
        boolean madeMistake = session.getMistakes() > mistakesBefore;
        if (!completed.isEmpty()) {
            view.celebrateCompletedUnits(completed);
        }
        GameStatus status = session.getStatus();
        if (status == GameStatus.WON) {
            soundManager.play(SoundEffect.WIN);
            view.syncOverlayForSession(session);
        } else if (status == GameStatus.LOST) {
            soundManager.play(SoundEffect.LOSE);
            view.syncOverlayForSession(session);
        } else if (!completed.isEmpty()) {
            soundManager.play(SoundEffect.UNIT_COMPLETE);
        } else if (madeMistake) {
            soundManager.play(SoundEffect.MISTAKE);
        } else if (mode == InputMode.NOTE) {
            soundManager.play(SoundEffect.PENCIL);
        } else if (mode == InputMode.ERASE) {
            soundManager.play(SoundEffect.ERASE);
        } else {
            soundManager.play(SoundEffect.CLICK);
        }
    }

    private void handleToolbarAction(
            SudokuPlayView view,
            ToolbarPane.Action action,
            Runnable pauseToggle) {
        if ((action != ToolbarPane.Action.PAUSE) && (session.getStatus() != GameStatus.PLAYING)) {
            return;
        }
        switch (action) {
            case UNDO -> {
                session.undo();
                completionTracker.detectNewlyCompleted(session.getBoard());
                soundManager.play(SoundEffect.ERASE);
            }
            case REDO -> {
                int mistakesBefore = session.getMistakes();
                session.redo();
                afterBoardMutation(view, mistakesBefore, InputMode.PEN);
                return;
            }
            case PAUSE -> {
                soundManager.play(SoundEffect.CLICK);
                pauseToggle.run();
                return;
            }
            case RESTART -> {
                soundManager.play(SoundEffect.CLICK);
                restartPuzzle(view);
                return;
            }
            case HINT -> {
                session.requestHint().ifPresentOrElse(
                    view.getHintBanner()::showHint,
                    () -> view.getHintBanner().showMessage("No hint available."));
                view.getBoardPane().setHintPositions(view.getHintBanner().getHighlightedPositions());
                view.showHintBanner(true);
                soundManager.play(SoundEffect.HINT);
            }
            case APPLY_HINT -> {
                int mistakesBefore = session.getMistakes();
                session.requestAndApplyHint();
                view.getHintBanner().clearHint();
                view.showHintBanner(false);
                view.getBoardPane().setHintPositions(Set.of());
                afterBoardMutation(view, mistakesBefore, InputMode.PEN);
                view.getToolbar().setActionEnabled(ToolbarPane.Action.APPLY_HINT, false);
                return;
            }
        }
        view.refresh(session);
        view.getToolbar().setActionEnabled(
            ToolbarPane.Action.APPLY_HINT,
            view.getHintBanner().getCurrentHint() != null);
    }
}
