/*
 * Pure-terminal CLI and REPL for testing the Sudoku Studio logic and hint engine.
 */
package application;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import logic.board.AbstractSudokuBoard;
import logic.board.BoardPosition;
import logic.board.Difficulty;
import logic.board.VariantType;
import logic.game.GameSession;
import logic.game.GameStatus;
import logic.persistence.FileGameStorage;
import logic.persistence.GameStorage;
import logic.persistence.StorageException;
import logic.solver.HintStep;

/**
 * Interactive and one-shot terminal CLI for testing Sudoku board variants, puzzle generation,
 * step-by-step {@link logic.solver.HintEngine} explanations, undo/redo, and persistence without
 * launching JavaFX.
 */
public class SudokuCli {

    private static final int DEFAULT_TRACE_STEPS = 5;
    private static final int EXPECTED_DEMO_VARIANT_ARG = 1;
    private static final int EXPECTED_DEMO_DIFFICULTY_ARG = 2;
    private static final int EXPECTED_DEMO_STEPS_ARG = 3;

    private static final String PRESET_NAKED_SINGLE =
        "534078902672190348198300567850760420426853790013920850061537284280419635305286079";
    private static final String PRESET_HIDDEN_SINGLE =
        "030070900602005040008002007800700020000053700710920050000530080207410600040000000";
    private static final String PRESET_NAKED_PAIR =
        "504608002602000308008002060809061020020800000000920800961000280287019605345286179";
    private static final String PRESET_POINTING_PAIR =
        "504078900070195048098042507850761400400853700000924856900507084080409605045286079";
    private static final String PRESET_DIAGONAL_HIDDEN =
        "100006780000009000080020450210005807008000500500000000000000205030500901000000348";

    private final InputStream inputStream;
    private final PrintStream out;
    private final GameSession session;
    private final GameStorage storage;

    /**
     * Creates a CLI instance bound to the given input and output streams.
     *
     * @param inputStream terminal input stream
     * @param out         terminal output stream
     */
    public SudokuCli(InputStream inputStream, PrintStream out) {
        this.inputStream = inputStream;
        this.out = out;
        this.session = new GameSession();
        this.storage = new FileGameStorage();
    }

    /**
     * CLI application entry point.
     *
     * @param args optional one-shot mode flags ({@code --demo}, {@code --preset}, {@code --puzzle})
     */
    public static void main(String[] args) {
        SudokuCli cli = new SudokuCli(System.in, System.out);
        int exitCode = cli.run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /**
     * Executes either one-shot flag mode or interactive REPL mode, shutting down session
     * resources cleanly before returning.
     *
     * @param args command-line arguments
     * @return {@code 0} on success, non-zero on invalid arguments
     */
    public int run(String[] args) {
        try {
            if ((args != null) && (args.length > 0)) {
                return runOneShot(args);
            }
            runInteractiveRepl();
            return 0;
        } finally {
            session.shutdown();
        }
    }

    private int runOneShot(String[] args) {
        String mode = args[0].toLowerCase(Locale.ROOT);
        if ("--help".equals(mode) || "-h".equals(mode)) {
            printHelp();
            return 0;
        }
        if ("--demo".equals(mode)) {
            return handleDemoArgs(args);
        }
        if ("--preset".equals(mode)) {
            return handlePresetArgs(args);
        }
        if ("--puzzle".equals(mode)) {
            return handlePuzzleArgs(args);
        }
        out.println("Unknown option: " + args[0]);
        printHelp();
        return 1;
    }

    private int handleDemoArgs(String[] args) {
        if (args.length < 3) {
            out.println("Usage: --demo <standard|diagonal> <easy|medium|hard|evil> [steps]");
            return 1;
        }
        try {
            VariantType variant = parseVariant(args[EXPECTED_DEMO_VARIANT_ARG]);
            Difficulty difficulty = parseDifficulty(args[EXPECTED_DEMO_DIFFICULTY_ARG]);
            int steps = args.length > EXPECTED_DEMO_STEPS_ARG
                ? Integer.parseInt(args[EXPECTED_DEMO_STEPS_ARG])
                : DEFAULT_TRACE_STEPS;
            session.startNewGame(variant, difficulty);
            printBoardAndStatus();
            printTrace(steps);
            return 0;
        } catch (IllegalArgumentException ex) {
            out.println("Error: " + ex.getMessage());
            return 1;
        }
    }

    private int handlePresetArgs(String[] args) {
        if (args.length < 2) {
            out.println(
                "Usage: --preset <naked-single|hidden-single|naked-pair|pointing-pair|"
                    + "diagonal-hidden> [steps]"
            );
            return 1;
        }
        try {
            loadPreset(args[1]);
            printBoardAndStatus();
            if (args.length >= 3) {
                printTrace(Integer.parseInt(args[2]));
            } else {
                printSingleHint();
            }
            return 0;
        } catch (IllegalArgumentException | StorageException ex) {
            out.println("Error: " + ex.getMessage());
            return 1;
        }
    }

    private int handlePuzzleArgs(String[] args) {
        if (args.length < 2) {
            out.println(
                "Usage: --puzzle <81-char-string> [--variant standard|diagonal] [--steps N]"
            );
            return 1;
        }
        String puzzleText = args[1];
        VariantType variant = VariantType.STANDARD;
        int steps = DEFAULT_TRACE_STEPS;
        try {
            for (int index = 2; index < args.length; index++) {
                if ("--variant".equals(args[index]) && ((index + 1) < args.length)) {
                    variant = parseVariant(args[++index]);
                } else if ("--steps".equals(args[index]) && ((index + 1) < args.length)) {
                    steps = Integer.parseInt(args[++index]);
                } else {
                    throw new IllegalArgumentException("Unexpected argument: " + args[index]);
                }
            }
            AbstractSudokuBoard parsed = storage.parsePuzzleString(variant, puzzleText);
            session.startGameFromPuzzle(parsed, Difficulty.MEDIUM);
            printBoardAndStatus();
            printTrace(steps);
            return 0;
        } catch (IllegalArgumentException | IllegalStateException | StorageException ex) {
            out.println("Error: " + ex.getMessage());
            return 1;
        }
    }

    private void runInteractiveRepl() {
        session.startNewGame(VariantType.STANDARD, Difficulty.EASY);
        out.println("Sudoku Studio Hint & Logic CLI (type 'help' for commands, 'quit' to exit)");
        printBoardAndStatus();

        try (Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8)) {
            while (true) {
                out.print("sudoku> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (!dispatchCommand(line)) {
                    break;
                }
            }
        }
    }

    private boolean dispatchCommand(String line) {
        String[] tokens = line.split("\\s+");
        String cmd = tokens[0].toLowerCase(Locale.ROOT);
        try {
            switch (cmd) {
                case "quit", "exit" -> {
                    out.println("Goodbye.");
                    return false;
                }
                case "help" -> printHelp();
                case "show" -> printBoardAndStatus();
                case "new" -> executeNewCommand(tokens);
                case "preset" -> executePresetCommand(tokens);
                case "loadstr" -> executeLoadStringCommand(tokens);
                case "candidates" -> executeCandidatesCommand(tokens);
                case "hint" -> printSingleHint();
                case "apply" -> executeApplyHintCommand();
                case "trace" -> executeTraceCommand(tokens);
                case "set" -> executeSetCommand(tokens);
                case "note" -> executeNoteCommand(tokens);
                case "erase" -> executeEraseCommand(tokens);
                case "undo" -> executeUndoCommand();
                case "redo" -> executeRedoCommand();
                case "solve" -> executeSolveCommand();
                case "save" -> executeSaveCommand(tokens);
                case "load" -> executeLoadCommand(tokens);
                default -> out.println("Unknown command '" + cmd + "'. Type 'help'.");
            }
        } catch (IllegalArgumentException | IllegalStateException | StorageException ex) {
            out.println("Error: " + ex.getMessage());
        }
        return true;
    }

    private void executeNewCommand(String[] tokens) {
        VariantType variant = tokens.length >= 2 ? parseVariant(tokens[1]) : VariantType.STANDARD;
        Difficulty difficulty = tokens.length >= 3 ? parseDifficulty(tokens[2]) : Difficulty.EASY;
        session.startNewGame(variant, difficulty);
        printBoardAndStatus();
    }

    private void executePresetCommand(String[] tokens) throws StorageException {
        if (tokens.length < 2) {
            out.println(
                "Usage: preset <naked-single|hidden-single|naked-pair|pointing-pair|"
                    + "diagonal-hidden>"
            );
            return;
        }
        loadPreset(tokens[1]);
        printBoardAndStatus();
    }

    private void executeLoadStringCommand(String[] tokens) throws StorageException {
        if (tokens.length < 3) {
            out.println("Usage: loadstr <standard|diagonal> <81-char-string>");
            return;
        }
        VariantType variant = parseVariant(tokens[1]);
        AbstractSudokuBoard board = storage.parsePuzzleString(variant, tokens[2]);
        session.startGameFromPuzzle(board, Difficulty.MEDIUM);
        printBoardAndStatus();
    }

    private void executeCandidatesCommand(String[] tokens) {
        if (tokens.length < 3) {
            out.println("Usage: candidates <row 1-9> <col 1-9>");
            return;
        }
        int row = parseOneBasedCoord(tokens[1]);
        int col = parseOneBasedCoord(tokens[2]);
        AbstractSudokuBoard board = session.getBoard();
        BoardPosition pos = new BoardPosition(row, col);
        Set<Integer> candidates = board.getCandidates(row, col);
        Set<Integer> notes = board.getCell(pos).getNotes();
        out.println(
            pos.toDisplayLabel()
                + " -> value=" + board.getValue(row, col)
                + ", legalCandidates=" + candidates
                + ", notes=" + notes
        );
    }

    private void executeApplyHintCommand() {
        Optional<HintStep> applied = session.requestAndApplyHint();
        if (applied.isEmpty()) {
            out.println("No hint could be applied (board solved, conflicting, or not playing).");
            return;
        }
        out.println(applied.get().toDetailedString());
        printBoardAndStatus();
    }

    private void executeTraceCommand(String[] tokens) {
        int steps = tokens.length >= 2 ? Integer.parseInt(tokens[1]) : DEFAULT_TRACE_STEPS;
        printTrace(steps);
    }

    private void executeSetCommand(String[] tokens) {
        if (tokens.length < 4) {
            out.println("Usage: set <row 1-9> <col 1-9> <digit 1-9>");
            return;
        }
        int row = parseOneBasedCoord(tokens[1]);
        int col = parseOneBasedCoord(tokens[2]);
        int digit = Integer.parseInt(tokens[3]);
        if (session.placeDigit(row, col, digit)) {
            printBoardAndStatus();
        } else {
            out.println("Move rejected (fixed cell, unchanged, or game not active).");
        }
    }

    private void executeNoteCommand(String[] tokens) {
        if (tokens.length < 4) {
            out.println("Usage: note <row 1-9> <col 1-9> <digit 1-9>");
            return;
        }
        int row = parseOneBasedCoord(tokens[1]);
        int col = parseOneBasedCoord(tokens[2]);
        int digit = Integer.parseInt(tokens[3]);
        if (session.toggleNote(row, col, digit)) {
            out.println("Toggled note " + digit + " at R" + (row + 1) + "C" + (col + 1));
        } else {
            out.println("Note rejected (cell fixed or already filled).");
        }
    }

    private void executeEraseCommand(String[] tokens) {
        if (tokens.length < 3) {
            out.println("Usage: erase <row 1-9> <col 1-9>");
            return;
        }
        int row = parseOneBasedCoord(tokens[1]);
        int col = parseOneBasedCoord(tokens[2]);
        if (session.eraseCell(row, col)) {
            printBoardAndStatus();
        } else {
            out.println("Nothing to erase (or cell is fixed).");
        }
    }

    private void executeUndoCommand() {
        if (session.undo()) {
            printBoardAndStatus();
        } else {
            out.println("Nothing to undo.");
        }
    }

    private void executeRedoCommand() {
        if (session.redo()) {
            printBoardAndStatus();
        } else {
            out.println("Nothing to redo.");
        }
    }

    private void executeSolveCommand() {
        if (session.solveBoard()) {
            printBoardAndStatus();
        } else {
            out.println("Cannot solve board in current state.");
        }
    }

    private void executeSaveCommand(String[] tokens) throws StorageException {
        if (tokens.length < 2) {
            out.println("Usage: save <file-path>");
            return;
        }
        session.saveTo(storage, Path.of(tokens[1]));
        out.println("Saved session to " + tokens[1]);
    }

    private void executeLoadCommand(String[] tokens) throws StorageException {
        if (tokens.length < 2) {
            out.println("Usage: load <file-path>");
            return;
        }
        session.loadFrom(storage, Path.of(tokens[1]));
        printBoardAndStatus();
    }

    private void loadPreset(String presetName) throws StorageException {
        String key = presetName.toLowerCase(Locale.ROOT);
        VariantType variant = VariantType.STANDARD;
        String puzzleString;
        switch (key) {
            case "naked-single" -> puzzleString = PRESET_NAKED_SINGLE;
            case "hidden-single" -> puzzleString = PRESET_HIDDEN_SINGLE;
            case "naked-pair" -> puzzleString = PRESET_NAKED_PAIR;
            case "pointing-pair" -> puzzleString = PRESET_POINTING_PAIR;
            case "diagonal-hidden" -> {
                variant = VariantType.DIAGONAL;
                puzzleString = PRESET_DIAGONAL_HIDDEN;
            }
            default -> throw new IllegalArgumentException("Unknown preset: " + presetName);
        }
        AbstractSudokuBoard board = storage.parsePuzzleString(variant, puzzleString);
        session.startGameFromPuzzle(board, Difficulty.MEDIUM);
    }

    private void printBoardAndStatus() {
        AbstractSudokuBoard board = session.getBoard();
        out.println();
        out.println(board.toPrettyString());
        out.println(
            "Variant: " + board.getVariantType().getDisplayName()
                + " | Difficulty: " + session.getDifficulty().getDisplayName()
                + " | Status: " + session.getStatus()
        );
        out.println(
            "Mistakes: " + session.getMistakes() + "/" + session.getMaxMistakes()
                + " | Hints Used: " + session.getHintsUsed()
                + " | Empty Cells: " + board.countEmptyCells()
                + " | Time: " + session.getFormattedTime()
        );
        out.println("Remaining: " + formatRemainingCounts(board.getRemainingDigitCounts()));
        if (session.getStatus() == GameStatus.WON) {
            out.println("*** PUZZLE SOLVED! ***");
        } else if (session.getStatus() == GameStatus.LOST) {
            out.println("*** GAME OVER (Mistake limit reached) ***");
        }
    }

    private String formatRemainingCounts(Map<Integer, Integer> remaining) {
        StringBuilder outStr = new StringBuilder();
        boolean first = true;
        for (Map.Entry<Integer, Integer> entry : remaining.entrySet()) {
            if (!first) {
                outStr.append(" ");
            }
            outStr.append(entry.getKey()).append(':').append(entry.getValue());
            first = false;
        }
        return outStr.toString();
    }

    private void printSingleHint() {
        Optional<HintStep> hintOpt = session.requestHint();
        if (hintOpt.isEmpty()) {
            out.println("No hint available (puzzle solved or has conflicts).");
            return;
        }
        out.println("--- Hint ---");
        out.println(hintOpt.get().toDetailedString());
    }

    private void printTrace(int maxSteps) {
        List<HintStep> trace = session.getHintEngine().traceSolutionHints(
            session.getBoard(),
            maxSteps
        );
        if (trace.isEmpty()) {
            out.println("No deductions available (already solved or conflicting).");
            return;
        }
        out.println("--- Hint Trace (" + trace.size() + " step(s)) ---");
        for (int index = 0; index < trace.size(); index++) {
            out.println("Step " + (index + 1) + ":");
            out.println(trace.get(index).toDetailedString());
        }
    }

    private VariantType parseVariant(String raw) {
        return VariantType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    }

    private Difficulty parseDifficulty(String raw) {
        return Difficulty.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    }

    private int parseOneBasedCoord(String raw) {
        int oneBased = Integer.parseInt(raw.trim());
        int zeroBased = oneBased - 1;
        if (!session.getBoard().isInBounds(zeroBased, zeroBased)) {
            throw new IllegalArgumentException(
                "Coordinate must be between 1 and " + session.getBoard().getSize()
            );
        }
        return zeroBased;
    }

    private void printHelp() {
        out.println("One-shot CLI flags:");
        out.println("  --demo <standard|diagonal> <easy|medium|hard|evil> [steps]");
        out.println(
            "  --preset <naked-single|hidden-single|naked-pair|pointing-pair|diagonal-hidden>"
                + " [steps]"
        );
        out.println("  --puzzle <81-char-string> [--variant standard|diagonal] [--steps N]");
        out.println("Interactive REPL commands:");
        out.println("  new <standard|diagonal> <easy|medium|hard|evil>");
        out.println("  preset <name>             Load curated strategy test puzzle");
        out.println("  loadstr <variant> <81ch>  Load custom 81-char puzzle string");
        out.println("  show                      Display board and counters");
        out.println("  candidates <row> <col>    Show legal candidates & notes (1-based)");
        out.println("  hint                      Explain next deduction without modifying board");
        out.println("  apply                     Apply next hint step (undoable)");
        out.println("  trace [steps]             Trace sequential hint steps");
        out.println("  set <row> <col> <digit>   Place digit (1-based)");
        out.println("  note <row> <col> <digit>  Toggle pencil note (1-based)");
        out.println("  erase <row> <col>         Erase cell value & notes");
        out.println("  undo / redo / solve       History & solver controls");
        out.println("  save <path> / load <path> File persistence");
        out.println("  quit                      Exit CLI");
    }
}
