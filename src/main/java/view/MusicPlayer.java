package view;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

/**
 * Plays music in the background
 */
public class MusicPlayer {
    /**
     * Instance of the class
     */
    private static MusicPlayer instance;
    /**
     * The audio clip playing
     */
    private Clip clip;
    /**
     * Status variable
     */
    private boolean isPlaying;
    /**
     * For logging
     */
    private static final Logger logger = LoggerFactory.getLogger(MusicPlayer.class);

    private MusicPlayer() {}

    public static MusicPlayer getInstance() {
        if (instance == null)
            instance = new MusicPlayer();
        return instance;
    }

    /**
     * Play a song
     * @param filePath path to the wav file of the song
     * @param loop play in loop
     */
    public void play(String filePath, boolean loop) {
        // Terminating previous song
        stop();

        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream(filePath);
            if (is == null) {
                throw new IllegalArgumentException("Resource not found: " + filePath);
            }
            BufferedInputStream bis = new BufferedInputStream(is);

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bis);

            clip = AudioSystem.getClip();
            clip.open(audioStream);

            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }

            clip.start();
            isPlaying = true;

        } catch (Exception e) {
            logger.error("An error occurred while loading song %s".formatted(filePath));
            e.printStackTrace();
        }
    }

    /**
     * Stop the music
     */
    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
            isPlaying = false;
        }
    }

    /**
     * Pause the music
     */
    public void pause() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            isPlaying = false;
        }
    }

    /**
     * Resume the music
     */
    public void resume() {
        if (clip != null && !clip.isRunning()) {
            clip.start();
            isPlaying = true;
        }
    }

    /**
     * Is music playing
     * @return true if music is playing
     */
    public boolean isPlaying() {
        return isPlaying && clip != null && clip.isRunning();
    }

    /**
     * Play the song Gymnopedie
     */
    public static void playHomeMusic() {
        MusicPlayer player = MusicPlayer.getInstance();
        player.play("audio/gymnopedie.wav", true);
    }

    /**
     * Play Moonlight Sonata
     */
    public static void playGameMusic() {
        MusicPlayer.getInstance().play("audio/moonlight_sonata.wav", true);
    }
}