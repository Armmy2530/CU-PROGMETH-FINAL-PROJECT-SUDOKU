/*
 * Central game-session orchestrator coordinating board variants, solvers, hints,
 * undo/redo commands, timer, mistakes, autosave, and observer notifications.
 */
package logic.game;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Cell;
import logic.board.Difficulty;
import logic.board.StandardSudokuBoard;
import logic.board.VariantType;
import logic.command.ApplyHintCommand;
import logic.command.CommandHistory;
import logic.command.EraseCellCommand;
import logic.command.SetValueCommand;
import logic.command.ToggleNoteCommand;
import logic.persistence.GameSnapshot;
import logic.persistence.GameStorage;
import logic.persistence.StorageException;
import logic.solver.BacktrackingSolver;
import logic.solver.GeneratedPuzzle;
import logic.solver.HintEngine;
import logic.solver.HintStep;
import logic.solver.PuzzleGenerator;
import logic.solver.SudokuSolver;

/**
 * Pure-Java stateful game controller managing active Sudoku sessions and Board Creator mode.
 */
public class GameSession {

    private static final int UNIQUE_SOLUTION_CHECK_LIMIT = 2;

    private final SudokuSolver solver;
    private final HintEngine hintEngine;
    private final PuzzleGenerator puzzleGenerator;
    private final CommandHistory commandHistory;
    private final GameTimer timer;
    private final List<GameStateListener> listeners;

    private AbstractSudokuBoard board;
    private AbstractSudokuBoard solutionBoard;
    private Difficulty difficulty;
    private GameStatus status;
    private InputMode inputMode;
    private int mistakes;
    private int maxMistakes;
    private int hintsUsed;
    private GameStorage autosaveStorage;
    private Path autosavePath;
    private String lastAutosaveError;

    /**
     * Creates a new {@code GameSession} with default solver, hint engine, generator, and timer.
     */
    public GameSession() {
        this(
            new BacktrackingSolver(),
            new HintEngine(),
            new PuzzleGenerator(),
            new GameTimer()
        );
    }

    /**
     * Creates a {@code GameSession} with injected dependencies for deterministic testing.
     *
     * @param solver          Sudoku solver instance
     * @param hintEngine      hint deduction engine
     * @param puzzleGenerator puzzle generator
     * @param timer           gameplay timer
     * @throws IllegalArgumentException if any dependency is null
     */
    public GameSession(
        SudokuSolver solver,
        HintEngine hintEngine,
        PuzzleGenerator puzzleGenerator,
        GameTimer timer
    ) {
        if ((solver == null)
            || (hintEngine == null)
            || (puzzleGenerator == null)
            || (timer == null)) {
            throw new IllegalArgumentException("Session dependencies must not be null");
        }
        this.solver = solver;
        this.hintEngine = hintEngine;
        this.puzzleGenerator = puzzleGenerator;
        this.commandHistory = new CommandHistory();
        this.timer = timer;
        this.listeners = new java.util.concurrent.CopyOnWriteArrayList<>();

        this.board = new StandardSudokuBoard();
        this.difficulty = Difficulty.EASY;
        this.status = GameStatus.NOT_STARTED;
        this.inputMode = InputMode.PEN;
        this.maxMistakes = Difficulty.EASY.getDefaultMistakeLimit();
        this.timer.addTickListener(this::notifyTimerTick);
    }

    /**
     * Generates and starts a fresh game for the specified variant and difficulty.
     *
     * @param variant    board variant
     * @param difficulty difficulty preset
     */
    public void startNewGame(VariantType variant, Difficulty difficulty) {
        if ((variant == null) || (difficulty == null)) {
            throw new IllegalArgumentException("VariantType and Difficulty must not be null");
        }
        GeneratedPuzzle generated = puzzleGenerator.generate(variant, difficulty);
        this.board = generated.getPuzzleBoard();
        this.solutionBoard = generated.getSolutionBoard();
        initializePlayingState(difficulty);
    }

    /**
     * Starts a game using an existing puzzle board (computing and caching its solution).
     *
     * @param puzzleBoard initial puzzle board
     * @param difficulty  difficulty setting governing mistake limits
     * @throws IllegalArgumentException if {@code puzzleBoard} or {@code difficulty} is null
     * @throws IllegalStateException    if {@code puzzleBoard} has conflicts or no valid solution
     */
    public void startGameFromPuzzle(AbstractSudokuBoard puzzleBoard, Difficulty difficulty) {
        if ((puzzleBoard == null) || (difficulty == null)) {
            throw new IllegalArgumentException("Puzzle board and Difficulty must not be null");
        }
        if (puzzleBoard.hasAnyConflict()) {
            throw new IllegalStateException("Puzzle board contains rule conflicts");
        }
        AbstractSudokuBoard working = puzzleBoard.copy();
        lockNonZeroCells(working);
        Optional<AbstractSudokuBoard> solved = solver.findSolution(working);
        if (solved.isEmpty()) {
            throw new IllegalStateException("Puzzle board has no valid solution");
        }
        this.board = working;
        this.solutionBoard = solved.get();
        initializePlayingState(difficulty);
    }

    /**
     * Enters Board Creator mode with an empty editable board of the requested variant.
     *
     * @param variant board variant to create
     * @throws IllegalArgumentException if {@code variant} is null
     */
    public void enterBoardCreator(VariantType variant) {
        if (variant == null) {
            throw new IllegalArgumentException("VariantType must not be null");
        }
        this.timer.reset();
        this.commandHistory.clear();
        this.board = variant.createEmptyBoard();
        this.solutionBoard = null;
        this.mistakes = 0;
        this.hintsUsed = 0;
        this.status = GameStatus.CREATING_BOARD;
        notifyBoardChanged();
        notifyStatusChanged();
    }

    /**
     * Edits a cell directly while in {@link GameStatus#CREATING_BOARD} mode.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param value digit in {@code [0, board.getSize()]}
     * @throws IllegalStateException if session is not in {@link GameStatus#CREATING_BOARD} mode
     */
    public void setCreatorCell(int row, int col, int value) {
        if (status != GameStatus.CREATING_BOARD) {
            throw new IllegalStateException("Not currently in Board Creator mode");
        }
        board.getCell(row, col).forceSetValue(value, false);
        notifyBoardChanged();
    }

    /**
     * Validates the current Board Creator puzzle for conflicts, solvability, and uniqueness.
     *
     * @return immutable {@link BoardValidationResult}
     */
    public BoardValidationResult validateCreatorBoard() {
        int clueCount = board.countFilledCells();
        Set<BoardPosition> conflicts = board.getAllConflictingPositions();
        if (!conflicts.isEmpty()) {
            return new BoardValidationResult(
                false,
                false,
                false,
                clueCount,
                conflicts,
                "Board contains " + conflicts.size() + " conflicting cell(s)."
            );
        }
        int solutions = solver.countSolutions(board, UNIQUE_SOLUTION_CHECK_LIMIT);
        if (solutions == 0) {
            return new BoardValidationResult(
                false,
                false,
                false,
                clueCount,
                Set.of(),
                "Board has no valid solution."
            );
        }
        if (solutions > 1) {
            return new BoardValidationResult(
                false,
                true,
                false,
                clueCount,
                Set.of(),
                "Board is solvable but has multiple solutions."
            );
        }
        return new BoardValidationResult(
            true,
            true,
            true,
            clueCount,
            Set.of(),
            "Board is valid with a unique solution (" + clueCount + " clues)."
        );
    }

    /**
     * Locks non-empty cells in the creator board as fixed clues and starts gameplay.
     *
     * @param difficulty difficulty setting for mistake limits
     * @throws IllegalStateException if not in creator mode or board is invalid/unsolvable
     */
    public void playCreatorBoard(Difficulty difficulty) {
        if (status != GameStatus.CREATING_BOARD) {
            throw new IllegalStateException("Not currently in Board Creator mode");
        }
        startGameFromPuzzle(board, difficulty);
    }

    /**
     * Places {@code digit} at {@code (row, col)} via {@link SetValueCommand}, updating
     * mistakes, win/loss transitions, autosave, and observers.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param digit digit to place, or {@link Cell#EMPTY_VALUE} to erase
     * @return {@code true} if the board changed
     */
    public boolean placeDigit(int row, int col, int digit) {
        if (status != GameStatus.PLAYING) {
            return false;
        }
        if (digit == Cell.EMPTY_VALUE) {
            return eraseCell(row, col);
        }
        BoardPosition pos = new BoardPosition(row, col);
        if (!commandHistory.executeCommand(new SetValueCommand(board, pos, digit))) {
            return false;
        }
        evaluatePlacementOutcome(row, col, digit);
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Toggles a pencil-mark candidate note at {@code (row, col)} via {@link ToggleNoteCommand}.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param digit candidate digit
     * @return {@code true} if the note changed
     */
    public boolean toggleNote(int row, int col, int digit) {
        if (status != GameStatus.PLAYING) {
            return false;
        }
        BoardPosition pos = new BoardPosition(row, col);
        if (!commandHistory.executeCommand(new ToggleNoteCommand(board, pos, digit))) {
            return false;
        }
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Clears the cell's value and pencil notes at {@code (row, col)} via {@link EraseCellCommand}.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     * @return {@code true} if the cell changed
     */
    public boolean eraseCell(int row, int col) {
        if (status != GameStatus.PLAYING) {
            return false;
        }
        BoardPosition pos = new BoardPosition(row, col);
        if (!commandHistory.executeCommand(new EraseCellCommand(board, pos))) {
            return false;
        }
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Dispatches input to {@link #placeDigit}, {@link #toggleNote}, or {@link #eraseCell}
     * according to {@link #getInputMode()}.
     *
     * @param row   0-based row index
     * @param col   0-based column index
     * @param digit input digit
     * @return {@code true} if the board changed
     */
    public boolean applyInput(int row, int col, int digit) {
        if (inputMode == InputMode.ERASE) {
            return eraseCell(row, col);
        }
        if (inputMode == InputMode.NOTE) {
            return toggleNote(row, col, digit);
        }
        return placeDigit(row, col, digit);
    }

    /**
     * Undoes the most recent reversible command while playing.
     *
     * @return {@code true} if an action was undone
     */
    public boolean undo() {
        if ((status != GameStatus.PLAYING) || !commandHistory.undo()) {
            return false;
        }
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Re-applies the most recently undone command while playing.
     *
     * @return {@code true} if an action was redone
     */
    public boolean redo() {
        if ((status != GameStatus.PLAYING) || !commandHistory.redo()) {
            return false;
        }
        checkVictoryAfterChange();
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Returns whether undo is currently available.
     *
     * @return {@code true} if undo is enabled
     */
    public boolean canUndo() {
        return (status == GameStatus.PLAYING) && commandHistory.canUndo();
    }

    /**
     * Returns whether redo is currently available.
     *
     * @return {@code true} if redo is enabled
     */
    public boolean canRedo() {
        return (status == GameStatus.PLAYING) && commandHistory.canRedo();
    }

    /**
     * Requests a non-destructive next hint from {@link HintEngine} and notifies listeners.
     *
     * @return generated {@link HintStep}, or empty if not playing/conflicting/solved
     */
    public Optional<HintStep> requestHint() {
        if (status != GameStatus.PLAYING) {
            return Optional.empty();
        }
        Optional<HintStep> hint = hintEngine.findHint(board);
        if (hint.isPresent()) {
            hintsUsed++;
            notifyHintGenerated(hint.get());
            performAutosaveIfConfigured();
        }
        return hint;
    }

    /**
     * Finds the next hint and applies it reversibly to the board via {@link ApplyHintCommand}.
     *
     * @return applied {@link HintStep}, or empty if none applied
     */
    public Optional<HintStep> requestAndApplyHint() {
        if (status != GameStatus.PLAYING) {
            return Optional.empty();
        }
        Optional<HintStep> hintOpt = hintEngine.findHint(board);
        if (hintOpt.isEmpty()) {
            return Optional.empty();
        }
        HintStep step = hintOpt.get();
        hintsUsed++;
        commandHistory.executeCommand(new ApplyHintCommand(board, step));
        notifyHintGenerated(step);
        checkVictoryAfterChange();
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return Optional.of(step);
    }

    /**
     * Solves any remaining empty cells during active play and marks the game won if solved.
     *
     * @return {@code true} if solved completely
     */
    public boolean solveBoard() {
        if ((status != GameStatus.PLAYING) || !solver.solve(board)) {
            return false;
        }
        checkVictoryAfterChange();
        notifyBoardChanged();
        performAutosaveIfConfigured();
        return true;
    }

    /**
     * Pauses an active game and stops the timer tick.
     */
    public void pause() {
        if (status == GameStatus.PLAYING) {
            timer.pause();
            this.status = GameStatus.PAUSED;
            notifyStatusChanged();
            performAutosaveIfConfigured();
        }
    }

    /**
     * Resumes a paused game and restarts the timer tick.
     */
    public void resume() {
        if (status == GameStatus.PAUSED) {
            this.status = GameStatus.PLAYING;
            timer.resume();
            notifyStatusChanged();
            performAutosaveIfConfigured();
        }
    }

    /**
     * Clears all user-entered values and notes while preserving initial fixed clues.
     */
    public void restartCurrentPuzzle() {
        int size = board.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Cell cell = board.getCell(row, col);
                if (!cell.isFixed()) {
                    cell.forceSetValue(Cell.EMPTY_VALUE, false);
                    cell.clearNotes();
                }
            }
        }
        initializePlayingState(difficulty);
    }

    /**
     * Captures the current session state into an immutable {@link GameSnapshot}.
     *
     * @return snapshot of this session
     */
    public GameSnapshot createSnapshot() {
        return GameSnapshot.fromBoard(
            board,
            solutionBoard,
            difficulty,
            status.name(),
            mistakes,
            maxMistakes,
            hintsUsed,
            timer.getElapsedSeconds()
        );
    }

    /**
     * Restores this session from a previously persisted {@link GameSnapshot}.
     *
     * @param snapshot snapshot to restore
     * @throws IllegalArgumentException if {@code snapshot} is null or has an unknown status
     */
    public void restoreFromSnapshot(GameSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("Snapshot must not be null");
        }
        this.board = snapshot.toBoard();
        this.solutionBoard = snapshot.toSolutionBoard();
        if ((this.solutionBoard == null) && !this.board.hasAnyConflict()) {
            this.solutionBoard = solver.findSolution(this.board).orElse(null);
        }
        this.difficulty = snapshot.getDifficulty();
        this.mistakes = snapshot.getMistakes();
        this.maxMistakes = snapshot.getMaxMistakes();
        this.hintsUsed = snapshot.getHintsUsed();
        this.commandHistory.clear();

        GameStatus restoredStatus = GameStatus.valueOf(snapshot.getStatusName());
        this.status = restoredStatus;
        this.timer.reset();
        this.timer.setElapsedSeconds(snapshot.getElapsedSeconds());
        if (restoredStatus == GameStatus.PLAYING) {
            this.timer.start();
        }
        notifyBoardChanged();
        notifyStatusChanged();
        notifyMistakesChanged();
        notifyTimerTick(timer.getElapsedSeconds());
    }

    /**
     * Configures automatic saving after state transitions and moves.
     *
     * @param storage      storage backend (null disables autosave)
     * @param autosavePath destination path (null disables autosave)
     */
    public void configureAutosave(GameStorage storage, Path autosavePath) {
        this.autosaveStorage = storage;
        this.autosavePath = autosavePath;
        this.lastAutosaveError = null;
    }

    /**
     * Saves the current session snapshot explicitly to {@code filePath}.
     *
     * @param storage  storage backend
     * @param filePath target file path
     * @throws StorageException if saving fails
     */
    public void saveTo(GameStorage storage, Path filePath) throws StorageException {
        if (storage == null) {
            throw new StorageException("GameStorage must not be null");
        }
        storage.saveGame(createSnapshot(), filePath);
    }

    /**
     * Loads and restores a session snapshot from {@code filePath}.
     *
     * @param storage  storage backend
     * @param filePath source file path
     * @throws StorageException if loading fails
     */
    public void loadFrom(GameStorage storage, Path filePath) throws StorageException {
        if (storage == null) {
            throw new StorageException("GameStorage must not be null");
        }
        GameSnapshot snapshot = storage.loadGame(filePath);
        restoreFromSnapshot(snapshot);
    }

    /**
     * Registers a {@link GameStateListener} observer.
     *
     * @param listener listener to add
     */
    public void addListener(GameStateListener listener) {
        if ((listener != null) && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Unregisters a {@link GameStateListener} observer.
     *
     * @param listener listener to remove
     */
    public void removeListener(GameStateListener listener) {
        listeners.remove(listener);
    }

    /**
     * Returns the active board instance.
     *
     * @return current board
     */
    public AbstractSudokuBoard getBoard() {
        return board;
    }

    /**
     * Returns a defensive copy of the solved board, or {@code null} if not available.
     *
     * @return solved board copy or {@code null}
     */
    public AbstractSudokuBoard getSolutionBoard() {
        return solutionBoard == null ? null : solutionBoard.copy();
    }

    /**
     * Returns the active difficulty preset.
     *
     * @return current {@link Difficulty}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the current session lifecycle status.
     *
     * @return current {@link GameStatus}
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Returns the active input mode.
     *
     * @return current {@link InputMode}
     */
    public InputMode getInputMode() {
        return inputMode;
    }

    /**
     * Switches the active input mode.
     *
     * @param inputMode new {@link InputMode}
     * @throws IllegalArgumentException if {@code inputMode} is null
     */
    public void setInputMode(InputMode inputMode) {
        if (inputMode == null) {
            throw new IllegalArgumentException("InputMode must not be null");
        }
        this.inputMode = inputMode;
    }

    /**
     * Returns the number of mistakes recorded in this session.
     *
     * @return mistake count
     */
    public int getMistakes() {
        return mistakes;
    }

    /**
     * Returns the maximum mistakes allowed before game over.
     *
     * @return mistake limit
     */
    public int getMaxMistakes() {
        return maxMistakes;
    }

    /**
     * Updates the mistake limit for the current session.
     *
     * @param maxMistakes positive mistake limit
     * @throws IllegalArgumentException if {@code maxMistakes < 1}
     */
    public void setMaxMistakes(int maxMistakes) {
        if (maxMistakes < 1) {
            throw new IllegalArgumentException("maxMistakes must be >= 1");
        }
        this.maxMistakes = maxMistakes;
        notifyMistakesChanged();
    }

    /**
     * Returns the number of hints requested or applied in this session.
     *
     * @return hint usage count
     */
    public int getHintsUsed() {
        return hintsUsed;
    }

    /**
     * Returns total elapsed gameplay seconds.
     *
     * @return elapsed seconds
     */
    public long getElapsedSeconds() {
        return timer.getElapsedSeconds();
    }

    /**
     * Returns the formatted elapsed duration string.
     *
     * @return formatted duration ({@code MM:SS} or {@code HH:MM:SS})
     */
    public String getFormattedTime() {
        return timer.formatTime();
    }

    /**
     * Returns the {@link HintEngine} backing this session.
     *
     * @return hint engine
     */
    public HintEngine getHintEngine() {
        return hintEngine;
    }

    /**
     * Returns the {@link GameTimer} backing this session.
     *
     * @return game timer
     */
    public GameTimer getTimer() {
        return timer;
    }

    /**
     * Returns the most recent autosave error message if autosave failed, or {@code null}.
     *
     * @return autosave error text or {@code null}
     */
    public String getLastAutosaveError() {
        return lastAutosaveError;
    }

    /**
     * Stops the session timer and releases background executor resources.
     */
    public void shutdown() {
        timer.shutdown();
    }

    private void initializePlayingState(Difficulty targetDifficulty) {
        this.difficulty = targetDifficulty;
        this.maxMistakes = targetDifficulty.getDefaultMistakeLimit();
        this.mistakes = 0;
        this.hintsUsed = 0;
        this.commandHistory.clear();
        this.status = GameStatus.PLAYING;
        this.timer.reset();
        this.timer.start();

        notifyBoardChanged();
        notifyStatusChanged();
        notifyMistakesChanged();
        notifyTimerTick(0L);
        performAutosaveIfConfigured();
    }

    private void lockNonZeroCells(AbstractSudokuBoard targetBoard) {
        int size = targetBoard.getSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int val = targetBoard.getValue(row, col);
                targetBoard.setFixedClue(row, col, val);
            }
        }
    }

    private void evaluatePlacementOutcome(int row, int col, int digit) {
        boolean isMistake;
        if (solutionBoard != null) {
            isMistake = (digit != solutionBoard.getValue(row, col));
        } else {
            isMistake = !board.getConflictingPositions(row, col).isEmpty();
        }
        if (isMistake) {
            mistakes++;
            notifyMistakesChanged();
            if (mistakes >= maxMistakes) {
                this.status = GameStatus.LOST;
                this.timer.pause();
                notifyStatusChanged();
                notifyGameCompleted(false);
                return;
            }
        }
        checkVictoryAfterChange();
    }

    private void checkVictoryAfterChange() {
        if ((status == GameStatus.PLAYING) && board.isSolved()) {
            this.status = GameStatus.WON;
            this.timer.pause();
            notifyStatusChanged();
            notifyGameCompleted(true);
        }
    }

    private void performAutosaveIfConfigured() {
        if ((autosaveStorage == null) || (autosavePath == null)) {
            return;
        }
        try {
            autosaveStorage.saveGame(createSnapshot(), autosavePath);
            this.lastAutosaveError = null;
        } catch (StorageException ex) {
            this.lastAutosaveError = ex.getMessage();
        }
    }

    private void notifyBoardChanged() {
        for (GameStateListener listener : listeners) {
            listener.onBoardChanged(board);
        }
    }

    private void notifyStatusChanged() {
        for (GameStateListener listener : listeners) {
            listener.onStatusChanged(status);
        }
    }

    private void notifyMistakesChanged() {
        for (GameStateListener listener : listeners) {
            listener.onMistakeCountChanged(mistakes, maxMistakes);
        }
    }

    private void notifyTimerTick(long elapsedSeconds) {
        for (GameStateListener listener : listeners) {
            listener.onTimerTick(elapsedSeconds);
        }
    }

    private void notifyHintGenerated(HintStep hint) {
        for (GameStateListener listener : listeners) {
            listener.onHintGenerated(hint);
        }
    }

    private void notifyGameCompleted(boolean isVictory) {
        long elapsed = timer.getElapsedSeconds();
        for (GameStateListener listener : listeners) {
            listener.onGameCompleted(isVictory, elapsed, mistakes);
        }
    }
}
