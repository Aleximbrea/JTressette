package model;

import model.utils.UniqueNameManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a team in the game
 * Teams can be of 1 or 2 Players
 */
public class Team {

    /**
     * The list of Players in the Team
     * Teams can have only one player
     */
    private List<Player> players = new ArrayList<>();
    /**
     * The score of the team
     * Initialized at zero
     */
    private int score = 0;
    /**
     * The name of the team
     */
    private final String name;

    /**
     * Creates a new team using a random name
     */
    public Team() {
        name = UniqueNameManager.getInstance().getUniqueTeamName();
    }

    /**
     * Adds a player to the team
     * @param player the player to add to the team
     */
    public void addPlayer(Player player) {
        if (players.size() >= 2) {
            throw new IllegalStateException("A team can have at most 2 players");
        }
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }

        players.add(player);
        player.setTeam(this);
    }

    /**
     * Returns the list of players
     * @return the list of players
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns team score
     * @return team score
     */
    public int getScore() {
        return score;
    }

    /**
     * Increments the score of the team
     * @param points the points to add to the score
     */
    public void addPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        this.score += points;
    }

    public String getName() {
        return name;
    }
}
