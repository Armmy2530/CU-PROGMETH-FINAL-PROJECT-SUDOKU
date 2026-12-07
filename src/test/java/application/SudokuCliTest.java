/*
 * Unit tests for the terminal Hint & Logic CLI (application.SudokuCli).
 */
package application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Verifies one-shot flags and interactive REPL hint testing in {@link SudokuCli}.
 */
class SudokuCliTest {

    @Test
    void testOneShotPresetDiagonalHiddenAndNakedPair() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        SudokuCli cli = new SudokuCli(
            new ByteArrayInputStream(new byte[0]),
            new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );

        int code1 = cli.run(new String[] {"--preset", "diagonal-hidden"});
        assertEquals(0, code1);
        String out1 = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out1.contains("Hidden Single"));
        assertTrue(out1.contains("Main Diagonal"));

        buffer.reset();
        int code2 = cli.run(new String[] {"--preset", "naked-pair"});
        assertEquals(0, code2);
        String out2 = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out2.contains("Naked Pair"));
    }

    @Test
    void testOneShotDemoAndErrorExitCode() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        SudokuCli cli = new SudokuCli(
            new ByteArrayInputStream(new byte[0]),
            new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );

        int demoCode = cli.run(new String[] {"--demo", "standard", "easy", "2"});
        assertEquals(0, demoCode);
        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("Hint Trace"));

        int badCode = cli.run(new String[] {"--unknown-flag"});
        assertEquals(1, badCode);
    }

    @Test
    void testInteractiveReplPresetHintApplyAndQuit() {
        String script = String.join(
            System.lineSeparator(),
            "preset naked-single",
            "candidates 1 4",
            "hint",
            "apply",
            "undo",
            "quit"
        ) + System.lineSeparator();

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        SudokuCli cli = new SudokuCli(
            new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
            new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );

        int code = cli.run(new String[0]);
        assertEquals(0, code);
        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("R1C4 -> value=0"));
        assertTrue(out.contains("Naked Single"));
        assertTrue(out.contains("Goodbye."));
    }
}
