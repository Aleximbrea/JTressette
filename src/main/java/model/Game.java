package model;

import model.utils.UniqueNameManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a game of Tressette
 */
public class Game {
    /**
     * Threshold to win
     */
    private int winThreshold;
    /**
     * The teams playing the game
     */
    private List<Team> teams;
    /**
     * Number of players playing
     */
    private int nOfPlayers;
    /**
     * Reference to current match
     */
    private Match currentMatch;
    /**
     * Boolean for the state of the game
     * True if the game has ended
     */
    private boolean gameEnded = false;
    /**
     * For logging
     */
    private static final Logger logger = LoggerFactory.getLogger(Game.class);

    public Game(int winThreshold, int nOfPlayers) {
        this.winThreshold = winThreshold;
        this.nOfPlayers = nOfPlayers;
        // Resetting all used names because a new game is being created
        UniqueNameManager.getInstance().resetAllNames();
        // Creating the teams
        setupTeams();
    }

    /**
     * Chooses how to set up teams based on the number of players
     */
    private void setupTeams() {

        teams = new ArrayList<>();

        try {
            switch (nOfPlayers) {
                case 2 -> setupTwoPlayerGame();
                case 3 -> setupThreePlayerGame();
                case 4 -> setupFourPlayerGame();
                default -> throw new IllegalArgumentException("Games can be of 2, 3, or 4 players!");
            }
            // Writing teams and players
            for (Team t : teams) {
                System.out.println("TEAM %s".formatted(t.getName()));
                for (Player p : t.getPlayers()) {
                    System.out.println(" - %s".formatted(p.getName()));
                }
            }

        } catch (Exception e) {
            logger.error("AN ERROR OCCURED WHILE CREATING TEAMS - %s".formatted(e.toString()));
        }
    }

    /**
     * Creates two teams of 1 player each
     */
    private void setupTwoPlayerGame() {
        Team team1 = new Team();
        Team team2 = new Team();

        team1.addPlayer(ModelManager.getInstance().getRealPlayer());
        team2.addPlayer(new Bot());

        teams.add(team1);
        teams.add(team2);
    }

    /**
     * Creates two teams
     * Team 1 - Real player + Morto
     * Team 2 - Two bots
     */
    private void setupThreePlayerGame() {
        Team team1 = new Team();
        Team team2 = new Team();

        Player realPlayer = ModelManager.getInstance().getRealPlayer();
        Morto morto = new Morto();

        team1.addPlayer(realPlayer);
        team1.addPlayer(morto);
        team2.addPlayer(new Bot());
        team2.addPlayer(new Bot());

        teams.add(team1);
        teams.add(team2);
    }

    /**
     * Creates two teams of two player
     * Team 1 - Real player + Bot
     * Team 2 - Two bots
     */
    private void setupFourPlayerGame() {
        Team team1 = new Team();
        Team team2 = new Team();

        team1.addPlayer(ModelManager.getInstance().getRealPlayer());
        team1.addPlayer(new Bot());
        team2.addPlayer(new Bot());
        team2.addPlayer(new Bot());

        teams.add(team1);
        teams.add(team2);
    }

    /**
     * Starts a new match of the game if it isn't ended
     */
    public void startMatch() {
        if (!gameEnded) {
            logger.info("STARTING NEW MATCH");
            currentMatch = new Match(teams);
            currentMatch.start();

        } else {
            logger.info("CURRENT GAME HAS ENDED - START A NEW ONE");
        }
    }

    /**
     * Manages the end of a match and checks if a game is over
     */
    public void onMatchEnded() {

        // Checking if a team has reached the winning threshold
        Team gameWinner = null;
        for (Team team : teams) {
            if (team.getScore() >= winThreshold) {
                gameWinner = team;
                break;
            }
        }

        // Notifying game end
        if (gameWinner != null) {
            gameEnded = true;
            ModelManager.getInstance().notifyEvent(ModelManager.GameEvent.GAME_ENDED, gameWinner);
        }
    }


    public int getWinThreshold() {
        return winThreshold;
    }


    public List<Team> getTeams() {
        return teams;
    }

    public int getNumOfPlayers() {
        return nOfPlayers;
    }

    public Match getCurrentMatch() {
        return currentMatch;
    }

    public boolean isGameEnded() {
        return gameEnded;
    }
}
