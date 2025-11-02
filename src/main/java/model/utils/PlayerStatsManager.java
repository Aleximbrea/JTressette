package model.utils;

import model.ModelManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Class that stores and load / updates player stats
 */
public class PlayerStatsManager {

    /**
     * This is the path to the output file where values are stored
     */
    private static final String FILE_PATH = "player_stats.yaml";
    private static final String DEFAULT_PLAYER_NAME = "Player1";

    /**
     * Instance of the class
     */
    private static PlayerStatsManager instance;

    /**
     * Player name
     */
    private String playerName;
    /**
     * Number of games played
     */
    private int gamesPlayed;
    /**
     * Number of games won
     */
    private int gamesWon;
    /**
     * Average score in games
     */
    private double averageScore;
    /**
     * Total time played in seconds
     */
    private int totalSecondsPlayed;
    /**
     * Used for Logging
     */
    private static final Logger logger = LoggerFactory.getLogger(PlayerStatsManager.class);

    /**
     * Load stats
     */
    private PlayerStatsManager() {
        loadStats();
    }

    /**
     * Returns the instance of the class
     * @return instance of the class
     */
    public static PlayerStatsManager getInstance() {
        if(instance == null)
            instance = new PlayerStatsManager();
        return instance;
    }

    /**
     * If the output file doesn't exist it creates it
     * If it does exist loads stats from it
     */
    private void loadStats() {
        logger.info("LOADING PLAYER STATS");
        File file = new File(FILE_PATH);
        Yaml yaml = new Yaml();

        if (!file.exists()) {
            logger.debug("STATS FILE NOT FOUND");
            resetStats();
            saveStats();
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            Map<String, Object> stats = yaml.load(fis);

            this.playerName = (String) stats.getOrDefault("playerName", "Unknown");
            this.gamesPlayed = ((Number) stats.getOrDefault("gamesPlayed", 0)).intValue();
            this.gamesWon = ((Number) stats.getOrDefault("gamesWon", 0)).intValue();
            this.averageScore = ((Number) stats.getOrDefault("averageScore", 0.0)).doubleValue();
            this.totalSecondsPlayed = ((Number) stats.getOrDefault("totalSecondsPlayed", 0)).intValue();
            logger.debug("STATS LOADED SUCCESSFULLY");
            System.out.printf("Hello %s \uD83D\uDD96\uD83C\uDFFB%n", playerName);

        } catch (IOException e) {
            logger.error("AN ERROR OCCURRED WHILE LOADING PLAYER STATS");
            resetStats();
        }
    }

    private void resetStats() {
        this.playerName = "Unknown";
        this.gamesPlayed = 0;
        this.gamesWon = 0;
        this.averageScore = 0.0;
        this.totalSecondsPlayed = 0;
    }

    public void saveStats() {
        logger.debug("SAVING PLAYER STATS");
        // SnakeYaml output configurations
        DumperOptions options = new DumperOptions();
        // Output more readable
        options.setPrettyFlow(true);
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);

        Yaml yaml = new Yaml(options);

        // Creating a map to pass to SnakeYAML
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("playerName", this.playerName);
        stats.put("gamesPlayed", this.gamesPlayed);
        stats.put("gamesWon", this.gamesWon);
        stats.put("averageScore", this.averageScore);
        stats.put("totalSecondsPlayed", this.totalSecondsPlayed);

        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            // Writing output file
            yaml.dump(stats, writer);
        } catch (IOException e) {
            logger.error("AN ERROR OCCURRED WHILE SAVING PLAYER STATS");
        }
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getGamesWon() {
        return gamesWon;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public int getTotalSecondsPlayed() {
        return totalSecondsPlayed;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName != null ? playerName : DEFAULT_PLAYER_NAME;
        saveStats();
    }

    public void incrementGamesPlayed() {
        this.gamesPlayed++;
        saveStats();
    }

    public void incrementGamesWon() {
        this.gamesWon++;
        saveStats();
    }

    public void updateAverageScore(double newScore) {
        if (gamesPlayed > 0) {
            this.averageScore = ((this.averageScore * (gamesPlayed - 1)) + newScore) / gamesPlayed;
        } else {
            this.averageScore = newScore;
        }
        saveStats();
    }

    public void addPlayTime(int seconds) {
        this.totalSecondsPlayed += seconds;
        saveStats();
    }
}

