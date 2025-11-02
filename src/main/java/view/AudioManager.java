package view;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Class that plays audio of game effects
 */
public class AudioManager {
	/**
	 * Singleton class
	 */
	private static AudioManager instance;
	/**
	 * Memory of sounds
	 */
	private final Map<String, Clip> soundCache;
	/**
	 * For logging
	 */
	private final static Logger logger = LoggerFactory.getLogger(AudioManager.class);


	public static AudioManager getInstance() {
		if (instance == null)
			instance = new AudioManager();
		return instance;
	}


	private AudioManager() {
		soundCache = new HashMap<>();
		// Loading audio clips in memory
		loadSound("button_click", "audio/button_click.wav");
		loadSound("card", "audio/card_flip.wav");
		loadSound("beep", "audio/beep.wav");
		loadSound("win", "audio/winning.wav");
		loadSound("lose", "audio/lose.wav");
		loadSound("knock", "audio/knock.wav");
		loadSound("fly", "audio/flying.wav");
		loadSound("slide", "audio/sliding.wav");
	}

	/**
	 * Load a sound into memory
	 * @param name name to give to the sound
	 * @param filePath path to the file
	 */
	private void loadSound(String name, String filePath) {
		try {
			InputStream is = getClass().getClassLoader().getResourceAsStream(filePath);
			if (is == null) {
				throw new IllegalArgumentException("Resource not found: " + filePath);
			}
			BufferedInputStream bis = new BufferedInputStream(is);

			AudioInputStream audioStream = AudioSystem.getAudioInputStream(bis);

			Clip clip = AudioSystem.getClip();
			clip.open(audioStream);

			soundCache.put(name, clip);

		} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
			e.printStackTrace();
			logger.error("Couldn't play sound at %s".formatted(filePath));
		}
	}

	/**
	 * Play a sound if present in the sound manager
	 * @param name key of the sound to play
	 */
	public void play(String name) {
		Clip clip = soundCache.get(name);
		if (clip != null) {
			if (clip.isRunning()) {
				clip.stop();
			}
			clip.setFramePosition(0);

			clip.start();
		} else {
			logger.error("Sound not found %s".formatted(name));
		}
	}

	/**
	 * Get the name of the sounds present in memory
	 * @return list of sounds in memory
	 */
	public List<String> getSounds() {
		return soundCache.keySet().stream().toList();
	}
}
