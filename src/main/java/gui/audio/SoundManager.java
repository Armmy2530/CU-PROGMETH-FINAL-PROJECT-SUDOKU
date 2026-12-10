/*
 * JavaFX AudioClip manager loading bundled WAV cues via ClassLoader with mute control.
 */
package gui.audio;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import javafx.scene.media.AudioClip;

/**
 * Loads and plays bundled {@link SoundEffect} clips from the application classpath via
 * {@link ClassLoader#getResource(String)}, degrading safely in headless or audio-less environments.
 */
public class SoundManager {

    private static final double DEFAULT_VOLUME = 0.65;

    private final Map<SoundEffect, AudioClip> clipCache = new EnumMap<>(SoundEffect.class);
    private boolean muted;
    private double volume = DEFAULT_VOLUME;

    /**
     * Creates a new unmuted {@code SoundManager} that loads clips lazily on first playback.
     */
    public SoundManager() {
        this.muted = false;
    }

    /**
     * Plays {@code effect} if audio is not muted and the runtime supports {@link AudioClip}.
     *
     * @param effect sound cue to play
     */
    public void play(SoundEffect effect) {
        Objects.requireNonNull(effect, "SoundEffect must not be null");
        if (muted) {
            return;
        }
        AudioClip clip = loadClip(effect);
        if (clip != null) {
            try {
                if (effect == SoundEffect.LOSE_CP) {
                    clip.stop();
                }
                clip.play(volume);
            } catch (RuntimeException ignored) {
                // Ignore playback failures in headless CI or audio-less environments.
            }
        }
    }

    /**
     * Stops {@code effect} if it is currently playing.
     *
     * @param effect sound cue to stop
     */
    public void stop(SoundEffect effect) {
        Objects.requireNonNull(effect, "SoundEffect must not be null");
        AudioClip clip = clipCache.get(effect);
        if (clip != null) {
            try {
                clip.stop();
            } catch (RuntimeException ignored) {
                // Ignore stop failures in headless CI or audio-less environments.
            }
        }
    }

    /**
     * Stops every cached audio clip that may currently be playing.
     */
    public void stopAll() {
        for (AudioClip clip : clipCache.values()) {
            if (clip != null) {
                try {
                    clip.stop();
                } catch (RuntimeException ignored) {
                    // Ignore stop failures in headless CI or audio-less environments.
                }
            }
        }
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
        if (muted) {
            stopAll();
        }
    }

    /**
     * Toggles the mute flag and returns the updated mute state.
     *
     * @return new value of {@link #isMuted()}
     */
    public boolean toggleMuted() {
        setMuted(!this.muted);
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

    private AudioClip loadClip(SoundEffect effect) {
        if (clipCache.containsKey(effect)) {
            return clipCache.get(effect);
        }
        URL url = resolveResource(effect);
        if (url == null) {
            return null;
        }
        try {
            AudioClip clip = new AudioClip(url.toExternalForm());
            clipCache.put(effect, clip);
            return clip;
        } catch (RuntimeException | UnsatisfiedLinkError ignored) {
            clipCache.put(effect, null);
            return null;
        }
    }
}
