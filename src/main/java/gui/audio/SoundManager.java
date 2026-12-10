/*
 * Cross-platform Java Sound (javax.sound.sampled) manager playing bundled PCM WAV cues with mute/volume control.
 */
package gui.audio;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Loads and plays bundled PCM WAV {@link SoundEffect} clips from the application classpath via
 * {@link ClassLoader#getResource(String)} using {@code javax.sound.sampled.Clip}, avoiding
 * native GStreamer/JavaFX media failures on Linux while degrading safely in headless environments.
 */
public class SoundManager {

    private static final double DEFAULT_VOLUME = 0.85;
    private static final double MIN_AUDIBLE_VOLUME = 0.0001;

    private final Map<SoundEffect, DecodedSound> soundCache = new EnumMap<>(SoundEffect.class);
    private final ExecutorService playbackExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "sudoku-sound-player");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean muted;
    private volatile double volume = DEFAULT_VOLUME;

    /**
     * Creates a new unmuted {@code SoundManager} that loads and caches WAV clips lazily.
     */
    public SoundManager() {
        this.muted = false;
    }

    /**
     * Plays {@code effect} asynchronously if audio is unmuted and an audio mixer is available.
     *
     * @param effect sound cue to play
     */
    public void play(SoundEffect effect) {
        Objects.requireNonNull(effect, "SoundEffect must not be null");
        double activeVolume = volume;
        if (muted || (activeVolume <= 0.0)) {
            return;
        }
        playbackExecutor.execute(() -> playBlocking(effect, activeVolume));
    }

    /**
     * Returns whether audio playback is currently muted.
     *
     * @return {@code true} if muted
     */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Enables or disables audio muting.
     *
     * @param muted {@code true} to silence all sound effects
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /**
     * Toggles the mute flag and returns the updated mute state.
     *
     * @return new value of {@link #isMuted()}
     */
    public boolean toggleMuted() {
        this.muted = !this.muted;
        return this.muted;
    }

    /**
     * Returns the current playback volume in {@code [0.0, 1.0]}.
     *
     * @return playback volume
     */
    public double getVolume() {
        return volume;
    }

    /**
     * Sets playback volume clamped to {@code [0.0, 1.0]}.
     *
     * @param volume desired volume level
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
    }

    /**
     * Resolves the classpath URL for {@code effect} via {@link ClassLoader#getResource(String)}.
     *
     * @param effect target sound effect
     * @return resolved resource {@link URL}, or null if missing
     */
    public static URL resolveResource(SoundEffect effect) {
        Objects.requireNonNull(effect, "SoundEffect must not be null");
        ClassLoader loader = SoundManager.class.getClassLoader();
        return loader == null ? null : loader.getResource(effect.getResourcePath());
    }

    private void playBlocking(SoundEffect effect, double activeVolume) {
        DecodedSound sound = loadDecodedSound(effect);
        if (sound == null) {
            return;
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.open(sound.format(), sound.pcmBytes(), 0, sound.pcmBytes().length);
            applyGain(clip, activeVolume);
            clip.start();
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException ignored) {
            // Degrade silently in headless CI or audio-less environments.
        }
    }

    private void applyGain(Clip clip, double linearVolume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float dB = (float) (20.0 * Math.log10(Math.max(MIN_AUDIBLE_VOLUME, linearVolume)));
        float clamped = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
        gain.setValue(clamped);
    }

    private DecodedSound loadDecodedSound(SoundEffect effect) {
        if (soundCache.containsKey(effect)) {
            return soundCache.get(effect);
        }
        URL url = resolveResource(effect);
        if (url == null) {
            soundCache.put(effect, null);
            return null;
        }
        try (InputStream raw = new BufferedInputStream(url.openStream());
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(raw)) {
            AudioFormat format = audioStream.getFormat();
            byte[] pcmBytes = audioStream.readAllBytes();
            DecodedSound decoded = new DecodedSound(format, pcmBytes);
            soundCache.put(effect, decoded);
            return decoded;
        } catch (UnsupportedAudioFileException | IOException ignored) {
            soundCache.put(effect, null);
            return null;
        }
    }

    private record DecodedSound(AudioFormat format, byte[] pcmBytes) {
    }
}
