package ui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;

public final class SoundEffects {

    public enum Effect {
        START("/sounds/start.wav"),
        MOVE("/sounds/move.wav"),
        RESERVE("/sounds/reserve.wav"),
        DOCK("/sounds/dock.wav"),
        ALERT("/sounds/alert.wav");

        private final String resourcePath;

        Effect(String resourcePath) {
            this.resourcePath = resourcePath;
        }
    }

    private final Map<Effect, byte[]> audioCache = new EnumMap<>(Effect.class);
    private boolean muted = false;

    public SoundEffects() {
        for (Effect effect : Effect.values()) {
            audioCache.put(effect, readResourceBytes(effect.resourcePath));
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public void play(Effect effect) {
        if (muted || effect == null) {
            return;
        }
        byte[] data = audioCache.get(effect);
        if (data == null || data.length == 0) {
            return;
        }

        try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                new BufferedInputStream(new ByteArrayInputStream(data)))) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException ex) {
            // Keep UI responsive even if an audio device or format is unavailable.
        }
    }

    private static byte[] readResourceBytes(String path) {
        try (InputStream is = SoundEffects.class.getResourceAsStream(path)) {
            if (is == null) {
                return null;
            }
            return is.readAllBytes();
        } catch (IOException ex) {
            return null;
        }
    }
}
