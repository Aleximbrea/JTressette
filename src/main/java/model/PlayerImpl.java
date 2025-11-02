package model;

import ch.qos.logback.core.model.Model;
import model.utils.PlayerStatsManager;

/**
 * Represents the real player
 */
public class PlayerImpl extends Player {
    /**
     * This class is a singleton
     */
    private static PlayerImpl instance;

    /**
     * Initializes the player this the name saved on the stats file
     */
    private PlayerImpl() {
        super(PlayerStatsManager.getInstance().getPlayerName());
    }

    /**
     * Returns the instance of the player
     * @return instance of the player
     */
    public static PlayerImpl getInstance() {
        if (instance == null)
            instance = new PlayerImpl();
        return instance;
    }

    @Override
    public void setName(String name) {
        super.setName(name);
        PlayerStatsManager.getInstance().setPlayerName(name);
    }
}
