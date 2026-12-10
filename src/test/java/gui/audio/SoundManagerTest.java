/*
 * Unit tests for SoundEffect resource resolution and SoundManager mute/volume state.
 */
package gui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import org.junit.jupiter.api.Test;

/**
 * Verifies every bundled WAV cue loads cleanly via {@link ClassLoader} and mute/volume controls work.
 */
class SoundManagerTest {

    @Test
    void everySoundEffectResolvesToValidWavResourceOnClasspath() throws IOException {
        for (SoundEffect effect : SoundEffect.values()) {
            URL url = SoundManager.resolveResource(effect);
            assertNotNull(url, "Missing classpath audio resource for " + effect);
            try (InputStream stream = url.openStream()) {
                byte[] header = stream.readNBytes(12);
                assertEquals(12, header.length, "Truncated WAV header for " + effect);
                assertEquals('R', (char) header[0]);
                assertEquals('I', (char) header[1]);
                assertEquals('F', (char) header[2]);
                assertEquals('F', (char) header[3]);
                assertEquals('W', (char) header[8]);
                assertEquals('A', (char) header[9]);
                assertEquals('V', (char) header[10]);
                assertEquals('E', (char) header[11]);
            }
        }
    }

    @Test
    void muteAndVolumeControlsUpdateSafely() {
        SoundManager manager = new SoundManager();
        assertFalse(manager.isMuted());
        assertTrue(manager.toggleMuted());
        assertTrue(manager.isMuted());
        manager.play(SoundEffect.CLICK);

        manager.setVolume(2.0);
        assertEquals(1.0, manager.getVolume());
        manager.setVolume(-0.5);
        assertEquals(0.0, manager.getVolume());
    }

    @Test
    void everySoundEffectDecodesAsValidPcmAudioStream() throws IOException, UnsupportedAudioFileException {
        for (SoundEffect effect : SoundEffect.values()) {
            URL url = SoundManager.resolveResource(effect);
            assertNotNull(url);
            try (InputStream raw = new BufferedInputStream(url.openStream());
                    AudioInputStream stream = AudioSystem.getAudioInputStream(raw)) {
                assertTrue(stream.getFrameLength() > 0, "Empty audio frames for " + effect);
                assertTrue(stream.getFormat().getSampleRate() > 0, "Invalid sample rate for " + effect);
            }
        }
    }
}
