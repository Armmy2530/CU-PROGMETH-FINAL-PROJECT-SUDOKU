/*
 * Thread-safe game timer backed by a daemon ScheduledExecutorService.
 */
package logic.game;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongConsumer;

/**
 * Pure-Java gameplay timer tracking elapsed seconds with start, pause, resume, reset,
 * and deterministic single-tick testing support.
 */
public class GameTimer {

    private static final long SECONDS_PER_MINUTE = 60L;
    private static final long SECONDS_PER_HOUR = 3600L;

    private final AtomicLong elapsedSeconds;
    private final AtomicBoolean running;
    private final List<LongConsumer> tickListeners;
    private final Object scheduleLock;
    private ScheduledExecutorService executor;
    private ScheduledFuture<?> scheduledTask;

    /**
     * Creates a stopped {@code GameTimer} initialized to zero elapsed seconds.
     */
    public GameTimer() {
        this.elapsedSeconds = new AtomicLong(0L);
        this.running = new AtomicBoolean(false);
        this.tickListeners = new CopyOnWriteArrayList<>();
        this.scheduleLock = new Object();
    }

    /**
     * Starts (or resumes) the 1-second background timer ticker.
     */
    public void start() {
        synchronized (scheduleLock) {
            ensureScheduled();
            running.set(true);
        }
    }

    /**
     * Pauses the timer without resetting elapsed seconds.
     */
    public void pause() {
        running.set(false);
    }

    /**
     * Resumes the timer from its current elapsed seconds.
     */
    public void resume() {
        start();
    }

    /**
     * Stops the timer and resets elapsed seconds to {@code 0}.
     */
    public void reset() {
        running.set(false);
        elapsedSeconds.set(0L);
    }

    /**
     * Sets elapsed seconds explicitly (for example when restoring a saved game).
     *
     * @param seconds non-negative elapsed seconds
     * @throws IllegalArgumentException if {@code seconds} is negative
     */
    public void setElapsedSeconds(long seconds) {
        if (seconds < 0L) {
            throw new IllegalArgumentException("Elapsed seconds must be non-negative");
        }
        elapsedSeconds.set(seconds);
    }

    /**
     * Returns total elapsed gameplay seconds.
     *
     * @return elapsed seconds
     */
    public long getElapsedSeconds() {
        return elapsedSeconds.get();
    }

    /**
     * Returns whether the timer is actively counting.
     *
     * @return {@code true} if running
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * Advances the timer by exactly one second and notifies all tick listeners.
     *
     * <p>Exposed for deterministic unit testing and scheduled periodic execution.
     */
    public void tickOnce() {
        long current = elapsedSeconds.incrementAndGet();
        for (LongConsumer listener : tickListeners) {
            listener.accept(current);
        }
    }

    /**
     * Formats {@link #getElapsedSeconds()} as {@code MM:SS} (or {@code HH:MM:SS} at or above
     * one hour).
     *
     * @return formatted duration string
     */
    public String formatTime() {
        return formatDuration(elapsedSeconds.get());
    }

    /**
     * Formats an arbitrary second count as {@code MM:SS} or {@code HH:MM:SS}.
     *
     * @param totalSeconds duration in seconds
     * @return formatted duration string
     */
    public static String formatDuration(long totalSeconds) {
        long clamped = Math.max(0L, totalSeconds);
        long hours = clamped / SECONDS_PER_HOUR;
        long minutes = (clamped % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE;
        long seconds = clamped % SECONDS_PER_MINUTE;
        if (hours > 0L) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    /**
     * Registers a listener notified on each 1-second tick.
     *
     * @param listener consumer receiving updated elapsed seconds
     */
    public void addTickListener(LongConsumer listener) {
        if ((listener != null) && !tickListeners.contains(listener)) {
            tickListeners.add(listener);
        }
    }

    /**
     * Removes a previously registered tick listener.
     *
     * @param listener listener to remove
     */
    public void removeTickListener(LongConsumer listener) {
        tickListeners.remove(listener);
    }

    /**
     * Permanently stops the background scheduler thread and releases timer resources.
     */
    public void shutdown() {
        running.set(false);
        synchronized (scheduleLock) {
            if (scheduledTask != null) {
                scheduledTask.cancel(true);
                scheduledTask = null;
            }
            if (executor != null) {
                executor.shutdownNow();
                executor = null;
            }
        }
    }

    private void ensureScheduled() {
        if ((executor == null) || executor.isShutdown()) {
            ThreadFactory daemonFactory = runnable -> {
                Thread thread = new Thread(runnable, "sudoku-game-timer");
                thread.setDaemon(true);
                return thread;
            };
            this.executor = Executors.newSingleThreadScheduledExecutor(daemonFactory);
        }
        if ((scheduledTask == null) || scheduledTask.isCancelled()) {
            this.scheduledTask = executor.scheduleAtFixedRate(
                () -> {
                    if (running.get()) {
                        tickOnce();
                    }
                },
                1L,
                1L,
                TimeUnit.SECONDS
            );
        }
    }
}
