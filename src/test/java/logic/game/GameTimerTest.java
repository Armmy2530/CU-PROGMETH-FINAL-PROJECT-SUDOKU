/*
 * Unit tests for GameTimer formatting, pause/resume/reset, and tick notifications.
 */
package logic.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Verifies {@link GameTimer} deterministic tick behavior, formatting, and lifecycle state.
 */
class GameTimerTest {

    @Test
    void testDeterministicTickListenersPauseResetAndFormatting() {
        GameTimer timer = new GameTimer();
        List<Long> ticks = new ArrayList<>();
        timer.addTickListener(ticks::add);

        assertEquals("00:00", timer.formatTime());
        assertFalse(timer.isRunning());

        timer.tickOnce();
        timer.tickOnce();
        assertEquals(2L, timer.getElapsedSeconds());
        assertEquals(List.of(1L, 2L), ticks);
        assertEquals("00:02", timer.formatTime());

        timer.setElapsedSeconds(3665L);
        assertEquals("01:01:05", timer.formatTime());

        timer.start();
        assertTrue(timer.isRunning());
        timer.pause();
        assertFalse(timer.isRunning());
        timer.reset();
        assertEquals(0L, timer.getElapsedSeconds());
        timer.shutdown();
    }

    @Test
    void testRejectsNegativeElapsedSeconds() {
        GameTimer timer = new GameTimer();
        assertThrows(IllegalArgumentException.class, () -> timer.setElapsedSeconds(-1L));
        timer.shutdown();
    }
}
