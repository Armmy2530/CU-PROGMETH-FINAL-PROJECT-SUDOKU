/*
 * Root application shell routing HomeView, SudokuPlayView, and BoardCreatorView with persistence.
 */
package gui.view;

import gui.animation.UnitCompletionTracker;
import gui.audio.SoundEffect;
import gui.audio.SoundManager;
import gui.component.ToolbarPane;
import gui.controller.KeyboardShortcutHandler;
import gui.controller.KeyboardShortcutHandler.ShortcutAction;
import gui.theme.ThemeAppearanceState;
import gui.theme.ThemePreferencesStore;
import gui.theme.UiTheme;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.ConstraintGroup;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.GameSession;
import logic.game.GameStateListener;
import logic.game.GameStatus;
import logic.game.InputMode;
import logic.persistence.FileGameStorage;
import logic.persistence.GameSnapshot;
import logic.persistence.StorageException;
import logic.solver.GeneratedPuzzle;
import logic.solver.HintStep;
import logic.solver.PuzzleGenerator;
import logic.theme.ThemeManager;

/**
 * Coordinates navigation across {@link HomeView}, {@link SudokuPlayView}, and
 * {@link BoardCreatorView}, synchronizing {@link ThemeManager}, {@link ThemePreferencesStore},
 * {@link SoundManager}, background puzzle generation, {@link FileGameStorage} autosave/resume,
 * {@link GameStateListener} callbacks on the JavaFX thread, and {@link KeyboardShortcutHandler}.
 */
public class AppShell extends StackPane implements GameStateListener {

    private final ThemeManager themeManager;
    private final GameSession session;
    private final FileGameStorage storage;
    private final Path autosavePath;
    private final ThemePreferencesStore themeStore;
    private final PuzzleGenerator puzzleGenerator = new PuzzleGenerator();
    private final SoundManager soundManager = new SoundManager();
    private final UnitCompletionTracker completionTracker = new UnitCompletionTracker();
    private final HomeView homeView;

    private SudokuPlayView playView;
    private BoardCreatorView creatorView;
    private ThemeAppearanceState appearanceState;
    private VariantType activeVariant = VariantType.STANDARD;
    private Difficulty activeDifficulty = Difficulty.EASY;
    private boolean generatingPuzzle;

    /**
     * Creates a new {@code AppShell} using default autosave and theme preference paths.
     */
    public AppShell() {
        this(defaultAutosavePath(), new ThemePreferencesStore());
    }

    /**
     * Creates a new {@code AppShell} with an explicit autosave file path.
     *
     * @param autosavePath file path used for automatic session persistence
     */
    public AppShell(Path autosavePath) {
        this(autosavePath, new ThemePreferencesStore());
    }

    /**
     * Creates a new {@code AppShell} with explicit autosave and theme preference stores.
     *
     * @param autosavePath file path used for automatic session persistence
     * @param themeStore   store used to load and save theme mode and custom colors
     */
    public AppShell(Path autosavePath, ThemePreferencesStore themeStore) {
        this.themeManager = new ThemeManager();
        this.session = new GameSession();
        this.storage = new FileGameStorage();
        this.autosavePath = Objects.requireNonNull(autosavePath, "autosavePath must not be null");
        this.themeStore = Objects.requireNonNull(themeStore, "themeStore must not be null");
        this.appearanceState = this.themeStore.loadOrDefault();

        this.themeManager.applyPalette(appearanceState.getPalette());
        this.session.configureAutosave(storage, this.autosavePath);
        this.session.addListener(this);

        this.homeView = new HomeView(appearanceState);
        this.homeView.setOnAppearanceChanged(this::applyAppearance);
        this.homeView.setOnStartGame(this::startNewGame);
        this.homeView.setOnContinueSaved(this::continueSavedGame);
        this.homeView.setOnOpenBoardCreator(this::openBoardCreator);
        this.homeView.setSavedGameAvailable(hasResumableAutosave());

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleSceneKeyPressed);
            }
        });

        setMinSize(0.0, 0.0);
        getChildren().setAll(homeView);
    }

    /**
     * Returns the default user-home autosave path ({@code ~/.sudoku-studio/autosave.sudoku}).
     *
     * @return default autosave path
     */
    public static Path defaultAutosavePath() {
        String userHome = System.getProperty("user.home", ".");
        return Path.of(userHome, ".sudoku-studio", "autosave.sudoku");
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
     * Returns the current {@link BoardCreatorView}, or null if not yet opened.
     *
     * @return creator view, or null
     */
    public BoardCreatorView getCreatorView() {
        return creatorView;
    }

    /**
     * Starts a game synchronously from an existing puzzle board and navigates to
     * {@link SudokuPlayView}. Useful for deterministic demos and automated tests.
     *
     * @param puzzleBoard valid initial puzzle board
     * @param difficulty  puzzle difficulty
     */
    public void startPuzzleImmediate(AbstractSudokuBoard puzzleBoard, Difficulty difficulty) {
        soundManager.stop(SoundEffect.LOSE_CP);
        this.activeVariant = puzzleBoard.getVariantType();
        this.activeDifficulty = difficulty;
        homeView.setThemePopupOpen(false);
        session.startGameFromPuzzle(puzzleBoard, difficulty);
        enterActivePlayView();
    }

    /**
     * Checks whether an in-progress ({@code PLAYING} or {@code PAUSED}) autosaved game exists.
     *
     * @return {@code true} if a resumable autosave file is available
     */
    public boolean hasResumableAutosave() {
        if (!Files.isRegularFile(autosavePath)) {
            return false;
        }
        try {
            GameSnapshot snapshot = storage.loadGame(autosavePath);
            String statusName = snapshot.getStatusName();
            return GameStatus.PLAYING.name().equals(statusName)
                || GameStatus.PAUSED.name().equals(statusName);
        } catch (StorageException | IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Generates a fresh puzzle of {@code variant} and {@code difficulty} on a background thread
     * so the JavaFX UI never freezes, then launches {@link SudokuPlayView}.
     *
     * @param variant    board variant ({@code STANDARD} or {@code DIAGONAL})
     * @param difficulty puzzle difficulty
     */
    public void startNewGame(VariantType variant, Difficulty difficulty) {
        if (generatingPuzzle) {
            return;
        }
        soundManager.stop(SoundEffect.LOSE_CP);
        this.generatingPuzzle = true;
        this.activeVariant = variant;
        this.activeDifficulty = difficulty;
        homeView.setThemePopupOpen(false);
        homeView.setGenerating(true);

        Task<GeneratedPuzzle> generationTask = new Task<>() {
            @Override
            protected GeneratedPuzzle call() {
                return puzzleGenerator.generate(variant, difficulty);
            }
        };
        generationTask.setOnSucceeded(event -> {
            generatingPuzzle = false;
            homeView.setGenerating(false);
            GeneratedPuzzle generated = generationTask.getValue();
            session.startGameFromPuzzle(generated.getPuzzleBoard(), difficulty);
            enterActivePlayView();
        });
        generationTask.setOnFailed(event -> {
            generatingPuzzle = false;
            homeView.setGenerating(false);
            session.startNewGame(variant, difficulty);
            enterActivePlayView();
        });

        Thread worker = new Thread(generationTask, "sudoku-puzzle-generator");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Restores the previously autosaved game and enters {@link SudokuPlayView}.
     */
    public void continueSavedGame() {
        if (!hasResumableAutosave()) {
            homeView.setSavedGameAvailable(false);
            return;
        }
        try {
            session.loadFrom(storage, autosavePath);
            if (session.getStatus() == GameStatus.PAUSED) {
                session.resume();
            }
            this.activeVariant = session.getBoard().getVariantType();
            this.activeDifficulty = session.getDifficulty();
            homeView.setThemePopupOpen(false);
            enterActivePlayView();
        } catch (StorageException ex) {
            homeView.setSavedGameAvailable(false);
        }
    }

    /**
     * Opens the {@link BoardCreatorView} screen for authoring custom puzzles.
     */
    public void openBoardCreator() {
        homeView.setThemePopupOpen(false);
        if (creatorView == null) {
            creatorView = new BoardCreatorView(session, storage, appearanceState);
            creatorView.setOnBackHome(this::showHome);
            creatorView.setOnPlayBoard(difficulty -> {
                this.activeVariant = session.getBoard().getVariantType();
                this.activeDifficulty = difficulty;
                enterActivePlayView();
            });
        } else {
            creatorView.resetCreator(homeView.getSelectedVariant());
            creatorView.applyAppearance(appearanceState);
        }
        getChildren().setAll(creatorView);
    }

    /**
     * Pauses any active game and navigates back to {@link HomeView}.
     */
    public void showHome() {
        soundManager.stop(SoundEffect.LOSE_CP);
        if (session.getStatus() == GameStatus.PLAYING) {
            session.pause();
        }
        if (playView != null) {
            playView.setThemePopupOpen(false);
            playView.getGameOverlay().hideOverlay();
            playView.getBoardPane().setPausedMask(false);
        }
        homeView.setSavedGameAvailable(hasResumableAutosave());
        homeView.applyAppearance(appearanceState);
        getChildren().setAll(homeView);
    }

    /**
     * Applies and persists a new {@link ThemeAppearanceState} across {@link ThemeManager}
     * and all views.
     *
     * @param nextState updated appearance state
     */
    public void applyAppearance(ThemeAppearanceState nextState) {
        this.appearanceState = nextState;
        themeManager.applyPalette(nextState.getPalette());
        themeStore.saveQuietly(nextState);
        homeView.applyAppearance(nextState);
        if (playView != null) {
            playView.applyAppearance(nextState);
        }
        if (creatorView != null) {
            creatorView.applyAppearance(nextState);
        }
    }

    /**
     * Releases background timer resources and saves any active game on exit.
     */
    public void shutdown() {
        soundManager.stopAll();
        if (session.getStatus() == GameStatus.PLAYING) {
            session.pause();
        }
        session.removeListener(this);
        session.shutdown();
    }

    @Override
    public void onBoardChanged(AbstractSudokuBoard board) {
        Platform.runLater(() -> {
            if ((playView != null) && getChildren().contains(playView)) {
                playView.refresh(session);
            }
        });
    }

    @Override
    public void onStatusChanged(GameStatus newStatus) {
        if ((newStatus == GameStatus.WON) || (newStatus == GameStatus.LOST)) {
            clearAutosaveFile();
        }
        Platform.runLater(() -> {
            if ((playView != null) && getChildren().contains(playView)) {
                playView.syncOverlayForSession(session);
            }
            homeView.setSavedGameAvailable(hasResumableAutosave());
        });
    }

    @Override
    public void onMistakeCountChanged(int mistakes, int maxMistakes) {
        Platform.runLater(() -> {
            if ((playView != null) && getChildren().contains(playView)) {
                playView.refresh(session);
            }
        });
    }

    @Override
    public void onTimerTick(long elapsedSeconds) {
        Platform.runLater(() -> {
            if (playView != null) {
                playView.getStatusBar().setElapsedSeconds(elapsedSeconds);
            }
        });
    }

    @Override
    public void onHintGenerated(HintStep hint) {
        // Handled explicitly by the toolbar/shortcut hint trigger.
    }

    private void enterActivePlayView() {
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

    private SudokuPlayView createPlayView() {
        SudokuPlayView view = new SudokuPlayView(session, appearanceState);
        view.setOnAppearanceChanged(this::applyAppearance);
        view.getStatusBar().setOnMuteToggle(() -> toggleMute(view));
        view.getStatusBar().setMuted(soundManager.isMuted());
        view.getStatusBar().setOnThemeToggle(() ->
            view.setThemePopupOpen(!view.isThemePopupOpen()));

        view.getNumberPad().setOnNumberSelected(digit -> submitDigit(view, digit));
        view.getToolbar().setOnModeChanged(mode -> {
            session.setInputMode(mode);
            soundManager.play(SoundEffect.CLICK);
        });
        view.getToolbar().setOnImmediateErase(() -> {
            if (session.getStatus() == GameStatus.PLAYING) {
                eraseSelectedCell(view);
            }
        });

        view.getHintBanner().setOnApplyHint(() ->
            handleToolbarAction(view, ToolbarPane.Action.APPLY_HINT, () -> togglePause(view)));
        view.getHintBanner().setOnDismiss(() -> {
            view.getHintBanner().clearHint();
            view.showHintBanner(false);
            view.getBoardPane().setHintPositions(Set.of());
        });

        Runnable pauseToggle = () -> togglePause(view);
        view.getStatusBar().setOnPause(pauseToggle);
        view.getToolbar().setOnAction(action -> handleToolbarAction(view, action, pauseToggle));

        view.getGameOverlay().setOnResume(() -> {
            if (session.getStatus() == GameStatus.PAUSED) {
                soundManager.play(SoundEffect.CLICK);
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

    private void handleSceneKeyPressed(KeyEvent event) {
        Optional<ShortcutAction> resolved = KeyboardShortcutHandler.resolve(event);
        if (resolved.isEmpty()) {
            return;
        }
        ShortcutAction shortcut = resolved.get();

        if ((creatorView != null) && getChildren().contains(creatorView)) {
            if (creatorView.handleShortcut(shortcut)) {
                soundManager.play(SoundEffect.CLICK);
                event.consume();
            }
            return;
        }

        if ((playView == null) || !getChildren().contains(playView) || playView.isThemePopupOpen()) {
            return;
        }

        switch (shortcut.type()) {
            case TOGGLE_PAUSE -> {
                if ((session.getStatus() == GameStatus.PLAYING)
                        || (session.getStatus() == GameStatus.PAUSED)) {
                    soundManager.play(SoundEffect.CLICK);
                    togglePause(playView);
                    event.consume();
                }
            }
            case TOGGLE_MUTE -> {
                toggleMute(playView);
                event.consume();
            }
            case MOVE_UP -> moveSelection(playView, -1, 0, event);
            case MOVE_DOWN -> moveSelection(playView, 1, 0, event);
            case MOVE_LEFT -> moveSelection(playView, 0, -1, event);
            case MOVE_RIGHT -> moveSelection(playView, 0, 1, event);
            case DIGIT -> {
                if (session.getStatus() == GameStatus.PLAYING) {
                    submitDigit(playView, shortcut.digit());
                    event.consume();
                }
            }
            case ERASE -> {
                if (session.getStatus() == GameStatus.PLAYING) {
                    eraseSelectedCell(playView);
                    event.consume();
                }
            }
            case TOGGLE_NOTE_MODE -> {
                if (session.getStatus() == GameStatus.PLAYING) {
                    InputMode next = session.getInputMode() == InputMode.NOTE
                        ? InputMode.PEN
                        : InputMode.NOTE;
                    session.setInputMode(next);
                    playView.getToolbar().setInputMode(next);
                    soundManager.play(SoundEffect.CLICK);
                    event.consume();
                }
            }
            case UNDO -> {
                handleToolbarAction(playView, ToolbarPane.Action.UNDO, () -> togglePause(playView));
                event.consume();
            }
            case REDO -> {
                handleToolbarAction(playView, ToolbarPane.Action.REDO, () -> togglePause(playView));
                event.consume();
            }
            case HINT -> {
                handleToolbarAction(playView, ToolbarPane.Action.HINT, () -> togglePause(playView));
                event.consume();
            }
            case APPLY_HINT -> {
                handleToolbarAction(
                    playView, ToolbarPane.Action.APPLY_HINT, () -> togglePause(playView));
                event.consume();
            }
        }
    }

    private void moveSelection(SudokuPlayView view, int dRow, int dCol, KeyEvent event) {
        if (session.getStatus() != GameStatus.PLAYING) {
            return;
        }
        BoardPosition current = view.getBoardPane().getSelectedPosition();
        int row = current == null ? 0 : Math.max(0, Math.min(8, current.getRow() + dRow));
        int col = current == null ? 0 : Math.max(0, Math.min(8, current.getCol() + dCol));
        view.getBoardPane().selectCell(row, col);
        event.consume();
    }

    private void submitDigit(SudokuPlayView view, int digit) {
        if (session.getStatus() != GameStatus.PLAYING) {
            return;
        }
        BoardPosition position = view.getBoardPane().getSelectedPosition();
        if (position == null) {
            return;
        }
        int mistakesBefore = session.getMistakes();
        InputMode mode = session.getInputMode();
        session.applyInput(position.getRow(), position.getCol(), digit);
        view.getHintBanner().clearHint();
        view.showHintBanner(false);
        view.getBoardPane().setHintPositions(Set.of());
        afterBoardMutation(view, mistakesBefore, mode);
    }

    private void eraseSelectedCell(SudokuPlayView view) {
        BoardPosition position = view.getBoardPane().getSelectedPosition();
        if (position == null) {
            return;
        }
        int mistakesBefore = session.getMistakes();
        session.eraseCell(position.getRow(), position.getCol());
        view.getHintBanner().clearHint();
        view.showHintBanner(false);
        view.getBoardPane().setHintPositions(Set.of());
        afterBoardMutation(view, mistakesBefore, InputMode.ERASE);
    }

    private void toggleMute(SudokuPlayView view) {
        boolean muted = soundManager.toggleMuted();
        view.getStatusBar().setMuted(muted);
        if (!muted) {
            soundManager.play(SoundEffect.CLICK);
        }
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
        soundManager.stop(SoundEffect.LOSE_CP);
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
            soundManager.play(appearanceState.getUiTheme() == UiTheme.CP
                ? SoundEffect.LOSE_CP
                : SoundEffect.LOSE);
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

    private void clearAutosaveFile() {
        try {
            Files.deleteIfExists(autosavePath);
        } catch (IOException ignored) {
            // Non-fatal cleanup failure.
        }
    }
}
